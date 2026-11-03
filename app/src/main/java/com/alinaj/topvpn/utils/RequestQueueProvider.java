package com.alinaj.topvpn.utils;

import android.content.Context;

import com.android.volley.RequestQueue;
import com.android.volley.toolbox.Volley;

/**
 * Provides a lazily initialized singleton Volley RequestQueue.
 */
public final class RequestQueueProvider {

    private static volatile RequestQueue requestQueue;

    private RequestQueueProvider() {
    }

    public static RequestQueue getRequestQueue(Context context) {
        if (requestQueue == null) {
            synchronized (RequestQueueProvider.class) {
                if (requestQueue == null) {
                    Context appContext = context.getApplicationContext();
                    requestQueue = Volley.newRequestQueue(appContext);
                }
            }
        }
        return requestQueue;
    }
}
