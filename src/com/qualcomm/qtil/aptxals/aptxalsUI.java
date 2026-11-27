package com.qualcomm.qtil.aptxals;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Handler;
import android.os.IBinder;
import android.os.Message;
import android.os.Messenger;
import android.os.RemoteException;
import android.text.TextUtils;
import android.util.Log;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes.dex */
public class aptxalsUI extends Handler {
    private static final int EVENT_NOTIFY_ALS_PREFERENCES_UPDATED = 3;
    private static final int RETRY_NOTIFICATION_ATTEMPTS = 5;
    private static final int RETRY_NOTIFICATION_DELAY_MS = 500;
    private static final String TAG = "aptxalsUI";
    boolean mACUAvailable;
    private aptxalsApplication mApp;
    Messenger mACUService = null;
    boolean mACUBound = false;
    private String mACUAppPackageName = "com.qualcomm.qtil.aptxacu";
    private String mACUAppServiceClass = "aptxacuService";
    private ServiceConnection mACUConnection = new ServiceConnection() { // from class: com.qualcomm.qtil.aptxals.aptxalsUI.1
        @Override // android.content.ServiceConnection
        public void onServiceConnected(ComponentName className, IBinder service) {
            Log.i(aptxalsUI.TAG, "onServiceConnected: " + className);
            aptxalsUI.this.mACUService = new Messenger(service);
            aptxalsUI.this.mACUBound = true;
        }

        @Override // android.content.ServiceConnection
        public void onServiceDisconnected(ComponentName className) {
            Log.i(aptxalsUI.TAG, "onServiceDisconnected: " + className);
            aptxalsUI.this.mACUService = null;
            aptxalsUI.this.mACUBound = false;
        }
    };

    private void bind() {
        try {
            if (!this.mACUBound) {
                Log.i(TAG, "bind to " + this.mACUAppPackageName + "." + this.mACUAppServiceClass);
                Intent intentACU = new Intent();
                intentACU.setAction(this.mACUAppPackageName + "." + this.mACUAppServiceClass);
                intentACU.setComponent(new ComponentName(this.mACUAppPackageName, this.mACUAppPackageName + "." + this.mACUAppServiceClass));
                this.mApp.bindService(intentACU, this.mACUConnection, 1);
            }
        } catch (SecurityException e) {
            Log.e(TAG, "can't bind to mACUAppServiceClass: " + this.mACUAppServiceClass);
        }
    }

    aptxalsUI(Context context) {
        this.mApp = null;
        this.mACUAvailable = false;
        this.mApp = (aptxalsApplication) context;
        if (TextUtils.isEmpty(this.mACUAppPackageName) || TextUtils.isEmpty(this.mACUAppServiceClass)) {
            Log.i(TAG, "Using built-in ACU");
            this.mACUAvailable = false;
        } else {
            this.mACUAvailable = true;
            Log.i(TAG, "mACUAppPackageName: " + this.mACUAppPackageName);
            Log.i(TAG, "mACUAppServiceClass: " + this.mACUAppServiceClass);
        }
    }

    public boolean IsACUAvailable() {
        return this.mACUAvailable;
    }

    public void AddPreferences(Intent intent, String aptx_and_aptx_hd_priority, String aptx_adaptive_96khz_sample_rate, String audio_profile_override) {
        intent.putExtra(aptxalsUIDefs.APTX_AND_APTX_HD_PRIORITY, aptx_and_aptx_hd_priority);
        intent.putExtra(aptxalsUIDefs.APTX_ADAPTIVE_96KHZ_SAMPLE_RATE, aptx_adaptive_96khz_sample_rate);
        intent.putExtra(aptxalsUIDefs.AUDIO_PROFILE_OVERRIDE, audio_profile_override);
    }

    public void NotifyAlsPreferencesUpdated(Intent intent) {
        if (!this.mACUBound) {
            Message msg_delayed = obtainMessage(EVENT_NOTIFY_ALS_PREFERENCES_UPDATED);
            msg_delayed.obj = intent;
            sendMessageDelayed(msg_delayed, 500L);
            return;
        }
        Message msg = obtainMessage(1);
        intent.setAction(aptxalsUIDefs.ACTION_ALS_PREFERENCES_UPDATED);
        msg.obj = intent;
        try {
            this.mACUService.send(msg);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    @Override // android.os.Handler
    public void handleMessage(Message msg) {
        switch (msg.what) {
            case EVENT_NOTIFY_ALS_PREFERENCES_UPDATED /* 3 */:
                Intent intent = (Intent) msg.obj;
                if (this.mACUBound) {
                    NotifyAlsPreferencesUpdated(intent);
                } else {
                    int attempt = msg.arg1;
                    if (attempt > RETRY_NOTIFICATION_ATTEMPTS) {
                        Log.e(TAG, "Failed to bind to " + this.mACUAppPackageName + "." + this.mACUAppServiceClass + " after " + RETRY_NOTIFICATION_ATTEMPTS + " attempts");
                    } else {
                        bind();
                        removeMessages(EVENT_NOTIFY_ALS_PREFERENCES_UPDATED);
                        Message msg_delayed = obtainMessage(EVENT_NOTIFY_ALS_PREFERENCES_UPDATED);
                        msg_delayed.obj = intent;
                        msg_delayed.arg1 = attempt + 1;
                        sendMessageDelayed(msg_delayed, 500L);
                    }
                }
                break;
            default:
                Log.w(TAG, "Received unexpected msg:" + msg.what);
                break;
        }
    }

    public String GetACUPackageName() {
        return this.mACUAppPackageName;
    }

    public void dump(PrintWriter pw) {
        pw.println("");
        pw.println("[aptxalsUI]");
        if (this.mACUAvailable) {
            pw.println("mACUAppPackageName: " + this.mACUAppPackageName);
            pw.println("mACUAppServiceClass: " + this.mACUAppServiceClass);
            pw.println("mACUBound: " + this.mACUBound);
        } else {
            pw.println("mACUAppPackageName unavailable");
        }
        pw.flush();
    }
}
