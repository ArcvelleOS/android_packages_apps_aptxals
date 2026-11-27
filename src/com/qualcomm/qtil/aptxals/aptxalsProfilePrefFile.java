package com.qualcomm.qtil.aptxals;

import android.content.Context;
import android.os.FileObserver;
import android.util.Log;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.json.JSONArray;
import org.json.JSONObject;

/* JADX INFO: loaded from: classes.dex */
public class aptxalsProfilePrefFile {
    private static final String AUTO_ADJUST = "AUTO_ADJUST";
    private static final boolean DBG = false;
    private static final String DEFAULT = "*";
    private static final String GAMING_MODE = "GAMING_MODE";
    private static final String HIGH_QUALITY = "HIGH_QUALITY";
    private static final String TAG = "aptxalsProfilePrefFile";
    private static final String oemDocName = "oem-profile-prefs.json";
    private static final String userDocName = "user-profile-prefs.json";
    private String docPath = "";
    private Context mContext;
    private String mOemPrefFilePath;
    private Map<String, String> mPrefMap;
    private String mUserPrefFilePath;
    private static aptxalsApplication mApp = null;
    private static FileObserver docFileObserver = null;

    public aptxalsProfilePrefFile(Context context) {
        this.mContext = null;
        this.mContext = context;
        mApp = (aptxalsApplication) this.mContext;
        this.mPrefMap = new ConcurrentHashMap();
        if (GetFilePath()) {
            Log.i(TAG, "Profile Preferences OEM File is: " + this.mOemPrefFilePath);
            Log.i(TAG, "Profile Preferences User File is: " + this.mUserPrefFilePath);
            LoadAllPrefFiles();
        }
        docFileObserver = new FileObserver(this.docPath, 4095) { // from class: com.qualcomm.qtil.aptxals.aptxalsProfilePrefFile.1
            @Override // android.os.FileObserver
            public void onEvent(int event, String path) {
                switch (event) {
                    case 8:
                    case 512:
                        aptxalsProfilePrefFile.this.LoadAllPrefFiles();
                        break;
                }
            }
        };
        docFileObserver.startWatching();
    }

    public Map<String, String> GetPrefMap() {
        return this.mPrefMap;
    }

    public String CheckPrefMap(String focusedPackageName) {
        String preference = AUTO_ADJUST;
        try {
            boolean zContainsKey = this.mPrefMap.containsKey(focusedPackageName);
            Map<String, String> map = this.mPrefMap;
            if (zContainsKey) {
                preference = map.get(focusedPackageName);
            } else if (map.containsKey(DEFAULT)) {
                preference = this.mPrefMap.get(DEFAULT);
                if (preference.equals(GAMING_MODE)) {
                    preference = AUTO_ADJUST;
                }
            } else {
                preference = AUTO_ADJUST;
            }
            if (!preference.equals(AUTO_ADJUST) && !preference.equals(HIGH_QUALITY) && !preference.equals(GAMING_MODE)) {
                Log.e(TAG, "CheckPrefMap invalid preference: " + preference);
                return AUTO_ADJUST;
            }
            return preference;
        } catch (Exception e) {
            Log.e(TAG, "Exception on CheckPrefMap " + e.toString());
            return preference;
        }
    }

    private boolean GetFilePath() {
        try {
            if (this.mContext == null) {
                return DBG;
            }
            this.docPath = this.mContext.getFilesDir().getAbsolutePath();
            this.mOemPrefFilePath = this.docPath + "/" + oemDocName;
            this.mUserPrefFilePath = this.docPath + "/" + userDocName;
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Exception on loading Profile Preference File resource " + e.toString());
            return DBG;
        }
    }

    private void LoadPrefFile(String prefFilePath) {
        BufferedReader jsonStreamReader2 = null;
        try {
            File jsonInputFile2 = new File(prefFilePath);
            if (jsonInputFile2.exists()) {
                Log.i(TAG, "LoadPrefFile Profile Preference File " + prefFilePath);
                jsonStreamReader2 = new BufferedReader(new InputStreamReader(new FileInputStream(jsonInputFile2), "UTF-8"));
                StringBuilder jsonStrBuilder = new StringBuilder();
                while (true) {
                    String jsonLine = jsonStreamReader2.readLine();
                    if (jsonLine == null) {
                        break;
                    }
                    jsonStrBuilder.append(jsonLine);
                }
                JSONArray jsonData = new JSONArray(jsonStrBuilder.toString());
                long length = jsonData.length();
                for (int i = 0; i < length; i++) {
                    JSONObject jsonOb = jsonData.optJSONObject(i);
                    if (jsonOb != null) {
                        Iterator<String> keys = jsonOb.keys();
                        while (keys.hasNext()) {
                            String key = keys.next();
                            String value = jsonOb.getString(key);
                            Log.i(TAG, "LoadPrefFile Profile Preference: " + key + "->" + value);
                            this.mPrefMap.put(key, value);
                        }
                    }
                }
                mApp.SetAppAudioProfilePreferenceList(jsonData.toString());
            } else {
                Log.i(TAG, "LoadPrefFile Profile Preference File " + prefFilePath + " does not exist: skipping");
            }
        } catch (Exception e) {
            Log.e(TAG, "Exception on loading Profile Preference File JSON data from " + prefFilePath + ": " + e.toString());
        } finally {
            if (jsonStreamReader2 != null) {
                try {
                    jsonStreamReader2.close();
                } catch (IOException e) {
                    Log.e(TAG, "IOException " + e.toString());
                }
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void LoadAllPrefFiles() {
        try {
            this.mPrefMap.clear();
            LoadPrefFile(this.mOemPrefFilePath);
            LoadPrefFile(this.mUserPrefFilePath);
        } catch (Exception e) {
            Log.e(TAG, "Exception while loading profile preference files: " + e.toString());
        }
    }

    public void acuAppAudioProfilePreferenceListUpdated() {
        String audioProfilePreferenceList = mApp.GetAppAudioProfilePreferenceList();
        try {
            FileWriter file = new FileWriter(this.mUserPrefFilePath, DBG);
            file.write(audioProfilePreferenceList);
            file.close();
        } catch (Exception e) {
            Log.e(TAG, "acuAppAudioProfilePreferenceListUpdated error: " + e.toString());
            e.printStackTrace();
        }
    }
}
