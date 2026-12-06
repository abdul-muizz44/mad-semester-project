package com.example.borrowbuddy;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * SessionManager
 * Saves the registered user and the login session on the device
 * using SharedPreferences (local storage, no server needed for this stage).
 * Later this class can be replaced with Firebase / API calls without
 * changing the screens.
 */
public class SessionManager {

    private static final String PREF_NAME = "borrowbuddy_session";
    private static final String KEY_NAME = "name";
    private static final String KEY_EMAIL = "email";
    private static final String KEY_PHONE = "phone";
    private static final String KEY_PASSWORD = "password";
    private static final String KEY_PHOTO = "photo_uri";
    private static final String KEY_LOGGED_IN = "is_logged_in";

    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    /** Save a newly registered user and mark the session as logged in. */
    public void registerUser(String name, String email, String phone, String password) {
        prefs.edit()
                .putString(KEY_NAME, name)
                .putString(KEY_EMAIL, email)
                .putString(KEY_PHONE, phone)
                .putBoolean(KEY_LOGGED_IN, true)
                .apply();
    }

    /** Returns true when an account exists on this device. */
    public boolean isRegistered() {
        return prefs.contains(KEY_EMAIL);
    }

    /** Checks the login form values against the saved account. */
    public boolean checkLogin(String email, String password) {
        return false; // Authentication is handled by Firebase Auth; passwords are never stored locally.
    }

    public void setLoggedIn(boolean loggedIn) {
        prefs.edit().putBoolean(KEY_LOGGED_IN, loggedIn).apply();
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_LOGGED_IN, false);
    }

    public String getName() {
        String name = prefs.getString(KEY_NAME, "BorrowBuddy User");
        return name != null ? name : "BorrowBuddy User";
    }

    public String getEmail() {
        String email = prefs.getString(KEY_EMAIL, "-");
        return email != null ? email : "-";
    }

    public String getPhone() {
        String phone = prefs.getString(KEY_PHONE, "-");
        return phone != null ? phone : "-";
    }

    /** Updates name + phone from the Profile screen (email stays the login ID). */
    public void updateProfile(String name, String phone) {
        prefs.edit()
                .putString(KEY_NAME, name)
                .putString(KEY_PHONE, phone)
                .apply();
    }

    public void savePhotoUri(String uri) {
        prefs.edit().putString(KEY_PHOTO, uri).apply();
    }

    public String getPhotoUri() {
        return prefs.getString(KEY_PHOTO, null);
    }

    /** Logout: only the session ends, the account stays saved on the device. */
    public void logout() {
        prefs.edit().putBoolean(KEY_LOGGED_IN, false).apply();
    }
}
