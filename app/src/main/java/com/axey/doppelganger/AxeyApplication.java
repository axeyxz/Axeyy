package com.axey.doppelganger;

import android.app.Application;
import android.content.Context;
import android.util.Log;

import com.lody.virtual.client.core.VirtualCore;
import com.lody.virtual.client.stub.VASettings;

/**
 * Application bootstrap for the embedded VirtualApp engine.
 * Engine initialization is intentionally gated on the engine module being
 * present at build time, so the dashboard-only build remains launchable.
 */
public final class AxeyApplication extends Application {
    private static final String TAG = "AxeyApplication";
    private static volatile boolean engineReady;

    public static boolean isEngineReady() {
        return engineReady;
    }

    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base);
        try {
            VASettings.ENABLE_IO_REDIRECT = true;
            VASettings.ENABLE_INNER_SHORTCUT = false;
            VirtualCore.get().startup(base);
        } catch (Throwable error) {
            Log.e(TAG, "Virtualization engine startup failed", error);
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        try {
            VirtualCore core = VirtualCore.get();
            core.initialize(new VirtualCore.VirtualInitializer() {
                @Override public void onMainProcess() { }
                @Override public void onVirtualProcess() { }
                @Override public void onServerProcess() { }
                @Override public void onChildProcess() { }
            });
            engineReady = true;
        } catch (Throwable error) {
            Log.e(TAG, "Virtualization engine process initialization failed", error);
        }
    }
}
