package com.qualcomm.qtil.aptxals;

import android.app.ActivityManager;
import android.content.Context;
import android.util.Log;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

/* JADX INFO: loaded from: classes.dex */
public class aptxalsAudioPlaybackClientList {
    private static final boolean DBG = false;
    private static final String TAG = "aptxalsAudioPlaybackClientList";
    private static final boolean VDBG = false;
    private static ActivityManager mActivityMgr = null;
    Context mContext;
    private final int AUDIO_FORMAT_PCM_16_BIT = 1;
    private List<aptxalsAudioPlaybackClient> mList = new ArrayList();
    private List<String> mAppId96KTrackCache = new ArrayList();
    private List<Integer> mPid96KTrackCache = new ArrayList();
    private List<Integer> mGamingModeTrackCache = new ArrayList();

    private class aptxalsAudioPlaybackClient {
        boolean mActive;
        String mAppId;
        int mAudioFormat;
        int mPid;
        int mSampleRate = 0;
        int mTrackID = 0;
        boolean mSpatializerTrack = false;
        boolean mPathFound = false;
        boolean mHasFastPath = false;
        boolean mHasFocus = false;

        public aptxalsAudioPlaybackClient(aptxalsAudioPlaybackClientList aptxalsaudioplaybackclientlist, int pid, String appId, boolean active) {
            this.mActive = active;
            this.mPid = pid;
            this.mAppId = appId;
        }
    }

