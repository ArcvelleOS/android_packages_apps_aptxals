package com.qualcomm.qtil.aptxals;

import android.app.ActivityManager;
import android.content.Context;
import android.util.Log;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

/* JADX INFO: loaded from: classes.dex */
public class aptxalsAudioRecordingClientList {
    private static final String TAG = "aptxalsAudioRecordingClientList";
    private static ActivityManager mActivityMgr = null;
    private boolean mBuiltInTestsPassed;
    Context mContext;
    private List<aptxalsAudioRecordingClient> mList = new ArrayList();
    private List<String> mAppIdUsedGameAudioRecordingCache = new ArrayList();

    private class aptxalsAudioRecordingClient {
        String mAppId;
        boolean mAudioDeviceConnected;
        int mPid;
        boolean mHasFocus = false;
        boolean mGameAudioRecording = false;

        public aptxalsAudioRecordingClient(aptxalsAudioRecordingClientList aptxalsaudiorecordingclientlist, int pid, String appId, boolean AudioDeviceConnected) {
            this.mPid = pid;
            this.mAppId = appId;
            this.mAudioDeviceConnected = AudioDeviceConnected;
            Log.i(aptxalsAudioRecordingClientList.TAG, "created new aptxalsAudioRecordingClient, pid:" + pid + " appId: " + appId + " AudioDeviceConnected: " + AudioDeviceConnected);
        }
    }

    public aptxalsAudioRecordingClientList(Context context) {
        this.mContext = null;
        this.mBuiltInTestsPassed = false;
        this.mContext = context;
        mActivityMgr = (ActivityManager) this.mContext.getSystemService("activity");
        if (mActivityMgr == null) {
            Log.e(TAG, "unable to get handle to ActivityManager");
        } else {
            this.mBuiltInTestsPassed = true;
        }
    }

    public void Clear() {
        this.mList.clear();
    }

    public boolean IsEmpty() {
        return this.mList == null || this.mList.size() == 0;
    }

    public int Count() {
        if (this.mList == null) {
            return 0;
        }
        return this.mList.size();
    }

    public boolean SetFocused(int pid, String appId) {
        boolean found = false;
        for (aptxalsAudioRecordingClient client : this.mList) {
            if (client.mPid == pid || client.mAppId.equals(appId)) {
                client.mHasFocus = true;
                found = true;
            } else {
                client.mHasFocus = false;
            }
        }
        return found;
    }

    void Add(int pid, String appId, boolean AudioDeviceConnected) {
        aptxalsAudioRecordingClient client = new aptxalsAudioRecordingClient(this, pid, appId, AudioDeviceConnected);
        this.mList.add(client);
    }

    public boolean IsSystemAudioRecordingAudioDeviceConnected() {
        for (aptxalsAudioRecordingClient client : this.mList) {
            if (!client.mAudioDeviceConnected) {
                return true;
            }
        }
        return false;
    }

    public boolean Contains(int pid) {
        boolean found = false;
        for (aptxalsAudioRecordingClient client : this.mList) {
            if (client.mPid == pid) {
                found = true;
            }
        }
        return found;
    }

    public void Remove(List<Integer> pidList) {
        List<aptxalsAudioRecordingClient> removePidList = new ArrayList<>();
        try {
            for (aptxalsAudioRecordingClient client : this.mList) {
                if (!pidList.contains(Integer.valueOf(client.mPid))) {
                    removePidList.add(client);
                }
            }
            this.mList.removeAll(removePidList);
        } catch (Exception e) {
            Log.e(TAG, "Exception: " + e.toString());
        }
    }

    public static String getAppNameByPID(int pid) {
        if (mActivityMgr == null) {
            return "";
        }
        for (ActivityManager.RunningAppProcessInfo processInfo : mActivityMgr.getRunningAppProcesses()) {
            if (processInfo.pid == pid) {
                return processInfo.processName;
            }
        }
        return "";
    }

    public static String getAppIdByPID(int pid) {
        if (mActivityMgr == null) {
            return "";
        }
        for (ActivityManager.RunningAppProcessInfo processInfo : mActivityMgr.getRunningAppProcesses()) {
            if (processInfo.pid == pid) {
                StringTokenizer st = new StringTokenizer(processInfo.processName, ":");
                if (st.hasMoreTokens()) {
                    String appId = st.nextToken();
                    return appId;
                }
            }
        }
        return "";
    }

    public static int getPidByAppId(String appId) {
        if (mActivityMgr == null) {
            return 0;
        }
        for (ActivityManager.RunningAppProcessInfo processInfo : mActivityMgr.getRunningAppProcesses()) {
            StringTokenizer st = new StringTokenizer(processInfo.processName, ":");
            if (st.hasMoreTokens()) {
                String processPackageName = st.nextToken();
                if (appId.equals(processPackageName)) {
                    return processInfo.pid;
                }
            }
        }
        return 0;
    }

    public void SetUsedGameAudioRecording(String appId) {
        if (!this.mAppIdUsedGameAudioRecordingCache.contains(appId)) {
            this.mAppIdUsedGameAudioRecordingCache.add(appId);
        }
        for (aptxalsAudioRecordingClient client : this.mList) {
            if (client.mAppId.equals(appId)) {
                client.mGameAudioRecording = true;
            }
        }
    }

    public boolean GetUsedGameAudioRecording(String appId) {
        if (this.mAppIdUsedGameAudioRecordingCache.contains(appId)) {
            return true;
        }
        return false;
    }

    public boolean IsForegroundAppAudioRecording(String appId) {
        for (aptxalsAudioRecordingClient client : this.mList) {
            if (client.mAppId.equals(appId) && client.mHasFocus) {
                return true;
            }
        }
        return false;
    }

    public boolean HasBackgroundAppGameAudioRecording() {
        for (aptxalsAudioRecordingClient client : this.mList) {
            if (!client.mHasFocus && client.mGameAudioRecording) {
                return true;
            }
        }
        return false;
    }

    public void dump(PrintWriter pw) {
        pw.println("");
        pw.println("aptxalsAudioRecordingClientList (" + this.mList.size() + "):");
        if (!this.mBuiltInTestsPassed) {
            pw.println("Built-in tests failed");
            return;
        }
        if (this.mList.size() < 1) {
            return;
        }
        pw.println("Pid\tFocus\tAudioDevCon\tGMAudioRec\tUsedGMAudioRec\tProcessName\t");
        for (aptxalsAudioRecordingClient client : this.mList) {
            String str = "yes";
            StringBuilder sbAppend = new StringBuilder().append("").append(client.mPid).append("\t").append(client.mHasFocus ? "yes" : "no").append("\t").append(client.mAudioDeviceConnected).append("\t\t").append(client.mGameAudioRecording).append("\t\t");
            if (!GetUsedGameAudioRecording(client.mAppId)) {
                str = "  ";
            }
            pw.println(sbAppend.append(str).append("\t\t").append(getAppNameByPID(client.mPid)).toString());
        }
        pw.flush();
    }
}
