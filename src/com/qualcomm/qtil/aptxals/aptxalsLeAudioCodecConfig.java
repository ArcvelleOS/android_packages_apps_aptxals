package com.qualcomm.qtil.aptxals;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothLeAudio;
import android.bluetooth.BluetoothLeAudioCodecConfig;
import android.bluetooth.BluetoothLeAudioCodecStatus;
import android.content.Context;
import android.util.Log;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/* JADX INFO: loaded from: classes.dex */
public class aptxalsLeAudioCodecConfig {
    private static final int CODEC_TYPE_NONE = aptxalsUIDefs.SOURCE_CODEC_TYPE_NONE;
    private static final boolean DBG = false;
    private static final String TAG = "aptxalsLeAudioCodecConfig";
    private static final boolean VDBG = false;
    private aptxalsApplication mApp;
    private Context mContext;
    private final long FULL_MASK = -1;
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
    private BluetoothLeAudio mLeAudio = null;
    private BluetoothDevice mActiveDevice = null;
    private int mCodecType = CODEC_TYPE_NONE;
    private BluetoothLeAudioCodecConfig mLeAudioPreviousInputCodecConfig = null;
    private BluetoothLeAudioCodecConfig mLeAudioCurrentInputCodecConfig = null;
    private BluetoothLeAudioCodecConfig mLeAudioPreviousOutputCodecConfig = null;
    private BluetoothLeAudioCodecConfig mLeAudioCurrentOutputCodecConfig = null;
    private long mInputCs4 = 0;
    private long mOutputCs4 = 4096;
    private List<leAudioDeviceCapability> mLeAudioDeviceCaps = new ArrayList();

    private class leAudioDeviceCapability {
        BluetoothDevice mDevice;
        List<BluetoothLeAudioCodecConfig> mInputCodecSelectableCapabilities;
        List<BluetoothLeAudioCodecConfig> mOutputCodecSelectableCapabilities;

        public leAudioDeviceCapability(BluetoothDevice device, List<BluetoothLeAudioCodecConfig> inputCodecSelectableCapabilities, List<BluetoothLeAudioCodecConfig> outputCodecSelectableCapabilities) {
            this.mDevice = null;
            this.mInputCodecSelectableCapabilities = new ArrayList();
            this.mOutputCodecSelectableCapabilities = new ArrayList();
            if (device == null) {
                throw new RuntimeException("failed to create leAudioDeviceCapability, device is null");
            }
            this.mDevice = device;
            if (inputCodecSelectableCapabilities == null) {
                throw new RuntimeException("failed to create leAudioDeviceCapability, inputCodecSelectableCapabilities is null");
            }
            this.mInputCodecSelectableCapabilities = inputCodecSelectableCapabilities;
            if (outputCodecSelectableCapabilities == null) {
                throw new RuntimeException("failed to create leAudioDeviceCapability, outputCodecSelectableCapabilities is null");
            }
            this.mOutputCodecSelectableCapabilities = outputCodecSelectableCapabilities;
        }

        public boolean IsSampleRateAvailable(int sampleRate) {
            if (aptxalsLeAudioCodecConfig.this.mCodecType == aptxalsLeAudioCodecConfig.CODEC_TYPE_NONE || this.mOutputCodecSelectableCapabilities == null) {
                return false;
            }
            for (BluetoothLeAudioCodecConfig codecConfig : this.mOutputCodecSelectableCapabilities) {
                if (codecConfig.getCodecType() == aptxalsLeAudioCodecConfig.this.mCodecType && (codecConfig.getSampleRate() & sampleRate) > 0) {
                    return true;
                }
            }
            return false;
        }

