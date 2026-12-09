package com.qualcomm.qtil.aptxals;

import android.app.ActivityManager;
import android.app.ActivityTaskManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.media.AudioDeviceCallback;
import android.media.AudioDeviceInfo;
import android.media.AudioManager;
import android.media.AudioPlaybackConfiguration;
import android.media.AudioRecordingConfiguration;
import android.media.Spatializer;
import android.os.Handler;
import android.os.Message;
import android.os.RemoteException;
import android.util.Log;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.StringTokenizer;
import java.util.concurrent.Executors;

/* JADX INFO: loaded from: classes.dex */
public class aptxalsAudioMonitor extends Handler {
    private static final String APTX = "APTX";
    private static final String APTX_HD = "APTX_HD";
    private static final String AUTO_ADJUST = "AUTO_ADJUST";
    private static final boolean DBG = false;
    private static final int EVENT_APP_CHECK_FOCUS = 3;
    private static final int EVENT_APP_IMPORTANCE_CHANGED = 2;
    private static final int EVENT_APTXALS_AUDIO_PLAYBACK_MONITOR_DISABLED = 6;
    private static final int EVENT_APTXALS_AUDIO_PLAYBACK_MONITOR_ENABLED = 5;
    private static final int EVENT_APTXALS_AUDIO_RECORDING_MONITOR_DISABLED = 8;
    private static final int EVENT_APTXALS_AUDIO_RECORDING_MONITOR_ENABLED = 7;
    private static final int EVENT_APTXALS_SPATIALIZER_MONITOR_DISABLED = 10;
    private static final int EVENT_APTXALS_SPATIALIZER_MONITOR_ENABLED = 9;
    private static final int EVENT_AUDIO_DEVICE_CHANGED = 4;
    private static final int EVENT_PLAYBACK_CONFIG_CHANGED = 0;
    private static final int EVENT_RECORDING_CONFIG_CHANGED = 1;
    private static final int EVENT_REFRESH_AUDIO_CONFIG = 11;
    private static final String GAMING_MODE = "GAMING_MODE";
    private static final String HIGH_QUALITY = "HIGH_QUALITY";
    private static final String TAG = "aptxalsAudioMonitor";
    private static final boolean VDBG = false;
    private aptxalsAudioPlaybackClientList mAudioPlaybackClientList;
    private aptxalsAudioRecordingClientList mAudioRecordingClientList;
    Context mContext;
    private static long UPDATE_INTERVAL_MS = 1000;
    private static boolean mAudioDeviceConnected = false;
    private static ActivityManager mActivityMgr = null;
    private static AudioManager mAudioMgr = null;
    private static AudioDeviceMonitor mAudioDeviceMonitor = null;
    private static AudioPlaybackConfigsMonitor mAPCMonitor = null;
    private static AudioRecordingonfigsMonitor mARCMonitor = null;
    private static Spatializer mSpatializer = null;
    private static boolean mAudioPlaybackRegisteredListeners = false;
    private static boolean mAudioRecordingRegisteredListeners = false;
    private static boolean mSpatializerRegisteredListener = false;
    private static aptxalsApplication mApp = null;
    private HeadTrackerAvailableListener mHeadTrackerAvailableListener = null;
    private SpatializerStateChangedListener mSpatializerStateChangedListener = null;
    private String mFocusedPackageName = "";
    private String mPrevFocusedPackageName = "";
    private String mProfilePref = "";
    private boolean mFocusedPackageUsedGamingMode = false;
    private boolean mPlaybackConfigPending = false;
    private boolean mIsSpatializerEnabled = false;
    private boolean mIsSpatializerAvailable = false;
    private boolean mIsHeadTrackerAvailable = false;
    private boolean mFocusedPackageFound = false;
    private boolean mFocusedAppWithAudioPlayback = false;
    private boolean mFocusedAppUsingFastMixer = false;
    private boolean mFocusedAppUsingHighSampleRate = false;
    private boolean mForegroundAppAudioFormat16bit = false;
    private boolean mBackgroundAppAudioFormat16bit = false;
    private boolean mForegroundAppSpatialAudioTrack = false;
    private boolean mBackgroundAppActiveSpatialAudioTrack = false;
    private boolean mSystemAudioRecording = false;
    private boolean mGamingAudioRecording = false;
    private ActivityManager.OnUidImportanceListener mUidImportanceForegroundListener = new ActivityManager.OnUidImportanceListener() { // from class: com.qualcomm.qtil.aptxals.aptxalsAudioMonitor.1
        public void onUidImportance(int uid, int importance) {
            if (!aptxalsAudioMonitor.mAudioDeviceConnected) {
                return;
            }
            Message msg = aptxalsAudioMonitor.this.obtainMessage(aptxalsAudioMonitor.EVENT_APP_IMPORTANCE_CHANGED);
            msg.arg1 = uid;
            msg.arg2 = importance;
            aptxalsAudioMonitor.this.sendMessage(msg);
        }
    };

    public aptxalsAudioMonitor(Context context) {
        this.mContext = null;
        this.mAudioPlaybackClientList = null;
        this.mAudioRecordingClientList = null;
        this.mContext = context;
        mApp = (aptxalsApplication) this.mContext;
        mAudioMgr = new AudioManager(this.mContext);
        if (mAudioMgr == null) {
            Log.e(TAG, "unable to get handle to AudioManager");
            return;
        }
        mAPCMonitor = new AudioPlaybackConfigsMonitor();
        if (mAPCMonitor == null) {
            Log.e(TAG, "unable to create AudioPlaybackConfigsMonitor");
            return;
        }
        mARCMonitor = new AudioRecordingonfigsMonitor();
        if (mARCMonitor == null) {
            Log.e(TAG, "unable to create AudioRecordingonfigsMonitor");
            return;
        }
        mActivityMgr = (ActivityManager) this.mContext.getSystemService("activity");
        if (mActivityMgr == null) {
            Log.e(TAG, "unable to get handle to ActivityManager");
            return;
        }
        mAudioDeviceMonitor = new AudioDeviceMonitor();
        if (mAudioDeviceMonitor == null) {
            Log.e(TAG, "unable to create AudioDeviceMonitor");
            return;
        }
        this.mAudioPlaybackClientList = new aptxalsAudioPlaybackClientList(this.mContext);
        if (this.mAudioPlaybackClientList == null) {
            Log.e(TAG, "unable to create aptxalsAudioPlaybackClientList");
            return;
        }
        this.mAudioRecordingClientList = new aptxalsAudioRecordingClientList(this.mContext);
        if (this.mAudioRecordingClientList == null) {
            Log.e(TAG, "unable to create aptxalsAudioRecordingClientList");
        } else {
            SetAptxalsAudioRecordingMonitorEnabled(true);
            Log.d(TAG, "creation complete");
        }
    }

