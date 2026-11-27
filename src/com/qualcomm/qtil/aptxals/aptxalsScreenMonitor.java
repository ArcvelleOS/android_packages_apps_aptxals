package com.qualcomm.qtil.aptxals;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.hardware.display.DisplayManager;
import android.os.Handler;
import android.os.Message;
import android.util.Log;
import android.view.Display;
import java.io.PrintWriter;

/* JADX INFO: loaded from: classes.dex */
public class aptxalsScreenMonitor extends Handler {
    private static final int EVENT_DISABLE = 3;
    private static final int EVENT_ENABLE = 2;
    private static final int EVENT_SCREEN_OFF = 1;
    private static final int EVENT_SCREEN_ON = 0;
    private static final String TAG = "aptxalsScreenMonitor";
    private static boolean mEnabled = false;
    private aptxalsApplication mApp;
    Context mContext;
    private DisplayManager mDisplayManager;
    private BroadcastReceiver mReceiver = null;

    aptxalsScreenMonitor(Context context) {
        this.mContext = null;
        this.mApp = null;
        this.mDisplayManager = null;
        this.mContext = context;
        this.mDisplayManager = (DisplayManager) context.getSystemService("display");
        if (this.mDisplayManager == null) {
            Log.e(TAG, "unabled to get handle to DisplayManager");
        } else {
            this.mApp = (aptxalsApplication) this.mContext;
            Log.d(TAG, "creation complete");
        }
    }

    public void SetEnabled(boolean enabled) {
        if (enabled) {
            Message msg = obtainMessage(EVENT_ENABLE);
            sendMessage(msg);
        } else {
            Message msg2 = obtainMessage(EVENT_DISABLE);
            sendMessage(msg2);
        }
    }

    private void enable() {
        if (mEnabled || this.mDisplayManager == null) {
            return;
        }
        IntentFilter intentFilter = new IntentFilter("android.intent.action.SCREEN_ON");
        intentFilter.addAction("android.intent.action.SCREEN_OFF");
        this.mReceiver = new ScreenMonitorBroadcastReceiver();
        this.mContext.registerReceiver(this.mReceiver, intentFilter);
        boolean screenOn = false;
        Display[] displays = this.mDisplayManager.getDisplays();
        int length = displays.length;
        for (int i = EVENT_SCREEN_ON; i < length; i += EVENT_SCREEN_OFF) {
            Display display = displays[i];
            if (display.getState() == EVENT_ENABLE) {
                screenOn = true;
            }
        }
        this.mApp.UpdateScreenMode(screenOn);
        mEnabled = true;
    }

    private void disable() {
        if (mEnabled) {
            mEnabled = false;
            this.mContext.unregisterReceiver(this.mReceiver);
            removeMessages(EVENT_SCREEN_ON);
            removeMessages(EVENT_SCREEN_OFF);
        }
    }

    @Override // android.os.Handler
    public void handleMessage(Message msg) {
        switch (msg.what) {
            case EVENT_SCREEN_ON /* 0 */:
                Log.d(TAG, "EVENT_SCREEN_ON");
                this.mApp.UpdateScreenMode(true);
                break;
            case EVENT_SCREEN_OFF /* 1 */:
                Log.d(TAG, "EVENT_SCREEN_OFF");
                this.mApp.UpdateScreenMode(false);
                break;
            case EVENT_ENABLE /* 2 */:
                enable();
                break;
            case EVENT_DISABLE /* 3 */:
                disable();
                break;
        }
    }

    public void dump(PrintWriter pw) {
        pw.println("");
        pw.println("[aptxalsScreenMonitor]");
        if (!mEnabled) {
            pw.println("disabled");
        } else {
            pw.println("Screen on: " + this.mApp.IsScreenOn());
        }
        pw.flush();
    }

    private class ScreenMonitorBroadcastReceiver extends BroadcastReceiver {
        private ScreenMonitorBroadcastReceiver() {
        }

        @Override // android.content.BroadcastReceiver
        public void onReceive(Context context, Intent intent) {
            intent.getAction();
            if (intent.getAction().equals("android.intent.action.SCREEN_OFF")) {
                Message msg = aptxalsScreenMonitor.this.obtainMessage(aptxalsScreenMonitor.EVENT_SCREEN_OFF);
                aptxalsScreenMonitor.this.sendMessage(msg);
            } else if (intent.getAction().equals("android.intent.action.SCREEN_ON")) {
                Message msg2 = aptxalsScreenMonitor.this.obtainMessage(aptxalsScreenMonitor.EVENT_SCREEN_ON);
                aptxalsScreenMonitor.this.sendMessage(msg2);
            }
        }
    }
}
