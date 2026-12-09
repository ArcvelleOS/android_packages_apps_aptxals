package com.qualcomm.qtil.aptxals;

import android.bluetooth.BluetoothA2dp;
import android.bluetooth.BluetoothCodecConfig;
import android.bluetooth.BluetoothCodecStatus;
import android.bluetooth.BluetoothDevice;
import android.content.Context;
import android.os.SystemClock;
import android.util.Log;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class aptxalsCodecConfig {
    private static final int CODEC_TYPE_NONE = aptxalsUIDefs.SOURCE_CODEC_TYPE_NONE;
    private static final boolean DBG = false;
    private static final String TAG = "aptxalsCodecConfig";
    private static final boolean VDBG = false;
    private aptxalsApplication mApp;
    private Context mContext;
    private final long PREFERENCE_SETTINGS_ALS_CONFIG_MASK = 1;
    private final long PREFERENCE_SETTINGS_ALS_CONFIG = 1;
    private final long PREFERENCE_SETTINGS_USE96K_MASK = 2;
    private final long PREFERENCE_SETTINGS_USE96K_OFF = 0;
    private final long PREFERENCE_SETTINGS_USE96K_ON = 2;
    private final long APTX_ADAPTIVE_R2_2_SUPPORT_MASK = 12288;
    private final long APTX_ADAPTIVE_R2_2_SUPPORT_NOT_AVAILABLE = 4096;
    private final long APTX_ADAPTIVE_R2_2_SUPPORT_AVAILABLE = 8192;
    private final long FULL_MASK = -1;
    private final long APTX_ADAPTIVE_CHANNEL_MASK = 1056964608;
    private final long APTX_ADAPTIVE_CHANNELS_MONO = 16777216;
    private final long APTX_ADAPTIVE_CHANNELS_STEREO = 33554432;
    private final long APTX_ADAPTIVE_CHANNELS_TWS_STEREO = 67108864;
    private final long APTX_ADAPTIVE_CHANNELS_JOINT_STEREO = 134217728;
    private final long APTX_ADAPTIVE_CHANNELS_TWS_MONO = 268435456;
    private final long APTX_ADAPTIVE_CHANNELS_TWS_PLUS = 536870912;
    private final long HEAD_TRACKER_AVAILABLE_MASK = 3145728;
    private final long HEAD_TRACKER_AVAILABLE_OFF = 1048576;
    private final long HEAD_TRACKER_AVAILABLE_ON = 2097152;
    private final long GAME_AUDIO_RECORDING_MASK = 786432;
    private final long GAME_AUDIO_RECORDING_OFF = 262144;
    private final long GAME_AUDIO_RECORDING_ON = 524288;
    private final long SYSTEM_AUDIO_RECORDING_MASK = 196608;
    private final long SYSTEM_AUDIO_RECORDING_OFF = 65536;
    private final long SYSTEM_AUDIO_RECORDING_ON = 131072;
    private final long AUDIO_PROFILE_QUALITY_MASK = 64512;
    private final long AUDIO_PROFILE_RESERVED = 1024;
    private final long AUDIO_PROFILE_SPATIAL_AUDIO = 2048;
    private final long AUDIO_PROFILE_HIGH_QUALITY = 4096;
    private final long AUDIO_PROFILE_GAMING_MODE = 8192;
    private final long AUDIO_PROFILE_16_BIT_SOURCE = 16384;
    private final long AUDIO_PROFILE_SCAN_CONTROL = 32768;
    private BluetoothA2dp mA2dp = null;
    private BluetoothDevice mActiveDevice = null;
    private String mLastCs4DeviceAddress = null;
    private static final long SAMPLE_RATE_PENDING_WINDOW_MS = 2000L;
    private int mPendingSampleRateMask = 0;
    private long mPendingSampleRateTimeMs = 0L;
    private int mCodecType = CODEC_TYPE_NONE;
    private BluetoothCodecConfig mPreviousCodecConfig = null;
    private BluetoothCodecConfig mCurrentCodecConfig = null;
    private long mCs4Settings = 4096;
    private long mCs3Settings = 0;
    private long mCs2Settings = 0;
    private List<aptxalsDeviceCapability> mDeviceCaps = new ArrayList();

    private class aptxalsDeviceCapability {
        List<BluetoothCodecConfig> mCapabilities;
        BluetoothDevice mDevice;

        public aptxalsDeviceCapability(BluetoothDevice device, List<BluetoothCodecConfig> caps) {
            this.mDevice = null;
            this.mCapabilities = new ArrayList();
            if (device == null) {
                throw new RuntimeException("failed to create aptxalsDeviceCapability, device is null");
            }
            this.mDevice = device;
            if (caps == null) {
                throw new RuntimeException("failed to create aptxalsDeviceCapability, caps is null");
            }
            this.mCapabilities = caps;
        }

        public boolean IsSampleRateAvailable(int sr) {
            if (aptxalsCodecConfig.this.mCodecType == aptxalsCodecConfig.CODEC_TYPE_NONE || this.mCapabilities == null) {
                return false;
            }
            for (BluetoothCodecConfig config : this.mCapabilities) {
                if (config.getCodecType() == aptxalsCodecConfig.this.mCodecType && (config.getSampleRate() & sr) > 0) {
                    return true;
                }
            }
            return false;
        }

        public boolean IsAvailable(int codecType) {
            for (BluetoothCodecConfig config : this.mCapabilities) {
                if (config.getCodecType() == codecType) {
                    return true;
                }
            }
            return false;
        }

        public String GetAddress() {
            return this.mDevice == null ? "no available" : this.mDevice.getAddress();
        }

        public BluetoothDevice getDevice() {
            return this.mDevice;
        }
    }

    aptxalsCodecConfig(Context context) {
        this.mContext = null;
        this.mApp = null;
        this.mContext = context;
        this.mApp = (aptxalsApplication) this.mContext;
    }

    void InitA2dp(BluetoothA2dp a2dp) {
        Log.i(TAG, "InitA2dp:");
        this.mA2dp = a2dp;
    }

    public boolean IsA2dpActiveDevice() {
        return this.mActiveDevice != null;
    }

    public void Disconnect() {
        if (this.mActiveDevice != null) {
            for (aptxalsDeviceCapability deviceCap : this.mDeviceCaps) {
                if (deviceCap.GetAddress().equals(this.mActiveDevice.getAddress())) {
                    this.mDeviceCaps.remove(deviceCap);
                    break;
                }
            }
        }
        this.mCodecType = CODEC_TYPE_NONE;
        this.mPreviousCodecConfig = null;
        this.mCurrentCodecConfig = null;
        this.mCs4Settings = 0L;
        this.mCs3Settings = 0L;
        this.mCs2Settings = 0L;
        this.mActiveDevice = null;
        this.mLastCs4DeviceAddress = null;
        this.mPendingSampleRateMask = 0;
        this.mPendingSampleRateTimeMs = 0L;
    }

    private boolean hasPendingSampleRate() {
        if (this.mPendingSampleRateMask == 0) {
            return false;
        }
        if ((SystemClock.elapsedRealtime() - this.mPendingSampleRateTimeMs) >= SAMPLE_RATE_PENDING_WINDOW_MS) {
            this.mPendingSampleRateMask = 0;
            this.mPendingSampleRateTimeMs = 0L;
            return false;
        }
        return true;
    }

    public void GetA2dpActiveDevice(BluetoothDevice device) {
        if (this.mA2dp == null) {
            Log.e(TAG, "GetA2dpActiveDevice: mA2dp is null");
            return;
        }
        if (device == null) {
            Log.e(TAG, "GetA2dpActiveDevice: no device");
            return;
        }
        Log.i(TAG, "GetA2dpActiveDevice: device: " + device + " " + device.getName());
        Boolean isActiveDevice = Boolean.valueOf(aptxalsBTControl.mAdapter.getActiveDevices(2).contains(device));
        if (isActiveDevice.booleanValue()) {
            Log.i(TAG, "GetA2dpActiveDevice set active device for " + device + " " + device.getName());
            if (!device.equals(this.mActiveDevice)) {
                this.mPendingSampleRateMask = 0;
                this.mCurrentCodecConfig = null;
            }
            this.mActiveDevice = device;
        }
    }

    public void GetA2dpCodecsSelectableCapabilities(BluetoothDevice device) {
        if (this.mA2dp == null) {
            Log.e(TAG, "GetA2dpCodecsSelectableCapabilities: mA2dp is null");
            return;
        }
        if (device == null) {
            Log.e(TAG, "GetA2dpCodecsSelectableCapabilities: no device");
            return;
        }
        if (this.mDeviceCaps.size() > 0) {
            for (aptxalsDeviceCapability deviceCap : this.mDeviceCaps) {
                if (deviceCap.GetAddress().equals(device.getAddress())) {
                    this.mDeviceCaps.remove(deviceCap);
                    break;
                }
            }
        }
        BluetoothCodecStatus codecStatus = this.mA2dp.getCodecStatus(device);
        if (codecStatus == null) {
            Log.e(TAG, "codecStatus null for: " + device + " " + device.getName());
            return;
        }
        List<BluetoothCodecConfig> capabilities = codecStatus.getCodecsSelectableCapabilities();
        if (capabilities == null) {
            Log.e(TAG, "capabilities empty");
        } else {
            aptxalsDeviceCapability newDeviceCap = new aptxalsDeviceCapability(device, capabilities);
            this.mDeviceCaps.add(newDeviceCap);
        }
    }

    public void GetA2dpCodecConfig(BluetoothDevice device) {
        if (this.mA2dp == null) {
            Log.e(TAG, "GetA2dpCodecConfig: mA2dp is null");
            return;
        }
        if (this.mActiveDevice == null) {
            Log.e(TAG, "GetA2dpCodecConfig: mActiveDevice is null");
            this.mCurrentCodecConfig = null;
            return;
        }
        if (!device.getAddress().equals(this.mActiveDevice.getAddress())) {
            Log.i(TAG, "GetA2dpCodecConfig: only get codec status for active device: " + this.mActiveDevice);
            return;
        }
        BluetoothCodecStatus codecStatus = this.mA2dp.getCodecStatus(this.mActiveDevice);
        if (codecStatus == null) {
            Log.e(TAG, "GetA2dpCodecConfig: codecStatus null");
            return;
        }
        long prevCs4Settings = this.mCs4Settings;
        boolean pendingAdaptiveRate = hasPendingSampleRate()
                && this.mActiveDevice.getAddress().equals(this.mLastCs4DeviceAddress)
                && this.mCodecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_ADAPTIVE;
        this.mPreviousCodecConfig = this.mCurrentCodecConfig;
        this.mCurrentCodecConfig = codecStatus.getCodecConfig();
        if (this.mCurrentCodecConfig != null) {
            if (this.mCodecType != this.mCurrentCodecConfig.getCodecType()
                    || this.mCurrentCodecConfig.getSampleRate() == this.mPendingSampleRateMask) {
                this.mPendingSampleRateMask = 0;
                this.mPendingSampleRateTimeMs = 0L;
            }
            this.mCodecType = this.mCurrentCodecConfig.getCodecType();
            this.mCs4Settings = this.mCurrentCodecConfig.getCodecSpecific4();
            this.mCs3Settings = this.mCurrentCodecConfig.getCodecSpecific3();
            this.mCs2Settings = this.mCurrentCodecConfig.getCodecSpecific2();
            if (this.mCurrentCodecConfig.getCodecType() == aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_ADAPTIVE) {
                // Some rate-change callbacks omit CS4 entirely. A reported profile is authoritative.
                if (pendingAdaptiveRate && this.mCs4Settings == 0L) {
                    this.mCs4Settings = prevCs4Settings;
                }
                this.mLastCs4DeviceAddress = this.mActiveDevice.getAddress();
                this.mCs2Settings |= 1;
                String getAptxAdaptive96KHzSampleRate = this.mApp.GetAptxAdaptive96KHzSampleRate();
                boolean zEquals = getAptxAdaptive96KHzSampleRate.equals("ON");
                long j = this.mCs2Settings;
                if (zEquals) {
                    this.mCs2Settings = j | 2;
                } else {
                    this.mCs2Settings = j | 0;
                }
            }
        }
    }

    public String GetCodecType() {
        if (this.mCurrentCodecConfig == null) {
            return "not available";
        }
        int codecType = this.mCurrentCodecConfig.getCodecType();
        if (codecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_SBC) {
            return "SBC";
        }
        if (codecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_AAC) {
            return "AAC";
        }
        if (codecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX) {
            return "aptX";
        }
        if (codecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_HD) {
            return "aptX HD";
        }
        if (codecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_ADAPTIVE) {
            return "aptX Adaptive";
        }
        if (codecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_LDAC) {
            return "LDAC";
        }
        if (codecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_LC3) {
            return "LC3";
        }
        return codecType == CODEC_TYPE_NONE ? "not available" : "Invalid codec";
    }

    public String GetBitsPerSample() {
        if (this.mCurrentCodecConfig == null) {
            return "not available";
        }
        int bps = this.mCurrentCodecConfig.getBitsPerSample();
        if ((bps & 1) != 0) {
            return "16";
        }
        if ((bps & 2) != 0) {
            return "24";
        }
        if ((bps & 4) == 0) {
            return "not available";
        }
        return "32";
    }

    public String GetChannelMode() {
        if (this.mCurrentCodecConfig == null) {
            return "not available";
        }
        long cs4 = this.mCurrentCodecConfig.getCodecSpecific4();
        if (cs4 <= 0) {
            return "not available";
        }
        long mode = 1056964608 & cs4;
        if ((16777216 & mode) != 0) {
            return "mono";
        }
        if ((33554432 & mode) != 0) {
            return "stereo";
        }
        if ((67108864 & mode) != 0) {
            return "TWS stereo";
        }
        if ((134217728 & mode) != 0) {
            return "Joint stereo";
        }
        if ((268435456 & mode) != 0) {
            return "TWS mono";
        }
        if ((536870912 & mode) == 0) {
            return "not available";
        }
        return "TWS plus";
    }

    public String GetSampleRate() {
        if (this.mCurrentCodecConfig == null) {
            return "not available";
        }
        int sr = this.mCurrentCodecConfig.getSampleRate();
        if ((sr & 1) != 0) {
            return "44100";
        }
        if ((sr & 2) != 0) {
            return "48000";
        }
        if ((sr & 4) != 0) {
            return "88200";
        }
        if ((sr & 8) != 0) {
            return "96000";
        }
        if ((sr & 16) != 0) {
            return "176400";
        }
        if ((sr & 32) == 0) {
            return "not available";
        }
        return "192000";
    }

    public boolean IsSampleRateCapabilityAvailable(int sampleRate) {
        int sr;
        if (this.mDeviceCaps.size() == 0 || this.mActiveDevice == null) {
            Log.e(TAG, "IsSampleRateCapabilityAvailable mDeviceCaps.size(): " + this.mDeviceCaps.size());
            if (this.mActiveDevice == null) {
                Log.e(TAG, "IsSampleRateCapabilityAvailable mActiveDevice is null ");
            }
            return false;
        }
        switch (sampleRate) {
            case 44100:
                sr = 1;
                break;
            case 48000:
                sr = 2;
                break;
            case 96000:
                sr = 8;
                break;
            default:
                Log.e(TAG, "IsSampleRateCapabilityAvailable invalid sample rate: 0");
                return false;
        }
        for (aptxalsDeviceCapability deviceCap : this.mDeviceCaps) {
            if (deviceCap.GetAddress().equals(this.mActiveDevice.getAddress()) && deviceCap.IsSampleRateAvailable(sr)) {
                return true;
            }
        }
        return false;
    }

    boolean UsingAudioProfileHighQuality() {
        if (!IsAptXAdaptiveSelected() && ((!IsAptXAdaptiveNotSelected() || !IsLc3Available()) && !IsLc3Selected())) {
            return false;
        }
        boolean ret = (this.mCs4Settings & 4096) > 0;
        return ret;
    }

    boolean UsingAudioProfileGamingMode() {
        if (!IsAptXAdaptiveSelected() && ((!IsAptXAdaptiveNotSelected() || !IsLc3Available()) && !IsLc3Selected())) {
            return false;
        }
        boolean ret = (this.mCs4Settings & 8192) > 0;
        return ret;
    }

    boolean UsingAudioProfileSpatialAudio() {
        if (!IsAptXAdaptiveSelected() && ((!IsAptXAdaptiveNotSelected() || !IsLc3Available()) && !IsLc3Selected())) {
            return false;
        }
        boolean ret = (this.mCs4Settings & 2048) > 0;
        return ret;
    }

    boolean UsingAudioProfileScanControl() {
        if (!IsAptXAdaptiveSelected() && ((!IsAptXAdaptiveNotSelected() || !IsLc3Available()) && !IsLc3Selected())) {
            return false;
        }
        boolean ret = (this.mCs4Settings & 32768) > 0;
        return ret;
    }

    boolean UsingAudioFormat16bit() {
        if (!IsAptXAdaptiveSelected()) {
            return false;
        }
        boolean ret = (this.mCs4Settings & 16384) > 0;
        return ret;
    }

    boolean IsGameAudioRecordingOn() {
        if (!IsAptXAdaptiveSelected() && ((!IsAptXAdaptiveNotSelected() || !IsLc3Available()) && !IsLc3Selected())) {
            return false;
        }
        boolean ret = (this.mCs4Settings & 524288) > 0;
        return ret;
    }

    boolean IsGameAudioRecordingOff() {
        if (!IsAptXAdaptiveSelected() && ((!IsAptXAdaptiveNotSelected() || !IsLc3Available()) && !IsLc3Selected())) {
            return false;
        }
        boolean ret = (this.mCs4Settings & 262144) > 0;
        return ret;
    }

    boolean IsSystemAudioRecordingOn() {
        if (!IsAptXAdaptiveSelected() && ((!IsAptXAdaptiveNotSelected() || !IsLc3Available()) && !IsLc3Selected())) {
            return false;
        }
        boolean ret = (this.mCs4Settings & 131072) > 0;
        return ret;
    }

    boolean IsSystemAudioRecordingOff() {
        if (!IsAptXAdaptiveSelected() && ((!IsAptXAdaptiveNotSelected() || !IsLc3Available()) && !IsLc3Selected())) {
            return false;
        }
        boolean ret = (this.mCs4Settings & 65536) > 0;
        return ret;
    }

    boolean UsingHeadTrackerAvailable() {
        if (!IsAptXAdaptiveSelected() && ((!IsAptXAdaptiveNotSelected() || !IsLc3Available()) && !IsLc3Selected())) {
            return false;
        }
        boolean ret = (this.mCs4Settings & 2097152) > 0;
        return ret;
    }

    public void SetAudioProfileGamingMode(boolean scanControlState, boolean usedGameAudioRecording, boolean spatialAudioTrack) {
        this.mCs4Settings &= -64513;
        this.mCs4Settings |= 8192;
        Log.i(TAG, "SetAudioProfileGamingMode AUDIO_PROFILE_GAMING_MODE");
        if (spatialAudioTrack) {
            Log.i(TAG, "SetAudioProfileGamingMode AUDIO_PROFILE_SPATIAL_AUDIO");
            this.mCs4Settings |= 2048;
        }
        if (scanControlState) {
            Log.i(TAG, "SetAudioProfileGamingMode AUDIO_PROFILE_SCAN_CONTROL");
            this.mCs4Settings |= 32768;
        }
        if (this.mActiveDevice != null) {
            if (usedGameAudioRecording && !IsGameAudioRecordingOn()) {
                Log.i(TAG, "SetAudioProfileGamingMode call SetGameAudioRecording(2)");
                SetGameAudioRecording(2);
            } else {
                adaptA2dpCodecConfigPreference(false);
            }
        }
    }

    public void SetAudioProfileHighQuality(boolean scanControlState, boolean audioFormat16bit, boolean spatialAudioTrack) {
        this.mCs4Settings &= -64513;
        this.mCs4Settings |= 4096;
        Log.i(TAG, "SetAudioProfileHighQuality AUDIO_PROFILE_HIGH_QUALITY");
        if (audioFormat16bit) {
            Log.i(TAG, "SetAudioProfileHighQuality AUDIO_PROFILE_16_BIT_SOURCE");
            this.mCs4Settings |= 16384;
        }
        if (scanControlState) {
            Log.i(TAG, "SetAudioProfileHighQuality AUDIO_PROFILE_SCAN_CONTROL");
            this.mCs4Settings |= 32768;
        }
        if (spatialAudioTrack) {
            Log.i(TAG, "SetAudioProfileHighQuality AUDIO_PROFILE_SPATIAL_AUDIO");
            this.mCs4Settings |= 2048;
        }
        if (this.mActiveDevice != null) {
            adaptA2dpCodecConfigPreference(false);
        }
    }

    public void SetGameAudioRecording(int val) {
        Log.i(TAG, "SetGameAudioRecording: " + val);
        this.mCs4Settings &= -786433;
        switch (val) {
            case 0:
                this.mCs4Settings &= -786433;
                break;
            case 1:
                Log.i(TAG, "SetGameAudioRecording GAME_AUDIO_RECORDING_OFF");
                this.mCs4Settings |= 262144;
                break;
            case 2:
                Log.i(TAG, "SetGameAudioRecording GAME_AUDIO_RECORDING_ON");
                this.mCs4Settings |= 524288;
                break;
            default:
                Log.e(TAG, "SetGameAudioRecording invalid val: " + val);
                return;
        }
        adaptA2dpCodecConfigPreference(false);
    }

    public void SetSystemAudioRecording(boolean active) {
        Log.i(TAG, "SetSystemAudioRecording: " + active);
        this.mCs4Settings &= -196609;
        if (active) {
            Log.i(TAG, "SetSystemAudioRecording SYSTEM_AUDIO_RECORDING_ON");
            this.mCs4Settings |= 131072;
        } else {
            Log.i(TAG, "SetSystemAudioRecording SYSTEM_AUDIO_RECORDING_OFF");
            this.mCs4Settings |= 65536;
        }
        adaptA2dpCodecConfigPreference(false);
    }

    public void SetHeadTrackerAvailable(boolean available) {
        Log.i(TAG, "SetHeadTrackerAvailable: " + available);
        this.mCs4Settings &= -3145729;
        if (available) {
            Log.i(TAG, "SetHeadTrackerAvailable HEAD_TRACKER_AVAILABLE_ON");
            this.mCs4Settings |= 2097152;
        } else {
            Log.i(TAG, "SetHeadTrackerAvailable HEAD_TRACKER_AVAILABLE_OFF");
            this.mCs4Settings |= 1048576;
        }
        adaptA2dpCodecConfigPreference(false);
    }

    public void RefreshAudioProfile(boolean surpressLog) {
        if ((this.mCs4Settings & 4096 & (-1)) == 0 && (this.mCs4Settings & 8192 & (-1)) == 0) {
            Log.i(TAG, "RefreshAudioProfile: no profile has been set, mCs4Settings: " + this.mCs4Settings);
        } else {
            adaptA2dpCodecConfigPreference(surpressLog);
        }
    }

    public void SetAptxAdaptive96KHzSampleRate(boolean use96K) {
        this.mCs2Settings &= -3;
        long j = this.mCs2Settings;
        if (use96K) {
            this.mCs2Settings = j | 2;
        } else {
            this.mCs2Settings = j | 0;
        }
        adaptA2dpCodecConfigPreference(false);
    }

    public void SetSampleRate(int rateVal) {
        int rate;
        aptxalsCodecConfig aptxalscodecconfig = this;
        if (aptxalscodecconfig.mA2dp == null) {
            Log.e(TAG, "a2dp service not available, unable to switch");
            return;
        }
        if (aptxalscodecconfig.mActiveDevice == null) {
            Log.e(TAG, "no connected device available, unable to switch");
            return;
        }
        if (aptxalscodecconfig.mDeviceCaps.size() == 0) {
            Log.e(TAG, "No device caps available, unable to switch");
            return;
        }
        List<BluetoothCodecConfig> selectableCapabilities = new ArrayList<>();
        List<BluetoothCodecConfig> selectableCapabilities2 = selectableCapabilities;
        for (aptxalsDeviceCapability deviceCap : aptxalscodecconfig.mDeviceCaps) {
            if (deviceCap.GetAddress().equals(aptxalscodecconfig.mActiveDevice.getAddress())) {
                selectableCapabilities2 = deviceCap.mCapabilities;
            }
        }
        if (selectableCapabilities2 == null) {
            Log.e(TAG, "No selectable caps available, unable to switch");
            return;
        }
        if (aptxalscodecconfig.mCurrentCodecConfig == null) {
            return;
        }
        int codec = aptxalscodecconfig.mCurrentCodecConfig.getCodecType();
        switch (rateVal) {
            case 44100:
                rate = 1;
                break;
            case 48000:
                rate = 2;
                break;
            case 88200:
                rate = 4;
                break;
            case 96000:
                rate = 8;
                break;
            case 176400:
                rate = 16;
                break;
            case 192000:
                rate = 32;
                break;
            default:
                Log.e(TAG, "invalid sample rate: " + rateVal);
                return;
        }
        int effectiveRate = hasPendingSampleRate()
                ? mPendingSampleRateMask : mCurrentCodecConfig.getSampleRate();
        if (effectiveRate == rate) {
            return;
        }
        for (BluetoothCodecConfig config : selectableCapabilities2) {
            if (codec == config.getCodecType() && (config.getSampleRate() & rate) != 0) {
                int priority = aptxalscodecconfig.mCurrentCodecConfig.getCodecPriority();
                int bitsPerSample = aptxalscodecconfig.mCurrentCodecConfig.getBitsPerSample();
                int channelMode = aptxalscodecconfig.mCurrentCodecConfig.getChannelMode();
                long cs1 = aptxalscodecconfig.mCurrentCodecConfig.getCodecSpecific1();
                long cs2 = aptxalscodecconfig.mCs2Settings;
                long cs3 = aptxalscodecconfig.mCs3Settings;
                aptxalscodecconfig.mPendingSampleRateMask = rate;
                aptxalscodecconfig.mPendingSampleRateTimeMs = SystemClock.elapsedRealtime();
                Log.i(TAG, "SetSampleRate: Set sample rate to: " + rateVal);
                updateA2dpCodecConfigPreference(codec, priority, rate, bitsPerSample, channelMode, cs1, cs2, cs3, aptxalscodecconfig.mCs4Settings, false);
                return;
            }
            aptxalscodecconfig = this;
        }
    }

    public void Select(int codecType) {
        aptxalsCodecConfig aptxalscodecconfig = this;
        int i = codecType;
        if (i != aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_HD && i != aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX) {
            Log.e(TAG, "only possible to switch to aptX or aptX HD");
            return;
        }
        if (aptxalscodecconfig.mA2dp == null) {
            Log.e(TAG, "Select: a2dp service not available, unable to switch");
            return;
        }
        if (aptxalscodecconfig.mActiveDevice == null) {
            Log.e(TAG, "no connected device available, unable to switch");
            return;
        }
        if (aptxalscodecconfig.mDeviceCaps.size() == 0) {
            Log.e(TAG, "No device caps available, unable to switch");
            return;
        }
        List<BluetoothCodecConfig> selectableCapabilities = new ArrayList<>();
        List<BluetoothCodecConfig> selectableCapabilities2 = selectableCapabilities;
        for (aptxalsDeviceCapability deviceCap : aptxalscodecconfig.mDeviceCaps) {
            if (deviceCap.GetAddress().equals(aptxalscodecconfig.mActiveDevice.getAddress())) {
                selectableCapabilities2 = deviceCap.mCapabilities;
            }
        }
        if (selectableCapabilities2 == null) {
            Log.e(TAG, "No selectable caps available, unable to switch");
            return;
        }
        for (BluetoothCodecConfig config : selectableCapabilities2) {
            if (i == config.getCodecType()) {
                int sampleRate = aptxalscodecconfig.selectHighestSampleRate(config.getSampleRate());
                int bitsPerSample = config.getBitsPerSample();
                int channelMode = config.getChannelMode();
                long cs1 = config.getCodecSpecific1();
                long cs2 = aptxalscodecconfig.mCs2Settings;
                long cs3 = config.getCodecSpecific3();
                long cs4 = config.getCodecSpecific4();
                aptxalscodecconfig.updateA2dpCodecConfigPreference(i, 1000000, sampleRate, bitsPerSample, channelMode, cs1, cs2, cs3, cs4, false);
                return;
            }
            aptxalscodecconfig = this;
            i = codecType;
        }
        Log.e(TAG, "unable to switch codec");
    }

    private int selectHighestSampleRate(int sampleRateMask) {
        if ((sampleRateMask & 2) != 0) {
            return 2;
        }
        if ((sampleRateMask & 1) != 0) {
            return 1;
        }
        return 0;
    }

    public boolean IsAptxAdaptiveR2x2Supported() {
        return (this.mCs3Settings & 12288) != 4096 && (12288 & this.mCs3Settings) == 8192;
    }

    public boolean IsAptXAdaptiveNotSelected() {
        return (this.mCodecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_NONE || this.mCodecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_ADAPTIVE) ? false : true;
    }

    public boolean IsAptXSelected() {
        return this.mCodecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX;
    }

    public boolean IsAptXHDSelected() {
        return this.mCodecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_HD;
    }

    public boolean IsAptXHDAvailable() {
        if (this.mDeviceCaps.size() == 0 || this.mActiveDevice == null) {
            return false;
        }
        for (aptxalsDeviceCapability deviceCap : this.mDeviceCaps) {
            if (deviceCap.GetAddress().equals(this.mActiveDevice.getAddress()) && deviceCap.IsAvailable(aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_HD)) {
                return true;
            }
        }
        return false;
    }

    public boolean IsAptXAdaptiveSelected() {
        return this.mCodecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_ADAPTIVE;
    }

    public boolean IsAptXAdaptiveAvailable() {
        if (this.mDeviceCaps.size() == 0 || this.mActiveDevice == null) {
            return false;
        }
        for (aptxalsDeviceCapability deviceCap : this.mDeviceCaps) {
            if (deviceCap.GetAddress().equals(this.mActiveDevice.getAddress()) && deviceCap.IsAvailable(aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_ADAPTIVE)) {
                return true;
            }
        }
        return false;
    }

    public boolean IsLc3Selected() {
        return this.mCodecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_LC3;
    }

    public boolean IsLc3Available() {
        if (this.mDeviceCaps.size() == 0 || this.mActiveDevice == null) {
            return false;
        }
        for (aptxalsDeviceCapability deviceCap : this.mDeviceCaps) {
            if (deviceCap.GetAddress().equals(this.mActiveDevice.getAddress()) && deviceCap.IsAvailable(aptxalsUIDefs.SOURCE_CODEC_TYPE_LC3)) {
                return true;
            }
        }
        return false;
    }

    private String getAudioProfile() {
        if (!IsAptXAdaptiveSelected() && ((!IsAptXAdaptiveNotSelected() || !IsLc3Available()) && !IsLc3Selected())) {
            return "none";
        }
        if ((this.mCs4Settings & 8192 & (-1)) != 0) {
            return "GAMING_MODE";
        }
        return "HIGH_QUALITY";
    }

    private String getCodecName(int codec) {
        if (codec == aptxalsUIDefs.SOURCE_CODEC_TYPE_SBC) {
            return "SBC";
        }
        if (codec == aptxalsUIDefs.SOURCE_CODEC_TYPE_AAC) {
            return "AAC";
        }
        if (codec == aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX) {
            return "aptX";
        }
        if (codec == aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_HD) {
            return "aptX HD";
        }
        if (codec == aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_ADAPTIVE) {
            return "aptX Adaptive";
        }
        if (codec == aptxalsUIDefs.SOURCE_CODEC_TYPE_LDAC) {
            return "LDAC";
        }
        if (codec == aptxalsUIDefs.SOURCE_CODEC_TYPE_LC3) {
            return "LC3";
        }
        if (codec == CODEC_TYPE_NONE) {
            return "not available";
        }
        return "Invalid codec";
    }

    private void adaptA2dpCodecConfigPreference(boolean surpressLog) {
        if (this.mA2dp == null) {
            Log.e(TAG, "adaptA2dpCodecConfigPreference : mA2dp is null");
            return;
        }
        if (this.mCurrentCodecConfig == null) {
            return;
        }
        if (!IsAptXAdaptiveSelected() && ((!IsAptXAdaptiveNotSelected() || !IsLc3Available()) && !IsLc3Selected())) {
            return;
        }
        int priority = this.mCurrentCodecConfig.getCodecPriority();
        int sampleRate = hasPendingSampleRate()
                ? this.mPendingSampleRateMask
                : this.mCurrentCodecConfig.getSampleRate();
        int bitsPerSample = this.mCurrentCodecConfig.getBitsPerSample();
        int channelMode = this.mCurrentCodecConfig.getChannelMode();
        long cs1 = this.mCurrentCodecConfig.getCodecSpecific1();
        long cs2 = this.mCs2Settings;
        long cs3 = this.mCs3Settings;
        long cs4 = this.mCs4Settings;
        updateA2dpCodecConfigPreference(this.mCodecType, priority, sampleRate, bitsPerSample, channelMode, cs1, cs2, cs3, cs4, surpressLog);
    }

    private void updateA2dpCodecConfigPreference(int codecType, int codecPriority, int sampleRate, int bitsPerSample, int channelMode, long codecSpecific1, long codecSpecific2, long codecSpecific3, long codecSpecific4, boolean surpressLog) {
        int prevCodecType = this.mCurrentCodecConfig.getCodecType();
        BluetoothCodecConfig requestedConfig = new BluetoothCodecConfig.Builder().setCodecType(codecType).setCodecPriority(codecPriority).setSampleRate(sampleRate).setBitsPerSample(bitsPerSample).setChannelMode(channelMode).setCodecSpecific1(codecSpecific1).setCodecSpecific2(codecSpecific2).setCodecSpecific3(codecSpecific3).setCodecSpecific4(codecSpecific4).build();
        if (this.mA2dp == null) {
            Log.e(TAG, "updateA2dpCodecConfigPreference : mA2dp is null");
            return;
        }
        if (codecSpecific2 != 0) {
            Log.i(TAG, "codec_specific_2: 0x" + Long.toHexString(codecSpecific2 & (-1)));
        }
        if (codecSpecific3 != 0) {
            Log.i(TAG, "codec_specific_3: 0x" + Long.toHexString(codecSpecific3 & (-1)));
        }
        if (codecSpecific4 != 0) {
            Log.i(TAG, "codec_specific_4: 0x" + Long.toHexString(codecSpecific4 & (-1)));
        }
        if (this.mActiveDevice != null) {
            if ((IsAptXAdaptiveSelected() || ((IsAptXAdaptiveNotSelected() && IsLc3Available()) || IsLc3Selected())) && !surpressLog) {
                Log.i(TAG, "Scan Control is " + (UsingAudioProfileScanControl() ? "on" : "off"));
            }
            if (prevCodecType != codecType) {
                Log.i(TAG, "Changing codec type from " + getCodecName(prevCodecType) + " to " + getCodecName(codecType));
            }
            this.mA2dp.setCodecConfigPreference(this.mActiveDevice, requestedConfig);
        }
    }

    private String sanitizeCodecString(String sCodecConfigOrg) {
        String sCodeConfigNew = sCodecConfigOrg.replaceAll("codecName:", "");
        return sCodeConfigNew.replaceAll("mCodecType", "type").replaceAll("mCodecPriority", "prio").replaceAll("mSampleRate", "rate").replaceAll("mBitsPerSample", "bits").replaceAll("mChannelMode", "ch").replaceAll("mCodecSpecific", "cs");
    }

    public void dump(PrintWriter pw) {
        pw.println("");
        pw.println("[aptxalsCodecConfig]");
        pw.println("A2DP connected devices (" + this.mDeviceCaps.size() + ")");
        if (this.mDeviceCaps.size() > 0) {
            for (aptxalsDeviceCapability deviceCap : this.mDeviceCaps) {
                pw.println("Device: " + deviceCap.GetAddress());
                pw.println("Capabilities: ");
                if (deviceCap.mCapabilities != null) {
                    for (BluetoothCodecConfig config : deviceCap.mCapabilities) {
                        if (config != null) {
                            pw.println(" " + sanitizeCodecString(config.toString()));
                        }
                    }
                }
            }
            pw.println("");
            if (!IsA2dpActiveDevice()) {
                pw.println("< A2DP device not active >");
                return;
            }
            pw.println("A2DP active device: " + this.mActiveDevice);
            pw.println("Codec: " + getCodecName(this.mCodecType));
            pw.println("Audio Profile: " + getAudioProfile());
            pw.println("Sample rate: " + GetSampleRate());
            pw.println("Channel mode: " + GetChannelMode());
            pw.println("BitsPerSample: " + GetBitsPerSample());
            pw.println("");
            if (this.mPreviousCodecConfig != null) {
                pw.println("Previous codec config.");
                pw.println(" " + sanitizeCodecString(this.mPreviousCodecConfig.toString()));
            }
            if (this.mCurrentCodecConfig != null) {
                pw.println("Current codec config.");
                pw.println(" " + sanitizeCodecString(this.mCurrentCodecConfig.toString()));
            }
            pw.println("");
            if (IsAptXAdaptiveSelected() || ((IsAptXAdaptiveNotSelected() && IsLc3Available()) || IsLc3Selected())) {
                pw.println("codec specific settings.");
                pw.println("cs4: 0x" + Long.toHexString(this.mCs4Settings));
                if ((this.mCs4Settings & 2048 & (-1)) != 0) {
                    pw.println("AUDIO_PROFILE_SPATIAL_AUDIO");
                }
                if ((this.mCs4Settings & 4096 & (-1)) != 0) {
                    pw.println("AUDIO_PROFILE_HIGH_QUALITY");
                }
                if ((this.mCs4Settings & 8192 & (-1)) != 0) {
                    pw.println("AUDIO_PROFILE_GAMING_MODE");
                }
                if ((this.mCs4Settings & 16384 & (-1)) != 0) {
                    pw.println("AUDIO_PROFILE_16_BIT_SOURCE");
                }
                if ((this.mCs4Settings & 32768 & (-1)) != 0) {
                    pw.println("AUDIO_PROFILE_SCAN_CONTROL");
                }
                if ((this.mCs4Settings & 64512 & (-1)) == 0) {
                    pw.println("AUDIO_PROFILE_HIGH_QUALITY (selected by encoder default)");
                }
                if ((this.mCs4Settings & 524288 & (-1)) != 0) {
                    pw.println("GAME_AUDIO_RECORDING_ON");
                }
                if ((this.mCs4Settings & 262144 & (-1)) != 0) {
                    pw.println("GAME_AUDIO_RECORDING_OFF");
                }
                if ((this.mCs4Settings & 131072 & (-1)) != 0) {
                    pw.println("SYSTEM_AUDIO_RECORDING_ON");
                }
                if ((this.mCs4Settings & 65536 & (-1)) != 0) {
                    pw.println("SYSTEM_AUDIO_RECORDING_OFF");
                }
                if ((this.mCs4Settings & 2097152 & (-1)) != 0) {
                    pw.println("HEAD_TRACKER_AVAILABLE_ON");
                }
                if ((this.mCs4Settings & 1048576 & (-1)) != 0) {
                    pw.println("HEAD_TRACKER_AVAILABLE_OFF");
                }
                pw.println("");
                pw.println("cs3: 0x" + Long.toHexString(this.mCs3Settings));
                if ((this.mCs3Settings & 12288) == 4096) {
                    pw.println("APTX_ADAPTIVE_R2_2_SUPPORT_NOT_AVAILABLE");
                }
                if ((this.mCs3Settings & 12288) == 8192) {
                    pw.println("APTX_ADAPTIVE_R2_2_SUPPORT_AVAILABLE");
                }
                pw.println("");
                pw.println("cs2: 0x" + Long.toHexString(this.mCs2Settings));
                if ((this.mCs2Settings & 1) == 1) {
                    pw.println("PREFERENCE_SETTINGS_ALS_CONFIG");
                }
                if ((this.mCs2Settings & 2) == 2) {
                    pw.println("PREFERENCE_SETTINGS_USE96K_ON");
                }
                if ((this.mCs2Settings & 2) == 0) {
                    pw.println("PREFERENCE_SETTINGS_USE96K_OFF");
                    return;
                }
                return;
            }
            return;
        }
        pw.println("A2DP device not connected");
    }
}