        public boolean IsAvailable(int codecType) {
            for (BluetoothLeAudioCodecConfig codecConfig : this.mOutputCodecSelectableCapabilities) {
                if (codecConfig.getCodecType() == codecType) {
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

    aptxalsLeAudioCodecConfig(Context context) {
        this.mContext = null;
        this.mApp = null;
        this.mContext = context;
        this.mApp = (aptxalsApplication) this.mContext;
    }

    void InitLeAudio(BluetoothLeAudio leAudio) {
        Log.i(TAG, "InitLeAudio:");
        this.mLeAudio = leAudio;
    }

    public boolean IsLeAudioActiveDevice() {
        return this.mActiveDevice != null;
    }

    public void Disconnect() {
        if (this.mActiveDevice != null) {
            for (leAudioDeviceCapability leAudioDeviceCap : this.mLeAudioDeviceCaps) {
                if (leAudioDeviceCap.GetAddress().equals(this.mActiveDevice.getAddress())) {
                    this.mLeAudioDeviceCaps.remove(leAudioDeviceCap);
                    break;
                }
            }
        }
        this.mCodecType = CODEC_TYPE_NONE;
        this.mLeAudioPreviousInputCodecConfig = null;
        this.mLeAudioCurrentInputCodecConfig = null;
        this.mLeAudioPreviousOutputCodecConfig = null;
        this.mLeAudioCurrentOutputCodecConfig = null;
        this.mInputCs4 = 0L;
        this.mOutputCs4 = 0L;
        this.mActiveDevice = null;
    }

    public void GetLeAudioActiveDevice(BluetoothDevice device) {
        if (this.mLeAudio == null) {
            Log.e(TAG, "GetLeAudioActiveDevice: mLeAudio is null");
            return;
        }
        if (device == null) {
            Log.e(TAG, "GetLeAudioActiveDevice: no device");
            return;
        }
        Log.i(TAG, "GetLeAudioActiveDevice: device: " + device + " " + device.getName());
        Boolean isActiveDevice = Boolean.valueOf(aptxalsBTControl.mAdapter.getActiveDevices(22).contains(device));
        if (isActiveDevice.booleanValue()) {
            Log.i(TAG, "GetLeAudioActiveDevice: set active device for " + device + " " + device.getName());
            this.mActiveDevice = device;
        }
    }

    public void GetLeAudioCodecsSelectableCapabilities(BluetoothDevice device) {
        if (this.mLeAudio == null) {
            Log.e(TAG, "GetLeAudioCodecsSelectableCapabilities: mLeAudio is null");
            return;
        }
        if (device == null) {
            Log.e(TAG, "GetLeAudioCodecsSelectableCapabilities: no device");
            return;
        }
        if (this.mLeAudioDeviceCaps.size() > 0) {
            for (leAudioDeviceCapability leAudioDeviceCap : this.mLeAudioDeviceCaps) {
                if (leAudioDeviceCap.GetAddress().equals(device.getAddress())) {
                    this.mLeAudioDeviceCaps.remove(leAudioDeviceCap);
                    break;
                }
            }
        }
        int groupId = this.mLeAudio.getGroupId(device);
        BluetoothLeAudioCodecStatus codecStatus = this.mLeAudio.getCodecStatus(groupId);
        if (codecStatus == null) {
            Log.e(TAG, "GetLeAudioCodecsSelectableCapabilities: codecStatus null for: " + device + " " + device.getName());
            return;
        }
        List<BluetoothLeAudioCodecConfig> inputCodecSelectableCapabilities = codecStatus.getInputCodecSelectableCapabilities();
        if (inputCodecSelectableCapabilities == null) {
            Log.e(TAG, "GetLeAudioCodecsSelectableCapabilities: inputCodecSelectableCapabilities empty");
            return;
        }
        List<BluetoothLeAudioCodecConfig> outputCodecSelectableCapabilities = codecStatus.getOutputCodecSelectableCapabilities();
        if (outputCodecSelectableCapabilities == null) {
            Log.e(TAG, "GetLeAudioCodecsSelectableCapabilities: outputCodecSelectableCapabilities empty");
        } else {
            leAudioDeviceCapability newLeAudioDeviceCap = new leAudioDeviceCapability(device, inputCodecSelectableCapabilities, outputCodecSelectableCapabilities);
            this.mLeAudioDeviceCaps.add(newLeAudioDeviceCap);
        }
    }

    public void GetLeAudioCodecConfig(BluetoothDevice device) {
        if (this.mLeAudio == null) {
            Log.e(TAG, "GetLeAudioCodecConfig: mLeAudio is null");
            return;
        }
        if (this.mActiveDevice == null) {
            Log.e(TAG, "GetLeAudioCodecConfig: mActiveDevice is null");
            this.mLeAudioCurrentInputCodecConfig = null;
            this.mLeAudioCurrentOutputCodecConfig = null;
        } else {
            if (!device.getAddress().equals(this.mActiveDevice.getAddress())) {
                Log.i(TAG, "GetLeAudioCodecConfig: only get codec status for active device: " + this.mActiveDevice);
                return;
            }
            int groupId = this.mLeAudio.getGroupId(this.mActiveDevice);
            BluetoothLeAudioCodecStatus codecStatus = this.mLeAudio.getCodecStatus(groupId);
            if (codecStatus == null) {
                Log.e(TAG, "GetLeAudioCodecConfig: codecStatus null");
                return;
            }
            this.mLeAudioCurrentInputCodecConfig = codecStatus.getInputCodecConfig();
            this.mLeAudioCurrentOutputCodecConfig = codecStatus.getOutputCodecConfig();
            if (this.mLeAudioCurrentOutputCodecConfig != null) {
                this.mCodecType = this.mLeAudioCurrentOutputCodecConfig.getCodecType();
            }
        }
    }

    public String getCodecType() {
        if (this.mLeAudioCurrentOutputCodecConfig == null) {
            return "not available";
        }
        int codecType = this.mLeAudioCurrentOutputCodecConfig.getCodecType();
        if (codecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_LC3_LE) {
            return "LC3";
        }
        if (codecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_ADAPTIVE_LE) {
            return "aptX Adaptive LE";
        }
        return codecType == CODEC_TYPE_NONE ? "not available" : "Invalid codec";
    }

    public String getBitsPerSample() {
        if (this.mLeAudioCurrentOutputCodecConfig == null) {
            return "not available";
        }
        int bitsPerSample = this.mLeAudioCurrentOutputCodecConfig.getBitsPerSample();
        if ((bitsPerSample & 1) != 0) {
            return "16";
        }
        if ((bitsPerSample & 2) != 0) {
            return "24";
        }
        if ((bitsPerSample & 8) == 0) {
            return "not available";
        }
        return "32";
    }

    public String getChannelCount() {
        if (this.mLeAudioCurrentOutputCodecConfig == null) {
            return "not available";
        }
        int channelCount = this.mLeAudioCurrentOutputCodecConfig.getChannelCount();
        if ((channelCount & 1) != 0) {
            return "1";
        }
        if ((channelCount & 2) == 0) {
            return "not available";
        }
        return "2";
    }

    public String getSampleRate() {
        if (this.mLeAudioCurrentOutputCodecConfig == null) {
            return "not available";
        }
        int sampleRate = this.mLeAudioCurrentOutputCodecConfig.getSampleRate();
        if ((sampleRate & 1) != 0) {
            return "8000";
        }
        if ((sampleRate & 4) != 0) {
            return "16000";
        }
        if ((sampleRate & 16) != 0) {
            return "24000";
        }
        if ((sampleRate & 32) != 0) {
            return "32000";
        }
        if ((sampleRate & 64) != 0) {
            return "44100";
        }
        if ((sampleRate & 128) != 0) {
            return "48000";
        }
        if ((sampleRate & 512) == 0) {
            return "not available";
        }
        return "96000";
    }

    public boolean IsSampleRateCapabilityAvailable(int sampleRateValue) {
        int sampleRate;
        if (this.mLeAudioDeviceCaps.size() == 0 || this.mActiveDevice == null) {
            Log.e(TAG, "IsSampleRateCapabilityAvailable mLeAudioDeviceCaps.size(): " + this.mLeAudioDeviceCaps.size());
            if (this.mActiveDevice == null) {
                Log.e(TAG, "IsSampleRateCapabilityAvailable mActiveDevice is null ");
            }
            return false;
        }
        switch (sampleRateValue) {
            case 44100:
                sampleRate = 64;
                break;
            case 48000:
                sampleRate = 128;
                break;
            case 96000:
                sampleRate = 512;
                break;
            default:
                Log.e(TAG, "<IsSampleRateCapabilityAvailable invalid sample rate: " + sampleRateValue + ">");
                return false;
        }
        for (leAudioDeviceCapability leAudioDeviceCap : this.mLeAudioDeviceCaps) {
            if (leAudioDeviceCap.GetAddress().equals(this.mActiveDevice.getAddress()) && leAudioDeviceCap.IsSampleRateAvailable(sampleRate)) {
                return true;
            }
        }
        return false;
    }

    public void SetSampleRate(int sampleRateValue) {
        int sampleRate;
        BluetoothLeAudioCodecConfig inputCodecConfig;
        if (this.mLeAudio == null) {
            Log.e(TAG, "LE Audio profile not available, unable to switch");
            return;
        }
        if (this.mActiveDevice == null) {
            Log.e(TAG, "no connected device available, unable to switch");
            return;
        }
        if (this.mLeAudioDeviceCaps.size() == 0) {
            Log.e(TAG, "No device caps available, unable to switch");
            return;
        }
        List<BluetoothLeAudioCodecConfig> outputCodecSelectableCapabilities = new ArrayList<>();
        for (leAudioDeviceCapability leAudioDeviceCap : this.mLeAudioDeviceCaps) {
            if (leAudioDeviceCap.GetAddress().equals(this.mActiveDevice.getAddress())) {
                outputCodecSelectableCapabilities = leAudioDeviceCap.mOutputCodecSelectableCapabilities;
            }
        }
        if (outputCodecSelectableCapabilities == null) {
            Log.e(TAG, "No selectable caps available, unable to switch");
            return;
        }
        if (this.mLeAudioCurrentOutputCodecConfig == null && this.mLeAudioCurrentInputCodecConfig == null) {
            Log.e(TAG, "SetSampleRate: mLeAudioCurrentOutputCodecConfig and mLeAudioCurrentInputCodecConfig is null");
            return;
        }
        this.mLeAudioCurrentOutputCodecConfig.getCodecType();
        switch (sampleRateValue) {
            case 8000:
                sampleRate = 1;
                break;
            case 16000:
                sampleRate = 4;
                break;
            case 24000:
                sampleRate = 16;
                break;
            case 32000:
                sampleRate = 32;
                break;
            case 44100:
                sampleRate = 64;
                break;
            case 48000:
                sampleRate = 128;
                break;
            case 96000:
                sampleRate = 512;
                break;
            default:
                Log.e(TAG, "SetSampleRate: <invalid sample rate: " + sampleRateValue + ">");
                return;
        }
        if (this.mLeAudioCurrentOutputCodecConfig.getSampleRate() == sampleRate) {
            return;
        }
        Log.i(TAG, "SetSampleRate: Set sample rate to: " + sampleRateValue);
        BluetoothLeAudioCodecConfig outputCodecConfig = new BluetoothLeAudioCodecConfig.Builder().setCodecType(this.mLeAudioCurrentOutputCodecConfig.getCodecType()).setCodecPriority(this.mLeAudioCurrentOutputCodecConfig.getCodecPriority()).setSampleRate(sampleRate).setBitsPerSample(this.mLeAudioCurrentOutputCodecConfig.getBitsPerSample()).setChannelCount(this.mLeAudioCurrentOutputCodecConfig.getChannelCount()).setFrameDuration(this.mLeAudioCurrentOutputCodecConfig.getFrameDuration()).setOctetsPerFrame(this.mLeAudioCurrentOutputCodecConfig.getOctetsPerFrame()).setMinOctetsPerFrame(this.mLeAudioCurrentOutputCodecConfig.getMinOctetsPerFrame()).setMaxOctetsPerFrame(this.mLeAudioCurrentOutputCodecConfig.getMaxOctetsPerFrame()).build();
        if (this.mLeAudioCurrentInputCodecConfig == null) {
            Log.w(TAG, "SetSampleRate: mLeAudioCurrentInputCodecConfig is null, set inputCodecConfig");
            inputCodecConfig = new BluetoothLeAudioCodecConfig.Builder().setCodecType(3).setCodecPriority(0).setSampleRate(0).setBitsPerSample(0).setChannelCount(0).setFrameDuration(0).setOctetsPerFrame(0).setMinOctetsPerFrame(0).setMaxOctetsPerFrame(0).build();
        } else {
            inputCodecConfig = this.mLeAudioCurrentInputCodecConfig;
        }
        updateLeAudioCodecConfigPreference(inputCodecConfig, outputCodecConfig);
    }

    boolean UsingAudioProfileHighQuality() {
        if (!IsLeAudioCodecSelected()) {
            return false;
        }
        boolean ret = (this.mOutputCs4 & 4096) > 0;
        return ret;
    }

    boolean UsingAudioProfileGamingMode() {
        if (!IsLeAudioCodecSelected()) {
            return false;
        }
        boolean ret = (this.mOutputCs4 & 8192) > 0;
        return ret;
    }

    boolean UsingAudioProfileSpatialAudio() {
        if (!IsLeAudioCodecSelected()) {
            return false;
        }
        boolean ret = (this.mOutputCs4 & 2048) > 0;
        return ret;
    }

    boolean UsingAudioProfileScanControl() {
        if (!IsLeAudioCodecSelected()) {
            return false;
        }
        boolean ret = (this.mOutputCs4 & 32768) > 0;
        return ret;
    }

    boolean IsGameAudioRecordingOn() {
        if (!IsLeAudioCodecSelected()) {
            return false;
        }
        boolean ret = (this.mInputCs4 & 524288) > 0;
        return ret;
    }

    boolean IsGameAudioRecordingOff() {
        if (!IsLeAudioCodecSelected()) {
            return false;
        }
        boolean ret = (this.mInputCs4 & 262144) > 0;
        return ret;
    }

    boolean IsSystemAudioRecordingOn() {
        if (!IsLeAudioCodecSelected()) {
            return false;
        }
        boolean ret = (this.mInputCs4 & 131072) > 0;
        return ret;
    }

    boolean IsSystemAudioRecordingOff() {
        if (!IsLeAudioCodecSelected()) {
            return false;
        }
        boolean ret = (this.mInputCs4 & 65536) > 0;
        return ret;
    }

    boolean UsingHeadTrackerAvailable() {
        if (!IsLeAudioCodecSelected()) {
            return false;
        }
        boolean ret = (this.mOutputCs4 & 2097152) > 0;
        return ret;
    }

    public void SetAudioProfileGamingMode(boolean scanControlState, boolean usedGameAudioRecording, boolean spatialAudioTrack) {
        Log.i(TAG, "SetAudioProfileGamingMode");
        long j = this.mOutputCs4;
        this.mOutputCs4 &= -64513;
        this.mOutputCs4 |= 8192;
        Log.i(TAG, "SetAudioProfileGamingMode AUDIO_PROFILE_GAMING_MODE");
        if (spatialAudioTrack) {
            Log.i(TAG, "SetAudioProfileGamingMode AUDIO_PROFILE_SPATIAL_AUDIO");
            this.mOutputCs4 |= 2048;
        }
        if (scanControlState) {
            Log.i(TAG, "SetAudioProfileGamingMode AUDIO_PROFILE_SCAN_CONTROL");
            this.mOutputCs4 |= 32768;
        }
        if (this.mActiveDevice != null && usedGameAudioRecording && !IsGameAudioRecordingOn()) {
            Log.i(TAG, "SetAudioProfileGamingMode call SetGameAudioRecording(2)");
            SetGameAudioRecording(2);
        }
    }

    public void SetAudioProfileHighQuality(boolean scanControlState, boolean spatialAudioTrack) {
        Log.i(TAG, "SetAudioProfileHighQuality");
        long j = this.mOutputCs4;
        this.mOutputCs4 &= -64513;
        this.mOutputCs4 |= 4096;
        Log.i(TAG, "SetAudioProfileHighQuality AUDIO_PROFILE_HIGH_QUALITY");
        if (scanControlState) {
            Log.i(TAG, "SetAudioProfileHighQuality AUDIO_PROFILE_SCAN_CONTROL");
            this.mOutputCs4 |= 32768;
        }
        if (spatialAudioTrack) {
            Log.i(TAG, "SetAudioProfileHighQuality AUDIO_PROFILE_SPATIAL_AUDIO");
            this.mOutputCs4 |= 2048;
        }
    }

    public void SetGameAudioRecording(int val) {
        Log.i(TAG, "SetGameAudioRecording: " + val);
        this.mInputCs4 &= -786433;
        switch (val) {
            case 0:
                this.mInputCs4 &= -786433;
                break;
            case 1:
                this.mInputCs4 |= 262144;
                break;
            case 2:
                this.mInputCs4 |= 524288;
                break;
            default:
                Log.e(TAG, "SetGameAudioRecording invalid val: " + val);
                break;
        }
    }

    public void SetSystemAudioRecording(boolean active) {
        Log.i(TAG, "SetSystemAudioRecording: " + active);
        this.mInputCs4 &= -196609;
        long j = this.mInputCs4;
        if (active) {
            this.mInputCs4 = j | 131072;
        } else {
            this.mInputCs4 = j | 65536;
        }
    }

    public void SetHeadTrackerAvailable(boolean available) {
        Log.i(TAG, "SetHeadTrackerAvailable: " + available);
        this.mOutputCs4 &= -3145729;
        if (available) {
            Log.i(TAG, "SetHeadTrackerAvailable HEAD_TRACKER_AVAILABLE_ON");
            this.mOutputCs4 |= 2097152;
        } else {
            Log.i(TAG, "SetHeadTrackerAvailable HEAD_TRACKER_AVAILABLE_OFF");
            this.mOutputCs4 |= 1048576;
        }
    }

    public void RefreshAudioProfile() {
        if ((this.mOutputCs4 & 4096 & (-1)) == 0 && (this.mOutputCs4 & 8192 & (-1)) == 0) {
            Log.i(TAG, "RefreshAudioProfile: no profile has been set, mOutputCs4: " + this.mOutputCs4);
        }
    }

    public boolean IsAptXAdaptiveLeNotSelected() {
        return (this.mCodecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_NONE || this.mCodecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_ADAPTIVE_LE) ? false : true;
    }

    public boolean IsAptXAdaptiveLeSelected() {
        return this.mCodecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_ADAPTIVE_LE;
    }

    public boolean IsAptXAdaptiveLeAvailable() {
        if (this.mLeAudioDeviceCaps.size() == 0 || this.mActiveDevice == null) {
            return false;
        }
        for (leAudioDeviceCapability leAudioDeviceCap : this.mLeAudioDeviceCaps) {
            if (leAudioDeviceCap.GetAddress().equals(this.mActiveDevice.getAddress()) && leAudioDeviceCap.IsAvailable(aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_ADAPTIVE_LE)) {
                return true;
            }
        }
        return false;
    }

    public boolean IsLc3Selected() {
        return this.mCodecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_LC3_LE;
    }

    public boolean IsLc3Available() {
        if (this.mLeAudioDeviceCaps.size() == 0 || this.mActiveDevice == null) {
            return false;
        }
        for (leAudioDeviceCapability leAudioDeviceCap : this.mLeAudioDeviceCaps) {
            if (leAudioDeviceCap.GetAddress().equals(this.mActiveDevice.getAddress()) && leAudioDeviceCap.IsAvailable(aptxalsUIDefs.SOURCE_CODEC_TYPE_LC3_LE)) {
                return true;
            }
        }
        return false;
    }

    public boolean IsLeAudioCodecSelected() {
        return this.mCodecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_LC3_LE || this.mCodecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_ADAPTIVE_LE;
    }

    private String getAudioProfile() {
        if (!IsLeAudioCodecSelected()) {
            return "none";
        }
        if ((this.mOutputCs4 & 8192 & (-1)) != 0) {
            return "GAMING_MODE";
        }
        return "HIGH_QUALITY";
    }

    private String getCodecName(int codecType) {
        if (codecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_LC3_LE) {
            return "LC3";
        }
        if (codecType == aptxalsUIDefs.SOURCE_CODEC_TYPE_APTX_ADAPTIVE_LE) {
            return "aptX Adaptive LE";
        }
        if (codecType == CODEC_TYPE_NONE) {
            return "not available";
        }
        return "UNKNOWN CODEC(" + codecType + ")";
    }

    private void updateLeAudioCodecConfigPreference(BluetoothLeAudioCodecConfig inputCodecConfig, BluetoothLeAudioCodecConfig outputCodecConfig) {
        Log.i(TAG, "updateLeAudioCodecConfigPreference");
        this.mLeAudioPreviousInputCodecConfig = this.mLeAudioCurrentInputCodecConfig;
        this.mLeAudioPreviousOutputCodecConfig = this.mLeAudioCurrentOutputCodecConfig;
        this.mLeAudioCurrentInputCodecConfig = inputCodecConfig;
        this.mLeAudioCurrentOutputCodecConfig = outputCodecConfig;
        if (this.mLeAudio == null) {
            Log.e(TAG, "updateLeAudioCodecConfigPreference: mLeAudio is null");
            return;
        }
        if (this.mLeAudioCurrentInputCodecConfig != null && this.mLeAudioCurrentInputCodecConfig.getCodecType() != CODEC_TYPE_NONE) {
            Log.i(TAG, "Input codecType: 0x" + Long.toHexString(this.mLeAudioCurrentInputCodecConfig.getCodecType()));
        } else {
            Log.e(TAG, "mLeAudioCurrentInputCodecConfig is null or codec type is NONE");
        }
        if (this.mLeAudioCurrentOutputCodecConfig != null && this.mLeAudioCurrentOutputCodecConfig.getCodecType() != CODEC_TYPE_NONE) {
            Log.i(TAG, "Output codecType: 0x" + Long.toHexString(this.mLeAudioCurrentOutputCodecConfig.getCodecType()));
        } else {
            Log.e(TAG, "mLeAudioCurrentOutputCodecConfig is null or codec type is NONE");
        }
        if (this.mActiveDevice != null) {
            if (IsLeAudioCodecSelected()) {
                Log.i(TAG, "BT scan control is " + (UsingAudioProfileScanControl() ? "on" : "off"));
            }
            int groupId = this.mLeAudio.getGroupId(this.mActiveDevice);
            this.mLeAudio.setCodecConfigPreference(groupId, this.mLeAudioCurrentInputCodecConfig, this.mLeAudioCurrentOutputCodecConfig);
        }
    }

    private String sanitizeCodecConfigString(String sCodecConfigOrg) {
        String sCodeConfigNew = sCodecConfigOrg.replaceAll("codecName:", "");
        return sCodeConfigNew.replaceAll("mCodecType", "ct").replaceAll("mCodecPriority", "cp").replaceAll("mSampleRate", "sr").replaceAll("mBitsPerSample", "bps").replaceAll("mChannelCount", "cc").replaceAll("mFrameDuration", "fd").replaceAll("mOctetsPerFrame", "opf").replaceAll("mMinOctetsPerFrame", "minopf").replaceAll("mMaxOctetsPerFrame", "maxopf");
    }

    public void dump(PrintWriter pw) {
        pw.println("");
        pw.println("[aptxalsLeAudioCodecConfig]");
        pw.println("LE Audio connected devices (" + this.mLeAudioDeviceCaps.size() + ")");
        if (this.mLeAudioDeviceCaps.size() > 0) {
            for (leAudioDeviceCapability leAudioDeviceCap : this.mLeAudioDeviceCaps) {
                pw.println("Device: " + leAudioDeviceCap.GetAddress());
                pw.println("Input capabilities: ");
                if (leAudioDeviceCap.mInputCodecSelectableCapabilities != null) {
                    for (BluetoothLeAudioCodecConfig codecConfig : leAudioDeviceCap.mInputCodecSelectableCapabilities) {
                        if (codecConfig != null) {
                            pw.println(" " + sanitizeCodecConfigString(codecConfig.toString()));
                        }
                    }
                }
                pw.println("Output capabilities: ");
                if (leAudioDeviceCap.mOutputCodecSelectableCapabilities != null) {
                    for (BluetoothLeAudioCodecConfig codecConfig2 : leAudioDeviceCap.mOutputCodecSelectableCapabilities) {
                        if (codecConfig2 != null) {
                            pw.println(" " + sanitizeCodecConfigString(codecConfig2.toString()));
                        }
                    }
                }
            }
            pw.println("");
            if (IsLeAudioActiveDevice()) {
                pw.println("LE Audio active device: " + this.mActiveDevice);
                pw.println("Codec: " + getCodecName(this.mCodecType));
                pw.println("Audio Profile: " + getAudioProfile());
                pw.println("Sample rate: " + getSampleRate());
                pw.println("Channel count: " + getChannelCount());
                pw.println("BitsPerSample: " + getBitsPerSample());
                pw.println("");
                if (this.mLeAudioPreviousInputCodecConfig != null) {
                    pw.println("Previous input codec config.");
                    pw.println(" " + sanitizeCodecConfigString(this.mLeAudioPreviousInputCodecConfig.toString()));
                }
                if (this.mLeAudioCurrentInputCodecConfig != null) {
                    pw.println("Current input codec config.");
                    pw.println(" " + sanitizeCodecConfigString(this.mLeAudioCurrentInputCodecConfig.toString()));
                }
                if (this.mLeAudioPreviousOutputCodecConfig != null) {
                    pw.println("Previous output codec config.");
                    pw.println(" " + sanitizeCodecConfigString(this.mLeAudioPreviousOutputCodecConfig.toString()));
                }
                if (this.mLeAudioCurrentOutputCodecConfig != null) {
                    pw.println("Current output codec config.");
                    pw.println(" " + sanitizeCodecConfigString(this.mLeAudioCurrentOutputCodecConfig.toString()));
                }
                pw.println("");
                if (IsLeAudioCodecSelected()) {
                    pw.println("Input codec specific settings.");
                    pw.println("codecSpecific4: 0x" + Long.toHexString(this.mInputCs4));
                    if ((this.mInputCs4 & 524288 & (-1)) != 0) {
                        pw.println("GAME_AUDIO_RECORDING_ON");
                    }
                    if ((this.mInputCs4 & 262144 & (-1)) != 0) {
                        pw.println("GAME_AUDIO_RECORDING_OFF");
                    }
                    if ((this.mInputCs4 & 131072 & (-1)) != 0) {
                        pw.println("SYSTEM_AUDIO_RECORDING_ON");
                    }
                    if ((this.mInputCs4 & 65536 & (-1)) != 0) {
                        pw.println("SYSTEM_AUDIO_RECORDING_OFF");
                    }
                    pw.println("");
                    pw.println("Output codec specific settings.");
                    pw.println("codecSpecific4: 0x" + Long.toHexString(this.mOutputCs4));
                    if ((this.mOutputCs4 & 2048 & (-1)) != 0) {
                        pw.println("AUDIO_PROFILE_SPATIAL_AUDIO");
                    }
                    if ((this.mOutputCs4 & 4096 & (-1)) != 0) {
                        pw.println("AUDIO_PROFILE_HIGH_QUALITY");
                    }
                    if ((this.mOutputCs4 & 8192 & (-1)) != 0) {
                        pw.println("AUDIO_PROFILE_GAMING_MODE");
                    }
                    if ((this.mOutputCs4 & 32768 & (-1)) != 0) {
                        pw.println("AUDIO_PROFILE_SCAN_CONTROL");
                    }
                    if ((this.mOutputCs4 & 64512 & (-1)) == 0) {
                        pw.println("AUDIO_PROFILE_HIGH_QUALITY");
                    }
                    if ((this.mOutputCs4 & 524288 & (-1)) != 0) {
                        pw.println("GAME_AUDIO_RECORDING_ON");
                    }
                    if ((this.mOutputCs4 & 262144 & (-1)) != 0) {
                        pw.println("GAME_AUDIO_RECORDING_OFF");
                    }
                    if ((this.mOutputCs4 & 131072 & (-1)) != 0) {
                        pw.println("SYSTEM_AUDIO_RECORDING_ON");
                    }
                    if ((this.mOutputCs4 & 65536 & (-1)) != 0) {
                        pw.println("SYSTEM_AUDIO_RECORDING_OFF");
                    }
                    if ((this.mOutputCs4 & 2097152 & (-1)) != 0) {
                        pw.println("HEAD_TRACKER_AVAILABLE_ON");
                    }
                    if ((this.mOutputCs4 & 1048576 & (-1)) != 0) {
                        pw.println("HEAD_TRACKER_AVAILABLE_OFF");
                        return;
                    }
                    return;
                }
                return;
            }
            pw.println("< LE Audio device not active >");
            return;
        }
        pw.println("LE Audio device not connected");
    }
}
