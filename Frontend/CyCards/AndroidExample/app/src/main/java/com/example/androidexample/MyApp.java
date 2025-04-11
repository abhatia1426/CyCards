package com.example.androidexample;

import android.app.Application;

import java.net.CookieHandler;
import java.net.CookieManager;
import java.net.CookiePolicy;

public class MyApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();

        // Install the global CookieManager so Volley + HttpURLConnection use it
        CookieManager cookieManager = new CookieManager();
        cookieManager.setCookiePolicy(CookiePolicy.ACCEPT_ALL);
        CookieHandler.setDefault(cookieManager);
    }
}
