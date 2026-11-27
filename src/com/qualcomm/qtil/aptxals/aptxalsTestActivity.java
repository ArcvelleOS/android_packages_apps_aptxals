package com.qualcomm.qtil.aptxals;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.os.UserManager;
import android.text.TextUtils;
import android.util.Log;

/* JADX INFO: loaded from: classes.dex */
public class aptxalsTestActivity extends Activity {
    private static final String TAG = "aptxalsTestActivity";
    private aptxalsApplication mApp = null;

    private static boolean isUserUnlocked(Context context) {
        UserManager userManager = (UserManager) context.getSystemService(UserManager.class);
        return userManager.isUserUnlocked();
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        String DEFAULT;
        String OFF = "OFF";
        super.onCreate(savedInstanceState);
        try {
            if (isUserUnlocked(this)) {
                this.mApp = (aptxalsApplication) getApplicationContext();
                String profileVal = getIntent().getExtras().getString("profile");
                if (!TextUtils.isEmpty(profileVal)) {
                    if (profileVal.compareToIgnoreCase("AUTO_ADJUST") == 0) {
                        Log.i(TAG, "setting auto audio profile mode");
                        this.mApp.DisableForcedAudioProfile();
                    } else if (profileVal.compareToIgnoreCase("GAMING_MODE") == 0) {
                        Log.i(TAG, "forcing audio profile GAMING_MODE mode");
                        this.mApp.ForceAudioProfileGamingMode(false);
                    } else if (profileVal.compareToIgnoreCase("HIGH_QUALITY") == 0) {
                        Log.i(TAG, "forcing audio profile HIGH_QUALITY mode");
                        this.mApp.ForceAudioProfileHighQuality();
                    }
                }
                String profileAndGameAudioRecordingVal = getIntent().getExtras().getString("profileAndGameAudioRecording");
                if (!TextUtils.isEmpty(profileAndGameAudioRecordingVal)) {
                    if (profileAndGameAudioRecordingVal.compareToIgnoreCase("GAMING_MODE_AND_GAME_AUDIO_RECORDING_ON") == 0) {
                        Log.i(TAG, "forcing audio profile GAMING_MODE + GAME_AUDIO_RECORDING_ON");
                        this.mApp.ForceAudioProfileGamingMode(true);
                    } else if (profileAndGameAudioRecordingVal.compareToIgnoreCase("GAMING_MODE_AND_GAME_AUDIO_RECORDING_OFF") == 0) {
                        Log.i(TAG, "forcing audio profile GAMING_MODE + GAME_AUDIO_RECORDING_OFF");
                        this.mApp.ForceAudioProfileGamingMode(false);
                    }
                }
                String setAptxAdaptive96KHzSampleRateVal = getIntent().getExtras().getString("SetAptxAdaptive96KHzSampleRate");
                if (TextUtils.isEmpty(setAptxAdaptive96KHzSampleRateVal)) {
                    OFF = "OFF";
                } else {
                    if (setAptxAdaptive96KHzSampleRateVal.compareToIgnoreCase("ON") == 0) {
                        Log.i(TAG, "setting SetAptxAdaptive96KHzSampleRate : " + setAptxAdaptive96KHzSampleRateVal);
                        this.mApp.SetAptxAdaptive96KHzSampleRate("ON");
                    } else if (setAptxAdaptive96KHzSampleRateVal.compareToIgnoreCase("OFF") == 0) {
                        Log.i(TAG, "setting SetAptxAdaptive96KHzSampleRate : " + setAptxAdaptive96KHzSampleRateVal);
                        this.mApp.SetAptxAdaptive96KHzSampleRate("OFF");
                    } else {
                        Log.e(TAG, "invalid SetAptxAdaptive96KHzSampleRate value : " + setAptxAdaptive96KHzSampleRateVal);
                    }
                    this.mApp.alsPreferencesUpdated();
                }
                String setAptxAndAptxHdPriorityVal = getIntent().getExtras().getString("SetAptxAndAptxHdPriority");
                if (!TextUtils.isEmpty(setAptxAndAptxHdPriorityVal)) {
                    if (setAptxAndAptxHdPriorityVal.compareToIgnoreCase("DEFAULT") == 0) {
                        Log.i(TAG, "setting SetAptxAndAptxHdPriority : " + setAptxAndAptxHdPriorityVal);
                        this.mApp.SetAptxAndAptxHdPriority("DEFAULT");
                        DEFAULT = "APTX_HD";
                    } else if (setAptxAndAptxHdPriorityVal.compareToIgnoreCase("APTX") == 0) {
                        Log.i(TAG, "setting SetAptxAndAptxHdPriority : " + setAptxAndAptxHdPriorityVal);
                        this.mApp.SetAptxAndAptxHdPriority("APTX");
                        DEFAULT = "APTX_HD";
                    } else {
                        DEFAULT = "APTX_HD";
                        if (setAptxAndAptxHdPriorityVal.compareToIgnoreCase(DEFAULT) == 0) {
                            Log.i(TAG, "setting SetAptxAndAptxHdPriority : " + setAptxAndAptxHdPriorityVal);
                            this.mApp.SetAptxAndAptxHdPriority(DEFAULT);
                        } else {
                            Log.e(TAG, "invalid SetAptxAndAptxHdPriority value : " + setAptxAndAptxHdPriorityVal);
                        }
                    }
                    this.mApp.alsPreferencesUpdated();
                } else {
                    DEFAULT = "APTX_HD";
                }
                String setAudioProfileOverrideVal = getIntent().getExtras().getString("SetAudioProfileOverride");
                if (!TextUtils.isEmpty(setAudioProfileOverrideVal)) {
                    if (setAudioProfileOverrideVal.compareToIgnoreCase("AUTO_ADJUST") == 0) {
                        Log.i(TAG, "setting SetAudioProfileOverride : " + setAudioProfileOverrideVal);
                        this.mApp.SetAudioProfileOverride("AUTO_ADJUST");
                    } else if (setAudioProfileOverrideVal.compareToIgnoreCase("GAMING_MODE") == 0) {
                        Log.i(TAG, "setting SetAudioProfileOverride : " + setAudioProfileOverrideVal);
                        this.mApp.SetAudioProfileOverride("GAMING_MODE");
                    } else if (setAudioProfileOverrideVal.compareToIgnoreCase("HIGH_QUALITY") == 0) {
                        Log.i(TAG, "setting SetAudioProfileOverride : " + setAudioProfileOverrideVal);
                        this.mApp.SetAudioProfileOverride("HIGH_QUALITY");
                    } else {
                        Log.e(TAG, "invalid SetAudioProfileOverride value : " + setAudioProfileOverrideVal);
                    }
                    this.mApp.alsPreferencesUpdated();
                }
                String epccVal = getIntent().getExtras().getString("SendEventPlaybackConfigChanged");
                if (!TextUtils.isEmpty(epccVal)) {
                    this.mApp.SendEventPlaybackConfigChanged();
                    Log.i(TAG, "SendEventPlaybackConfigChanged: SendEventPlaybackConfigChanged = " + epccVal);
                }
                String erccVal = getIntent().getExtras().getString("SendEventRecordingConfigChanged");
                if (!TextUtils.isEmpty(erccVal)) {
                    this.mApp.SendEventRecordingConfigChanged();
                    Log.i(TAG, "SendEventRecordingConfigChanged: SendEventRecordingConfigChanged = " + erccVal);
                }
                String setSystemAudioRecordingVal = getIntent().getExtras().getString("SetSystemAudioRecording");
                String SYSTEM_AUDIO_RECORDING_OFF = OFF;
                if (!TextUtils.isEmpty(setSystemAudioRecordingVal)) {
                    if (setSystemAudioRecordingVal.compareToIgnoreCase("ON") == 0) {
                        Log.i(TAG, "setting SetSystemAudioRecording : " + setSystemAudioRecordingVal);
                        this.mApp.SetSystemAudioRecording(true);
                    } else if (setSystemAudioRecordingVal.compareToIgnoreCase(SYSTEM_AUDIO_RECORDING_OFF) == 0) {
                        Log.i(TAG, "setting SetSystemAudioRecording : " + setSystemAudioRecordingVal);
                        this.mApp.SetSystemAudioRecording(false);
                    } else {
                        Log.e(TAG, "invalid SetSystemAudioRecording value : " + setSystemAudioRecordingVal);
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Exception: " + e);
        }
        finish();
    }
}
