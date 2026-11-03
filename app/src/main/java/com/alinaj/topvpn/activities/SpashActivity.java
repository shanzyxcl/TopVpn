package com.alinaj.topvpn.activities;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.WindowInsetsCompat;
import android.app.Application;
import android.os.Build;
import android.os.*;
import android.view.View;
import com.alinaj.topvpn.R;
import android.content.*;
import android.preference.PreferenceManager;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.alinaj.topvpn.activities.OpenVPNApplication;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import android.util.Log;

public class SpashActivity extends AppCompatActivity
{
    private static final String LOG_TAG = "SplashActivity";
    private final AtomicBoolean isMobileAdsInitializeCalled = new AtomicBoolean(false);
    private final AtomicBoolean gatherConsentFinished = new AtomicBoolean(false);
    private AdsConsent googleMobileAdsConsentManager;
    private static final long COUNTER_TIME_MILLISECONDS = 5000;
    private long secondsRemaining;
    
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        
        super.onCreate(savedInstanceState);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        // Status bar and navigation bar color change
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(getResources().getColor(R.color.primary_color));
            getWindow().setNavigationBarColor(getResources().getColor(R.color.primary_color));
        }

        setContentView(R.layout.splash);
        createTimer();
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        

        googleMobileAdsConsentManager = AdsConsent.getInstance(getApplicationContext());
        googleMobileAdsConsentManager.gatherConsent(this, consentError -> {
            if (consentError != null) {
                Log.w(LOG_TAG, String.format("%s: %s", consentError.getErrorCode(), consentError.getMessage()));
            }
            gatherConsentFinished.set(true);
            if (googleMobileAdsConsentManager.canRequestAds()) {
                initializeMobileAdsSdk();
            }
            if (secondsRemaining <= 0) {
                launchActivity();
            }
        });

        if (googleMobileAdsConsentManager.canRequestAds()) {
            initializeMobileAdsSdk();
        }

    }
    
    private void createTimer() {

        CountDownTimer countDownTimer = new CountDownTimer(COUNTER_TIME_MILLISECONDS, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                secondsRemaining = TimeUnit.MILLISECONDS.toSeconds(millisUntilFinished) + 1;
            }

            @Override
            public void onFinish() {
                secondsRemaining = 0;
                Application application = getApplication();
                ((OpenVPNApplication) application).showAdIfAvailable(SpashActivity.this, () -> {
                    launchActivity();
                });
            }
        };
        countDownTimer.start();
    }
    
    private void initializeMobileAdsSdk() {
        if (isMobileAdsInitializeCalled.getAndSet(true)) {
            return;
        }

        MobileAds.setRequestConfiguration(new RequestConfiguration.Builder().build());
        new Thread(() -> {
            MobileAds.initialize(this, initializationStatus -> {});
            runOnUiThread(() -> {
                Application application = getApplication();
                ((OpenVPNApplication) application).loadAd(this);
            });
        }).start();
    }
    
    
    void launchActivity()
    {
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        prefs.edit().putBoolean("isLogin", true).apply();
        
        Intent intent = new Intent(this, OpenVPNClient.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
        startActivity(intent);
        finish();
    }
}