    public void SetAptxalsAudioPlaybackMonitorEnabled(boolean enabled) {
        if (enabled) {
            Message msg = obtainMessage(EVENT_APTXALS_AUDIO_PLAYBACK_MONITOR_ENABLED);
            sendMessage(msg);
        } else {
            Message msg2 = obtainMessage(EVENT_APTXALS_AUDIO_PLAYBACK_MONITOR_DISABLED);
            sendMessage(msg2);
        }
    }

    public void SetAptxalsAudioRecordingMonitorEnabled(boolean enabled) {
        if (enabled) {
            Message msg = obtainMessage(EVENT_APTXALS_AUDIO_RECORDING_MONITOR_ENABLED);
            sendMessage(msg);
        } else {
            Message msg2 = obtainMessage(EVENT_APTXALS_AUDIO_RECORDING_MONITOR_DISABLED);
            sendMessage(msg2);
        }
    }

    public void SetAptxalsSpatializerMonitorEnabled(boolean enabled) {
        if (enabled && mApp.IsAptXAdaptiveSelected()) {
            Message msg = obtainMessage(EVENT_APTXALS_SPATIALIZER_MONITOR_ENABLED);
            sendMessage(msg);
        } else {
            Message msg2 = obtainMessage(EVENT_APTXALS_SPATIALIZER_MONITOR_DISABLED);
            sendMessage(msg2);
        }
    }

    public void RefreshAudioConfig() {
        Log.i(TAG, "RefreshAudioConfig");
        removeMessages(EVENT_REFRESH_AUDIO_CONFIG);
        Message msg = obtainMessage(EVENT_REFRESH_AUDIO_CONFIG);
        sendMessage(msg);
    }

    private void refreshAudioConfig() {
        if (this.mAudioPlaybackClientList != null) {
            this.mAudioPlaybackClientList.Clear();
            Log.i(TAG, "refreshAudioConfig: cleared mAudioPlaybackClientList");
        }
        if (this.mAudioRecordingClientList != null) {
            this.mAudioRecordingClientList.Clear();
            Log.i(TAG, "refreshAudioConfig: cleared mAudioRecordingClientList");
        }
        SendEventRecordingConfigChanged();
        SendEventPlaybackConfigChanged();
    }

    public void SendEventPlaybackConfigChanged() {
        Log.i(TAG, "SendEventPlaybackConfigChanged");
        removeMessages(EVENT_PLAYBACK_CONFIG_CHANGED);
        Message msg = obtainMessage(EVENT_PLAYBACK_CONFIG_CHANGED);
        msg.arg1 = EVENT_PLAYBACK_CONFIG_CHANGED;
        sendMessage(msg);
    }

    public void SendEventRecordingConfigChanged() {
        Log.i(TAG, "SendEventRecordingConfigChanged");
        removeMessages(EVENT_RECORDING_CONFIG_CHANGED);
        Message msg = obtainMessage(EVENT_RECORDING_CONFIG_CHANGED);
        msg.arg1 = EVENT_PLAYBACK_CONFIG_CHANGED;
        sendMessage(msg);
    }

    private void aptxalsAudioPlaybackMonitorEnabled() {
        if (!mAudioPlaybackRegisteredListeners) {
            mAudioMgr.registerAudioPlaybackCallback(mAPCMonitor, this);
            SendEventRecordingConfigChanged();
            SendEventPlaybackConfigChanged();
            if (mActivityMgr != null && this.mUidImportanceForegroundListener != null) {
                Log.i(TAG, "listening for app focus changed events");
                mActivityMgr.addOnUidImportanceListener(this.mUidImportanceForegroundListener, 200);
                Log.i(TAG, "added mUidImportanceForegroundListener");
                mAudioPlaybackRegisteredListeners = true;
                Log.i(TAG, "listening for focus and audio playback changed events");
                Message msg = obtainMessage(EVENT_APP_CHECK_FOCUS);
                sendMessage(msg);
            }
        }
    }

    private void aptxalsAudioRecordingMonitorEnabled() {
        if (!mAudioRecordingRegisteredListeners) {
            mAudioMgr.registerAudioRecordingCallback(mARCMonitor, this);
            SendEventRecordingConfigChanged();
            mAudioRecordingRegisteredListeners = true;
            Log.i(TAG, "listening for audio recording changed events");
        }
    }

