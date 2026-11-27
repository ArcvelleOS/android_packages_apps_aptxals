package com.qualcomm.qtil.aptxals;

import android.bluetooth.BluetoothA2dp;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothHeadset;
import android.bluetooth.BluetoothLeAudio;
import android.bluetooth.BluetoothLeAudioCodecStatus;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothPbap;
import android.bluetooth.BluetoothProfile;
import android.content.Context;
import android.os.Bundle;
import android.os.Message;
import android.util.Log;
import java.io.PrintWriter;
import java.util.List;
import java.util.concurrent.Executor;

/* JADX INFO: loaded from: classes.dex */
public class aptxalsBTControl {
    private static final boolean DBG = false;
    private static final String TAG = "aptxalsBTControl";
    private static final boolean VDBG = false;
    public static BluetoothAdapter mAdapter;
    private aptxalsApplication mApp;
    private Context mContext;
    private Executor mExecutor;
    private static BluetoothA2dp mA2dp = null;
    private static BluetoothLeAudio mLeAudio = null;
    private static BluetoothHeadset mHeadset = null;
    private static BluetoothPbap mPbap = null;
    private static aptxalsCodecConfig mCodecConfig = null;
    private static aptxalsLeAudioCodecConfig mLeAudioCodecConfig = null;
    private static aptxalsBTEventHandler mHandler = null;
    private boolean mLeAudioCallbackRegistered = false;
    private boolean mPreferredAudioProfilesChangedCallbackRegistered = false;
    private int mAudioModeOutputOnly = 0;
    private int mAudioModeDuplex = 0;
    private BluetoothAdapter.PreferredAudioProfilesChangedCallback mPreferredAudioProfilesChangedCallback = new BluetoothAdapter.PreferredAudioProfilesChangedCallback() { // from class: com.qualcomm.qtil.aptxals.aptxalsBTControl.1
        public void onPreferredAudioProfilesChanged(BluetoothDevice device, Bundle preferredAudioProfiles, int status) {
            aptxalsBTControl.this.mAudioModeOutputOnly = preferredAudioProfiles.getInt("audio_mode_output_only");
            aptxalsBTControl.this.mAudioModeDuplex = preferredAudioProfiles.getInt("audio_mode_duplex");
            Log.i(aptxalsBTControl.TAG, "onPreferredAudioProfilesChanged: device: " + device + " mAudioModeOutputOnly: " + aptxalsBTControl.this.mAudioModeOutputOnly + " mAudioModeDuplex: " + aptxalsBTControl.this.mAudioModeDuplex + " status: " + status);
        }
    };
    private BluetoothLeAudio.Callback mLeAudioCallbacks = new BluetoothLeAudio.Callback() { // from class: com.qualcomm.qtil.aptxals.aptxalsBTControl.2
        public void onCodecConfigChanged(int groupId, BluetoothLeAudioCodecStatus status) {
            aptxalsBTEventHandler aptxalsbteventhandler = aptxalsBTControl.mHandler;
            aptxalsBTEventHandler unused = aptxalsBTControl.mHandler;
            Message msg = aptxalsbteventhandler.obtainMessage(26);
            msg.arg1 = groupId;
            msg.obj = status;
            aptxalsBTControl.mHandler.sendMessage(msg);
        }

        public void onGroupStatusChanged(int groupId, int groupStatus) {
        }

        public void onGroupNodeAdded(BluetoothDevice device, int groupId) {
        }

        public void onGroupNodeRemoved(BluetoothDevice device, int groupId) {
        }
    };

    private enum enumRequiredScanModeChange {
        NONE,
        MAKE_CONNECTABLE,
        MAKE_UNCONNECTABLE
    }

    aptxalsBTControl(Context context) {
        this.mContext = null;
        this.mApp = null;
        this.mContext = context;
        this.mExecutor = context.getMainExecutor();
        BluetoothManager bluetoothManager = (BluetoothManager) context.getSystemService("bluetooth");
        if (bluetoothManager == null) {
            throw new RuntimeException("failed to create bluetoothManager object");
        }
        mAdapter = bluetoothManager.getAdapter();
        if (mAdapter == null) {
            throw new RuntimeException("failed to create adapter object");
        }
        mCodecConfig = new aptxalsCodecConfig(context);
        if (mCodecConfig == null) {
            throw new RuntimeException("failed to codec config object");
        }
        mLeAudioCodecConfig = new aptxalsLeAudioCodecConfig(context);
        if (mLeAudioCodecConfig == null) {
            throw new RuntimeException("failed to codec config object");
        }
        mHandler = new aptxalsBTEventHandler(this.mContext, this);
        if (mHandler == null) {
            throw new RuntimeException("failed to event handler object");
        }
        this.mApp = (aptxalsApplication) this.mContext;
        int a2dpState = mAdapter.getProfileConnectionState(2);
        if (a2dpState == 2) {
            Log.i(TAG, "A2DP already connected");
            mHandler.ConnectToA2dpProfile();
        }
        int leAudioSupported = mAdapter.isLeAudioSupported();
        if (leAudioSupported == 10) {
            Log.i(TAG, "LE Audio supported");
        } else if (leAudioSupported == 11) {
            Log.i(TAG, "LE Audio not supported");
        }
        int leAudioState = mAdapter.getProfileConnectionState(22);
        if (leAudioState == 2) {
            Log.i(TAG, "LE Audio already connected");
            mHandler.ConnectToLeAudioProfile();
        }
    }

