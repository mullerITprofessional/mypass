package com.privatevault.app

import android.app.Activity
import android.app.Application
import android.os.Bundle
import com.privatevault.app.di.ServiceLocator

class PrivateVaultApp : Application(), Application.ActivityLifecycleCallbacks {

    private var runningActivities = 0

    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
        registerActivityLifecycleCallbacks(this)
    }

    override fun onActivityStarted(activity: Activity) {
        if (runningActivities == 0) {
            // App came to foreground
            ServiceLocator.sessionManager.checkAutoLockCondition()
        }
        runningActivities++
    }

    override fun onActivityStopped(activity: Activity) {
        runningActivities--
        if (runningActivities == 0) {
            // App went to background
            ServiceLocator.sessionManager.onAppBackgrounded()
        }
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
    override fun onActivityResumed(activity: Activity) {}
    override fun onActivityPaused(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {}
}
