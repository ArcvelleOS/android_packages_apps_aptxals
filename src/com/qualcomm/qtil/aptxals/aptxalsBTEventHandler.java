package com.qualcomm.qtil.aptxals;

import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothLeAudioCodecStatus;
import android.bluetooth.BluetoothProfile;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Handler;
import android.os.Message;
import android.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class aptxalsBTEventHandler extends Handler {
    private static final boolean DBG = false;
    private static final int EVENT_A2DP_ACTIVE_DEVICE_CHANGED = 16;
    private static final int EVENT_A2DP_CODEC_CONFIG_CHANGED = 6;
    private static final int EVENT_A2DP_CONNECTION_STATE_CHANGED = 2;
    private static final int EVENT_A2DP_PLAYING_STATE_CHANGED = 5;
    private static final int EVENT_BT_ADAPTER_SCAN_MODE_CHANGED = 17;
    private static final int EVENT_BT_ADAPTER_STATE_CHANGED = 1;
    private static final int EVENT_BT_DEVICE_ACL_DISCONNECT = 18;
    private static final int EVENT_CONNECT_TO_A2DP_PROFILE = 13;
    private static final int EVENT_CONNECT_TO_LE_AUDIO_PROFILE = 27;
    private static final int EVENT_GAME_AUDIO_RECORDING = 11;
    private static final int EVENT_HEAD_TRACKER_AVAILABLE_CHANGED = 29;
    private static final int EVENT_LE_AUDIO_ACTIVE_DEVICE_CHANGED = 24;
    public static final int EVENT_LE_AUDIO_CODEC_CONFIG_CHANGED = 26;
    private static final int EVENT_LE_AUDIO_CONNECTION_STATE_CHANGED = 25;
    private static final int EVENT_REFRESH_AUDIO_PROFILE = 9;
    private static final int EVENT_REFRESH_EXISTING_A2DP_CONNECTION = 14;
    private static final int EVENT_REFRESH_EXISTING_LE_AUDIO_CONNECTION = 28;
    private static final int EVENT_SETTING_PREFERENCE_USE_96KHZ_CHANGED = 20;
    private static final int EVENT_SET_AUDIO_PROFILE_GAMING_MODE = 7;
    private static final int EVENT_SET_AUDIO_PROFILE_HIGH_QUALITY = 8;
    private static final int EVENT_SET_SAMPLERATE = 19;
    private static final int EVENT_SWITCH_CODEC = 3;
    private static final int EVENT_SYSTEM_AUDIO_RECORDING = 10;
    private static final int REFRESH_AUDIO_PROFILE_DELAY_MS = 100;
    private static final int REFRESH_EXISTING_CONNECTION_ATTEMPTS = 10;
    private static final int REFRESH_EXISTING_CONNECTION_DELAY_MS = 500;
    private static final String TAG = "aptxalsBTEventHandler";
    private static aptxalsBTControl mController;
    private aptxalsApplication mApp;
    private Context mContext;
    private aptxalsBTReceiver mReceiver;
    private int REFRESH_AUDIO_PROFILE_COUNT = EVENT_BT_ADAPTER_STATE_CHANGED;
    private int REFRESH_AUDIO_PROFILE_HIGH_QUALITY_COUNT = 0;
    private int REFRESH_AUDIO_PROFILE_GAMING_MODE_COUNT = EVENT_SWITCH_CODEC;

    aptxalsBTEventHandler(Context context, aptxalsBTControl controller) {
        this.mContext = null;
        this.mApp = null;
        this.mReceiver = null;
        this.mContext = context;
        this.mApp = (aptxalsApplication) this.mContext;
        mController = controller;
        IntentFilter intentFilter = new IntentFilter("android.bluetooth.adapter.action.SCAN_MODE_CHANGED");
        intentFilter.addAction("android.bluetooth.adapter.action.STATE_CHANGED");
        intentFilter.addAction("android.bluetooth.device.action.ACL_DISCONNECTED");
        intentFilter.addAction("android.bluetooth.a2dp.profile.action.ACTIVE_DEVICE_CHANGED");
        intentFilter.addAction("android.bluetooth.a2dp.profile.action.CONNECTION_STATE_CHANGED");
        intentFilter.addAction("android.bluetooth.a2dp.profile.action.CODEC_CONFIG_CHANGED");
        intentFilter.addAction("android.bluetooth.a2dp.profile.action.PLAYING_STATE_CHANGED");
        intentFilter.addAction("android.bluetooth.action.LE_AUDIO_ACTIVE_DEVICE_CHANGED");
        intentFilter.addAction("android.bluetooth.action.LE_AUDIO_CONNECTION_STATE_CHANGED");
        this.mReceiver = new aptxalsBTReceiver();
        if (this.mReceiver == null) {
            throw new RuntimeException("failed to create receiver object");
        }
        this.mContext.registerReceiver(this.mReceiver, intentFilter);
    }

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    /* JADX WARN: Code duplicated, block: B:41:0x016f  */
    /* JADX WARN: Code duplicated, block: B:42:0x0171  */
    /* JADX WARN: Code duplicated, block: B:67:0x0222  */
    @Override // android.os.Handler
    public void handleMessage(Message msg) {
        Intent intent;
        boolean use96K;
        Intent intent2;
        switch (msg.what) {
            case EVENT_BT_ADAPTER_STATE_CHANGED /* 1 */:
                int state = msg.arg1;
                if (state == EVENT_CONNECT_TO_A2DP_PROFILE) {
                    mController.AdapterOffCb();
                    cancelOutstandingAudioProfileRefreshes();
                    break;
                } else if (state == 12) {
                }
                break;
            case EVENT_A2DP_CONNECTION_STATE_CHANGED /* 2 */:
                int state2 = msg.arg1;
                Log.i(TAG, "EVENT_A2DP_CONNECTION_STATE_CHANGED: state: " + state2);
                if (state2 == EVENT_BT_ADAPTER_STATE_CHANGED) {
                    if (!mController.IsA2dpProfileAvailable()) {
                        Log.i(TAG, "EVENT_A2DP_CONNECTION_STATE_CHANGED: calling InitA2dpProfileCb");
                        mController.InitA2dpProfileCb();
                    }
                    break;
                } else if (state2 == 0) {
                    cancelOutstandingAudioProfileRefreshes();
                    mController.DisconnectCb();
                    break;
                } else if (state2 == EVENT_A2DP_CONNECTION_STATE_CHANGED && (intent = (Intent) msg.obj) != null) {
                    BluetoothDevice device = (BluetoothDevice) intent.getParcelableExtra("android.bluetooth.device.extra.DEVICE");
                    if (device == null) {
                        Log.e(TAG, "EVENT_A2DP_CONNECTION_STATE_CHANGED: but no device");
                    } else {
                        if (!mController.IsA2dpProfileAvailable()) {
                            Log.i(TAG, "EVENT_A2DP_CONNECTION_STATE_CHANGED: calling InitA2dpProfileCb");
                            mController.InitA2dpProfileCb();
                        }
                        Log.i(TAG, "EVENT_A2DP_CONNECTION_STATE_CHANGED: calling A2dpConnectionStateChangeCb");
                        mController.A2dpConnectionStateChangeCb(device);
                    }
                    break;
                }
                break;
            case EVENT_SWITCH_CODEC /* 3 */:
                int codec = msg.arg1;
                mController.SwitchCodecCb(codec);
                break;
            case EVENT_A2DP_PLAYING_STATE_CHANGED /* 5 */:
                if (msg.arg1 == 10 && this.mApp.IsOffloadEnabled() && mController.IsA2dpProfileAvailable()) {
                    if (this.mApp.IsRefreshAudioProfileCountEnabled()) {
                        this.REFRESH_AUDIO_PROFILE_COUNT = this.mApp.GetRefreshProfileCount();
                    }
                    if (this.REFRESH_AUDIO_PROFILE_COUNT > 0) {
                        refreshAudioProfile(this.REFRESH_AUDIO_PROFILE_COUNT - EVENT_BT_ADAPTER_STATE_CHANGED);
                    }
                    break;
                }
                break;
            case EVENT_A2DP_CODEC_CONFIG_CHANGED /* 6 */:
                BluetoothDevice device2 = (BluetoothDevice) ((Intent) msg.obj).getParcelableExtra("android.bluetooth.device.extra.DEVICE");
                Log.i(TAG, "EVENT_A2DP_CODEC_CONFIG_CHANGED: device: " + device2);
                mController.A2dpCodecConfigChangedCb(device2);
                break;
            case EVENT_SET_AUDIO_PROFILE_GAMING_MODE /* 7 */:
                cancelOutstandingAudioProfileRefreshes();
                if (this.mApp.IsOffloadEnabled()) {
                    if (this.mApp.IsRefreshAudioProfileCountEnabled()) {
                        this.REFRESH_AUDIO_PROFILE_GAMING_MODE_COUNT = this.mApp.GetRefreshAudioProfileGamingModeCount();
                    }
                    if (this.REFRESH_AUDIO_PROFILE_GAMING_MODE_COUNT > 0) {
                        refreshAudioProfile(this.REFRESH_AUDIO_PROFILE_GAMING_MODE_COUNT - EVENT_BT_ADAPTER_STATE_CHANGED);
                    }
                }
                boolean scanControl = msg.arg1 == EVENT_BT_ADAPTER_STATE_CHANGED;
                boolean usedGameAudioRecording = msg.arg2 == EVENT_BT_ADAPTER_STATE_CHANGED;
                boolean spatialAudioTrack = ((Integer) msg.obj).intValue() == EVENT_BT_ADAPTER_STATE_CHANGED;
                mController.SetAudioProfileGamingModeCb(scanControl, usedGameAudioRecording, spatialAudioTrack);
                break;
            case EVENT_SET_AUDIO_PROFILE_HIGH_QUALITY /* 8 */:
                cancelOutstandingAudioProfileRefreshes();
                if (this.mApp.IsOffloadEnabled()) {
                    if (this.mApp.IsRefreshAudioProfileCountEnabled()) {
                        this.REFRESH_AUDIO_PROFILE_HIGH_QUALITY_COUNT = this.mApp.GetRefreshAudioProfileHighQualityCount();
                    }
                    if (this.REFRESH_AUDIO_PROFILE_HIGH_QUALITY_COUNT > 0) {
                        refreshAudioProfile(this.REFRESH_AUDIO_PROFILE_HIGH_QUALITY_COUNT - EVENT_BT_ADAPTER_STATE_CHANGED);
                    }
                }
                boolean scanControl2 = msg.arg1 == EVENT_BT_ADAPTER_STATE_CHANGED;
                boolean audioFormat16bit = msg.arg2 == EVENT_BT_ADAPTER_STATE_CHANGED;
                boolean spatialAudioTrack2 = ((Integer) msg.obj).intValue() == EVENT_BT_ADAPTER_STATE_CHANGED;
                mController.SetAudioProfileHighQualityCb(scanControl2, audioFormat16bit, spatialAudioTrack2);
                break;
            case EVENT_REFRESH_AUDIO_PROFILE /* 9 */:
                mController.RefreshAudioProfileCb(msg.arg1);
                if (msg.arg1 > 0) {
                    refreshAudioProfile(msg.arg1 - EVENT_BT_ADAPTER_STATE_CHANGED);
                }
                break;
            case 10:
                int val = msg.arg1;
                boolean val2 = val == EVENT_BT_ADAPTER_STATE_CHANGED;
                mController.SetSystemAudioRecordingCb(val2);
                break;
            case EVENT_GAME_AUDIO_RECORDING /* 11 */:
                int val3 = msg.arg1;
                mController.SetGameAudioRecordingCb(val3);
                break;
            case EVENT_CONNECT_TO_A2DP_PROFILE /* 13 */:
                Log.i(TAG, "EVENT_CONNECT_TO_A2DP_PROFILE");
                if (!mController.IsA2dpProfileAvailable()) {
                    Log.e(TAG, "IsA2dpProfileAvailable is false");
                    mController.InitA2dpProfileCb();
                    Message msg_delayed = obtainMessage(EVENT_REFRESH_EXISTING_A2DP_CONNECTION);
                    msg_delayed.arg1 = 10;
                    sendMessageDelayed(msg_delayed, 500L);
                }
                break;
            case EVENT_REFRESH_EXISTING_A2DP_CONNECTION /* 14 */:
                Log.i(TAG, "EVENT_REFRESH_EXISTING_A2DP_CONNECTION");
                if (!mController.IsA2dpProfileAvailable()) {
                    int attempt = msg.arg1;
                    if (attempt == 0) {
                        Log.e(TAG, "unable to connect to A2DP profile after 10 atempts. aptxals will not be able to detect use of a2dp");
                    } else {
                        Message msg_delayed2 = obtainMessage(EVENT_REFRESH_EXISTING_A2DP_CONNECTION);
                        msg_delayed2.arg1 = attempt - 1;
                        Log.e(TAG, "Attempt " + (10 - msg_delayed2.arg1) + " to connect to A2DP profile");
                        sendMessageDelayed(msg_delayed2, 500L);
                    }
                } else {
                    mController.ConnectToExistingA2dpDevicesCb();
                    Log.i(TAG, "EVENT_CONNECT_TO_LE_AUDIO_PROFILE");
                    if (!mController.IsLeAudioProfileAvailable()) {
                        Log.e(TAG, "IsLeAudioProfileAvailable is false");
                        mController.InitLeAudioProfileCb();
                        Message msg_delayed3 = obtainMessage(EVENT_REFRESH_EXISTING_LE_AUDIO_CONNECTION);
                        msg_delayed3.arg1 = 10;
                        sendMessageDelayed(msg_delayed3, 500L);
                    }
                }
                break;
            case EVENT_A2DP_ACTIVE_DEVICE_CHANGED /* 16 */:
                BluetoothDevice device3 = (BluetoothDevice) ((Intent) msg.obj).getParcelableExtra("android.bluetooth.device.extra.DEVICE");
                Log.i(TAG, "EVENT_A2DP_ACTIVE_DEVICE_CHANGED: device: " + device3);
                mController.A2dpActiveDeviceChangedCb(device3);
                break;
            case EVENT_BT_ADAPTER_SCAN_MODE_CHANGED /* 17 */:
                if (mController != null && mController.IsA2dpProfileAvailable()) {
                    mController.ScanModeUpdatedCb();
                    break;
                }
                break;
            case EVENT_BT_DEVICE_ACL_DISCONNECT /* 18 */:
                if (mController != null && mController.IsA2dpProfileAvailable()) {
                    mController.DisconnectCb();
                    break;
                }
                break;
            case EVENT_SET_SAMPLERATE /* 19 */:
                int rate = msg.arg1;
                mController.SetSampleRateCb(rate);
                break;
            case EVENT_SETTING_PREFERENCE_USE_96KHZ_CHANGED /* 20 */:
                use96K = msg.arg1 == EVENT_BT_ADAPTER_STATE_CHANGED;
                mController.SetAptxAdaptive96KHzSampleRateCb(use96K);
                break;
            case EVENT_LE_AUDIO_ACTIVE_DEVICE_CHANGED /* 24 */:
                BluetoothDevice device4 = (BluetoothDevice) ((Intent) msg.obj).getParcelableExtra("android.bluetooth.device.extra.DEVICE");
                Log.i(TAG, "EVENT_LE_AUDIO_ACTIVE_DEVICE_CHANGED: device: " + device4);
                mController.LeAudioActiveDeviceChangedCb(device4);
                break;
            case EVENT_LE_AUDIO_CONNECTION_STATE_CHANGED /* 25 */:
                int state3 = msg.arg1;
                Log.i(TAG, "EVENT_LE_AUDIO_CONNECTION_STATE_CHANGED:  state: " + BluetoothProfile.getConnectionStateName(state3));
                if (state3 == EVENT_BT_ADAPTER_STATE_CHANGED) {
                    if (!mController.IsLeAudioProfileAvailable()) {
                        Log.i(TAG, "EVENT_LE_AUDIO_CONNECTION_STATE_CHANGED: call InitLeAudioProfileCb");
                        mController.InitLeAudioProfileCb();
                    }
                    break;
                } else if (state3 == 0) {
                    cancelOutstandingAudioProfileRefreshes();
                    mController.DisconnectCb();
                    break;
                } else if (state3 == EVENT_A2DP_CONNECTION_STATE_CHANGED && (intent2 = (Intent) msg.obj) != null) {
                    BluetoothDevice device5 = (BluetoothDevice) intent2.getParcelableExtra("android.bluetooth.device.extra.DEVICE");
                    if (device5 == null) {
                        Log.e(TAG, "EVENT_LE_AUDIO_CONNECTION_STATE_CHANGED: no device");
                    } else {
                        if (!mController.IsLeAudioProfileAvailable()) {
                            Log.i(TAG, "EVENT_LE_AUDIO_CONNECTION_STATE_CHANGED: call InitLeAudioProfileCb");
                            mController.InitLeAudioProfileCb();
                        }
                        Log.i(TAG, "EVENT_LE_AUDIO_CONNECTION_STATE_CHANGED: call LeAudioConnectionStateChangeCb");
                        mController.LeAudioConnectionStateChangeCb(device5);
                    }
                    break;
                }
                break;
            case EVENT_LE_AUDIO_CODEC_CONFIG_CHANGED /* 26 */:
                int groupId = msg.arg1;
                BluetoothLeAudioCodecStatus status = (BluetoothLeAudioCodecStatus) msg.obj;
                Log.i(TAG, "EVENT_LE_AUDIO_CODEC_CONFIG_CHANGED: group added " + groupId);
                Log.i(TAG, "EVENT_LE_AUDIO_CODEC_CONFIG_CHANGED: status.getInputCodecConfig(): " + status.getInputCodecConfig());
                Log.i(TAG, "EVENT_LE_AUDIO_CODEC_CONFIG_CHANGED: status.getOutputCodecConfig(): " + status.getOutputCodecConfig());
                mController.LeAudioCodecConfigChangedCb(groupId, status);
                break;
            case EVENT_CONNECT_TO_LE_AUDIO_PROFILE /* 27 */:
                Log.i(TAG, "EVENT_CONNECT_TO_LE_AUDIO_PROFILE");
                if (!mController.IsLeAudioProfileAvailable()) {
                    Log.e(TAG, "IsLeAudioProfileAvailable is false");
                    mController.InitLeAudioProfileCb();
                    Message msg_delayed4 = obtainMessage(EVENT_REFRESH_EXISTING_LE_AUDIO_CONNECTION);
                    msg_delayed4.arg1 = 10;
                    sendMessageDelayed(msg_delayed4, 500L);
                }
                break;
            case EVENT_REFRESH_EXISTING_LE_AUDIO_CONNECTION /* 28 */:
                Log.i(TAG, "EVENT_REFRESH_EXISTING_LE_AUDIO_CONNECTION");
                if (!mController.IsLeAudioProfileAvailable()) {
                    int attempt2 = msg.arg1;
                    if (attempt2 == 0) {
                        Log.e(TAG, "unable to connect to LE Audio profile after 10 atempts. aptxals will not be able to detect use of LE Audio");
                    } else {
                        Message msg_delayed5 = obtainMessage(EVENT_REFRESH_EXISTING_LE_AUDIO_CONNECTION);
                        msg_delayed5.arg1 = attempt2 - 1;
                        Log.e(TAG, "Attempt " + (10 - msg_delayed5.arg1) + " to connect to LE Audio profile");
                        sendMessageDelayed(msg_delayed5, 500L);
                    }
                } else {
                    mController.ConnectToExistingLeAudioDevicesCb();
                    use96K = msg.arg1 == EVENT_BT_ADAPTER_STATE_CHANGED;
                    mController.SetAptxAdaptive96KHzSampleRateCb(use96K);
                }
                break;
            case EVENT_HEAD_TRACKER_AVAILABLE_CHANGED /* 29 */:
                boolean available = msg.arg1 == EVENT_BT_ADAPTER_STATE_CHANGED;
                mController.SetHeadTrackerAvailableCb(available);
                mController.ScanModeUpdatedCb();
                break;
        }
    }

    public void SetAudioProfileHighQuality(boolean z, boolean z2, boolean z3) {
        Message messageObtainMessage = obtainMessage(EVENT_SET_AUDIO_PROFILE_HIGH_QUALITY);
        messageObtainMessage.arg1 = z ? 1 : 0;
        messageObtainMessage.arg2 = z2 ? 1 : 0;
        int i = z3 ? EVENT_BT_ADAPTER_STATE_CHANGED : 0;
        messageObtainMessage.obj = Integer.valueOf(i);
        sendMessage(messageObtainMessage);
    }

    public void SetAudioProfileGamingMode(boolean z, boolean z2, boolean z3) {
        Message messageObtainMessage = obtainMessage(EVENT_SET_AUDIO_PROFILE_GAMING_MODE);
        messageObtainMessage.arg1 = z ? 1 : 0;
        messageObtainMessage.arg2 = z2 ? 1 : 0;
        int i = z3 ? EVENT_BT_ADAPTER_STATE_CHANGED : 0;
        messageObtainMessage.obj = Integer.valueOf(i);
        sendMessage(messageObtainMessage);
    }

    public void SwitchCodec(int codec) {
        Message msg = obtainMessage(EVENT_SWITCH_CODEC);
        msg.arg1 = codec;
        sendMessage(msg);
    }

    public void SetSampleRate(int rate) {
        Message msg = obtainMessage(EVENT_SET_SAMPLERATE);
        msg.arg1 = rate;
        sendMessage(msg);
    }

    public void ConnectToA2dpProfile() {
        Message msg = obtainMessage(EVENT_CONNECT_TO_A2DP_PROFILE);
        sendMessage(msg);
    }

    public void ConnectToLeAudioProfile() {
        Message msg = obtainMessage(EVENT_CONNECT_TO_LE_AUDIO_PROFILE);
        sendMessage(msg);
    }

    public void SetAptxAdaptive96KHzSampleRate(boolean use96K) {
        Message msg = obtainMessage(EVENT_SETTING_PREFERENCE_USE_96KHZ_CHANGED);
        int i = use96K ? EVENT_BT_ADAPTER_STATE_CHANGED : 0;
        msg.arg1 = i;
        sendMessage(msg);
    }

    public void SetSystemAudioRecording(boolean z) {
        Message messageObtainMessage = obtainMessage(10);
        messageObtainMessage.arg1 = z ? 1 : 0;
        sendMessage(messageObtainMessage);
    }

    public void SetGameAudioRecording(int val) {
        Message msg = obtainMessage(EVENT_GAME_AUDIO_RECORDING);
        msg.arg1 = val;
        sendMessage(msg);
    }

    public void SetHeadTrackerAvailable(boolean z) {
        Message messageObtainMessage = obtainMessage(EVENT_HEAD_TRACKER_AVAILABLE_CHANGED);
        messageObtainMessage.arg1 = z ? 1 : 0;
        sendMessage(messageObtainMessage);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public String playStateToString(int state) {
        switch (state) {
            case 10:
                return "STATE_PLAYING";
            case EVENT_GAME_AUDIO_RECORDING /* 11 */:
                return "STATE_NOT_PLAYING";
            default:
                return "invalid state";
        }
    }

    class aptxalsBTReceiver extends BroadcastReceiver {
        aptxalsBTReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            byte b;
            String action = intent.getAction();
            Log.i(aptxalsBTEventHandler.TAG, "action: " + action);
            switch (action.hashCode()) {
                case -1765714821:
                    b = !action.equals("android.bluetooth.action.LE_AUDIO_CONNECTION_STATE_CHANGED") ? (byte) -1 : (byte) 8;
                    break;
                case -1752476703:
                    b = !action.equals("android.bluetooth.a2dp.profile.action.CODEC_CONFIG_CHANGED") ? (byte) -1 : (byte) 5;
                    break;
                case -1530327060:
                    b = !action.equals("android.bluetooth.adapter.action.STATE_CHANGED") ? (byte) -1 : (byte) 0;
                    break;
                case -855499628:
                    b = !action.equals("android.bluetooth.a2dp.profile.action.PLAYING_STATE_CHANGED") ? (byte) -1 : (byte) 4;
                    break;
                case -749511570:
                    b = !action.equals("android.bluetooth.action.LE_AUDIO_ACTIVE_DEVICE_CHANGED") ? (byte) -1 : (byte) 7;
                    break;
                case -206700896:
                    b = !action.equals("android.bluetooth.adapter.action.SCAN_MODE_CHANGED") ? (byte) -1 : (byte) 1;
                    break;
                case 487423555:
                    b = !action.equals("android.bluetooth.a2dp.profile.action.ACTIVE_DEVICE_CHANGED") ? (byte) -1 : aptxalsBTEventHandler.EVENT_A2DP_CODEC_CONFIG_CHANGED;
                    break;
                case 1244161670:
                    b = !action.equals("android.bluetooth.a2dp.profile.action.CONNECTION_STATE_CHANGED") ? (byte) -1 : (byte) 3;
                    break;
                case 1821585647:
                    b = !action.equals("android.bluetooth.device.action.ACL_DISCONNECTED") ? (byte) -1 : (byte) 2;
                    break;
                default:
                    b = -1;
                    break;
            }
            switch (b) {
                case 0:
                    int state = intent.getIntExtra("android.bluetooth.adapter.extra.STATE", Integer.MIN_VALUE);
                    Message msg = aptxalsBTEventHandler.this.obtainMessage(aptxalsBTEventHandler.EVENT_BT_ADAPTER_STATE_CHANGED);
                    msg.arg1 = state;
                    aptxalsBTEventHandler.this.sendMessage(msg);
                    break;
                case aptxalsBTEventHandler.EVENT_BT_ADAPTER_STATE_CHANGED /* 1 */:
                    int state2 = intent.getIntExtra("android.bluetooth.adapter.extra.STATE", Integer.MIN_VALUE);
                    Message msg2 = aptxalsBTEventHandler.this.obtainMessage(aptxalsBTEventHandler.EVENT_BT_ADAPTER_SCAN_MODE_CHANGED);
                    msg2.arg1 = state2;
                    aptxalsBTEventHandler.this.sendMessage(msg2);
                    break;
                case aptxalsBTEventHandler.EVENT_A2DP_CONNECTION_STATE_CHANGED /* 2 */:
                    aptxalsBTEventHandler.this.sendMessage(aptxalsBTEventHandler.this.obtainMessage(aptxalsBTEventHandler.EVENT_BT_DEVICE_ACL_DISCONNECT));
                    break;
                case aptxalsBTEventHandler.EVENT_SWITCH_CODEC /* 3 */:
                    int state3 = intent.getIntExtra("android.bluetooth.profile.extra.STATE", -1);
                    Message msg3 = aptxalsBTEventHandler.this.obtainMessage(aptxalsBTEventHandler.EVENT_A2DP_CONNECTION_STATE_CHANGED);
                    msg3.arg1 = state3;
                    msg3.obj = intent;
                    BluetoothDevice device = (BluetoothDevice) intent.getParcelableExtra("android.bluetooth.device.extra.DEVICE");
                    if (device != null) {
                        Log.i(aptxalsBTEventHandler.TAG, "received action: " + action + " for device: " + device.getAddress() + " state: " + BluetoothProfile.getConnectionStateName(state3));
                    }
                    aptxalsBTEventHandler.this.sendMessage(msg3);
                    break;
                case 4:
                    int state4 = intent.getIntExtra("android.bluetooth.profile.extra.STATE", Integer.MIN_VALUE);
                    Message msg4 = aptxalsBTEventHandler.this.obtainMessage(aptxalsBTEventHandler.EVENT_A2DP_PLAYING_STATE_CHANGED);
                    msg4.arg1 = state4;
                    BluetoothDevice device2 = (BluetoothDevice) intent.getParcelableExtra("android.bluetooth.device.extra.DEVICE");
                    if (device2 != null) {
                        Log.i(aptxalsBTEventHandler.TAG, "received action: " + action + " for device: " + device2.getAddress() + " state: " + aptxalsBTEventHandler.this.playStateToString(state4));
                    }
                    aptxalsBTEventHandler.this.sendMessage(msg4);
                    break;
                case aptxalsBTEventHandler.EVENT_A2DP_PLAYING_STATE_CHANGED /* 5 */:
                    int state5 = intent.getIntExtra("android.bluetooth.profile.extra.STATE", Integer.MIN_VALUE);
                    Message msg5 = aptxalsBTEventHandler.this.obtainMessage(aptxalsBTEventHandler.EVENT_A2DP_CODEC_CONFIG_CHANGED);
                    msg5.arg1 = state5;
                    msg5.obj = intent;
                    BluetoothDevice device3 = (BluetoothDevice) intent.getParcelableExtra("android.bluetooth.device.extra.DEVICE");
                    if (device3 != null) {
                        Log.i(aptxalsBTEventHandler.TAG, "received action: " + action + " for device: " + device3.getAddress());
                    }
                    aptxalsBTEventHandler.this.sendMessage(msg5);
                    break;
                case aptxalsBTEventHandler.EVENT_A2DP_CODEC_CONFIG_CHANGED /* 6 */:
                    int state6 = intent.getIntExtra("android.bluetooth.profile.extra.STATE", Integer.MIN_VALUE);
                    Message msg6 = aptxalsBTEventHandler.this.obtainMessage(aptxalsBTEventHandler.EVENT_A2DP_ACTIVE_DEVICE_CHANGED);
                    msg6.arg1 = state6;
                    msg6.obj = intent;
                    BluetoothDevice device4 = (BluetoothDevice) intent.getParcelableExtra("android.bluetooth.device.extra.DEVICE");
                    if (device4 != null) {
                        Log.i(aptxalsBTEventHandler.TAG, "received action: " + action + " for device: " + device4.getAddress());
                    }
                    aptxalsBTEventHandler.this.sendMessage(msg6);
                    break;
                case aptxalsBTEventHandler.EVENT_SET_AUDIO_PROFILE_GAMING_MODE /* 7 */:
                    int state7 = intent.getIntExtra("android.bluetooth.profile.extra.STATE", Integer.MIN_VALUE);
                    Message msg7 = aptxalsBTEventHandler.this.obtainMessage(aptxalsBTEventHandler.EVENT_LE_AUDIO_ACTIVE_DEVICE_CHANGED);
                    msg7.arg1 = state7;
                    msg7.obj = intent;
                    BluetoothDevice device5 = (BluetoothDevice) intent.getParcelableExtra("android.bluetooth.device.extra.DEVICE");
                    if (device5 != null) {
                        Log.i(aptxalsBTEventHandler.TAG, "received action: " + action + " for device: " + device5.getAddress());
                    }
                    aptxalsBTEventHandler.this.sendMessage(msg7);
                    break;
                case aptxalsBTEventHandler.EVENT_SET_AUDIO_PROFILE_HIGH_QUALITY /* 8 */:
                    int state8 = intent.getIntExtra("android.bluetooth.profile.extra.STATE", -1);
                    Message msg8 = aptxalsBTEventHandler.this.obtainMessage(aptxalsBTEventHandler.EVENT_LE_AUDIO_CONNECTION_STATE_CHANGED);
                    msg8.arg1 = state8;
                    msg8.obj = intent;
                    BluetoothDevice device6 = (BluetoothDevice) intent.getParcelableExtra("android.bluetooth.device.extra.DEVICE");
                    if (device6 != null) {
                        Log.i(aptxalsBTEventHandler.TAG, "received action: " + action + " for device: " + device6.getAddress() + " state: " + BluetoothProfile.getConnectionStateName(state8));
                    }
                    aptxalsBTEventHandler.this.sendMessage(msg8);
                    break;
            }
        }
    }

    private void refreshAudioProfile(int count) {
        Message msg_delayed = obtainMessage(EVENT_REFRESH_AUDIO_PROFILE);
        msg_delayed.arg1 = count;
        sendMessageDelayed(msg_delayed, 100L);
    }

    private void cancelOutstandingAudioProfileRefreshes() {
        removeMessages(EVENT_REFRESH_AUDIO_PROFILE);
    }
}
