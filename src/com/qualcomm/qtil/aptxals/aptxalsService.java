package com.qualcomm.qtil.aptxals;

import android.app.Service;
import android.content.Context;
import android.content.Intent;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.util.Log;
import java.io.FileDescriptor;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes.dex */
public class aptxalsService extends Service {
    private static final String APTXALS_SERVICE = "com.qualcomm.qtil.aptxals.aptxalsService";
    private static final String TAG = "aptxalsService";
    Messenger mMessenger;

    class IncomingHandler extends Handler {
        private Context applicationContext;

        IncomingHandler(Context context) {
            this.applicationContext = context.getApplicationContext();
        }

        /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
        /* JADX WARN: Code duplicated, block: B:17:0x006f  */
        @Override // android.os.Handler
        public void handleMessage(Message msg) {
            byte b;
            Context context = aptxalsService.this.getApplicationContext();
            aptxalsApplication app = (aptxalsApplication) context;
            Intent intent = (Intent) msg.obj;
            Log.i(aptxalsService.TAG, "handleMessage: " + intent);
            String action = intent.getAction();
            Log.i(aptxalsService.TAG, "handleMessage action: " + action);
            switch (action.hashCode()) {
                case -1607444252:
                    if (!action.equals(aptxalsUIDefs.ACTION_ACU_APTX_ADAPTIVE_96KHZ_SAMPLE_RATE)) {
                        b = -1;
                    } else {
                        b = 1;
                    }
                    break;
                case 766367776:
                    if (!action.equals(aptxalsUIDefs.ACTION_ACU_AUDIO_PROFILE_OVERRIDE)) {
                        b = -1;
                    } else {
                        b = 2;
                    }
                    break;
                case 1730985840:
                    if (!action.equals(aptxalsUIDefs.ACTION_ACU_APP_AUDIO_PROFILE_PREFERENCE_LIST)) {
                        b = -1;
                    } else {
                        b = 3;
                    }
                    break;
                case 1987501178:
                    if (!action.equals(aptxalsUIDefs.ACTION_ACU_APTX_AND_APTX_HD_PRIORITY)) {
                        b = -1;
                    } else {
                        b = 0;
                    }
                    break;
                default:
                    b = -1;
                    break;
            }
            switch (b) {
                case 0:
                    String aptx_and_aptx_hd_priority = intent.getStringExtra(aptxalsUIDefs.APTX_AND_APTX_HD_PRIORITY);
                    app.SetAptxAndAptxHdPriority(aptx_and_aptx_hd_priority);
                    app.acuPreferencesUpdated();
                    break;
                case 1:
                    String aptx_adaptive_96khz_sample_rate = intent.getStringExtra(aptxalsUIDefs.APTX_ADAPTIVE_96KHZ_SAMPLE_RATE);
                    app.SetAptxAdaptive96KHzSampleRate(aptx_adaptive_96khz_sample_rate);
                    app.acuPreferencesUpdated();
                    break;
                case 2:
                    String audio_profile_override = intent.getStringExtra(aptxalsUIDefs.AUDIO_PROFILE_OVERRIDE);
                    app.SetAudioProfileOverride(audio_profile_override);
                    app.acuPreferencesUpdated();
                    break;
                case 3:
                    String app_audio_profile_preference_list = intent.getStringExtra(aptxalsUIDefs.APP_AUDIO_PROFILE_PREFERENCE_LIST);
                    app.SetAppAudioProfilePreferenceList(app_audio_profile_preference_list);
                    app.acuAppAudioProfilePreferenceListUpdated();
                    break;
                default:
                    Log.e(aptxalsService.TAG, "handleMessage unknown action: " + action);
                    super.handleMessage(msg);
                    break;
            }
        }
    }

    @Override // android.app.Service
    protected void dump(FileDescriptor fd, PrintWriter writer, String[] args) {
        aptxalsApplication app = (aptxalsApplication) getApplicationContext();
        app.dump(writer, args);
        writer.flush();
        writer.close();
        Log.i(TAG, "dump complete");
    }

    @Override // android.app.Service
    public IBinder onBind(Intent intent) {
        Log.i(TAG, "onBind: " + intent);
        if (APTXALS_SERVICE.equals(intent.getAction())) {
            this.mMessenger = new Messenger(new IncomingHandler(this));
            return this.mMessenger.getBinder();
        }
        return null;
    }
}