    public boolean IsA2dpProfileAvailable() {
        return mA2dp != null;
    }

    public boolean isA2dpProfilePreferred() {
        return this.mAudioModeOutputOnly == 2;
    }

    public boolean IsLeAudioProfileAvailable() {
        return mLeAudio != null;
    }

    public boolean isLeAudioProfilePreferred() {
        return this.mAudioModeOutputOnly == 22;
    }

    public boolean isDualModeAudioEnabled() {
        return (this.mAudioModeOutputOnly == 0 && this.mAudioModeDuplex == 0) ? false : true;
    }

    public void getPreferredAudioProfiles(BluetoothDevice device) {
        Bundle mPreferredAudioProfiles = mAdapter.getPreferredAudioProfiles(device);
        this.mAudioModeOutputOnly = mPreferredAudioProfiles.getInt("audio_mode_output_only");
        this.mAudioModeDuplex = mPreferredAudioProfiles.getInt("audio_mode_duplex");
    }

    public String GetCodecType() {
        String ret = "not available";
        if (mCodecConfig == null) {
            return "not available";
        }
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            ret = mCodecConfig.GetCodecType();
        }
        if (mLeAudioCodecConfig != null && IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice()) {
            if (isLeAudioProfilePreferred() || !isDualModeAudioEnabled()) {
                return mLeAudioCodecConfig.getCodecType();
            }
            return ret;
        }
        return ret;
    }

    public String GetBitsPerSample() {
        String ret = "not available";
        if (mCodecConfig == null) {
            return "not available";
        }
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            ret = mCodecConfig.GetBitsPerSample();
        }
        if (mLeAudioCodecConfig != null && IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice()) {
            if (isLeAudioProfilePreferred() || !isDualModeAudioEnabled()) {
                return mLeAudioCodecConfig.getBitsPerSample();
            }
            return ret;
        }
        return ret;
    }

    public String GetChannelMode() {
        if (mCodecConfig == null || !IsA2dpProfileAvailable() || !mCodecConfig.IsA2dpActiveDevice()) {
            return "not available";
        }
        if (!isA2dpProfilePreferred() && isDualModeAudioEnabled()) {
            return "not available";
        }
        String ret = mCodecConfig.GetChannelMode();
        return ret;
    }

    public String GetSampleRate() {
        String ret = "not available";
        if (mCodecConfig == null) {
            return "not available";
        }
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            ret = mCodecConfig.GetSampleRate();
        }
        if (mLeAudioCodecConfig != null && IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice()) {
            if (isLeAudioProfilePreferred() || !isDualModeAudioEnabled()) {
                return mLeAudioCodecConfig.getSampleRate();
            }
            return ret;
        }
        return ret;
    }

    public boolean IsSampleRateCapabilityAvailable(int sampleRate) {
        if (mCodecConfig == null) {
            return false;
        }
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            return mCodecConfig.IsSampleRateCapabilityAvailable(sampleRate);
        }
        if (mLeAudioCodecConfig != null && IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice() && (isLeAudioProfilePreferred() || !isDualModeAudioEnabled())) {
            return mLeAudioCodecConfig.IsSampleRateCapabilityAvailable(sampleRate);
        }
        return false;
    }

    public boolean IsAptXSelected() {
        if (mCodecConfig != null && IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            return mCodecConfig.IsAptXSelected();
        }
        return false;
    }

    public boolean IsAptXHDAvailable() {
        if (mCodecConfig != null && IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            return mCodecConfig.IsAptXHDAvailable();
        }
        return false;
    }

    public boolean IsAptXHDSelected() {
        if (mCodecConfig != null && IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            return mCodecConfig.IsAptXHDSelected();
        }
        return false;
    }

    public boolean IsGameAudioRecordingOn() {
        if (mCodecConfig == null) {
            return false;
        }
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            return mCodecConfig.IsGameAudioRecordingOn();
        }
        if (mLeAudioCodecConfig != null && IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice() && (isLeAudioProfilePreferred() || !isDualModeAudioEnabled())) {
            return mLeAudioCodecConfig.IsGameAudioRecordingOn();
        }
        return false;
    }

    public boolean IsGameAudioRecordingOff() {
        if (mCodecConfig == null) {
            return false;
        }
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            return mCodecConfig.IsGameAudioRecordingOff();
        }
        if (mLeAudioCodecConfig != null && IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice() && (isLeAudioProfilePreferred() || !isDualModeAudioEnabled())) {
            return mLeAudioCodecConfig.IsGameAudioRecordingOff();
        }
        return false;
    }

    public boolean IsSystemAudioRecordingOn() {
        if (mCodecConfig == null) {
            return false;
        }
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            return mCodecConfig.IsSystemAudioRecordingOn();
        }
        if (mLeAudioCodecConfig != null && IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice() && (isLeAudioProfilePreferred() || !isDualModeAudioEnabled())) {
            return mLeAudioCodecConfig.IsSystemAudioRecordingOn();
        }
        return false;
    }

    public boolean IsSystemAudioRecordingOff() {
        if (mCodecConfig == null) {
            return false;
        }
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            return mCodecConfig.IsSystemAudioRecordingOff();
        }
        if (mLeAudioCodecConfig != null && IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice() && (isLeAudioProfilePreferred() || !isDualModeAudioEnabled())) {
            return mLeAudioCodecConfig.IsSystemAudioRecordingOff();
        }
        return false;
    }

    public boolean UsingAudioProfileHighQuality() {
        if (mCodecConfig == null) {
            return false;
        }
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            return mCodecConfig.UsingAudioProfileHighQuality();
        }
        if (mLeAudioCodecConfig != null && IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice() && (isLeAudioProfilePreferred() || !isDualModeAudioEnabled())) {
            return mLeAudioCodecConfig.UsingAudioProfileHighQuality();
        }
        return false;
    }

    public boolean UsingAudioProfileGamingMode() {
        if (mCodecConfig == null) {
            return false;
        }
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            return mCodecConfig.UsingAudioProfileGamingMode();
        }
        if (mLeAudioCodecConfig != null && IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice() && (isLeAudioProfilePreferred() || !isDualModeAudioEnabled())) {
            return mLeAudioCodecConfig.UsingAudioProfileGamingMode();
        }
        return false;
    }

    public boolean UsingAudioFormat16bit() {
        if (mCodecConfig != null && IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            return mCodecConfig.UsingAudioFormat16bit();
        }
        return false;
    }

    public boolean UsingAudioProfileSpatialAudio() {
        if (mCodecConfig == null) {
            return false;
        }
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            return mCodecConfig.UsingAudioProfileSpatialAudio();
        }
        if (mLeAudioCodecConfig != null && IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice() && (isLeAudioProfilePreferred() || !isDualModeAudioEnabled())) {
            return mLeAudioCodecConfig.UsingAudioProfileSpatialAudio();
        }
        return false;
    }

    public boolean UsingHeadTrackerAvailable() {
        if (mCodecConfig == null) {
            return false;
        }
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            return mCodecConfig.UsingHeadTrackerAvailable();
        }
        if (mLeAudioCodecConfig != null && IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice() && (isLeAudioProfilePreferred() || !isDualModeAudioEnabled())) {
            return mLeAudioCodecConfig.UsingHeadTrackerAvailable();
        }
        return false;
    }

    public boolean IsAptXAdaptiveSelected() {
        if (mCodecConfig != null && IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            return mCodecConfig.IsAptXAdaptiveSelected();
        }
        return false;
    }

    public boolean IsAptXAdaptiveNotSelected() {
        if (mCodecConfig != null && IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            return mCodecConfig.IsAptXAdaptiveNotSelected();
        }
        return false;
    }

    public boolean IsAptXAdaptiveAvailable() {
        if (mCodecConfig != null && IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            return mCodecConfig.IsAptXAdaptiveAvailable();
        }
        return false;
    }

    public boolean IsLc3Available() {
        if (mCodecConfig == null) {
            return false;
        }
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            return mCodecConfig.IsLc3Available();
        }
        if (mLeAudioCodecConfig != null && IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice() && (isLeAudioProfilePreferred() || !isDualModeAudioEnabled())) {
            return mLeAudioCodecConfig.IsLc3Available();
        }
        return false;
    }

    public boolean IsLc3Selected() {
        if (mCodecConfig == null) {
            return false;
        }
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            return mCodecConfig.IsLc3Selected();
        }
        if (mLeAudioCodecConfig != null && IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice() && (isLeAudioProfilePreferred() || !isDualModeAudioEnabled())) {
            return mLeAudioCodecConfig.IsLc3Selected();
        }
        return false;
    }

    public boolean IsAptXAdaptiveLeSelected() {
        if (mLeAudioCodecConfig != null && IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice() && (isLeAudioProfilePreferred() || !isDualModeAudioEnabled())) {
            return mLeAudioCodecConfig.IsAptXAdaptiveLeSelected();
        }
        return false;
    }

    public boolean IsLeAudioCodecSelected() {
        if (mLeAudioCodecConfig != null && IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice() && (isLeAudioProfilePreferred() || !isDualModeAudioEnabled())) {
            return mLeAudioCodecConfig.IsLeAudioCodecSelected();
        }
        return false;
    }

    public boolean IsAptxAdaptiveR2x2Supported() {
        if (mCodecConfig != null && IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            return mCodecConfig.IsAptxAdaptiveR2x2Supported();
        }
        return false;
    }

    public boolean UsingAudioProfileScanControl() {
        if (mCodecConfig == null) {
            return false;
        }
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            return mCodecConfig.UsingAudioProfileScanControl();
        }
        if (mLeAudioCodecConfig != null && IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice() && (isLeAudioProfilePreferred() || !isDualModeAudioEnabled())) {
            return mLeAudioCodecConfig.UsingAudioProfileScanControl();
        }
        return false;
    }

    public List<BluetoothDevice> GetConnectedDevices() {
        if (mA2dp == null) {
            Log.i(TAG, "GetConnectedDevices: mA2dp is null");
            return null;
        }
        return mA2dp.getConnectedDevices();
    }

    public void dump(PrintWriter pw) {
        pw.println("");
        pw.println("[aptxalsBTControl]");
        pw.println("Dual Mode Audio Enabled: " + isDualModeAudioEnabled());
        pw.println("A2DP profile available: " + IsA2dpProfileAvailable());
        pw.println("A2DP preferred profile: " + isA2dpProfilePreferred());
        pw.println("LE Audio profile available: " + IsLeAudioProfileAvailable());
        pw.println("LE Audio preferred profile: " + isLeAudioProfilePreferred());
        pw.println("");
        if (mA2dp == null) {
            pw.println("A2DP profile not available");
        } else {
            mCodecConfig.dump(pw);
        }
        if (mLeAudio == null) {
            pw.println("LE Audio profile not available");
        } else {
            mLeAudioCodecConfig.dump(pw);
        }
    }

    public void SetAudioProfileHighQuality(boolean scanControl, boolean audioFormat16bit, boolean spatialAudioTrack) {
        mHandler.SetAudioProfileHighQuality(scanControl, audioFormat16bit, spatialAudioTrack);
    }

    public void SetAudioProfileGamingMode(boolean scanControl, boolean usedGameAudioRecording, boolean spatialAudioTrack) {
        mHandler.SetAudioProfileGamingMode(scanControl, usedGameAudioRecording, spatialAudioTrack);
    }

    public void SwitchCodec(int codec) {
        mHandler.SwitchCodec(codec);
    }

    public void SetSampleRate(int rate) {
        mHandler.SetSampleRate(rate);
    }

    public void SetAptxAdaptive96KHzSampleRate(boolean use96K) {
        mHandler.SetAptxAdaptive96KHzSampleRate(use96K);
    }

    public void SetGameAudioRecording(int val) {
        mHandler.SetGameAudioRecording(val);
    }

    public void SetSystemAudioRecording(boolean active) {
        mHandler.SetSystemAudioRecording(active);
    }

    public void SetHeadTrackerAvailable(boolean available) {
        mHandler.SetHeadTrackerAvailable(available);
    }

    public void InitA2dpProfileCb() {
        Log.i(TAG, "InitA2dpProfileCb");
        if (mA2dp != null) {
            return;
        }
        mAdapter.getProfileProxy(this.mContext, new aptxalsBTControlListener(), 2);
        mAdapter.getProfileProxy(this.mContext, new aptxalsBTControlListener(), 1);
        mAdapter.getProfileProxy(this.mContext, new aptxalsBTControlListener(), 6);
    }

    public void InitLeAudioProfileCb() {
        Log.i(TAG, "InitLeAudioProfileCb");
        if (mLeAudio != null) {
            return;
        }
        mAdapter.getProfileProxy(this.mContext, new aptxalsBTControlListener(), 22);
    }

    public void AdapterOffCb() {
        if (mCodecConfig == null) {
            return;
        }
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice()) {
            mCodecConfig.Disconnect();
        }
        if (mLeAudioCodecConfig == null) {
            return;
        }
        if (IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice()) {
            mLeAudioCodecConfig.Disconnect();
        }
        this.mApp.SetAptxalsMonitorEnabled(false);
    }

    public void SetAudioProfileGamingModeCb(boolean scanControl, boolean usedGameAudioRecording, boolean spatialAudioTrack) {
        Log.i(TAG, "SetAudioProfileGamingModeCb");
        if (mCodecConfig == null) {
            return;
        }
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            mCodecConfig.SetAudioProfileGamingMode(scanControl, usedGameAudioRecording, spatialAudioTrack);
        }
        if (mLeAudioCodecConfig == null) {
            return;
        }
        if (IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice() && (isLeAudioProfilePreferred() || !isDualModeAudioEnabled())) {
            mLeAudioCodecConfig.SetAudioProfileGamingMode(scanControl, usedGameAudioRecording, spatialAudioTrack);
        }
        if ((scanControl && IsAptXAdaptiveSelected()) || ((IsAptXAdaptiveNotSelected() && IsLc3Available()) || IsLc3Selected() || IsLeAudioCodecSelected())) {
            enumRequiredScanModeChange scanModeRequired = determineNextScanMode();
            if (scanModeRequired == enumRequiredScanModeChange.MAKE_CONNECTABLE) {
                makeConnectable();
            } else if (scanModeRequired == enumRequiredScanModeChange.MAKE_UNCONNECTABLE) {
                makeUnconnectable();
            }
        }
    }

    public void SetAudioProfileHighQualityCb(boolean scanControl, boolean audioFormat16bit, boolean spatialAudioTrack) {
        Log.i(TAG, "SetAudioProfileHighQualityCb");
        if (mCodecConfig == null) {
            return;
        }
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            mCodecConfig.SetAudioProfileHighQuality(scanControl, audioFormat16bit, spatialAudioTrack);
        }
        if (mLeAudioCodecConfig == null) {
            return;
        }
        if (IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice() && (isLeAudioProfilePreferred() || !isDualModeAudioEnabled())) {
            mLeAudioCodecConfig.SetAudioProfileHighQuality(scanControl, spatialAudioTrack);
        }
        if ((scanControl && IsAptXAdaptiveSelected()) || ((IsAptXAdaptiveNotSelected() && IsLc3Available()) || IsLc3Selected() || IsLeAudioCodecSelected())) {
            enumRequiredScanModeChange scanModeRequired = determineNextScanMode();
            if (scanModeRequired == enumRequiredScanModeChange.MAKE_CONNECTABLE) {
                makeConnectable();
            }
        }
    }

    public void RefreshAudioProfileCb(int count) {
        if (mCodecConfig == null) {
            return;
        }
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            mCodecConfig.RefreshAudioProfile(true);
        }
        if (mLeAudioCodecConfig != null && IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice()) {
            if (isLeAudioProfilePreferred() || !isDualModeAudioEnabled()) {
                mLeAudioCodecConfig.RefreshAudioProfile();
            }
        }
    }

    public void SwitchCodecCb(int codec) {
        if (mCodecConfig != null && IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice()) {
            if (isA2dpProfilePreferred() || !isDualModeAudioEnabled()) {
                mCodecConfig.Select(codec);
            }
        }
    }

    public void SetSampleRateCb(int rate) {
        if (mCodecConfig == null) {
            return;
        }
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            mCodecConfig.SetSampleRate(rate);
        }
        if (mLeAudioCodecConfig != null && IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice()) {
            if (isLeAudioProfilePreferred() || !isDualModeAudioEnabled()) {
                mLeAudioCodecConfig.SetSampleRate(rate);
            }
        }
    }

    public void SetAptxAdaptive96KHzSampleRateCb(boolean use96K) {
        if (mCodecConfig != null && IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice()) {
            if (isA2dpProfilePreferred() || !isDualModeAudioEnabled()) {
                mCodecConfig.SetAptxAdaptive96KHzSampleRate(use96K);
            }
        }
    }

    public void SetGameAudioRecordingCb(int val) {
        if (mCodecConfig == null) {
            return;
        }
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            mCodecConfig.SetGameAudioRecording(val);
        }
        if (mLeAudioCodecConfig != null && IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice()) {
            if (isLeAudioProfilePreferred() || !isDualModeAudioEnabled()) {
                mLeAudioCodecConfig.SetGameAudioRecording(val);
            }
        }
    }

    public void SetSystemAudioRecordingCb(boolean active) {
        if (mCodecConfig == null) {
            return;
        }
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            mCodecConfig.SetSystemAudioRecording(active);
        }
        if (mLeAudioCodecConfig != null && IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice()) {
            if (isLeAudioProfilePreferred() || !isDualModeAudioEnabled()) {
                mLeAudioCodecConfig.SetSystemAudioRecording(active);
            }
        }
    }

    public void SetHeadTrackerAvailableCb(boolean available) {
        if (mCodecConfig == null) {
            return;
        }
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            mCodecConfig.SetHeadTrackerAvailable(available);
        }
        if (mLeAudioCodecConfig != null && IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice()) {
            if (isLeAudioProfilePreferred() || !isDualModeAudioEnabled()) {
                mLeAudioCodecConfig.SetHeadTrackerAvailable(available);
            }
        }
    }

    public void SetAptxalsMonitor(boolean checkConfig) {
        boolean aptXAdaptiveSelected = IsAptXAdaptiveSelected();
        boolean aptXAdaptiveNotSelected = IsAptXAdaptiveNotSelected();
        boolean lc3Selected = IsLc3Selected();
        boolean lc3Available = IsLc3Available();
        boolean aptXSelected = IsAptXSelected();
        boolean aptXHDSelected = IsAptXHDSelected();
        boolean aptXHDAvailable = IsAptXHDAvailable();
        boolean isLeAudioCodecSelected = IsLeAudioCodecSelected();
        if (aptXAdaptiveSelected || ((aptXAdaptiveNotSelected && lc3Available) || lc3Selected || (((aptXSelected || aptXHDSelected) && aptXHDAvailable) || isLeAudioCodecSelected))) {
            Log.i(TAG, "SetAptxalsMonitor: true");
            this.mApp.SetAptxalsMonitorEnabled(true);
            this.mApp.RefreshAudioProfileIfForced();
            if (checkConfig) {
                Log.i(TAG, "SetAptxalsMonitor: check Audio Recording + Playback config");
                this.mApp.RefreshAudioConfig();
                return;
            }
            return;
        }
        Log.i(TAG, "SetAptxalsMonitor: false");
        this.mApp.SetAptxalsMonitorEnabled(false);
        makeConnectable();
    }

    public void A2dpConnectionStateChangeCb(BluetoothDevice device) {
        Log.i(TAG, "A2dpConnectionStateChangeCb: " + device);
        if (device == null) {
            Log.w(TAG, "A2dpConnectionStateChangeCb: no device");
            return;
        }
        mCodecConfig.GetA2dpActiveDevice(device);
        mCodecConfig.GetA2dpCodecsSelectableCapabilities(device);
        mCodecConfig.GetA2dpCodecConfig(device);
        SetAptxalsMonitor(false);
    }

    public void A2dpCodecConfigChangedCb(BluetoothDevice device) {
        Log.d(TAG, "A2dpCodecConfigChangedCb: " + device);
        if (device == null) {
            Log.w(TAG, "A2dpCodecConfigChangedCb: no device");
            return;
        }
        mCodecConfig.GetA2dpCodecsSelectableCapabilities(device);
        mCodecConfig.GetA2dpCodecConfig(device);
        SetAptxalsMonitor(true);
    }

    public void A2dpActiveDeviceChangedCb(BluetoothDevice activeDevice) {
        Log.i(TAG, "A2dpActiveDeviceChangedCb");
        if (activeDevice == null) {
            Log.i(TAG, "A2dpActiveDeviceChangedCb: no active device");
            mCodecConfig.Disconnect();
            SetAptxalsMonitor(false);
        } else {
            getPreferredAudioProfiles(activeDevice);
            Log.i(TAG, "A2dpActiveDeviceChangedCb: active device: " + activeDevice.getAddress());
            mCodecConfig.GetA2dpActiveDevice(activeDevice);
            mCodecConfig.GetA2dpCodecsSelectableCapabilities(activeDevice);
            mCodecConfig.GetA2dpCodecConfig(activeDevice);
            SetAptxalsMonitor(true);
        }
    }

    public void LeAudioConnectionStateChangeCb(BluetoothDevice device) {
        Log.i(TAG, "LeAudioConnectionStateChangeCb: device: " + device);
        if (device == null) {
            Log.w(TAG, "LeAudioConnectionStateChangeCb: no device");
            return;
        }
        mLeAudioCodecConfig.GetLeAudioActiveDevice(device);
        mLeAudioCodecConfig.GetLeAudioCodecsSelectableCapabilities(device);
        mLeAudioCodecConfig.GetLeAudioCodecConfig(device);
        SetAptxalsMonitor(true);
    }

    public void LeAudioCodecConfigChangedCb(int groupId, BluetoothLeAudioCodecStatus status) {
        Log.i(TAG, "LeAudioCodecConfigChangedCb: groupId: " + groupId + " status:" + status.toString());
        if (status == null) {
            Log.w(TAG, "LeAudioCodecConfigChangedCb: status is null");
            return;
        }
        if (mLeAudio == null) {
            Log.e(TAG, "LeAudioCodecConfigChangedCb: mLeAudio is null");
            return;
        }
        BluetoothDevice connectedGroupLeadDevice = mLeAudio.getConnectedGroupLeadDevice(groupId);
        if (connectedGroupLeadDevice == null) {
            Log.e(TAG, "LeAudioCodecConfigChangedCb: connectedGroupLeadDevice null");
            return;
        }
        mLeAudioCodecConfig.GetLeAudioCodecsSelectableCapabilities(connectedGroupLeadDevice);
        mLeAudioCodecConfig.GetLeAudioCodecConfig(connectedGroupLeadDevice);
        SetAptxalsMonitor(true);
    }

    public void LeAudioActiveDeviceChangedCb(BluetoothDevice activeDevice) {
        Log.i(TAG, "LeAudioActiveDeviceChangedCb: activeDevice: " + activeDevice);
        if (activeDevice == null) {
            Log.i(TAG, "LeAudioActiveDeviceChangedCb: no active device");
            mLeAudioCodecConfig.Disconnect();
            SetAptxalsMonitor(false);
        } else {
            getPreferredAudioProfiles(activeDevice);
            mLeAudioCodecConfig.GetLeAudioActiveDevice(activeDevice);
            mLeAudioCodecConfig.GetLeAudioCodecsSelectableCapabilities(activeDevice);
            mLeAudioCodecConfig.GetLeAudioCodecConfig(activeDevice);
            SetAptxalsMonitor(true);
        }
    }

    public void DisconnectCb() {
        Log.i(TAG, "DisconnectCb");
        if (IsA2dpProfileAvailable() && mCodecConfig.IsA2dpActiveDevice() && (isA2dpProfilePreferred() || !isDualModeAudioEnabled())) {
            List<BluetoothDevice> remainingDevices = mA2dp.getConnectedDevices();
            if (remainingDevices.isEmpty()) {
                Log.i(TAG, "DisconnectCb: No A2DP devices available");
                mCodecConfig.Disconnect();
                SetAptxalsMonitor(false);
                return;
            } else {
                List<BluetoothDevice> activeDevices = mAdapter.getActiveDevices(2);
                if (activeDevices.size() == 0) {
                    Log.i(TAG, "DisconnectCb: No A2DP active devices available");
                    mCodecConfig.Disconnect();
                    SetAptxalsMonitor(false);
                    return;
                }
                return;
            }
        }
        if (IsLeAudioProfileAvailable() && mLeAudioCodecConfig.IsLeAudioActiveDevice()) {
            if (isLeAudioProfilePreferred() || !isDualModeAudioEnabled()) {
                List<BluetoothDevice> remainingDevices2 = mLeAudio.getConnectedDevices();
                if (remainingDevices2.isEmpty()) {
                    Log.i(TAG, "DisconnectCb: No LE Audio devices available");
                    mLeAudioCodecConfig.Disconnect();
                    SetAptxalsMonitor(false);
                } else {
                    List<BluetoothDevice> activeDevices2 = mAdapter.getActiveDevices(22);
                    if (activeDevices2.size() == 0) {
                        Log.i(TAG, "DisconnectCb: No LE Audio active devices available");
                        mLeAudioCodecConfig.Disconnect();
                        SetAptxalsMonitor(false);
                    }
                }
            }
        }
    }

    public void ConnectToExistingA2dpDevicesCb() {
        if (mA2dp == null) {
            Log.e(TAG, "mA2dp is null");
            return;
        }
        List<BluetoothDevice> connectedDevices = mA2dp.getConnectedDevices();
        if (connectedDevices != null && connectedDevices.isEmpty()) {
            Log.i(TAG, "No devices available");
            return;
        }
        List<BluetoothDevice> activeDevices = mAdapter.getActiveDevices(2);
        for (BluetoothDevice device : connectedDevices) {
            if (activeDevices.size() == 0 || !activeDevices.contains(device)) {
                Log.i(TAG, "ConnectToExistingA2dpDevicesCb: Refresh handle to non-active device: " + device.getAddress());
                A2dpConnectionStateChangeCb(device);
            }
        }
        if (activeDevices.size() != 0) {
            Log.i(TAG, "ConnectToExistingA2dpDevicesCb: Refresh handle to active device " + activeDevices.get(0));
            A2dpActiveDeviceChangedCb(activeDevices.get(0));
        }
    }

    public void ConnectToExistingLeAudioDevicesCb() {
        if (mLeAudio == null) {
            Log.e(TAG, "ConnectToExistingLeAudioDevicesCb: mLeAudio is null");
            return;
        }
        List<BluetoothDevice> connectedDevices = mLeAudio.getConnectedDevices();
        if (connectedDevices != null && connectedDevices.isEmpty()) {
            Log.i(TAG, "ConnectToExistingLeAudioDevicesCb: No devices available");
            return;
        }
        List<BluetoothDevice> activeDevices = mAdapter.getActiveDevices(22);
        for (BluetoothDevice device : connectedDevices) {
            if (activeDevices.size() == 0 || !activeDevices.contains(device)) {
                Log.i(TAG, "ConnectToExistingLeAudioDevicesCb: Refresh handle to non-active device: " + device.getAddress());
                LeAudioConnectionStateChangeCb(device);
            }
        }
        if (activeDevices.size() != 0) {
            Log.i(TAG, "ConnectToExistingLeAudioDevicesCb: Refresh handle to active device " + activeDevices.get(0));
            LeAudioActiveDeviceChangedCb(activeDevices.get(0));
        }
    }

    private final class aptxalsBTControlListener implements BluetoothProfile.ServiceListener {
        private aptxalsBTControlListener() {
        }

        @Override // android.bluetooth.BluetoothProfile.ServiceListener
        public void onServiceConnected(int profile, BluetoothProfile proxy) {
            Log.i(aptxalsBTControl.TAG, "aptxalsBTControlListener: onServiceConnected: profile:" + BluetoothProfile.getProfileName(profile));
            switch (profile) {
                case 1:
                    aptxalsBTControl.mHeadset = (BluetoothHeadset) proxy;
                    break;
                case 2:
                    aptxalsBTControl.mA2dp = (BluetoothA2dp) proxy;
                    aptxalsBTControl.mCodecConfig.InitA2dp(aptxalsBTControl.mA2dp);
                    aptxalsBTControl.this.registerPreferredAudioProfilesChangedCallback();
                    break;
                case 6:
                    aptxalsBTControl.mPbap = (BluetoothPbap) proxy;
                    break;
                case 22:
                    aptxalsBTControl.mLeAudio = (BluetoothLeAudio) proxy;
                    aptxalsBTControl.mLeAudioCodecConfig.InitLeAudio(aptxalsBTControl.mLeAudio);
                    if (!aptxalsBTControl.this.mLeAudioCallbackRegistered) {
                        try {
                            Log.i(aptxalsBTControl.TAG, "aptxalsBTControlListener: registerCallback BluetoothLeAudio.Callback");
                            aptxalsBTControl.mLeAudio.registerCallback(aptxalsBTControl.this.mExecutor, aptxalsBTControl.this.mLeAudioCallbacks);
                            aptxalsBTControl.this.mLeAudioCallbackRegistered = true;
                        } catch (Exception e) {
                            Log.e(aptxalsBTControl.TAG, "Exception on registering callbacks: " + e.toString());
                        }
                    }
                    aptxalsBTControl.this.registerPreferredAudioProfilesChangedCallback();
                    break;
            }
        }

        @Override // android.bluetooth.BluetoothProfile.ServiceListener
        public void onServiceDisconnected(int profile) {
            Log.i(aptxalsBTControl.TAG, "aptxalsBTControlListener: onServiceDisconnected: profile:" + BluetoothProfile.getProfileName(profile));
            switch (profile) {
                case 1:
                    aptxalsBTControl.mHeadset = null;
                    break;
                case 2:
                    aptxalsBTControl.mA2dp = null;
                    aptxalsBTControl.mCodecConfig.InitA2dp(aptxalsBTControl.mA2dp);
                    aptxalsBTControl.this.unregisterPreferredAudioProfilesChangedCallback();
                    break;
                case 6:
                    aptxalsBTControl.mPbap = null;
                    break;
                case 22:
                    aptxalsBTControl.mLeAudio = null;
                    aptxalsBTControl.mLeAudioCodecConfig.InitLeAudio(aptxalsBTControl.mLeAudio);
                    aptxalsBTControl.this.unregisterPreferredAudioProfilesChangedCallback();
                    break;
            }
        }
    }

    public void registerPreferredAudioProfilesChangedCallback() {
        if (!this.mPreferredAudioProfilesChangedCallbackRegistered) {
            try {
                Log.i(TAG, "registerCallback PreferredAudioProfilesChangedCallback");
                mAdapter.registerPreferredAudioProfilesChangedCallback(this.mExecutor, this.mPreferredAudioProfilesChangedCallback);
                this.mPreferredAudioProfilesChangedCallbackRegistered = true;
            } catch (Exception e) {
                Log.e(TAG, "Exception on registering callback: " + e.toString());
            }
        }
    }

    public void unregisterPreferredAudioProfilesChangedCallback() {
        if (this.mPreferredAudioProfilesChangedCallbackRegistered && !IsA2dpProfileAvailable() && !IsLeAudioProfileAvailable()) {
            try {
                this.mPreferredAudioProfilesChangedCallbackRegistered = false;
                this.mAudioModeOutputOnly = 0;
                this.mAudioModeDuplex = 0;
                Log.i(TAG, "unregisterCallback PreferredAudioProfilesChangedCallback");
                mAdapter.unregisterPreferredAudioProfilesChangedCallback(this.mPreferredAudioProfilesChangedCallback);
            } catch (Exception e) {
                Log.e(TAG, "Exception on unregistering callback: " + e.toString());
            }
        }
    }

    private void makeConnectable() {
        switch (mAdapter.getScanMode()) {
            case 20:
                Log.i(TAG, "SCAN_MODE_NONE -> SCAN_MODE_CONNECTABLE");
                mAdapter.setScanMode(21);
                break;
            case 21:
                Log.i(TAG, "SCAN_MODE_CONNECTABLE");
                break;
            case 22:
            default:
                Log.i(TAG, "makeConnectable invalid existing scan state");
                break;
            case 23:
                Log.i(TAG, "SCAN_MODE_CONNECTABLE_DISCOVERABLE");
                break;
        }
    }

    private void makeUnconnectable() {
        if (!mCodecConfig.UsingAudioProfileScanControl()) {
            Log.i(TAG, "scanning control is off, not making unconnectable");
        }
        switch (mAdapter.getScanMode()) {
            case 20:
                Log.i(TAG, "already SCAN_MODE_NONE");
                break;
            case 21:
                Log.i(TAG, "SCAN_MODE_CONNECTABLE -> SCAN_MODE_NONE");
                mAdapter.setScanMode(20);
                break;
            case 22:
            default:
                Log.i(TAG, "makeUnconnectable invalid existing scan mode");
                break;
            case 23:
                Log.i(TAG, "SCAN_MODE_CONNECTABLE_DISCOVERABLE -> SCAN_MODE_NONE");
                mAdapter.setScanMode(20);
                break;
        }
    }

    public void ScanModeUpdatedCb() {
        boolean scanControl = mCodecConfig.UsingAudioProfileScanControl();
        if ((scanControl && IsAptXAdaptiveSelected()) || ((IsAptXAdaptiveNotSelected() && IsLc3Available()) || IsLc3Selected() || IsLeAudioCodecSelected())) {
            enumRequiredScanModeChange scanModeRequired = determineNextScanMode();
            if (scanModeRequired == enumRequiredScanModeChange.MAKE_CONNECTABLE) {
                makeConnectable();
            } else if (scanModeRequired == enumRequiredScanModeChange.MAKE_UNCONNECTABLE) {
                makeUnconnectable();
            }
        }
    }

    private enumRequiredScanModeChange determineNextScanMode() {
        int mode = mAdapter.getScanMode();
        if (!UsingAudioProfileGamingMode() || IsAptXAdaptiveNotSelected() || (UsingAudioProfileGamingMode() && UsingAudioProfileSpatialAudio() && UsingHeadTrackerAvailable())) {
            if (mode == 20) {
                return enumRequiredScanModeChange.MAKE_CONNECTABLE;
            }
            return enumRequiredScanModeChange.NONE;
        }
        if (mode == 20) {
            return enumRequiredScanModeChange.NONE;
        }
        return enumRequiredScanModeChange.MAKE_UNCONNECTABLE;
    }

    String getScanModeStr(int mode) {
        switch (mode) {
            case 20:
                return "SCAN_MODE_NONE";
            case 21:
                return "SCAN_MODE_CONNECTABLE";
            case 22:
            default:
                return "unknown";
            case 23:
                return "SCAN_MODE_CONNECTABLE_DISCOVERABLE";
        }
    }
}
