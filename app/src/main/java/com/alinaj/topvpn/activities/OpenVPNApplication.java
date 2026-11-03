package com.alinaj.topvpn.activities;

import android.app.Activity;
import android.app.AlarmManager;
import android.app.Application;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleObserver;
import androidx.lifecycle.OnLifecycleEvent;
import androidx.lifecycle.ProcessLifecycleOwner;
import android.content.SharedPreferences;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.appopen.AppOpenAd;
import com.google.android.gms.ads.initialization.InitializationStatus;
import com.google.android.gms.ads.initialization.OnInitializationCompleteListener;
import com.alinaj.topvpn.openconnect.core.ProfileManager;
import com.alinaj.topvpn.R;
import com.alinaj.topvpn.interfaces.*;
import com.alinaj.topvpn.utils.ConfigUtil;
import com.alinaj.topvpn.v2ray.V2rayController;
import com.tencent.mmkv.MMKV;
import com.alinaj.topvpn.AppOpenAdManager;
import java.util.Date;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class OpenVPNApplication extends Application {

    private static final String TAG = "OpenVPNApplication";
    private AppOpenAdManager appOpenAdManager;
    public static Context context;
    private static SharedPreferences privateSharedPreferences;
    private static SharedPreferences defaultSharedPreferences;
    private final ExecutorService initExecutor = Executors.newSingleThreadExecutor();
    private static final String PREF_LAST_VERSION = "pref_last_version";
    static boolean firstRun = false;
    private static final String PREFS_GERAL = "HarlieApplication";
	private static OnByteCountListener mOnByCountListener;
	
	@Override
    public void onCreate() {
        super.onCreate();
        context = getApplicationContext();
        setupCrashHandler();
        try {
            MMKV.initialize(this);
        } catch (Throwable t) {
            Log.e(TAG, "MMKV init failed", t);
        }
        SharedPreferences prefs = PreferenceManager.getDefaultSharedPreferences(this);
        appOpenAdManager = new AppOpenAdManager(this);
       /* appOpenAdManager = new AppOpenAdManager(this);
		this.registerActivityLifecycleCallbacks(this);
		ProcessLifecycleOwner.get().getLifecycle().addObserver(this);
        appOpenAdManager = new AppOpenAdManager();
        initializeLibrariesAsync();*/
    }
    
    public void loadAd(@NonNull Activity activity) {
        appOpenAdManager.loadAd(activity);
    }

    public void showAdIfAvailable(@NonNull Activity activity, @NonNull OnShowAdCompleteListener onShowAdCompleteListener) {
        appOpenAdManager.showAdIfAvailable(activity, onShowAdCompleteListener);
    }

    public interface OnShowAdCompleteListener {
        void onShowAdComplete();
    }

   /* private void initializeLibrariesAsync() {
        initExecutor.execute(() -> {
            try {
                MobileAds.initialize(this);
            } catch (Throwable t) {
                Log.e(TAG, "MobileAds init failed", t);
            }

            try {
                System.loadLibrary("openconnect");
                System.loadLibrary("stoken");
            } catch (Throwable t) {
                Log.e(TAG, "Native libs load failed", t);
            }

            try {
                ProfileManager.init(this);
            } catch (Throwable t) {
                Log.e(TAG, "ProfileManager init failed", t);
            }

            try {
                V2rayController.init(this, R.drawable.ic_launcher, getString(R.string.app));
            } catch (Throwable t) {
                Log.e(TAG, "V2rayController init failed", t);
            }
        });
    }*/

    private void setupCrashHandler() {
        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            String stackTrace = Log.getStackTraceString(throwable);
            Intent intent = new Intent(getApplicationContext(), ExceptionActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            intent.putExtra("error", stackTrace);

            PendingIntent pendingIntent = PendingIntent.getActivity(
                    getApplicationContext(),
                    0,
                    intent,
                    PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);

            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null) {
                alarmManager.set(AlarmManager.RTC, System.currentTimeMillis() + 200, pendingIntent);
            } else {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
            }

            android.os.Process.killProcess(android.os.Process.myPid());
            System.exit(10);
        });
    }

	public static void setByteCountListener(OnByteCountListener OnByCountListener)
	{
		mOnByCountListener = OnByCountListener;
	}
	public static void updateByteCount(long in, long out)
	{
		if (mOnByCountListener != null) {
			mOnByCountListener.onByteCount(in, out);
		}
	}
    public static String resString(int res_id) {
        return context.getString(res_id);
    }
    

}