    private void aptxalsSpatializerMonitorEnabled() {
        if (!mSpatializerRegisteredListener) {
            try {
                mSpatializer = mAudioMgr.getSpatializer();
                if (mSpatializer == null) {
                    throw new RuntimeException("failed to get handle to Spatializer: " + mSpatializer);
                }
                this.mHeadTrackerAvailableListener = new HeadTrackerAvailableListener();
                if (this.mHeadTrackerAvailableListener == null) {
                    throw new RuntimeException("failed to create mHeadTrackerAvailableListener: " + this.mHeadTrackerAvailableListener);
                }
                this.mSpatializerStateChangedListener = new SpatializerStateChangedListener();
                if (this.mSpatializerStateChangedListener == null) {
                    throw new RuntimeException("failed to create mSpatializerStateChangedListener: " + this.mSpatializerStateChangedListener);
                }
                if (mSpatializer != null && this.mHeadTrackerAvailableListener != null) {
                    mSpatializer.addOnHeadTrackerAvailableListener(Executors.newSingleThreadExecutor(), this.mHeadTrackerAvailableListener);
                    Log.i(TAG, "aptxalsSpatializerMonitorEnabled: added mHeadTrackerAvailableListener");
                }
                if (mSpatializer != null && this.mSpatializerStateChangedListener != null) {
                    mSpatializer.addOnSpatializerStateChangedListener(Executors.newSingleThreadExecutor(), this.mSpatializerStateChangedListener);
                    Log.i(TAG, "aptxalsSpatializerMonitorEnabled: added mSpatializerStateChangedListener");
                }
                mSpatializerRegisteredListener = true;
            } catch (RuntimeException r) {
                Log.e(TAG, "aptxalsSpatializerMonitorEnabled: RuntimeException: " + r.toString());
                return;
            }
        }
        if (mSpatializerRegisteredListener) {
            try {
                this.mIsSpatializerEnabled = mSpatializer.isEnabled();
                this.mIsSpatializerAvailable = mSpatializer.isAvailable();
                this.mIsHeadTrackerAvailable = mSpatializer.isHeadTrackerAvailable();
                setHeadTrackerAvailable(this.mIsHeadTrackerAvailable);
            } catch (RuntimeException r2) {
                Log.e(TAG, "aptxalsSpatializerMonitorEnabled: RuntimeException: " + r2.toString());
            }
        }
    }

    private void aptxalsAudioPlaybackMonitorDisabled() {
        if (mAudioPlaybackRegisteredListeners) {
            mAudioMgr.unregisterAudioPlaybackCallback(mAPCMonitor);
            removeMessages(EVENT_PLAYBACK_CONFIG_CHANGED);
            removeMessages(EVENT_APP_CHECK_FOCUS);
            removeMessages(EVENT_APP_IMPORTANCE_CHANGED);
            if (mActivityMgr != null && this.mUidImportanceForegroundListener != null) {
                mActivityMgr.removeOnUidImportanceListener(this.mUidImportanceForegroundListener);
            }
            mAudioPlaybackRegisteredListeners = false;
            this.mFocusedPackageFound = false;
            this.mFocusedAppUsingFastMixer = false;
            this.mFocusedAppUsingHighSampleRate = false;
            this.mForegroundAppAudioFormat16bit = false;
            this.mBackgroundAppAudioFormat16bit = false;
            this.mFocusedAppWithAudioPlayback = false;
            this.mFocusedPackageName = "";
            this.mPrevFocusedPackageName = "";
            this.mProfilePref = "";
            this.mFocusedPackageUsedGamingMode = false;
            this.mPlaybackConfigPending = false;
            if (this.mAudioPlaybackClientList != null) {
                this.mAudioPlaybackClientList.Clear();
            }
            Log.i(TAG, "stopped listening for focus and audio playback changed events");
        }
    }

    private void aptxalsAudioRecordingMonitorDisabled() {
        if (mAudioRecordingRegisteredListeners) {
            mAudioMgr.unregisterAudioRecordingCallback(mARCMonitor);
            removeMessages(EVENT_RECORDING_CONFIG_CHANGED);
            mAudioRecordingRegisteredListeners = false;
            this.mGamingAudioRecording = false;
            this.mSystemAudioRecording = false;
            if (this.mAudioRecordingClientList != null) {
                this.mAudioRecordingClientList.Clear();
            }
            Log.i(TAG, "stopped listening for audio recording changed events");
        }
    }

    private void aptxalsSpatializerMonitorDisabled() {
        if (mSpatializerRegisteredListener) {
            if (mSpatializer != null && this.mHeadTrackerAvailableListener != null) {
                mSpatializer.removeOnHeadTrackerAvailableListener(this.mHeadTrackerAvailableListener);
                Log.i(TAG, "aptxalsSpatializerMonitorDisabled: remove mHeadTrackerAvailableListener");
            }
            if (mSpatializer != null && this.mSpatializerStateChangedListener != null) {
                mSpatializer.removeOnSpatializerStateChangedListener(this.mSpatializerStateChangedListener);
                Log.i(TAG, "aptxalsSpatializerMonitorDisabled: remove mSpatializerStateChangedListener");
            }
            mSpatializerRegisteredListener = false;
            this.mIsSpatializerEnabled = false;
            this.mIsSpatializerAvailable = false;
            this.mIsHeadTrackerAvailable = false;
            this.mForegroundAppSpatialAudioTrack = false;
            this.mBackgroundAppActiveSpatialAudioTrack = false;
        }
    }

    private class PackageStateBroadcastReceiver extends BroadcastReceiver {
        private PackageStateBroadcastReceiver(aptxalsAudioMonitor aptxalsaudiomonitor) {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            Log.e(aptxalsAudioMonitor.TAG, "PackageStateBroadcastReceiver:" + action);
        }
    }

    private String getFocusedPackageName() {
        this.mFocusedPackageName = "";
        try {
            ActivityTaskManager.RootTaskInfo focusedTask = ActivityTaskManager.getService().getFocusedRootTaskInfo();
            if (focusedTask != null && focusedTask.topActivity != null) {
                this.mFocusedPackageName = focusedTask.topActivity.getPackageName();
                return this.mFocusedPackageName;
            }
        } catch (RemoteException e) {
            Log.e(TAG, "cannot get focusedTask", e);
        }
        return this.mFocusedPackageName;
    }

