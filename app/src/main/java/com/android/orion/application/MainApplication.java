package com.android.orion.application;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.os.Bundle;
import android.os.Environment;

import com.android.orion.config.Config;
import com.android.orion.setting.Setting;
import com.android.orion.utility.Logger;
import com.android.orion.utility.Utility;

public class MainApplication extends Application {

	public static Context mContext;
	private static MainApplication mInstance;
	Logger Log;
	int mActivityStartedCounter = 0;
	long mBackgroundTimeMillis = 0;

	public static Context getContext() {
		return mContext;
	}

	public static MainApplication getInstance() {
		return mInstance;
	}

	@Override
	public void onCreate() {
		super.onCreate();

		mContext = getApplicationContext();
		mInstance = this;
		Log = Logger.getLogger();

		// 在任何页面/服务读取 Config 之前加载用户选择的 K 线数据源。
		Setting.applyProvider();

		java.io.File appDir = getExternalFilesDir(null);
		if (appDir != null) {
			Utility.createDirectory(appDir.getAbsolutePath());
		}
		registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
			@Override
			public void onActivityCreated(Activity activity, Bundle savedInstanceState) {

			}

			@Override
			public void onActivityStarted(Activity activity) {
				mActivityStartedCounter++;
//				Log.d("mActivityStartedCounter=" + mActivityStartedCounter);
				if (mActivityStartedCounter > 0) {
					mBackgroundTimeMillis = 0;
				}
			}

			@Override
			public void onActivityResumed(Activity activity) {

			}

			@Override
			public void onActivityPaused(Activity activity) {

			}

			@Override
			public void onActivityStopped(Activity activity) {
				mActivityStartedCounter--;
//				Log.d("mActivityStartedCounter=" + mActivityStartedCounter);
				if (mActivityStartedCounter == 0) {
					mBackgroundTimeMillis = System.currentTimeMillis();
				}
			}

			@Override
			public void onActivitySaveInstanceState(Activity activity, Bundle outState) {

			}

			@Override
			public void onActivityDestroyed(Activity activity) {

			}
		});
	}
}
