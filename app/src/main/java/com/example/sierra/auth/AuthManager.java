package com.example.sierra.auth;

import android.content.Context;
import android.content.SharedPreferences;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Local authentication manager using SharedPreferences.
 * Structured for easy replacement with Firebase Auth in the future.
 * To integrate Firebase: replace the methods in this class with
 * FirebaseAuth calls and add google-services.json to the project.
 */
public class AuthManager {

    private static final String PREFS_NAME = "sierra_auth";
    private static final String KEY_IS_LOGGED_IN = "is_logged_in";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_NAME = "user_name";
    private static final String KEY_USER_ID = "user_id";

    private static AuthManager instance;
    private final SharedPreferences prefs;

    private AuthManager(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static synchronized AuthManager getInstance(Context context) {
        if (instance == null) {
            instance = new AuthManager(context);
        }
        return instance;
    }

    public boolean isLoggedIn() {
        return prefs.getBoolean(KEY_IS_LOGGED_IN, false);
    }

    public String getCurrentUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, null);
    }

    public String getCurrentUserName() {
        return prefs.getString(KEY_USER_NAME, "Sierra User");
    }

    public String getCurrentUserId() {
        return prefs.getString(KEY_USER_ID, "local_user");
    }

    public void login(String email, String password, String name, AuthCallback callback) {
        String storedHash = prefs.getString("hash_" + email, null);

        if (storedHash != null) {
            String inputHash = hashPassword(password);
            if (storedHash.equals(inputHash)) {
                setLoggedIn(email, name);
                callback.onSuccess();
            } else {
                callback.onError("Invalid password");
            }
        } else {
            callback.onError("Account not found. Please sign up first.");
        }
    }

    public void signUp(String email, String password, String name, AuthCallback callback) {
        if (email == null || email.isEmpty()) {
            callback.onError("Email is required");
            return;
        }
        if (password == null || password.length() < 6) {
            callback.onError("Password must be at least 6 characters");
            return;
        }
        if (name == null || name.isEmpty()) {
            callback.onError("Name is required");
            return;
        }

        String existingHash = prefs.getString("hash_" + email, null);
        if (existingHash != null) {
            callback.onError("An account with this email already exists");
            return;
        }

        String hash = hashPassword(password);
        prefs.edit()
                .putString("hash_" + email, hash)
                .putString("name_" + email, name)
                .apply();

        setLoggedIn(email, name);
        callback.onSuccess();
    }

    public void logout() {
        prefs.edit()
                .putBoolean(KEY_IS_LOGGED_IN, false)
                .remove(KEY_USER_EMAIL)
                .remove(KEY_USER_NAME)
                .apply();
    }

    private void setLoggedIn(String email, String name) {
        if (name == null || name.isEmpty()) {
            name = prefs.getString("name_" + email, "Sierra User");
        }
        prefs.edit()
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putString(KEY_USER_EMAIL, email)
                .putString(KEY_USER_NAME, name)
                .putString(KEY_USER_ID, "local_" + email.hashCode())
                .apply();
    }

    private String hashPassword(String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) {
                sb.append(String.format("%02x", b));
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return password;
        }
    }

    public interface AuthCallback {
        void onSuccess();
        void onError(String message);
    }
}
