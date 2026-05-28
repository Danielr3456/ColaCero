package com.damb.colacero.util;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private SharedPreferences prefs;
    private static final String PREF_NAME = "ColaCeroPrefs";
    private static final String KEY_ROL = "rol";
    private static final String KEY_SUCURSAL_ID = "sucursal_id";
    private static final String KEY_UID = "firebase_uid";

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void setRol(String rol) {
        prefs.edit().putString(KEY_ROL, rol).apply();
    }

    public String getRol() {
        return prefs.getString(KEY_ROL, null);
    }

    public void setSucursalId(int id) {
        prefs.edit().putInt(KEY_SUCURSAL_ID, id).apply();
    }

    public int getSucursalId() {
        return prefs.getInt(KEY_SUCURSAL_ID, -1);
    }

    public void setUid(String uid) {
        prefs.edit().putString(KEY_UID, uid).apply();
    }

    public String getUid() {
        return prefs.getString(KEY_UID, null);
    }

    public void clear() {
        prefs.edit().clear().apply();
    }

    public void clearSession() {
        prefs.edit().clear().apply();
    }
}