    private void checkFocusedProcess() {
        boolean aptXSelected;
        boolean lc3Available;
        boolean aptXSelected2;
        boolean z;
        boolean aptXAdaptiveLeSelected;
        if (mAudioPlaybackRegisteredListeners) {
            removeMessages(EVENT_APP_CHECK_FOCUS);
            Message msg_delayed = obtainMessage(EVENT_APP_CHECK_FOCUS);
            sendMessageDelayed(msg_delayed, 1000L);
        }
        boolean aptXSelected3 = mApp.IsAptXSelected();
        boolean aptXHDSelected = mApp.IsAptXHDSelected();
        boolean aptXHDAvailable = mApp.IsAptXHDAvailable();
        boolean lc3Available2 = mApp.IsLc3Available();
        String getAptxAndAptxHdPriority = mApp.GetAptxAndAptxHdPriority();
        if (aptXHDAvailable && (aptXSelected3 || aptXHDSelected)) {
            if (aptXHDSelected && getAptxAndAptxHdPriority.equals(APTX)) {
                int CODEC_TYPE_APTX = aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX;
                mApp.SwitchCodec(CODEC_TYPE_APTX);
                return;
            } else if (aptXSelected3 && getAptxAndAptxHdPriority.equals(APTX_HD)) {
                int CODEC_TYPE_APTX_HD = aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_HD;
                mApp.SwitchCodec(CODEC_TYPE_APTX_HD);
                return;
            } else if (!lc3Available2) {
                return;
            }
        }
        this.mFocusedPackageName = getFocusedPackageName();
        String str = this.mFocusedPackageName;
        String str2 = TAG;
        boolean z2 = false;
        if (str == "") {
            Log.d(TAG, "mFocusedPackageName is empty");
            this.mFocusedPackageFound = false;
            this.mFocusedAppUsingFastMixer = false;
            this.mFocusedAppUsingHighSampleRate = false;
            this.mForegroundAppAudioFormat16bit = false;
            this.mBackgroundAppAudioFormat16bit = false;
            this.mFocusedAppWithAudioPlayback = false;
            this.mGamingAudioRecording = false;
            this.mSystemAudioRecording = false;
            return;
        }
        boolean z3 = true;
        this.mFocusedPackageFound = true;
        if (this.mFocusedPackageName.trim().equals(mApp.GetPackageName().trim())) {
            return;
        }
        Iterator<ActivityManager.RunningAppProcessInfo> it = mActivityMgr.getRunningAppProcesses().iterator();
        while (it.hasNext()) {
            ActivityManager.RunningAppProcessInfo process = it.next();
            StringTokenizer st = new StringTokenizer(process.processName, ":");
            if (st.hasMoreTokens()) {
                String processPackageName = st.nextToken();
                if (!this.mFocusedPackageName.equals(processPackageName) || process.importance > 325) {
                    aptXSelected = aptXSelected3;
                    lc3Available = z3;
                    it = it;
                    str2 = str2;
                    aptXSelected2 = z2;
                } else {
                    if (!this.mAudioRecordingClientList.IsEmpty()) {
                        this.mAudioRecordingClientList.SetFocused(process.pid, this.mFocusedPackageName);
                    }
                    boolean usingAudioProfileGamingMode = mApp.UsingAudioProfileGamingMode();
                    boolean getUsedGameAudioRecording = this.mAudioRecordingClientList.GetUsedGameAudioRecording(this.mFocusedPackageName);
                    boolean isForegroundAppAudioRecording = this.mAudioRecordingClientList.IsForegroundAppAudioRecording(this.mFocusedPackageName);
                    boolean hasBackgroundAppGameAudioRecording = this.mAudioRecordingClientList.HasBackgroundAppGameAudioRecording();
                    if ((usingAudioProfileGamingMode && (isForegroundAppAudioRecording || getUsedGameAudioRecording)) || hasBackgroundAppGameAudioRecording) {
                        this.mGamingAudioRecording = z3;
                        setGameAudioRecording(EVENT_APP_IMPORTANCE_CHANGED);
                        if (isForegroundAppAudioRecording) {
                            aptXSelected = aptXSelected3;
                            this.mAudioRecordingClientList.SetUsedGameAudioRecording(this.mFocusedPackageName);
                        } else {
                            aptXSelected = aptXSelected3;
                        }
                    } else {
                        aptXSelected = aptXSelected3;
                        if (!usingAudioProfileGamingMode && !getUsedGameAudioRecording) {
                            this.mGamingAudioRecording = false;
                            setGameAudioRecording(EVENT_RECORDING_CONFIG_CHANGED);
                        }
                    }
                    boolean packageChanged = !this.mFocusedPackageName.equals(this.mPrevFocusedPackageName);
                    if (packageChanged) {
                        this.mProfilePref = mApp.mProfilePrefFile.CheckPrefMap(this.mFocusedPackageName);
                        this.mPrevFocusedPackageName = this.mFocusedPackageName;
                        this.mFocusedPackageUsedGamingMode = false;
                        this.mFocusedAppUsingFastMixer = false;
                        this.mFocusedAppUsingHighSampleRate = false;
                    }
                    if (!this.mAudioPlaybackClientList.IsEmpty()) {
                        if (this.mPlaybackConfigPending && !packageChanged) {
                            return;
                        }
                        boolean aptXAdaptiveSelected = mApp.IsAptXAdaptiveSelected();
                        boolean aptXAdaptiveLeSelected2 = mApp.IsAptXAdaptiveLeSelected();
                        boolean found = this.mAudioPlaybackClientList.SetFocused(process.pid, this.mFocusedPackageName);
                        if (!mApp.IsSpatializerMonitorEnabled() || !aptXAdaptiveSelected || !this.mIsSpatializerEnabled) {
                            this.mForegroundAppSpatialAudioTrack = false;
                            this.mBackgroundAppActiveSpatialAudioTrack = false;
                        } else {
                            this.mForegroundAppSpatialAudioTrack = this.mAudioPlaybackClientList.IsForegroundAppSpatialAudioTrack();
                            this.mBackgroundAppActiveSpatialAudioTrack = this.mAudioPlaybackClientList.IsBackgroundAppActiveSpatialAudioTrack();
                        }
                        boolean mAppSpatialAudioTrack = this.mForegroundAppSpatialAudioTrack || this.mBackgroundAppActiveSpatialAudioTrack;
                        if (found) {
                            this.mFocusedAppWithAudioPlayback = true;
                            this.mForegroundAppAudioFormat16bit = false;
                            String getAudioProfileOverride = mApp.GetAudioProfileOverride();
                            if (getAudioProfileOverride.equals(GAMING_MODE)) {
                                aptXAdaptiveLeSelected = aptXAdaptiveLeSelected2;
                            } else {
                                aptXAdaptiveLeSelected = aptXAdaptiveLeSelected2;
                                if ((this.mProfilePref.equals(HIGH_QUALITY) || this.mProfilePref.equals(AUTO_ADJUST) || getAudioProfileOverride.equals(HIGH_QUALITY)) && mApp.Is96KSampleRateAvailable() && ((aptXAdaptiveSelected || aptXAdaptiveLeSelected) && (this.mAudioPlaybackClientList.IsFocussedAppUsingHighSampleRate() || this.mAudioPlaybackClientList.GetUsed96K(process.pid, this.mFocusedPackageName)))) {
                                    this.mFocusedAppUsingFastMixer = false;
                                    this.mFocusedAppUsingHighSampleRate = true;
                                    setAudioProfileHighQuality(false, this.mForegroundAppSpatialAudioTrack);
                                    setSampleRate(96000);
                                    this.mAudioPlaybackClientList.SetUsed96K(process.pid, this.mFocusedPackageName);
                                    return;
                                }
                            }
                            if (!getAudioProfileOverride.equals(HIGH_QUALITY) && (getAudioProfileOverride.equals(GAMING_MODE) || this.mProfilePref.equals(GAMING_MODE) || (this.mProfilePref.equals(AUTO_ADJUST) && (this.mAudioPlaybackClientList.IsFocussedAppUsingFastpath() || this.mFocusedPackageUsedGamingMode || (mApp.IsSpatializerMonitorEnabled() && aptXAdaptiveSelected && this.mIsSpatializerEnabled && this.mIsHeadTrackerAvailable && mAppSpatialAudioTrack))))) {
                                this.mFocusedAppUsingFastMixer = true;
                                this.mFocusedAppUsingHighSampleRate = false;
                                this.mFocusedPackageUsedGamingMode = this.mAudioPlaybackClientList.hasActivePlayback(this.mFocusedPackageName);
                                setAudioProfileGamingMode(getUsedGameAudioRecording, mAppSpatialAudioTrack);
                                if (aptXAdaptiveSelected || aptXAdaptiveLeSelected) {
                                    setSampleRate(48000);
                                }
                                return;
                            }
                            if (!getAudioProfileOverride.equals(GAMING_MODE) && (this.mProfilePref.equals(HIGH_QUALITY) || this.mProfilePref.equals(AUTO_ADJUST) || getAudioProfileOverride.equals(HIGH_QUALITY))) {
                                this.mFocusedAppUsingFastMixer = false;
                                this.mFocusedAppUsingHighSampleRate = false;
                                boolean useLossless44100 = (aptXAdaptiveSelected || aptXAdaptiveLeSelected)
                                        && mApp.IsAptxAdaptiveR2x2Supported()
                                        && mApp.IsSampleRateCapabilityAvailable(44100);
                                if (useLossless44100) {
                                    this.mForegroundAppAudioFormat16bit = this.mAudioPlaybackClientList.IsForegroundAppAudioFormat16bit();
                                }
                                setAudioProfileHighQuality(this.mForegroundAppAudioFormat16bit, this.mForegroundAppSpatialAudioTrack);
                                if (aptXAdaptiveSelected || aptXAdaptiveLeSelected) {
                                    setSampleRate(useLossless44100 ? 44100 : 48000);
                                }
                                return;
                            }
                            aptXSelected2 = false;
                            lc3Available = true;
                        } else {
                            this.mFocusedAppWithAudioPlayback = false;
                            this.mForegroundAppAudioFormat16bit = false;
                            this.mBackgroundAppAudioFormat16bit = false;
                            String getAudioProfileOverride = mApp.GetAudioProfileOverride();
                            boolean keepFocusedGamingMode = !getAudioProfileOverride.equals(HIGH_QUALITY)
                                    && (getAudioProfileOverride.equals(GAMING_MODE)
                                        || this.mProfilePref.equals(GAMING_MODE)
                                        || (this.mProfilePref.equals(AUTO_ADJUST)
                                            && this.mFocusedPackageUsedGamingMode));
                            if (keepFocusedGamingMode || (mApp.IsSpatializerMonitorEnabled() && aptXAdaptiveSelected && this.mIsSpatializerEnabled && this.mIsHeadTrackerAvailable && this.mBackgroundAppActiveSpatialAudioTrack)) {
                                this.mFocusedAppUsingFastMixer = keepFocusedGamingMode;
                                this.mFocusedAppUsingHighSampleRate = false;
                                setAudioProfileGamingMode(getUsedGameAudioRecording, keepFocusedGamingMode ? mAppSpatialAudioTrack : this.mBackgroundAppActiveSpatialAudioTrack);
                                if (aptXAdaptiveSelected || (keepFocusedGamingMode && aptXAdaptiveLeSelected2)) {
                                    setSampleRate(48000);
                                    return;
                                }
                                return;
                            }
                            if ((!aptXAdaptiveSelected && !aptXAdaptiveLeSelected2) || !mApp.Is96KSampleRateAvailable()) {
                                z = false;
                            } else {
                                if (this.mAudioPlaybackClientList.GetUsed96K(process.pid, this.mFocusedPackageName) || this.mAudioPlaybackClientList.IsBackgroundAppActiveUsed96K() || (mApp.GetSampleRate().equals("96000") && !this.mAudioPlaybackClientList.IsBackgroundAppActiveNotUsed96K())) {
                                    this.mFocusedAppUsingFastMixer = false;
                                    this.mFocusedAppUsingHighSampleRate = true;
                                    setAudioProfileHighQuality(false, this.mBackgroundAppActiveSpatialAudioTrack);
                                    setSampleRate(96000);
                                    return;
                                }
                                z = false;
                            }
                            this.mFocusedAppUsingFastMixer = z;
                            this.mFocusedAppUsingHighSampleRate = z;
                            boolean useLossless44100 = (aptXAdaptiveSelected || aptXAdaptiveLeSelected2)
                                    && mApp.IsAptxAdaptiveR2x2Supported()
                                    && mApp.IsSampleRateCapabilityAvailable(44100);
                            if (useLossless44100) {
                                this.mBackgroundAppAudioFormat16bit = this.mAudioPlaybackClientList.IsBackgroundAppActiveAudioFormat16bit();
                            }
                            setAudioProfileHighQuality(this.mBackgroundAppAudioFormat16bit, this.mBackgroundAppActiveSpatialAudioTrack);
                            if (aptXAdaptiveSelected || aptXAdaptiveLeSelected2) {
                                setSampleRate(useLossless44100 ? 44100 : 48000);
                            }
                            return;
                        }
                    } else {
                        Log.i(str2, "checkFocusedProcess no audio playback clients");
                        return;
                    }
                }
                z2 = aptXSelected2;
                z3 = lc3Available;
                aptXSelected3 = aptXSelected;
                aptXHDSelected = aptXHDSelected;
                aptXHDAvailable = aptXHDAvailable;
                lc3Available2 = lc3Available2;
                getAptxAndAptxHdPriority = getAptxAndAptxHdPriority;
                it = it;
                str2 = str2;
            }
        }
    }

