package com.alinaj.topvpn.activities;

import android.Manifest;
import android.os.Build;
import android.annotation.SuppressLint;
import android.app.Application;
import android.graphics.Color;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.util.Log;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import com.alinaj.topvpn.R;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import androidx.appcompat.app.AppCompatActivity;
import com.alinaj.topvpn.activities.OpenVPNApplication;
import android.content.pm.PackageManager;

public class SplashActivity extends AppCompatActivity {

    private ProgressBar progressBar;
    private TextView txtPercent;
    private ImageView logo;
    private int progress = 0;
    private static final String LOG_TAG = "SplashActivity";
    private final AtomicBoolean isMobileAdsInitializeCalled = new AtomicBoolean(false);
    private final AtomicBoolean gatherConsentFinished = new AtomicBoolean(false);
    private AdsConsent googleMobileAdsConsentManager;
    private static final long COUNTER_TIME_MILLISECONDS = 5000;
    private long secondsRemaining;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.splash_activity);
        
        getWindow().setStatusBarColor(getResources().getColor(R.color.primary_color));
        getWindow().setNavigationBarColor(getResources().getColor(R.color.primary_color));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            if (checkSelfPermission(
                    android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
                }
            }
        }
        
        progressBar = findViewById(R.id.progressBar);
        txtPercent = findViewById(R.id.txtPercent);
        logo = findViewById(R.id.logo);

        Animation animation = AnimationUtils.loadAnimation(this, R.anim.pop_in);
        logo.startAnimation(animation);
        
        createTimer();

        googleMobileAdsConsentManager = AdsConsent.getInstance(getApplicationContext());
        googleMobileAdsConsentManager.gatherConsent(this, consentError -> {
            if (consentError != null) {
                Log.w(LOG_TAG, String.format("%s: %s", consentError.getErrorCode(), consentError.getMessage()));
            }
            gatherConsentFinished.set(true);
            if (googleMobileAdsConsentManager.canRequestAds()) {
                initializeMobileAdsSdk();
            }
            
            Handler handler = new Handler();

        Runnable runnable = new Runnable() {
            @Override
            public void run() {

                progress++;

                progressBar.setProgress(progress);
                txtPercent.setText(progress + "%");

                if (progress < 100) {
                    handler.postDelayed(this, 30);
                } else {

                    //startActivity(new Intent(SplashActivity.this, OpenVPNClient.class));
                    Intent intent = new Intent(SplashActivity.this, OpenVPNClient.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                    startActivity(intent);
                    finish();
                }
            }
        };

        handler.post(runnable);
            /*if (secondsRemaining <= 0) {
                Handler handler = new Handler();

        Runnable runnable = new Runnable() {
            @Override
            public void run() {

                progress++;

                progressBar.setProgress(progress);
                txtPercent.setText(progress + "%");

                if (progress < 100) {
                    handler.postDelayed(this, 30);
                } else {

                    startActivity(new Intent(SplashActivity.this, OpenVPNClient.class));
                    finish();
                }
            }
        };

        handler.post(runnable);
            }*/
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
                ((OpenVPNApplication) application).showAdIfAvailable(SplashActivity.this, () -> {
                    Handler handler = new Handler();

        Runnable runnable = new Runnable() {
            @Override
            public void run() {

                progress++;

                progressBar.setProgress(progress);
                txtPercent.setText(progress + "%");

                if (progress < 100) {
                    handler.postDelayed(this, 30);
                } else {

                    //startActivity(new Intent(SplashActivity.this, OpenVPNClient.class));
                    Intent intent = new Intent(SplashActivity.this, OpenVPNClient.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
                    startActivity(intent);
                    finish();
                }
            }
        };

        handler.post(runnable);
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
    
}