    public aptxalsAudioPlaybackClientList(Context context) {
        this.mContext = null;
        this.mContext = context;
        mActivityMgr = (ActivityManager) this.mContext.getSystemService("activity");
        if (mActivityMgr == null) {
            Log.e(TAG, "unable to get handle to ActivityManager");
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
        for (aptxalsAudioPlaybackClient client : this.mList) {
            if (client.mPid == pid || client.mAppId.equals(appId)) {
                client.mHasFocus = true;
                found = true;
            } else {
                client.mHasFocus = false;
            }
        }
        return found;
    }

    public boolean AreAllTracksAvailable() {
        if (IsEmpty()) {
            return false;
        }
        for (aptxalsAudioPlaybackClient client : this.mList) {
            if (client != null && !client.mPathFound && client.mActive) {
                Log.i(TAG, "audio path type not found for active client pid: " + client.mPid);
                return false;
            }
        }
        return true;
    }

    void Add(int pid, String appId, boolean isActive) {
        aptxalsAudioPlaybackClient client = new aptxalsAudioPlaybackClient(this, pid, appId, isActive);
        this.mList.add(client);
    }

    public boolean GetTrackConfigs() {
        Process processExec = null;
        BufferedReader bufferedReader = null;
        Log.i(TAG, "GetTrackConfigs parsing audio flinger dumpsys track table");
        boolean z = false;
        try {
            processExec = Runtime.getRuntime().exec("dumpsys -t 2 media.audio_flinger\n");
            bufferedReader = new BufferedReader(new InputStreamReader(processExec.getInputStream()), 1024);
            String line = bufferedReader.readLine();
            int i5 = 0;
            while (line != null) {
                if (line.startsWith("Type     Id Active", 4)) {
                    String line2 = bufferedReader.readLine();
                    while (line2 != null && line2.length() >= 30) {
                        if (!parseMixerTrack(line2)) {
                            Log.e(TAG, "GetTrackConfigs: unable to parse mixer track");
                            return false;
                        }
                        i5++;
                        line2 = bufferedReader.readLine();
                    }
                    line = bufferedReader.readLine();
                } else {
                    if (line.startsWith("Client(pid/uid) Session Port Id   Format Chn mask  SRate", 4)) {
                        String line3 = bufferedReader.readLine();
                        while (line3 != null && line3.length() >= 30) {
                            if (!parseMmapPlaybackTrack(line3)) {
                                Log.e(TAG, "GetTrackConfigs: unable to parse mmap playback track");
                                return false;
                            }
                            i5++;
                            line3 = bufferedReader.readLine();
                        }
                    } else if (line.startsWith("Output thread", 0) && line.contains("SPATIALIZER")) {
                        String line4 = bufferedReader.readLine();
                        while (line4 != null && !z) {
                            if (line4.startsWith("Type     Id Active", 4)) {
                                String line5 = bufferedReader.readLine();
                                while (true) {
                                    if (line5 == null) {
                                        break;
                                    }
                                    if (line5.length() < 30) {
                                        z = true;
                                        break;
                                    }
                                    if (!parseSpatializerTrack(line5)) {
                                        Log.w(TAG, "GetTrackConfigs: unable to parse spatializer track");
                                        return false;
                                    }
                                    i5++;
                                    line5 = bufferedReader.readLine();
                                }
                                line4 = bufferedReader.readLine();
                            } else {
                                if (line4.startsWith("0 Tracks", 2)) {
                                    break;
                                }
                                line4 = bufferedReader.readLine();
                            }
                        }
                    }
                    line = bufferedReader.readLine();
                }
            }
            if (i5 != 0) {
                return true;
            }
            Log.w(TAG, "GetTrackConfigs no tracks available");
            return false;
        } catch (IOException e) {
            Log.e(TAG, "GetTrackConfigs Failed to get a dump: " + e);
            return false;
        } finally {
            if (bufferedReader != null) {
                try {
                    bufferedReader.close();
                } catch (IOException e) {
                    Log.e(TAG, "GetTrackConfigs: IOException " + e.toString());
                }
            }
            if (processExec != null) {
                processExec.destroy();
            }
        }
    }

    public boolean IsBackgroundAppActiveNotUsed96K() {
        for (aptxalsAudioPlaybackClient client : this.mList) {
            if (!client.mHasFocus && !client.mHasFastPath && client.mActive && !GetUsed96K(client.mPid, client.mAppId)) {
                return true;
            }
        }
        return false;
    }

    public boolean IsBackgroundAppActiveUsed96K() {
        for (aptxalsAudioPlaybackClient client : this.mList) {
            if (!client.mHasFocus && !client.mHasFastPath && client.mActive && GetUsed96K(client.mPid, client.mAppId)) {
                return true;
            }
        }
        return false;
    }

    public boolean IsFocussedAppUsingFastpath() {
        for (aptxalsAudioPlaybackClient client : this.mList) {
            if (client.mHasFocus && client.mHasFastPath) {
                return true;
            }
        }
        return false;
    }

    public boolean IsFocussedAppUsingHighSampleRate() {
        for (aptxalsAudioPlaybackClient client : this.mList) {
            if (client.mHasFocus && client.mSampleRate >= 88200 && client.mSampleRate <= 192000) {
                return true;
            }
        }
        return false;
    }

    public boolean IsForegroundAppAudioFormat16bit() {
        for (aptxalsAudioPlaybackClient client : this.mList) {
            if (client.mHasFocus && client.mAudioFormat == 1) {
                return true;
            }
        }
        return false;
    }

    public boolean IsForegroundAppSpatialAudioTrack() {
        for (aptxalsAudioPlaybackClient client : this.mList) {
            if (client.mHasFocus && client.mSpatializerTrack) {
                return true;
            }
        }
        return false;
    }

    public boolean IsBackgroundAppActiveAudioFormat16bit() {
        for (aptxalsAudioPlaybackClient client : this.mList) {
            if (!client.mHasFocus && !client.mHasFastPath && client.mActive && client.mAudioFormat == 1) {
                return true;
            }
        }
        return false;
    }

    public boolean IsBackgroundAppActiveSpatialAudioTrack() {
        for (aptxalsAudioPlaybackClient client : this.mList) {
            if (!client.mHasFocus && client.mActive && client.mSpatializerTrack) {
                return true;
            }
        }
        return false;
    }

    private void setMixerTrackConfig(int pid, boolean usesFastPath, int sampleRate, int audioFormat, int trackID) {
        if (this.mList == null) {
            return;
        }
        for (aptxalsAudioPlaybackClient client : this.mList) {
            if (client != null && client.mPid == pid) {
                if (client.mHasFastPath == usesFastPath || trackID != client.mTrackID) {
                    if (client.mSampleRate != sampleRate || client.mAudioFormat != audioFormat) {
                        if (trackID > client.mTrackID) {
                        }
                    }
                }
                client.mPathFound = true;
                client.mHasFastPath = usesFastPath;
                client.mSampleRate = sampleRate;
                client.mAudioFormat = audioFormat;
                client.mTrackID = trackID;
            }
        }
    }

    private boolean parseMixerTrack(String trackInfo) {
        boolean usesFastPath;
        boolean isActive = false;
        StringTokenizer st = new StringTokenizer(trackInfo);
        if (!st.hasMoreTokens()) {
            Log.e(TAG, "parseMixerTrack: unable to parse track info");
            return false;
        }
        String token = st.nextToken();
        if (token.startsWith("F")) {
            if (!st.hasMoreTokens()) {
                Log.e(TAG, "parseMixerTrack: unable to parse track type");
                return false;
            }
            token = st.nextToken();
            if (!token.equals("S") && !token.equals("P") && !token.equals("?")) {
                usesFastPath = true;
            } else {
                token = st.nextToken();
                usesFastPath = true;
            }
        } else if (token.equals("S") || token.equals("P") || token.equals("?")) {
            if (!st.hasMoreTokens()) {
                Log.e(TAG, "parseMixerTrack: unable to parse track ID");
                return false;
            }
            token = st.nextToken();
            usesFastPath = false;
        } else {
            usesFastPath = false;
        }
        try {
            int trackID = Integer.parseInt(token);
            if (!st.hasMoreTokens()) {
                Log.e(TAG, "parseMixerTrack: unable to parse active state");
                return false;
            }
            String token2 = st.nextToken();
            if (token2.equals("yes")) {
                isActive = true;
            } else if (!token2.equals("no")) {
                Log.e(TAG, "parseMixerTrack: unexpected value for Active: " + token2);
                Log.e(TAG, "parseMixerTrack: unrecognised af dumpsys line: " + trackInfo);
                return false;
            }
            if (!st.hasMoreTokens()) {
                Log.e(TAG, "parseMixerTrack: unable to parse client pid");
                return false;
            }
            String token3 = st.nextToken().replace("/", "");
            try {
                int clientpid = Integer.parseInt(token3);
                if (!st.hasMoreTokens()) {
                    Log.e(TAG, "parseMixerTrack: unable to parse client uid");
                    return false;
                }
                st.nextToken();
                st.nextToken();
                st.nextToken();
                st.nextToken();
                st.nextToken();
                String token4 = st.nextToken();
                try {
                    int audioFormat = Integer.parseInt(token4, 16);
                    st.nextToken();
                    String token5 = st.nextToken();
                    try {
                        int sampleRate = Integer.parseInt(token5);
                        Log.i(TAG, "parseMixerTrack: config - pid: " + clientpid + " usesFastPath: " + usesFastPath + " isActive: " + isActive + " sampleRate: " + sampleRate + " audioFormat:" + audioFormat + " trackID:" + trackID);
                        setMixerTrackConfig(clientpid, usesFastPath, sampleRate, audioFormat, trackID);
                        return true;
                    } catch (NumberFormatException e) {
                        Log.e(TAG, "parseMixerTrack: could not parse sampleRate from " + token5);
                        return false;
                    }
                } catch (NumberFormatException e2) {
                    Log.e(TAG, "parseMixerTrack: could not parse audioFormat from " + token4);
                    return false;
                }
            } catch (NumberFormatException e3) {
                Log.e(TAG, "parseMixerTrack: could not parse client pid from " + token3);
                return false;
            }
        } catch (NumberFormatException e4) {
            Log.e(TAG, "parseMixerTrack: could not parse trackID from " + token);
            return false;
        }
    }

    private void setMmapPlaybackTrackConfig(int pid, int sampleRate, int audioFormat, boolean fastPath) {
        if (this.mList == null) {
            return;
        }
        for (aptxalsAudioPlaybackClient client : this.mList) {
            if (client != null && client.mPid == pid && (client.mHasFastPath != fastPath || client.mSampleRate != sampleRate || client.mAudioFormat != audioFormat)) {
                client.mPathFound = true;
                client.mSampleRate = sampleRate;
                client.mAudioFormat = audioFormat;
                client.mHasFastPath = fastPath;
            }
        }
    }

    private boolean parseMmapPlaybackTrack(String trackInfo) {
        StringTokenizer st = new StringTokenizer(trackInfo);
        if (!st.hasMoreTokens()) {
            Log.e(TAG, "parseMmapPlaybackTrack: unable to parse track info");
            return false;
        }
        String token = st.nextToken().replace("/", "");
        try {
            int clientPid = Integer.parseInt(token);
            st.nextToken();
            if (!st.hasMoreTokens()) {
                Log.e(TAG, "parseMmapPlaybackTrack: Unable to parse session");
                return false;
            }
            st.nextToken();
            st.nextToken();
            String token2 = st.nextToken();
            try {
                int audioFormat = Integer.parseInt(token2, 16);
                st.nextToken();
                String token3 = st.nextToken();
                try {
                    int sampleRate = Integer.parseInt(token3);
                    Log.i(TAG, "parseMmapPlaybackTrack: config - pid: " + clientPid + " sampleRate: " + sampleRate + " audioFormat: " + audioFormat + " fastPath: true");
                    setMmapPlaybackTrackConfig(clientPid, sampleRate, audioFormat, true);
                    return true;
                } catch (NumberFormatException e) {
                    Log.e(TAG, "parseMmapPlaybackTrack: could not parse sample rate from " + token3);
                    return false;
                }
            } catch (NumberFormatException e2) {
                Log.e(TAG, "parseMmapPlaybackTrack: could not parse audioFormat from " + token2);
                return false;
            }
        } catch (NumberFormatException e3) {
            Log.e(TAG, "parseMmapPlaybackTrack: could not parse client pid from " + token);
            return false;
        }
    }

    private void setSpatializerTrackConfig(int pid, boolean usesFastPath, int sampleRate, int trackID, boolean spatializerTrack) {
        if (this.mList == null) {
            return;
        }
        for (aptxalsAudioPlaybackClient client : this.mList) {
            if (client != null && client.mPid == pid && ((client.mHasFastPath != usesFastPath && trackID == client.mTrackID) || (client.mSampleRate != sampleRate && trackID > client.mTrackID))) {
                client.mPathFound = true;
                client.mHasFastPath = usesFastPath;
                client.mSampleRate = sampleRate;
                client.mTrackID = trackID;
                client.mSpatializerTrack = spatializerTrack;
            }
        }
    }

    private boolean parseSpatializerTrack(String trackInfo) {
        boolean usesFastPath;
        boolean isActive = false;
        StringTokenizer st = new StringTokenizer(trackInfo);
        if (!st.hasMoreTokens()) {
            Log.e(TAG, "parseSpatializerTrack: unable to parse track info");
            return false;
        }
        String token = st.nextToken();
        if (token.startsWith("F")) {
            if (!st.hasMoreTokens()) {
                Log.e(TAG, "parseSpatializerTrack: unable to parse track type");
                return false;
            }
            token = st.nextToken();
            if (!token.equals("S") && !token.equals("P") && !token.equals("?")) {
                usesFastPath = true;
            } else {
                token = st.nextToken();
                usesFastPath = true;
            }
        } else if (token.equals("S") || token.equals("P") || token.equals("?")) {
            if (!st.hasMoreTokens()) {
                Log.e(TAG, "parseSpatializerTrack: unable to parse track ID");
                return false;
            }
            token = st.nextToken();
            usesFastPath = false;
        } else {
            usesFastPath = false;
        }
        try {
            int trackID = Integer.parseInt(token);
            if (!st.hasMoreTokens()) {
                Log.e(TAG, "parseSpatializerTrack: unable to parse active state");
                return false;
            }
            String token2 = st.nextToken();
            if (token2.equals("yes")) {
                isActive = true;
            } else if (!token2.equals("no")) {
                Log.e(TAG, "parseSpatializerTrack: unexpected value for Active: " + token2);
                Log.e(TAG, "parseSpatializerTrack: unrecognised af dumpsys line: " + trackInfo);
                return false;
            }
            if (!st.hasMoreTokens()) {
                Log.e(TAG, "parseSpatializerTrack: unable to parse pid");
                return false;
            }
            String token3 = st.nextToken().replace("/", "");
            try {
                int clientpid = Integer.parseInt(token3);
                if (!st.hasMoreTokens()) {
                    Log.e(TAG, "parseSpatializerTrack: unable to parse client uid");
                    return false;
                }
                st.nextToken();
                st.nextToken();
                st.nextToken();
                st.nextToken();
                st.nextToken();
                st.nextToken();
                st.nextToken();
                String token4 = st.nextToken();
                try {
                    int sampleRate = Integer.parseInt(token4);
                    Log.i(TAG, "parseSpatializerTrack: config - pid: " + clientpid + " usesFastPath: " + usesFastPath + " isActive: " + isActive + " sampleRate: " + sampleRate + " trackID:" + trackID);
                    setSpatializerTrackConfig(clientpid, usesFastPath, sampleRate, trackID, true);
                    return true;
                } catch (NumberFormatException e) {
                    Log.e(TAG, "parseSpatializerTrack: could not parse sampleRate from " + token4);
                    return false;
                }
            } catch (NumberFormatException e2) {
                Log.e(TAG, "parseSpatializerTrack: could not parse client pid from " + token3);
                return false;
            }
        } catch (NumberFormatException e3) {
            Log.e(TAG, "parseSpatializerTrack: could not parse trackID from " + token);
            return false;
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

    public void SetUsed96K(int pid, String appId) {
        if (!this.mPid96KTrackCache.contains(Integer.valueOf(pid)) || !this.mAppId96KTrackCache.contains(appId)) {
            this.mPid96KTrackCache.add(Integer.valueOf(pid));
            this.mAppId96KTrackCache.add(appId);
        }
    }

    public boolean GetUsed96K(int pid, String appId) {
        if (this.mPid96KTrackCache.contains(Integer.valueOf(pid)) || this.mAppId96KTrackCache.contains(appId)) {
            return true;
        }
        return false;
    }

    public void SetUsedGamingMode(int pid) {
        if (!this.mGamingModeTrackCache.contains(Integer.valueOf(pid))) {
            this.mGamingModeTrackCache.add(Integer.valueOf(pid));
        }
    }

    public boolean GetUsedGamingMode(int pid) {
        return this.mGamingModeTrackCache.contains(Integer.valueOf(pid));
    }

    public void dump(PrintWriter pw) {
        pw.println("");
        pw.println("aptxalsAudioPlaybackClientList (" + this.mList.size() + "):");
        if (this.mList.size() < 1) {
            return;
        }
        pw.println("FastPath\tSpatial\tSampleRate\tAudioFormat\tTrackID\tUsed96K\tUsedGamingMode\tActive\tFocus\tPid\tProcessName\t");
        for (aptxalsAudioPlaybackClient client : this.mList) {
            String str = "yes";
            StringBuilder sbAppend = new StringBuilder().append("").append(client.mHasFastPath ? "yes" : "  ").append("\t\t").append(client.mSpatializerTrack).append("\t").append(client.mSampleRate).append("\t\t").append(String.format("0x%08X", Integer.valueOf(client.mAudioFormat))).append("\t").append(client.mTrackID).append("\t").append(GetUsed96K(client.mPid, client.mAppId) ? "yes" : "  ").append("\t").append(GetUsedGamingMode(client.mPid) ? "yes" : "  ").append("\t\t").append(client.mActive ? "yes" : "  ").append("\t");
            if (!client.mHasFocus) {
                str = "  ";
            }
            pw.println(sbAppend.append(str).append("\t").append(client.mPid).append("\t").append(getAppNameByPID(client.mPid)).toString());
        }
        pw.flush();
    }
}