    private void handleAudioDeviceChanged() {
        AudioDeviceInfo[] devices = mAudioMgr.getDevices(EVENT_APP_CHECK_FOCUS);
        boolean isAudioDeviceConnected = false;
        int length = devices.length;
        for (int i = EVENT_PLAYBACK_CONFIG_CHANGED; i < length; i += EVENT_RECORDING_CONFIG_CHANGED) {
            AudioDeviceInfo device = devices[i];
            if (device.getType() == EVENT_APTXALS_AUDIO_RECORDING_MONITOR_DISABLED || device.getType() == 26) {
                Log.i(TAG, "handleAudioDeviceChanged: device.getType(): " + audioDeviceStateToString(device.getType()));
                isAudioDeviceConnected = true;
                break;
            }
        }
        Log.i(TAG, "handleAudioDeviceChanged: mAudioDeviceConnected: " + mAudioDeviceConnected);
        mAudioDeviceConnected = isAudioDeviceConnected;
    }

    public String audioDeviceStateToString(int state) {
        switch (state) {
            case EVENT_APTXALS_AUDIO_RECORDING_MONITOR_DISABLED /* 8 */:
                return "TYPE_BLUETOOTH_A2DP";
            case aptxalsBTEventHandler.EVENT_LE_AUDIO_CODEC_CONFIG_CHANGED /* 26 */:
                return "TYPE_BLE_HEADSET";
            default:
                return "<unknown state " + state + ">";
        }
    }

