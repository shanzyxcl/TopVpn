package com.alinaj.topvpn.activities;

import static com.alinaj.topvpn.activities.OpenVPNClient.decrypt;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.StringRequest;
import com.google.firebase.FirebaseApp;
import com.google.firebase.messaging.FirebaseMessaging;
import com.alinaj.topvpn.json.JsonManager;
import com.alinaj.topvpn.utils.ConfigUtil;
import com.alinaj.topvpn.R;
import com.alinaj.topvpn.utils.RequestQueueProvider;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Locale;

public class LoginActivity extends OpenVPNClientBase implements OnClickListener {

    private static final String TAG = "LoginActivity";

    private EditText mUsername;
    private EditText mPassword;
    private Button loginBtn;

    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate()");

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.primary_color));
            getWindow().setNavigationBarColor(getResources().getColor(R.color.primary_color));
        }

        setContentView(R.layout.activity_login);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        FirebaseApp.initializeApp(this);
        FirebaseMessaging.getInstance().subscribeToTopic("all");
        Log.d(TAG, "Firebase initialized");

        prefs = PreferenceManager.getDefaultSharedPreferences(this);
        editor = prefs.edit();

        mUsername = findViewById(R.id.login_username);
        mPassword = findViewById(R.id.login_password);
        loginBtn = findViewById(R.id.loginBtn);

        mUsername.setText(prefs.getString(OpenVPNClient.USERNAME, ""));
        mPassword.setText(prefs.getString(OpenVPNClient.PASSWORD, ""));

        loginBtn.setOnClickListener(this);

        checkUpdates();

        if (prefs.getBoolean("isLogin", false)) {
            Log.d(TAG, "Already logged in, redirecting");
            startActivity(new Intent(getApplicationContext(), OpenVPNClient.class));
            finish();
        }
    }

    @Override
    public void onClick(View v) {
        doLogin();
    }

    private void doLogin() {
        final String username = mUsername.getText().toString().trim();
        final String password = mPassword.getText().toString().trim();

        Log.d(TAG, "doLogin() username=" + username);

        if (username.isEmpty()) {
            Log.w(TAG, "Username empty");
            Toast.makeText(this, "Username is empty!", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.isEmpty()) {
            Log.w(TAG, "Password empty");
            Toast.makeText(this, "Password is empty!", Toast.LENGTH_SHORT).show();
            return;
        }

        ConnectivityManager cm = (ConnectivityManager) getSystemService(CONNECTIVITY_SERVICE);
        NetworkInfo info = cm != null ? cm.getActiveNetworkInfo() : null;
        if (info == null || !info.isConnected()) {
            Log.e(TAG, "No internet");
            Toast.makeText(this, "No Internet Connection!", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(this, "Checking...", Toast.LENGTH_SHORT).show();

        String format = prefs.getString(
                "auth_api",
                "https://rajabossvpn.xyz/api/zaiphieph6/auth?username=%s&password=%s&device_id=%s&device_model=%s"
        );

        String model = Build.MODEL;
        String id = getHWID();
        String jsonUrl = String.format(format, username, password, id, model);

        Log.d(TAG, "Auth URL: " + jsonUrl);

        StringRequest req = new StringRequest(jsonUrl,
                response -> {
                    Log.d(TAG, "Response: " + response);
                    try {
                        JSONObject js = new JSONObject(response);
                        String match = js.optString("device_match");
                        Log.d(TAG, "device_match=" + match);

                        if ("none".equals(match)) {
                            showAuthFailedDialog();
                            return;
                        }

                        if ("false".equals(match)) {
                            Toast.makeText(LoginActivity.this,
                                    "Account is used in another device, Please recheck your account",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        editor.putString(OpenVPNClient.USERNAME, username);
                        editor.putString(OpenVPNClient.PASSWORD, password);
                        editor.putBoolean("isLogin", true);
                        editor.apply();

                        Log.d(TAG, "Login success");
                        startActivity(new Intent(getApplicationContext(), OpenVPNClient.class));
                        finish();

                    } catch (Exception e) {
                        Log.e(TAG, "JSON parse error", e);
                    }
                },
                error -> {
                    Log.e(TAG, "Volley error", error);
                    Toast.makeText(LoginActivity.this, "Network error!", Toast.LENGTH_SHORT).show();
                });

        RequestQueue requestQueue = RequestQueueProvider.getRequestQueue(this);
        requestQueue.add(req);
    }

    private void showAuthFailedDialog() {
        Log.d(TAG, "showAuthFailedDialog()");
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.n_dialog);
        View inflate = getLayoutInflater().inflate(R.layout.dialog_auth_failed, null);
        builder.setView(inflate);
        AlertDialog dialog = builder.create();
        dialog.setCancelable(true);

        inflate.findViewById(R.id.reset).setOnClickListener(v -> {
            Log.d(TAG, "Reset credentials");
            editor.putString(OpenVPNClient.USERNAME, "").apply();
            editor.putString(OpenVPNClient.PASSWORD, "").apply();
            mUsername.setText("");
            mPassword.setText("");
            dialog.dismiss();
        });

        dialog.show();
    }

    public static String getHWID() {
        return md5(
                Build.SERIAL +
                        Build.BOARD.length() % 5 +
                        Build.BRAND.length() % 5 +
                        Build.DEVICE.length() % 5 +
                        Build.MANUFACTURER.length() % 5 +
                        Build.MODEL.length() % 5 +
                        Build.PRODUCT.length() % 5 +
                        Build.HARDWARE
        ).toUpperCase(Locale.getDefault());
    }

    public static String md5(String str) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            md.update(str.getBytes());
            byte[] digest = md.digest();
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) {
                String hex = Integer.toHexString(b & 0xFF);
                while (hex.length() < 2) hex = "0" + hex;
                sb.append(hex);
            }
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            return "";
        }
    }
    //https://rajabossvpn.xyz/api/app?json=28367133faaf086b88e0
    //https://rajabossvpn.xyz/api/app?json=dda2f7e5efd3e08cafde
    public void checkUpdates() {
        Log.d(TAG, "checkUpdates()");

        final JsonManager.ServerUpdate su = new JsonManager.ServerUpdate(this);
        String url = prefs.getString("update_api",
                "https://rajabossvpn.xyz/api/app?json=dda2f7e5efd3e08cafde");
        Log.d(TAG, "Update URL: " + url);

        su.setURL(url);
        su.setUpdateListener(new JsonManager.ServerUpdate.OnUpdateListener() {
            @Override
            public void onShowUpdate(JSONObject obj) {
                Log.d(TAG, "Update data: " + obj.toString());

                File[] files = getFilesDir().listFiles();
                if (files != null) {
                    for (File f : files) {
                        if (f.getAbsolutePath().endsWith(".ovpn")) {
                            f.delete();
                        }
                    }
                }

                prefs.edit().putString("banner_ad", obj.optString("banner_ad", "")).apply();
                prefs.edit().putString("interstitial_ad", obj.optString("interstitial_ad", "")).apply();
                prefs.edit().putString("rewarded_ad", obj.optString("rewarded_ad", "")).apply();
                prefs.edit().putString("app_open_ad", obj.optString("app_open_ad", "")).apply();
                prefs.edit().putString("auth_api", obj.optString("auth_api", "")).apply();

                if (!obj.optString("update_api", "").isEmpty()) {
                    prefs.edit().putString("update_api", obj.optString("update_api", "")).apply();
                }

                prefs.edit().putString("notice_api", obj.optString("notice_api", "")).apply();
                prefs.edit().putString("banner1_url", obj.optString("banner1_url", "")).apply();
                prefs.edit().putString("banner2_url", obj.optString("banner2_url", "")).apply();
                prefs.edit().putString("banner3_url", obj.optString("banner3_url", "")).apply();

                ConfigUtil.getInstance(LoginActivity.this)
                        .setOVPNCert(decrypt(obj.optString("OVPNCert", "")));

                Toast.makeText(LoginActivity.this, "Updated!", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onNoUpdateAvailable(String oldVersion) {
                Log.d(TAG, "No update available. Version=" + oldVersion);
            }

            @Override
            public void onUpdateError(String error) {
                Log.e(TAG, "Update error: " + error);
            }
        });

        try {
            su.setCurrentVersion(getJSONObject().getString("Version"));
            Log.d(TAG, "Current version set");
        } catch (JSONException e) {
            Log.e(TAG, "Version read error", e);
        }

        su.start();
    }
}
