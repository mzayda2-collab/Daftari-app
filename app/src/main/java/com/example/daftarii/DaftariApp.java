package com.example.daftarii;

import android.app.Activity;
import android.app.Application;
import android.os.Bundle;
import android.os.SystemClock;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.daftarii.logic.AppLock;

/** بيعدّ الشاشات الظاهرة، عشان AppLock يعرف إيمتى المستخدم طلع من التطبيق ورجع. */
public class DaftariApp extends Application {

    public static final AppLock LOCK = new AppLock();

    @Override
    public void onCreate() {
        super.onCreate();
        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            @Override
            public void onActivityStarted(@NonNull Activity a) {
                LOCK.onScreenStarted(SystemClock.elapsedRealtime());
            }

            @Override
            public void onActivityStopped(@NonNull Activity a) {
                LOCK.onScreenStopped(SystemClock.elapsedRealtime(), a.isChangingConfigurations());
            }

            @Override public void onActivityCreated(@NonNull Activity a, @Nullable Bundle state) {}
            @Override public void onActivityResumed(@NonNull Activity a) {}
            @Override public void onActivityPaused(@NonNull Activity a) {}
            @Override public void onActivitySaveInstanceState(@NonNull Activity a, @NonNull Bundle out) {}
            @Override public void onActivityDestroyed(@NonNull Activity a) {}
        });
    }
}