    private void handlePlaybackConfigChanged(int retryCount) {
        int pid;
        if (mAudioMgr != null && !mAudioMgr.isAudioServerRunning()) {
            Log.i(TAG, "audio server not running");
            return;
        }
        if (!mAudioPlaybackRegisteredListeners) {
            Log.i(TAG, "mAudioPlaybackRegisteredListeners == false");
            return;
        }
        List<AudioPlaybackConfiguration> config = mAudioMgr.getActivePlaybackConfigurations();
        Log.i(TAG, "handlePlaybackConfigChanged");
        if (config == null || config.size() == 0) {
            Log.i(TAG, "AudioPlaybackConfiguration empty config");
            this.mAudioPlaybackClientList.Clear();
            this.mFocusedPackageUsedGamingMode = false;
            this.mPlaybackConfigPending = false;
            removeMessages(EVENT_PLAYBACK_CONFIG_CHANGED);
            return;
        }
        this.mAudioPlaybackClientList.Clear();
        Iterator<AudioPlaybackConfiguration> it = config.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            AudioPlaybackConfiguration apc = it.next();
            if (apc != null && (pid = apc.getClientPid()) >= 0) {
                boolean isActive = apc.getPlayerState() == EVENT_APP_IMPORTANCE_CHANGED;
                String appId = aptxalsAudioPlaybackClientList.getAppIdByPID(pid);
                Log.i(TAG, "handlePlaybackConfigChanged adding to mAudioPlaybackClientList, pid: " + pid + " appId: " + appId + " isActive: " + isActive);
                this.mAudioPlaybackClientList.Add(pid, appId, isActive);
            }
        }
        if (!this.mAudioPlaybackClientList.hasActivePlayback(this.mFocusedPackageName)) {
            this.mFocusedPackageUsedGamingMode = false;
        }
        if (this.mAudioPlaybackClientList.IsEmpty()) {
            this.mPlaybackConfigPending = false;
            return;
        }
        boolean trackConfigAvailable = this.mAudioPlaybackClientList.GetTrackConfigs();
        if (trackConfigAvailable) {
            boolean allTracksAvailable = this.mAudioPlaybackClientList.AreAllTracksAvailable();
            if (allTracksAvailable) {
                this.mPlaybackConfigPending = false;
                Log.i(TAG, "audio flinger has " + this.mAudioPlaybackClientList.Count() + " tracks, checking for focussed app");
                checkFocusedProcess();
                return;
            }
            Log.w(TAG, "not all audio tracks available, trying again");
        }
        Log.w(TAG, "audio track config not available, trying again");
        if (retryCount < 17) {
            this.mPlaybackConfigPending = true;
            removeMessages(EVENT_PLAYBACK_CONFIG_CHANGED);
            Message msg = obtainMessage(EVENT_PLAYBACK_CONFIG_CHANGED);
            msg.arg1 = retryCount + EVENT_RECORDING_CONFIG_CHANGED;
            msg.obj = config;
            if (retryCount < EVENT_APTXALS_AUDIO_PLAYBACK_MONITOR_ENABLED) {
                sendMessageDelayed(msg, 50L);
                return;
            } else if (retryCount < 15) {
                sendMessageDelayed(msg, 500L);
                return;
            } else {
                sendMessageDelayed(msg, 1250L);
                return;
            }
        }
        this.mPlaybackConfigPending = false;
        Log.w(TAG, "not able to reconcile audio config with audio flinger dumpsys");
        if (!this.mAudioPlaybackClientList.IsEmpty()) {
            Log.i(TAG, "audio flinger has " + this.mAudioPlaybackClientList.Count() + " tracks, checking for focussed app");
            checkFocusedProcess();
        }
    }

    private void handleRecordingConfigChanged(int retryCount) {
        if (mAudioMgr != null && !mAudioMgr.isAudioServerRunning()) {
            Log.i(TAG, "audio server not running");
            return;
        }
        if (!mAudioRecordingRegisteredListeners) {
            Log.i(TAG, "mAudioRecordingRegisteredListeners == false");
            return;
        }
        List<AudioRecordingConfiguration> config = mAudioMgr.getActiveRecordingConfigurations();
        List<Integer> pidList = new ArrayList<>();
        Log.i(TAG, "handleRecordingConfigChanged");
        if (config == null || config.size() == 0) {
            Log.i(TAG, "handleRecordingConfigChanged empty config");
            this.mAudioRecordingClientList.Clear();
            this.mSystemAudioRecording = false;
            if (mAudioDeviceConnected) {
                setSystemAudioRecording(false);
                checkFocusedProcess();
                return;
            }
            return;
        }
        for (AudioRecordingConfiguration arc : config) {
            if (arc != null) {
                int uid = arc.getClientUid();
                String appId = arc.getClientPackageName();
                if (uid >= 0) {
                    int pid = aptxalsAudioRecordingClientList.getPidByAppId(appId);
                    pidList.size();
                    pidList.add(Integer.valueOf(pid));
                    if (!this.mAudioRecordingClientList.Contains(pid)) {
                        Log.i(TAG, "handleRecordingConfigChanged adding to mAudioRecordingClientList, pid: " + pid + " appId: " + appId + " mAudioDeviceConnected: " + mAudioDeviceConnected);
                        this.mAudioRecordingClientList.Add(pid, appId, mAudioDeviceConnected);
                    }
                }
            }
        }
        this.mAudioRecordingClientList.Remove(pidList);
        if (mAudioDeviceConnected) {
            checkFocusedProcess();
        }
        if (!this.mAudioRecordingClientList.IsSystemAudioRecordingAudioDeviceConnected()) {
            this.mSystemAudioRecording = true;
            if (mAudioDeviceConnected) {
                setSystemAudioRecording(true);
            }
        }
    }

    @Override // android.os.Handler
    public void handleMessage(Message msg) {
        switch (msg.what) {
            case EVENT_PLAYBACK_CONFIG_CHANGED /* 0 */:
                handlePlaybackConfigChanged(msg.arg1);
                break;
            case EVENT_RECORDING_CONFIG_CHANGED /* 1 */:
                handleRecordingConfigChanged(msg.arg1);
                break;
            case EVENT_APP_IMPORTANCE_CHANGED /* 2 */:
                checkFocusedProcess();
                break;
            case EVENT_APP_CHECK_FOCUS /* 3 */:
                checkFocusedProcess();
                break;
            case EVENT_AUDIO_DEVICE_CHANGED /* 4 */:
                handleAudioDeviceChanged();
                break;
            case EVENT_APTXALS_AUDIO_PLAYBACK_MONITOR_ENABLED /* 5 */:
                aptxalsAudioPlaybackMonitorEnabled();
                break;
            case EVENT_APTXALS_AUDIO_PLAYBACK_MONITOR_DISABLED /* 6 */:
                aptxalsAudioPlaybackMonitorDisabled();
                break;
            case EVENT_APTXALS_AUDIO_RECORDING_MONITOR_ENABLED /* 7 */:
                aptxalsAudioRecordingMonitorEnabled();
                break;
            case EVENT_APTXALS_AUDIO_RECORDING_MONITOR_DISABLED /* 8 */:
                aptxalsAudioRecordingMonitorDisabled();
                break;
            case EVENT_APTXALS_SPATIALIZER_MONITOR_ENABLED /* 9 */:
                aptxalsSpatializerMonitorEnabled();
                break;
            case EVENT_APTXALS_SPATIALIZER_MONITOR_DISABLED /* 10 */:
                aptxalsSpatializerMonitorDisabled();
                break;
            case EVENT_REFRESH_AUDIO_CONFIG /* 11 */:
                refreshAudioConfig();
                break;
        }
    }

    private void setAudioProfileHighQuality(boolean audioFormat16bit, boolean spatialAudioTrack) {
        mApp.SetAudioProfileHighQuality(false, audioFormat16bit, spatialAudioTrack);
    }

    private void setAudioProfileGamingMode(boolean usedGameAudioRecording, boolean spatialAudioTrack) {
        mApp.SetAudioProfileGamingMode(false, usedGameAudioRecording, spatialAudioTrack);
    }

    private void setSampleRate(int sampleRate) {
        mApp.SetSampleRate(sampleRate);
    }

    private void setGameAudioRecording(int val) {
        mApp.SetGameAudioRecording(val);
    }

    private void setSystemAudioRecording(boolean active) {
        mApp.SetSystemAudioRecording(active);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void setHeadTrackerAvailable(boolean available) {
        mApp.SetHeadTrackerAvailable(available);
    }

    private class AudioPlaybackConfigsMonitor extends AudioManager.AudioPlaybackCallback {
        AudioPlaybackConfigsMonitor() {
        }

        @Override // android.media.AudioManager.AudioPlaybackCallback
        public void onPlaybackConfigChanged(List<AudioPlaybackConfiguration> configs) {
            if (!aptxalsAudioMonitor.mAudioDeviceConnected) {
                Log.i(aptxalsAudioMonitor.TAG, "audio device not available");
                return;
            }
            aptxalsAudioMonitor.this.removeMessages(aptxalsAudioMonitor.EVENT_PLAYBACK_CONFIG_CHANGED);
            Message msg = aptxalsAudioMonitor.this.obtainMessage(aptxalsAudioMonitor.EVENT_PLAYBACK_CONFIG_CHANGED);
            msg.arg1 = aptxalsAudioMonitor.EVENT_PLAYBACK_CONFIG_CHANGED;
            aptxalsAudioMonitor.this.sendMessageDelayed(msg, 250L);
        }
    }

    private class AudioRecordingonfigsMonitor extends AudioManager.AudioRecordingCallback {
        AudioRecordingonfigsMonitor() {
        }

        @Override // android.media.AudioManager.AudioRecordingCallback
        public void onRecordingConfigChanged(List<AudioRecordingConfiguration> configs) {
            aptxalsAudioMonitor.this.removeMessages(aptxalsAudioMonitor.EVENT_RECORDING_CONFIG_CHANGED);
            Message msg = aptxalsAudioMonitor.this.obtainMessage(aptxalsAudioMonitor.EVENT_RECORDING_CONFIG_CHANGED);
            msg.arg1 = aptxalsAudioMonitor.EVENT_PLAYBACK_CONFIG_CHANGED;
            aptxalsAudioMonitor.this.sendMessage(msg);
        }
    }

    private class AudioDeviceMonitor {

        private class AudioDeviceMonitorCallback extends AudioDeviceCallback {
            private AudioDeviceMonitorCallback() {
            }

            private void sendEvent() {
                Message msg = aptxalsAudioMonitor.this.obtainMessage(aptxalsAudioMonitor.EVENT_AUDIO_DEVICE_CHANGED);
                aptxalsAudioMonitor.this.sendMessage(msg);
            }

            @Override // android.media.AudioDeviceCallback
            public void onAudioDevicesAdded(AudioDeviceInfo[] devices) {
                sendEvent();
            }

            @Override // android.media.AudioDeviceCallback
            public void onAudioDevicesRemoved(AudioDeviceInfo[] devices) {
                sendEvent();
            }
        }

        public AudioDeviceMonitor() {
            aptxalsAudioMonitor.mAudioDeviceConnected = false;
            aptxalsAudioMonitor.mAudioMgr.registerAudioDeviceCallback(new AudioDeviceMonitorCallback(), null);
        }
    }

    public void SendEventAppCheckFocus() {
        Log.i(TAG, "SendEventAppCheckFocus");
        removeMessages(EVENT_APP_CHECK_FOCUS);
        Message msg = obtainMessage(EVENT_APP_CHECK_FOCUS);
        sendMessage(msg);
    }

    private class HeadTrackerAvailableListener implements Spatializer.OnHeadTrackerAvailableListener {
        private HeadTrackerAvailableListener() {
        }

        @Override // android.media.Spatializer.OnHeadTrackerAvailableListener
        public void onHeadTrackerAvailableChanged(Spatializer spatializer, boolean available) {
            Log.i(aptxalsAudioMonitor.TAG, "onHeadTrackerAvailable(" + available + ")");
            aptxalsAudioMonitor.this.mIsHeadTrackerAvailable = available;
            aptxalsAudioMonitor.this.setHeadTrackerAvailable(available);
            aptxalsAudioMonitor.this.SendEventPlaybackConfigChanged();
            aptxalsAudioMonitor.this.SendEventAppCheckFocus();
        }
    }

    private class SpatializerStateChangedListener implements Spatializer.OnSpatializerStateChangedListener {
        private SpatializerStateChangedListener() {
        }

        @Override // android.media.Spatializer.OnSpatializerStateChangedListener
        public void onSpatializerEnabledChanged(Spatializer spatializer, boolean enabled) {
            Log.i(aptxalsAudioMonitor.TAG, "onSpatializerEnabledChanged:" + enabled);
            aptxalsAudioMonitor.this.mIsSpatializerEnabled = enabled;
            aptxalsAudioMonitor.this.SendEventPlaybackConfigChanged();
            aptxalsAudioMonitor.this.SendEventAppCheckFocus();
        }

        @Override // android.media.Spatializer.OnSpatializerStateChangedListener
        public void onSpatializerAvailableChanged(Spatializer spatializer, boolean available) {
            Log.i(aptxalsAudioMonitor.TAG, "onSpatializerAvailableChanged:" + available);
            aptxalsAudioMonitor.this.mIsSpatializerAvailable = available;
            aptxalsAudioMonitor.this.SendEventAppCheckFocus();
        }
    }

    public void dump(PrintWriter pw) {
        pw.println("");
        pw.println("[aptxalsAudioMonitor]");
        if (mAudioPlaybackRegisteredListeners) {
            this.mAudioPlaybackClientList.dump(pw);
            pw.println("");
            pw.println("Focussed Package found: " + this.mFocusedPackageFound);
            pw.println("Focussed Package name: " + this.mFocusedPackageName);
            pw.println("Focussed Package audio profile preference: " + this.mProfilePref);
            pw.println("Focussed app has audio playback: " + this.mFocusedAppWithAudioPlayback);
            pw.println("Focussed app using fast mixer: " + this.mFocusedAppUsingFastMixer);
            pw.println("Focussed app using high sample rate: " + this.mFocusedAppUsingHighSampleRate);
            pw.println("Foreground app audio format 16-bit: " + this.mForegroundAppAudioFormat16bit);
            pw.println("Background app audio format 16-bit: " + this.mBackgroundAppAudioFormat16bit);
        } else {
            pw.println("AudioPlaybackMonitor not enabled");
        }
        pw.println("");
        if (mAudioRecordingRegisteredListeners) {
            this.mAudioRecordingClientList.dump(pw);
            if (mAudioDeviceConnected) {
                pw.println("");
                pw.println("System audio recording: " + this.mSystemAudioRecording);
                if (mApp.UsingAudioProfileGamingMode()) {
                    pw.println("Game audio recording: " + this.mGamingAudioRecording);
                }
            }
        } else {
            pw.println("AudioRecordingMonitor not enabled");
        }
        pw.println("");
        if (mSpatializerRegisteredListener) {
            pw.println("SpatializerEnabled: " + this.mIsSpatializerEnabled);
            pw.println("SpatializerAvailable: " + this.mIsSpatializerAvailable);
            pw.println("HeadTrackerAvailable: " + this.mIsHeadTrackerAvailable);
            pw.println("Foreground app using spatial audio track: " + this.mForegroundAppSpatialAudioTrack);
            pw.println("Background app using active spatial audio track: " + this.mBackgroundAppActiveSpatialAudioTrack);
        } else {
            pw.println("SpatializerMonitor not enabled");
        }
        pw.flush();
    }
}
