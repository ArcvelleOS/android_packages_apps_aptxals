package com.qualcomm.qtil.aptxals;

import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.UserManager;
import android.preference.PreferenceManager;
import android.util.Log;
import java.io.PrintWriter;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class aptxalsApplication extends Application {
    private static final boolean DBG = false;
    private static final int EVENT_ACU_APP_AUDIO_PROFILE_PREFERENCE_LIST = 8;
    private static final int EVENT_ACU_PREFERENCE_UPDATED = 7;
    private static final int EVENT_ALS_PREFERENCE_UPDATED = 6;
    private static final int EVENT_SETTING_PREFERENCE_USE96K_UPDATED = 10;
    private static final int EVENT_SET_DISPLAY_SCREEN_MODE = 4;
    private static final int EVENT_USER_UNLOCKED = 9;
    private static final String TAG = "aptxalsApplication";
    private static final boolean VDBG = false;
    private Messenger mService = null;
    private aptxalsAudioMonitor mAudioMonitor = null;
    private aptxalsScreenMonitor mScreenMonitor = null;
    private aptxalsBTControl mBTControl = null;
    public aptxalsProfilePrefFile mProfilePrefFile = null;
    public aptxalsUI mUI = null;
    private boolean mStarted = false;
    private boolean mScreenOn = true;
    private boolean mForcedAudioProfileEnabled = false;
    private boolean mForcedGamingMode = false;
    private boolean mForcedGameAudioRecording = false;
    private boolean mOffloadEnabled = true;
    private boolean mBTScanningEnabledForAudioProfileGamingMode = false;
    private boolean mSpatializerMonitorEnabled = false;
    private String mVersionName = "Version not found";
    private String mPackageName = "not available";
    private boolean mRefreshAudioProfileCountEnabled = false;
    private int REFRESH_AUDIO_PROFILE_COUNT = 1;
    private int REFRESH_AUDIO_PROFILE_HIGH_QUALITY_COUNT = 0;
    private int REFRESH_AUDIO_PROFILE_GAMING_MODE_COUNT = 3;
    private final aptxalsApplicationHandler mHandler = new aptxalsApplicationHandler(this);
    private final UserUnlockedReceiver mUserUnlockedReceiver = new UserUnlockedReceiver();
    private final ServiceConnection mServiceConnection = new ServiceConnection() { // from class: com.qualcomm.qtil.aptxals.aptxalsApplication.1
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName className, IBinder service) {
            Log.i(aptxalsApplication.TAG, "onServiceConnected: " + className);
            aptxalsApplication.this.mService = new Messenger(service);
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName className) {
            Log.i(aptxalsApplication.TAG, "onServiceDisconnected: " + className);
            aptxalsApplication.this.mService = null;
        }
    };

    @Override // android.app.Application
    public void onCreate() {
        super.onCreate();
        try {
            this.mPackageName = getPackageName();
            this.mVersionName = getPackageManager().getPackageInfo(this.mPackageName, 0).versionName;
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "Exception Version Name: " + e.getLocalizedMessage());
        }
        Log.i(TAG, "aptxals Version Name: " + this.mVersionName);
        Log.i(TAG, "aptxals Package Name: " + this.mPackageName);
        try {
            if (!checkPermissions()) {
                throw new RuntimeException("Insufficient permissions to function.");
            }
            String A2dpOffloadEnabled = getResources().getString(R.string.a2dp_offload_enabled);
            this.mOffloadEnabled = A2dpOffloadEnabled.equalsIgnoreCase("true");
            Log.i(TAG, "A2dp Offload enabled: " + this.mOffloadEnabled);
            IntentFilter filter = new IntentFilter();
            filter.addAction("android.intent.action.USER_UNLOCKED");
            registerReceiver(this.mUserUnlockedReceiver, filter);
            if (isUserUnlocked(this)) {
                Log.i(TAG, "device is unlocked, starting up");
                start();
            } else {
                Log.i(TAG, "device locked, deferring startup");
            }
        } catch (Exception e2) {
            Log.e(TAG, "Exception: " + e2.toString());
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void start() {
        Class<?> cls = null;
        Class<?> cls2 = null;
        try {
            cls = Class.forName("android.bluetooth.BluetoothCodecConfig");
        } catch (ClassNotFoundException e) {
            Log.e(TAG, "ClassNotFoundException: " + e.toString());
        }
        try {
            cls2 = Class.forName("android.bluetooth.BluetoothLeAudioCodecConfig");
        } catch (ClassNotFoundException e2) {
            Log.e(TAG, "ClassNotFoundException: " + e2.toString());
        }
        try {
            Field sourceCodecTypeSbc = cls.getField("SOURCE_CODEC_TYPE_SBC");
            aptxalsUIDefs.SOURCE_CODEC_TYPE_SBC = sourceCodecTypeSbc.getInt(cls);
        } catch (Exception e3) {
            Log.e(TAG, "Exception: " + e3.toString());
        }
        try {
            Field sourceCodecTypeAac = cls.getField("SOURCE_CODEC_TYPE_AAC");
            aptxalsUIDefs.SOURCE_CODEC_TYPE_AAC = sourceCodecTypeAac.getInt(cls);
        } catch (Exception e4) {
            Log.e(TAG, "Exception: " + e4.toString());
        }
        try {
            Field sourceCodecTypeAptx = cls.getField("SOURCE_CODEC_TYPE_APTX");
            aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX = sourceCodecTypeAptx.getInt(cls);
        } catch (Exception e5) {
            Log.e(TAG, "Exception: " + e5.toString());
        }
        try {
            Field sourceCodecTypeAptxHd = cls.getField("SOURCE_CODEC_TYPE_APTX_HD");
            aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_HD = sourceCodecTypeAptxHd.getInt(cls);
        } catch (Exception e6) {
            Log.e(TAG, "Exception: " + e6.toString());
        }
        try {
            Field sourceCodecTypeAptxAdaptive = cls.getField("SOURCE_CODEC_TYPE_APTX_ADAPTIVE");
            aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_ADAPTIVE = sourceCodecTypeAptxAdaptive.getInt(cls);
        } catch (Exception e7) {
            Log.e(TAG, "Exception: " + e7.toString());
        }
        try {
            Field sourceCodecTypeLdac = cls.getField("SOURCE_CODEC_TYPE_LDAC");
            aptxalsUIDefs.SOURCE_CODEC_TYPE_LDAC = sourceCodecTypeLdac.getInt(cls);
        } catch (Exception e8) {
            Log.e(TAG, "Exception: " + e8.toString());
        }
        try {
            Field sourceCodecTypeMax = cls.getField("SOURCE_CODEC_TYPE_MAX");
            aptxalsUIDefs.SOURCE_CODEC_TYPE_MAX = sourceCodecTypeMax.getInt(cls);
            aptxalsUIDefs.SOURCE_CODEC_TYPE_NONE = aptxalsUIDefs.SOURCE_CODEC_TYPE_MAX;
        } catch (Exception e9) {
            Log.e(TAG, "Exception: " + e9.toString());
        }
        try {
            Field sourceQvaCodecTypeMax = cls.getField("SOURCE_QVA_CODEC_TYPE_MAX");
            aptxalsUIDefs.SOURCE_QVA_CODEC_TYPE_MAX = sourceQvaCodecTypeMax.getInt(cls);
            aptxalsUIDefs.SOURCE_CODEC_TYPE_NONE = aptxalsUIDefs.SOURCE_QVA_CODEC_TYPE_MAX;
        } catch (Exception e10) {
            Log.e(TAG, "Exception: " + e10.toString());
        }
        try {
            Field sourceCodecTypeLc3 = cls.getField("SOURCE_CODEC_TYPE_LC3");
            aptxalsUIDefs.SOURCE_CODEC_TYPE_LC3 = sourceCodecTypeLc3.getInt(cls);
        } catch (Exception e11) {
            Log.e(TAG, "Exception: " + e11.toString());
        }
        try {
            Field sourceCodecTypeLc4 = cls2.getField("SOURCE_CODEC_TYPE_LC3");
            aptxalsUIDefs.SOURCE_CODEC_TYPE_LC3_LE = sourceCodecTypeLc4.getInt(cls2);
        } catch (Exception e12) {
            Log.e(TAG, "Exception: " + e12.toString());
        }
        try {
            Field sourceCodecTypeAptxAdaptiveLe = cls2.getField("SOURCE_CODEC_TYPE_APTX_ADAPTIVE_LE");
            aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_ADAPTIVE_LE = sourceCodecTypeAptxAdaptiveLe.getInt(cls2);
        } catch (Exception e13) {
            Log.e(TAG, "Exception: " + e13.toString());
        }
        try {
            Field sourceCodecTypeInvalid = cls2.getField("SOURCE_CODEC_TYPE_INVALID");
            aptxalsUIDefs.SOURCE_CODEC_TYPE_INVALID = sourceCodecTypeInvalid.getInt(cls2);
        } catch (Exception e14) {
            Log.e(TAG, "Exception: " + e14.toString());
        }
        try {
            this.mScreenMonitor = new aptxalsScreenMonitor(this);
            if (this.mScreenMonitor == null) {
                throw new InstantiationException("Failed to instantiate aptxalsScreenMonitor.");
            }
            this.mAudioMonitor = new aptxalsAudioMonitor(this);
            if (this.mAudioMonitor == null) {
                throw new InstantiationException("Failed to instantiate aptxalsAudioMonitor.");
            }
            this.mProfilePrefFile = new aptxalsProfilePrefFile(this);
            if (this.mProfilePrefFile == null) {
                throw new InstantiationException("Failed to instantiate aptxalsProfilePrefFile.");
            }
            this.mBTControl = new aptxalsBTControl(this);
            if (this.mBTControl == null) {
                throw new InstantiationException("Failed to instantiate aptxalsBTControl.");
            }
            this.mUI = new aptxalsUI(this);
            if (this.mUI == null) {
                throw new InstantiationException("Failed to instantiate aptxalsUI.");
            }
            SetAptxalsMonitorEnabled(false);
            Intent mainServiceIntent = new Intent(this, (Class<?>) aptxalsService.class);
            mainServiceIntent.setAction(aptxalsService.class.getName());
            bindService(mainServiceIntent, this.mServiceConnection, 1);
            String str = getResources().getString(R.string.bt_scanning_enabled_for_audio_profile_gaming_mode);
            this.mBTScanningEnabledForAudioProfileGamingMode = str.equalsIgnoreCase("true");
            Log.i(TAG, "mBTScanningEnabledForAudioProfileGamingMode: " + (this.mBTScanningEnabledForAudioProfileGamingMode ? "true" : "false"));
            String RefreshAudioProfileCountEnabled = getResources().getString(R.string.refresh_audio_profile_count_enabled);
            this.mRefreshAudioProfileCountEnabled = RefreshAudioProfileCountEnabled.equalsIgnoreCase("true");
            Log.i(TAG, "mRefreshAudioProfileCountEnabled: " + (this.mRefreshAudioProfileCountEnabled ? "true" : "false"));
            this.REFRESH_AUDIO_PROFILE_COUNT = getResources().getInteger(R.integer.refresh_audio_profile_count);
            this.REFRESH_AUDIO_PROFILE_HIGH_QUALITY_COUNT = getResources().getInteger(R.integer.refresh_audio_profile_high_quality_count);
            this.REFRESH_AUDIO_PROFILE_GAMING_MODE_COUNT = getResources().getInteger(R.integer.refresh_audio_profile_gaming_mode_count);
            String SpatializerMonitorEnabled = getResources().getString(R.string.spatializer_monitor_enabled);
            this.mSpatializerMonitorEnabled = SpatializerMonitorEnabled.equalsIgnoreCase("true");
            Log.i(TAG, "mSpatializerMonitorEnabled: " + this.mSpatializerMonitorEnabled);
            Log.i(TAG, "startup complete");
            this.mStarted = true;
        } catch (Exception e15) {
            Log.e(TAG, "Exception: " + e15.toString());
        }
    }

    public String GetPackageName() {
        return this.mPackageName;
    }

    public boolean IsOffloadEnabled() {
        return this.mOffloadEnabled;
    }

    public boolean IsSpatializerMonitorEnabled() {
        return this.mSpatializerMonitorEnabled;
    }

    private static boolean isUserUnlocked(Context context) {
        UserManager userManager = (UserManager) context.getSystemService(UserManager.class);
        return userManager.isUserUnlocked();
    }

    protected void dump(PrintWriter pw, String[] args) {
        synchronized (this) {
            boolean minimum = false;
            boolean tracksOnly = false;
            boolean codecIdDef = false;
            pw.println("[aptxalsApplication]");
            pw.println("aptxals Version Name: " + this.mVersionName);
            pw.println("aptxals Package Name: " + this.mPackageName);
            pw.println("");
            if (args.length > 0) {
                if (args[0].startsWith("min")) {
                    minimum = true;
                } else if (args[0].startsWith("track")) {
                    tracksOnly = true;
                } else if (args[0].startsWith(aptxalsUIDefs.CODEC)) {
                    codecIdDef = true;
                }
            }
            if (minimum) {
                pw.println("Codec config.");
                if ((this.mBTControl != null && IsAptXAdaptiveSelected()) || ((IsAptXAdaptiveNotSelected() && IsLc3Available()) || IsLc3Selected() || IsLeAudioCodecSelected())) {
                    pw.println("Codec: " + GetCodecType());
                    pw.println("Audio Profile: " + GetAudioProfile());
                    pw.println("Sample rate: " + GetSampleRate());
                    pw.println("Channel Mode: " + GetChannelMode());
                    pw.println("BitsPerSample: " + GetBitsPerSample());
                } else {
                    pw.println("Codec: " + GetCodecType());
                }
                if (isUserUnlocked(this)) {
                    pw.println("");
                    pw.println("User Preferences.");
                    pw.println("Set aptX and aptX HD priority: " + GetAptxAndAptxHdPriority());
                    pw.println("Enable use 96KHz Samplerate: " + GetAptxAdaptive96KHzSampleRate());
                    pw.println("Set audio profile override: " + GetAudioProfileOverride());
                    pw.println("Get app audio profile preference list: " + GetAppAudioProfilePreferenceList());
                }
                pw.flush();
                return;
            }
            if (tracksOnly) {
                if (this.mAudioMonitor != null) {
                    this.mAudioMonitor.dump(pw);
                }
                pw.flush();
                return;
            }
            if (codecIdDef) {
                pw.println("SOURCE_CODEC_TYPE_SBC: " + aptxalsUIDefs.SOURCE_CODEC_TYPE_SBC);
                pw.println("SOURCE_CODEC_TYPE_AAC: " + aptxalsUIDefs.SOURCE_CODEC_TYPE_AAC);
                pw.println("SOURCE_CODEC_TYPE_APTX: " + aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX);
                pw.println("SOURCE_CODEC_TYPE_APTX_HD: " + aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_HD);
                pw.println("SOURCE_CODEC_TYPE_APTX_ADAPTIVE: " + aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_ADAPTIVE);
                pw.println("SOURCE_CODEC_TYPE_LDAC: " + aptxalsUIDefs.SOURCE_CODEC_TYPE_LDAC);
                pw.println("SOURCE_CODEC_TYPE_MAX: " + aptxalsUIDefs.SOURCE_CODEC_TYPE_MAX);
                pw.println("SOURCE_QVA_CODEC_TYPE_MAX: " + aptxalsUIDefs.SOURCE_QVA_CODEC_TYPE_MAX);
                pw.println("SOURCE_CODEC_TYPE_LC3: " + aptxalsUIDefs.SOURCE_CODEC_TYPE_LC3);
                pw.println("SOURCE_CODEC_TYPE_NONE: " + aptxalsUIDefs.SOURCE_CODEC_TYPE_NONE);
                pw.println("SOURCE_CODEC_TYPE_LC3_LE: " + aptxalsUIDefs.SOURCE_CODEC_TYPE_LC3_LE);
                pw.println("SOURCE_CODEC_TYPE_APTX_ADAPTIVE_LE: " + aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_ADAPTIVE_LE);
                pw.println("SOURCE_CODEC_TYPE_INVALID: " + aptxalsUIDefs.SOURCE_CODEC_TYPE_INVALID);
                pw.flush();
                return;
            }
            pw.println("Overlay Settings.");
            pw.println("A2dp Offload enabled: " + this.mOffloadEnabled);
            pw.println("BT Scanning Enabled for Audio Profile GAMING_MODE: " + this.mBTScanningEnabledForAudioProfileGamingMode);
            pw.println("Refresh Audio Profile Count Enabled: " + this.mRefreshAudioProfileCountEnabled);
            pw.println("Spatializer Monitor enabled: " + this.mSpatializerMonitorEnabled);
            if (this.mRefreshAudioProfileCountEnabled) {
                pw.println("Refresh Profile Count: " + this.REFRESH_AUDIO_PROFILE_COUNT);
                pw.println("Refresh Audio Profile HIGH_QUALITY Count: " + this.REFRESH_AUDIO_PROFILE_HIGH_QUALITY_COUNT);
                pw.println("Refresh Audio Profile GAMING_MODE Count: " + this.REFRESH_AUDIO_PROFILE_GAMING_MODE_COUNT);
            }
            if (this.mForcedAudioProfileEnabled) {
                pw.println("");
                pw.println("Developer Settings.");
                pw.println("Audio Profile set manually: " + this.mForcedAudioProfileEnabled);
                pw.println("Game Audio Recording set manually: " + this.mForcedGameAudioRecording);
                if (this.mForcedGamingMode) {
                    if (this.mForcedGameAudioRecording) {
                        pw.println("Audio Profile set manually to GAMING_MODE + GAME_AUDIO_RECORDING_ON");
                    } else {
                        pw.println("Audio Profile set manually to GAMING_MODE + GAME_AUDIO_RECORDING_OFF");
                    }
                } else {
                    pw.println("Audio Profile set manually to HIGH_QUALITY");
                }
            }
            if (this.mAudioMonitor != null) {
                this.mAudioMonitor.dump(pw);
            }
            if (this.mScreenMonitor != null) {
                this.mScreenMonitor.dump(pw);
            }
            if (this.mBTControl != null) {
                this.mBTControl.dump(pw);
            }
            if (this.mUI != null) {
                this.mUI.dump(pw);
            }
            if (isUserUnlocked(this)) {
                pw.println("");
                pw.println("User Preferences.");
                boolean capAvailable = false;
                if (this.mBTControl != null) {
                    capAvailable = this.mBTControl.IsSampleRateCapabilityAvailable(96000);
                }
                pw.println("Set aptX and aptX HD priority: " + GetAptxAndAptxHdPriority());
                pw.println("Enable use 96KHz Samplerate: " + GetAptxAdaptive96KHzSampleRate());
                pw.println("Capability: " + (capAvailable ? "available" : "not available"));
                pw.println("Set audio profile override: " + GetAudioProfileOverride());
                pw.println("Get app audio profile preference list: " + GetAppAudioProfilePreferenceList());
            }
            pw.flush();
        }
    }

    private class aptxalsApplicationHandler extends Handler {
        private final aptxalsApplication mApplication;

        public aptxalsApplicationHandler(aptxalsApplication application) {
            this.mApplication = application;
        }

        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            switch (msg.what) {
                case aptxalsApplication.EVENT_SET_DISPLAY_SCREEN_MODE /* 4 */:
                    aptxalsApplication.this.mScreenOn = msg.arg1 == 1;
                    boolean usingAudioProfileSpatialAudio = aptxalsApplication.this.UsingAudioProfileSpatialAudio();
                    if (aptxalsApplication.this.UsingAudioProfileGamingMode()) {
                        aptxalsApplication.this.SetAudioProfileGamingMode(false, false, usingAudioProfileSpatialAudio);
                    }
                    break;
                case aptxalsApplication.EVENT_ALS_PREFERENCE_UPDATED /* 6 */:
                    aptxalsApplication.this.settingsUpdated();
                    if (aptxalsApplication.this.mUI != null && aptxalsApplication.this.mUI.IsACUAvailable()) {
                        aptxalsApplication.this.getApplicationContext();
                        Intent intent = new Intent();
                        aptxalsApplication.this.mUI.AddPreferences(intent, aptxalsApplication.this.GetAptxAndAptxHdPriority(), aptxalsApplication.this.GetAptxAdaptive96KHzSampleRate(), aptxalsApplication.this.GetAudioProfileOverride());
                        aptxalsApplication.this.mUI.NotifyAlsPreferencesUpdated(intent);
                        break;
                    }
                    break;
                case aptxalsApplication.EVENT_ACU_PREFERENCE_UPDATED /* 7 */:
                    aptxalsApplication.this.settingsUpdated();
                    break;
                case aptxalsApplication.EVENT_ACU_APP_AUDIO_PROFILE_PREFERENCE_LIST /* 8 */:
                    aptxalsApplication.this.mProfilePrefFile.acuAppAudioProfilePreferenceListUpdated();
                    break;
                case aptxalsApplication.EVENT_USER_UNLOCKED /* 9 */:
                    Log.i(aptxalsApplication.TAG, "user unlocked");
                    if (!aptxalsApplication.this.mStarted) {
                        aptxalsApplication.this.start();
                    }
                    break;
                case aptxalsApplication.EVENT_SETTING_PREFERENCE_USE96K_UPDATED /* 10 */:
                    boolean use96K = msg.arg1 == 1;
                    if (aptxalsApplication.this.mBTControl != null) {
                        aptxalsApplication.this.mBTControl.SetAptxAdaptive96KHzSampleRate(use96K);
                    }
                    break;
            }
        }
    }

    public boolean IsAptXSelected() {
        if (this.mBTControl == null) {
            return false;
        }
        return this.mBTControl.IsAptXSelected();
    }

    public boolean IsAptXHDAvailable() {
        if (this.mBTControl == null) {
            return false;
        }
        return this.mBTControl.IsAptXHDAvailable();
    }

    public boolean IsAptXHDSelected() {
        if (this.mBTControl == null) {
            return false;
        }
        return this.mBTControl.IsAptXHDSelected();
    }

    public boolean IsAptXAdaptiveSelected() {
        if (this.mBTControl == null) {
            return false;
        }
        return this.mBTControl.IsAptXAdaptiveSelected();
    }

    public boolean IsAptXAdaptiveNotSelected() {
        if (this.mBTControl == null) {
            return false;
        }
        return this.mBTControl.IsAptXAdaptiveNotSelected();
    }

    public boolean IsAptXAdaptiveAvailable() {
        if (this.mBTControl == null) {
            return false;
        }
        return this.mBTControl.IsAptXAdaptiveAvailable();
    }

    public boolean IsLc3Available() {
        if (this.mBTControl == null) {
            return false;
        }
        return this.mBTControl.IsLc3Available();
    }

    public boolean IsLc3Selected() {
        if (this.mBTControl == null) {
            return false;
        }
        return this.mBTControl.IsLc3Selected();
    }

    public boolean IsAptXAdaptiveLeSelected() {
        if (this.mBTControl == null) {
            return false;
        }
        return this.mBTControl.IsAptXAdaptiveLeSelected();
    }

    public boolean IsLeAudioCodecSelected() {
        if (this.mBTControl == null) {
            return false;
        }
        return this.mBTControl.IsLeAudioCodecSelected();
    }

    public boolean IsAptxAdaptiveR2x2Supported() {
        if (this.mBTControl == null) {
            return false;
        }
        return this.mBTControl.IsAptxAdaptiveR2x2Supported();
    }

    public boolean UsingAudioProfileHighQuality() {
        if (this.mBTControl == null) {
            return false;
        }
        return this.mBTControl.UsingAudioProfileHighQuality();
    }

    public boolean UsingAudioProfileGamingMode() {
        if (this.mBTControl == null) {
            return false;
        }
        return this.mBTControl.UsingAudioProfileGamingMode();
    }

    public boolean UsingAudioProfileSpatialAudio() {
        if (this.mBTControl == null) {
            return false;
        }
        return this.mBTControl.UsingAudioProfileSpatialAudio();
    }

    public boolean UsingHeadTrackerAvailable() {
        if (this.mBTControl == null) {
            return false;
        }
        return this.mBTControl.UsingHeadTrackerAvailable();
    }

    public boolean UsingAudioFormat16bit() {
        if (this.mBTControl == null) {
            return false;
        }
        return this.mBTControl.UsingAudioFormat16bit();
    }

    public String GetCodecType() {
        return this.mBTControl == null ? "" : this.mBTControl.GetCodecType();
    }

    public String GetAudioProfile() {
        if (UsingAudioProfileGamingMode()) {
            return "GAMING_MODE";
        }
        return "HIGH_QUALITY";
    }

    public String GetBitsPerSample() {
        return this.mBTControl == null ? "" : this.mBTControl.GetBitsPerSample();
    }

    public String GetChannelMode() {
        return this.mBTControl == null ? "" : this.mBTControl.GetChannelMode();
    }

    public String GetSampleRate() {
        return this.mBTControl == null ? "" : this.mBTControl.GetSampleRate();
    }

    public boolean IsTrueWirelessLegacyEnabled() {
        if (this.mBTControl == null) {
            return false;
        }
        return this.mBTControl.GetChannelMode().contains("TWS stereo") || this.mBTControl.GetChannelMode().contains("TWS mono");
    }

    public void RefreshAudioProfileIfForced() {
        if (this.mForcedAudioProfileEnabled) {
            if (this.mForcedGamingMode) {
                ForceAudioProfileGamingMode(this.mForcedGameAudioRecording);
            } else {
                ForceAudioProfileHighQuality();
            }
        }
    }

    public boolean IsSampleRateCapabilityAvailable(int sampleRate) {
        if (this.mBTControl == null) {
            return false;
        }
        boolean capAvailable = this.mBTControl.IsSampleRateCapabilityAvailable(sampleRate);
        return capAvailable;
    }

    public boolean Is96KSampleRateAvailable() {
        if (this.mBTControl == null) {
            return false;
        }
        boolean capAvailable = this.mBTControl.IsSampleRateCapabilityAvailable(96000);
        if (capAvailable) {
            String getAptxAdaptive96KHzSampleRate = GetAptxAdaptive96KHzSampleRate();
            if (getAptxAdaptive96KHzSampleRate.equals("ON")) {
                return true;
            }
        }
        return false;
    }

    public boolean IsGameAudioRecordingOn() {
        if (this.mBTControl == null) {
            return false;
        }
        return this.mBTControl.IsGameAudioRecordingOn();
    }

    public boolean IsGameAudioRecordingOff() {
        if (this.mBTControl == null) {
            return false;
        }
        return this.mBTControl.IsGameAudioRecordingOff();
    }

    public boolean IsSystemAudioRecordingOn() {
        if (this.mBTControl == null) {
            return false;
        }
        return this.mBTControl.IsSystemAudioRecordingOn();
    }

    public boolean IsSystemAudioRecordingOff() {
        if (this.mBTControl == null) {
            return false;
        }
        return this.mBTControl.IsSystemAudioRecordingOff();
    }

    public void SetSampleRate(int rate) {
        if (this.mBTControl == null || this.mForcedGamingMode) {
            return;
        }
        String newRate = "" + rate;
        if (this.mBTControl.GetSampleRate().equals(newRate)) {
            return;
        }
        this.mBTControl.SetSampleRate(rate);
    }

    public void SetAudioProfileGamingMode(boolean forceRefresh, boolean usedGameAudioRecording, boolean spatialAudioTrack) {
        if (this.mBTControl == null) {
            Log.e(TAG, "aptxalsBTControl object not available");
            return;
        }
        if (this.mForcedAudioProfileEnabled) {
            return;
        }
        boolean scanControl = !this.mBTScanningEnabledForAudioProfileGamingMode;
        boolean usingAudioFormat16bit = UsingAudioFormat16bit();
        if (!this.mScreenOn && !spatialAudioTrack) {
            SetAudioProfileHighQuality(false, usingAudioFormat16bit, spatialAudioTrack);
            return;
        }
        if (IsTrueWirelessLegacyEnabled()) {
            SetAudioProfileHighQuality(false, usingAudioFormat16bit, spatialAudioTrack);
        } else {
            if (spatialAudioTrack == UsingAudioProfileSpatialAudio() && UsingAudioProfileGamingMode() && !forceRefresh) {
                return;
            }
            Log.i(TAG, "SetAudioProfileGamingMode");
            this.mBTControl.SetAudioProfileGamingMode(scanControl, usedGameAudioRecording, spatialAudioTrack);
        }
    }

    public void SetAudioProfileHighQuality(boolean forceRefresh, boolean audioFormat16bit, boolean spatialAudioTrack) {
        if (this.mBTControl == null) {
            Log.e(TAG, "bt control handle not available");
            return;
        }
        if (this.mForcedAudioProfileEnabled) {
            return;
        }
        boolean scanControl = !this.mBTScanningEnabledForAudioProfileGamingMode;
        if (audioFormat16bit == UsingAudioFormat16bit() && spatialAudioTrack == UsingAudioProfileSpatialAudio() && UsingAudioProfileHighQuality() && !forceRefresh) {
            return;
        }
        Log.i(TAG, "SetAudioProfileHighQuality");
        this.mBTControl.SetAudioProfileHighQuality(scanControl, audioFormat16bit, spatialAudioTrack);
    }

    public void SetGameAudioRecording(int val) {
        if (this.mBTControl == null) {
            Log.e(TAG, "aptxalsBTControl object not available");
            return;
        }
        if (this.mForcedGameAudioRecording) {
            return;
        }
        switch (val) {
            case 0:
                if (!IsGameAudioRecordingOff() && !IsGameAudioRecordingOn()) {
                    return;
                }
                break;
            case 1:
                if (IsGameAudioRecordingOff()) {
                    return;
                }
                break;
            case 2:
                if (IsGameAudioRecordingOn()) {
                    return;
                }
                break;
            default:
                Log.e(TAG, "SetGameAudioRecording invalid val: " + val);
                return;
        }
        Log.i(TAG, "SetGameAudioRecording val: " + val);
        this.mBTControl.SetGameAudioRecording(val);
    }

    public void SetSystemAudioRecording(boolean active) {
        if (this.mBTControl == null) {
            Log.e(TAG, "aptxalsBTControl object not available");
            return;
        }
        if (active) {
            if (IsSystemAudioRecordingOn()) {
                return;
            }
        } else if (IsSystemAudioRecordingOff()) {
            return;
        }
        Log.i(TAG, "SetSystemAudioRecording: " + active);
        this.mBTControl.SetSystemAudioRecording(active);
    }

    public void SetHeadTrackerAvailable(boolean available) {
        if (this.mBTControl == null) {
            Log.e(TAG, "aptxalsBTControl object not available");
            return;
        }
        if (available) {
            if (UsingHeadTrackerAvailable()) {
                return;
            }
        } else if (!UsingHeadTrackerAvailable()) {
            return;
        }
        Log.i(TAG, "SetHeadTrackerAvailable: " + available);
        this.mBTControl.SetHeadTrackerAvailable(available);
    }

    public void ForceAudioProfileHighQuality() {
        if (this.mBTControl != null) {
            this.mForcedAudioProfileEnabled = true;
            this.mForcedGamingMode = false;
            this.mForcedGameAudioRecording = false;
            Log.i(TAG, "Audio profile HIGH_QUALITY set manually");
            boolean scanControl = true ^ this.mBTScanningEnabledForAudioProfileGamingMode;
            boolean usingAudioFormat16bit = UsingAudioFormat16bit();
            boolean usingAudioProfileSpatialAudio = UsingAudioProfileSpatialAudio();
            this.mBTControl.SetAudioProfileHighQuality(scanControl, usingAudioFormat16bit, usingAudioProfileSpatialAudio);
        }
    }

    public void ForceAudioProfileGamingMode(boolean forceGameAudioRecording) {
        if (this.mBTControl != null) {
            this.mForcedAudioProfileEnabled = true;
            this.mForcedGamingMode = true;
            this.mForcedGameAudioRecording = forceGameAudioRecording;
            Log.i(TAG, "Audio profile GAMING_MODE set manually");
            boolean scanControl = !this.mBTScanningEnabledForAudioProfileGamingMode;
            boolean usingAudioProfileSpatialAudio = UsingAudioProfileSpatialAudio();
            this.mBTControl.SetAudioProfileGamingMode(scanControl, forceGameAudioRecording, usingAudioProfileSpatialAudio);
            if (!forceGameAudioRecording) {
                SetGameAudioRecording(1);
            }
            this.mBTControl.SetSampleRate(48000);
        }
    }

    public void RefreshAudioConfig() {
        if (this.mAudioMonitor != null) {
            this.mAudioMonitor.RefreshAudioConfig();
        }
    }

    public void SendEventPlaybackConfigChanged() {
        if (this.mAudioMonitor != null) {
            this.mAudioMonitor.SendEventPlaybackConfigChanged();
        }
    }

    public void SendEventRecordingConfigChanged() {
        if (this.mAudioMonitor != null) {
            this.mAudioMonitor.SendEventRecordingConfigChanged();
        }
    }

    public void SwitchCodec(Intent intent) {
        int invalidCodec = aptxalsUIDefs.SOURCE_CODEC_TYPE_NONE;
        if (IsAptXAdaptiveSelected()) {
            Log.e(TAG, "Not possible to switch codec when streaming aptX Adaptive");
        }
        int codec = intent.getIntExtra(aptxalsUIDefs.CODEC, invalidCodec);
        if (codec == invalidCodec) {
            Log.e(TAG, "invalid codec id, not switching");
        } else if (this.mBTControl != null) {
            this.mBTControl.SwitchCodec(codec);
        }
    }

    public void SwitchCodec(int codec) {
        if (this.mBTControl != null) {
            this.mBTControl.SwitchCodec(codec);
        }
    }

    public void DisableForcedAudioProfile() {
        this.mForcedAudioProfileEnabled = false;
        this.mForcedGamingMode = false;
        this.mForcedGameAudioRecording = false;
    }

    public void SetAptxalsMonitorEnabled(boolean enabled) {
        Log.d(TAG, "SetAptxalsMonitorEnabled, enabled: " + enabled);
        if (this.mAudioMonitor != null) {
            if (IsSpatializerMonitorEnabled()) {
                this.mAudioMonitor.SetAptxalsSpatializerMonitorEnabled(enabled);
            }
            this.mAudioMonitor.SetAptxalsAudioPlaybackMonitorEnabled(enabled);
        }
        if (this.mScreenMonitor != null) {
            this.mScreenMonitor.SetEnabled(enabled);
        }
    }

    public void UpdateScreenMode(boolean enabled) {
        Message msg = this.mHandler.obtainMessage(EVENT_SET_DISPLAY_SCREEN_MODE);
        msg.arg1 = !enabled ? 0 : 1;
        this.mHandler.sendMessage(msg);
    }

    public boolean IsScreenOn() {
        return this.mScreenOn;
    }

    public void alsPreferencesUpdated() {
        Message msg = this.mHandler.obtainMessage(EVENT_ALS_PREFERENCE_UPDATED);
        this.mHandler.sendMessage(msg);
    }

    public void acuPreferencesUpdated() {
        Message msg = this.mHandler.obtainMessage(EVENT_ACU_PREFERENCE_UPDATED);
        this.mHandler.sendMessage(msg);
    }

    public void acuAppAudioProfilePreferenceListUpdated() {
        Message msg = this.mHandler.obtainMessage(EVENT_ACU_APP_AUDIO_PROFILE_PREFERENCE_LIST);
        this.mHandler.sendMessage(msg);
    }

    public boolean IsBTScanningEnabledForAudioProfileGamingMode() {
        return this.mBTScanningEnabledForAudioProfileGamingMode;
    }

    public boolean IsRefreshAudioProfileCountEnabled() {
        return this.mRefreshAudioProfileCountEnabled;
    }

    public int GetRefreshProfileCount() {
        return this.REFRESH_AUDIO_PROFILE_COUNT;
    }

    public int GetRefreshAudioProfileHighQualityCount() {
        return this.REFRESH_AUDIO_PROFILE_HIGH_QUALITY_COUNT;
    }

    public int GetRefreshAudioProfileGamingModeCount() {
        return this.REFRESH_AUDIO_PROFILE_GAMING_MODE_COUNT;
    }

    private boolean checkPermissions() {
        List<String> notGrantedList = new ArrayList<>();
        try {
            PackageInfo pkgInfo = getPackageManager().getPackageInfo(getPackageName(), 4096);
            for (String perm : pkgInfo.requestedPermissions) {
                if (checkSelfPermission(perm) != 0) {
                    notGrantedList.add(perm);
                }
            }
        } catch (PackageManager.NameNotFoundException e) {
            Log.e(TAG, "Fail to get requestedPermissions " + e.getMessage());
        }
        if (!notGrantedList.isEmpty()) {
            Iterator<String> it = notGrantedList.iterator();
            while (it.hasNext()) {
                Log.w(TAG, "Not granted for " + it.next());
            }
            return false;
        }
        return true;
    }

    public String GetAptxAndAptxHdPriority() {
        try {
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
            String value = prefs.getString(aptxalsUIDefs.APTX_AND_APTX_HD_PRIORITY, "DEFAULT");
            return value;
        } catch (Exception e) {
            Log.e(TAG, "Exception failed: " + e);
            return "DEFAULT";
        }
    }

    public String GetAptxAdaptive96KHzSampleRate() {
        try {
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
            String value = prefs.getString(aptxalsUIDefs.APTX_ADAPTIVE_96KHZ_SAMPLE_RATE, "OFF");
            return value;
        } catch (Exception e) {
            Log.e(TAG, "Exception failed: " + e);
            return "OFF";
        }
    }

    public String GetAudioProfileOverride() {
        try {
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
            String value = prefs.getString(aptxalsUIDefs.AUDIO_PROFILE_OVERRIDE, "AUTO_ADJUST");
            return value;
        } catch (Exception e) {
            Log.e(TAG, "Exception failed: " + e);
            return "AUTO_ADJUST";
        }
    }

    public String GetAppAudioProfilePreferenceList() {
        try {
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
            String value = prefs.getString(aptxalsUIDefs.APP_AUDIO_PROFILE_PREFERENCE_LIST, "");
            return value;
        } catch (Exception e) {
            Log.e(TAG, "Exception: " + e);
            return "";
        }
    }

    public void SetAptxAndAptxHdPriority(String value) {
        try {
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString(aptxalsUIDefs.APTX_AND_APTX_HD_PRIORITY, value);
            editor.commit();
        } catch (Exception e) {
            Log.e(TAG, "Exception: " + e);
        }
    }

    public void SetAptxAdaptive96KHzSampleRate(String value) {
        try {
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString(aptxalsUIDefs.APTX_ADAPTIVE_96KHZ_SAMPLE_RATE, value);
            editor.commit();
            Message msg = this.mHandler.obtainMessage(EVENT_SETTING_PREFERENCE_USE96K_UPDATED);
            int i = 1;
            if (!value.equals("ON")) {
                i = 0;
            }
            msg.arg1 = i;
            this.mHandler.sendMessage(msg);
        } catch (Exception e) {
            Log.e(TAG, "Exception: " + e);
        }
    }

    public void SetAudioProfileOverride(String value) {
        try {
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString(aptxalsUIDefs.AUDIO_PROFILE_OVERRIDE, value);
            editor.commit();
        } catch (Exception e) {
            Log.e(TAG, "Exception: " + e);
        }
    }

    public void SetAppAudioProfilePreferenceList(String value) {
        try {
            SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString(aptxalsUIDefs.APP_AUDIO_PROFILE_PREFERENCE_LIST, value);
            editor.commit();
        } catch (Exception e) {
            Log.e(TAG, "Exception: " + e);
        }
    }

    public void settingsUpdated() {
        if (!IsAptXAdaptiveSelected() && ((!IsAptXAdaptiveNotSelected() || !IsLc3Available()) && !IsLc3Selected() && !IsLeAudioCodecSelected())) {
            Log.i(TAG, "not updating encoder with settings, since not configured");
            return;
        }
        boolean usingAudioFormat16bit = UsingAudioFormat16bit();
        boolean usingAudioProfileSpatialAudio = UsingAudioProfileSpatialAudio();
        if (UsingAudioProfileGamingMode()) {
            SetAudioProfileGamingMode(false, false, usingAudioProfileSpatialAudio);
        } else {
            SetAudioProfileHighQuality(false, usingAudioFormat16bit, usingAudioProfileSpatialAudio);
        }
    }

    private class UserUnlockedReceiver extends BroadcastReceiver {
        private UserUnlockedReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            String action = intent.getAction();
            if (action.equals("android.intent.action.USER_UNLOCKED")) {
                Message msg = aptxalsApplication.this.mHandler.obtainMessage(aptxalsApplication.EVENT_USER_UNLOCKED);
                aptxalsApplication.this.mHandler.sendMessage(msg);
            }
        }
    }
}
