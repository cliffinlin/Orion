package com.android.orion.setting;

import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.android.orion.config.Config;
import com.android.orion.data.Period;
import com.android.orion.database.Stock;
import com.android.orion.provider.QQFinance;
import com.android.orion.provider.SinaFinance;
import com.android.orion.utility.Preferences;

public class Setting {

	public static final String SETTING_PREFERENCE_INIT = "SETTING_PREFERENCE_INIT";

	// K 线数据源。股票基本信息/财务数据仍固定使用 SinaFinance（QQFinance 未实现这些下载）。
	public static final String SETTING_PROVIDER = "SETTING_PROVIDER";
	public static final String SETTING_PROVIDER_DEFAULT = SinaFinance.PROVIDER_NAME;

	public static final String SETTING_PERIOD_ = "SETTING_PERIOD_";

	public static final boolean SETTING_PERIOD_MONTH_DEFAULT = false;
	public static final boolean SETTING_PERIOD_WEEK_DEFAULT = false;
	public static final boolean SETTING_PERIOD_DAY_DEFAULT = true;
	public static final boolean SETTING_PERIOD_MIN120_DEFAULT = true;
	public static final boolean SETTING_PERIOD_MIN90_DEFAULT = true;
	public static final boolean SETTING_PERIOD_MIN60_DEFAULT = true;
	public static final boolean SETTING_PERIOD_MIN30_DEFAULT = true;
	public static final boolean SETTING_PERIOD_MIN15_DEFAULT = true;
	public static final boolean SETTING_PERIOD_MIN5_DEFAULT = true;

	public static final String SETTING_SORT_ORDER_FAVORITE_LIST = "SETTING_SORT_ORDER_FAVORITE_LIST";
	public static final String SETTING_SORT_ORDER_DEAL_LIST = "SETTING_SORT_ORDER_DEAL_LIST";
	public static final String SETTING_SORT_ORDER_FINANCIAL_LIST = "SETTING_SORT_ORDER_FINANCIAL_LIST";
	public static final String SETTING_SORT_ORDER_STOCK_LIST = "SETTING_SORT_ORDER_STOCK_LIST";
	public static final String SETTING_SORT_ORDER_TREND_LIST = "SETTING_SORT_ORDER_TREND_LIST";

	public static final String SETTING_STOCK_FILTER_ENABLED = "SETTING_STOCK_FILTER_ENABLED";
	public static final String SETTING_STOCK_FILTER_FAVORITE = "SETTING_STOCK_FILTER_FAVORITE";
	public static final String SETTING_STOCK_FILTER_HOLD = "SETTING_STOCK_FILTER_HOLD";
	public static final String SETTING_STOCK_FILTER_ROI = "SETTING_STOCK_FILTER_ROI";
	public static final String SETTING_STOCK_FILTER_RATE = "SETTING_STOCK_FILTER_RATE";
	public static final String SETTING_STOCK_FILTER_ROE = "SETTING_STOCK_FILTER_ROE";
	public static final String SETTING_STOCK_FILTER_PE = "SETTING_STOCK_FILTER_PE";
	public static final String SETTING_STOCK_FILTER_PB = "SETTING_STOCK_FILTER_PB";
	public static final String SETTING_STOCK_FILTER_DIVIDEND = "SETTING_STOCK_FILTER_DIVIDEND";
	public static final String SETTING_STOCK_FILTER_YIELD = "SETTING_STOCK_FILTER_YIELD";
	public static final String SETTING_STOCK_FILTER_DIVIDEND_RATIO = "SETTING_STOCK_FILTER_DIVIDEND_RATIO";

	public static final String SETTING_DISPLAY_CANDLE = "SETTING_DISPLAY_CANDLE";
	public static final boolean SETTING_DISPLAY_CANDLE_DEFAULT = false;

	public static final String SETTING_DISPLAY_THUMBNAIL = "SETTING_DISPLAY_THUMBNAIL";
	public static final boolean SETTING_DISPLAY_THUMBNAIL_DEFAULT = false;

	public static final String SETTING_DISPLAY_MAIN_INCOME = "SETTING_DISPLAY_MAIN_INCOME";
	public static final boolean SETTING_DISPLAY_MAIN_INCOME_DEFAULT = true;

	public static final String SETTING_DEBUG_LOG = "SETTING_DEBUG_LOG";
	public static final boolean SETTING_DEBUG_LOG_DEFAULT = true;

	public static final String SETTING_DOWNLOAD_STOCK_TIME_MILLIS_ = "SETTING_DOWNLOAD_STOCK_TIME_MILLIS_";
	public static final String SETTING_DOWNLOAD_STOCK_DATA_TIME_MILLIS_ = "SETTING_DOWNLOAD_STOCK_DATA_TIME_MILLIS_";
	public static final String SETTING_DOWNLOAD_STOCK_HSA_TIME_MILLIS = "SETTING_DOWNLOAD_STOCK_HSA_TIME_MILLIS";
	public static final String SETTING_TDX_DATA_FILE_URI_ = "SETTING_TDX_DATA_FILE_URI_";

	public static final String SETTING_STOCK_DATA_CHANGED_ = "SETTING_STOCK_DATA_CHANGED_";

	private Setting() {
	}

	public static boolean getPreferenceInit() {
		return Preferences.getBoolean(SETTING_PREFERENCE_INIT, false);
	}

	public static void setPreferenceInit(boolean value) {
		Preferences.putBoolean(SETTING_PREFERENCE_INIT, value);
	}

	public static String getProvider() {
		String provider = Preferences.getString(SETTING_PROVIDER, SETTING_PROVIDER_DEFAULT);
		if (!(TextUtils.equals(provider, SinaFinance.PROVIDER_NAME)
				|| TextUtils.equals(provider, QQFinance.PROVIDER_NAME))) {
			provider = SETTING_PROVIDER_DEFAULT;
		}
		return provider;
	}

	public static void setProvider(String provider) {
		if (!(TextUtils.equals(provider, SinaFinance.PROVIDER_NAME)
				|| TextUtils.equals(provider, QQFinance.PROVIDER_NAME))) {
			provider = SETTING_PROVIDER_DEFAULT;
		}
		Preferences.putString(SETTING_PROVIDER, provider);
		applyProvider();
	}

	// 把持久化设置同步到运行时配置；应用启动与设置变更时都要调用。
	public static void applyProvider() {
		Config.klineDataProvider = getProvider();
	}

	public static boolean getPeriod(@NonNull String period) {
		return Preferences.getBoolean(SETTING_PERIOD_ + period.toUpperCase(), false);
	}

	public static void setPeriod(@NonNull String period, boolean value) {
		Preferences.putBoolean(SETTING_PERIOD_ + period.toUpperCase(), value);
	}

	// 日/周/月/min90/min120 的最新一根都从 min5 合成；任一开启就必须下载 min5 原始数据。
	public static boolean shouldDownloadPeriod(@NonNull String period) {
		if (Period.isSynthesizedPeriod(period)) {
			return false;
		}
		if (TextUtils.equals(period, Period.MIN5)) {
			if (getPeriod(Period.MIN5)) {
				return true;
			}
			for (String synthesisPeriod : Period.SYNTHESIS_LATEST_PERIODS) {
				if (getPeriod(synthesisPeriod)) {
					return true;
				}
			}
			return false;
		}
		return getPeriod(period);
	}

	public static boolean getDisplayCandle() {
		return Preferences.getBoolean(SETTING_DISPLAY_CANDLE, SETTING_DISPLAY_CANDLE_DEFAULT);
	}

	public static void setDisplayCandle(boolean value) {
		Preferences.putBoolean(SETTING_DISPLAY_CANDLE, value);
	}

	public static boolean getDisplayThumbnail() {
		return Preferences.getBoolean(SETTING_DISPLAY_THUMBNAIL, SETTING_DISPLAY_THUMBNAIL_DEFAULT);
	}

	public static void setDisplayThumbnail(boolean value) {
		Preferences.putBoolean(SETTING_DISPLAY_THUMBNAIL, value);
	}

	public static boolean getDisplayMainIncome() {
		return Preferences.getBoolean(SETTING_DISPLAY_MAIN_INCOME, SETTING_DISPLAY_MAIN_INCOME_DEFAULT);
	}

	public static void setDisplayMainIncome(boolean value) {
		Preferences.putBoolean(SETTING_DISPLAY_MAIN_INCOME, value);
	}

	public static boolean getDebugLog() {
		return Preferences.getBoolean(SETTING_DEBUG_LOG, SETTING_DEBUG_LOG_DEFAULT);
	}

	public static void setDebugLog(boolean value) {
		Preferences.putBoolean(SETTING_DEBUG_LOG, value);
	}

	public static long getDownloadStockTimeMillis(Stock stock) {
		if (stock == null) {
			return 0;
		}
		return Preferences.getLong(SETTING_DOWNLOAD_STOCK_TIME_MILLIS_ + stock.getSeCodeUpperCase(), 0);
	}

	public static void setDownloadStockTimeMillis(Stock stock, long value) {
		if (stock == null) {
			return;
		}
		Preferences.putLong(SETTING_DOWNLOAD_STOCK_TIME_MILLIS_ + stock.getSeCodeUpperCase(), value);
	}

	public static long getDownloadStockDataTimeMillis(Stock stock) {
		if (stock == null) {
			return 0;
		}
		return Preferences.getLong(SETTING_DOWNLOAD_STOCK_DATA_TIME_MILLIS_ + stock.getSeCodeUpperCase(), 0);
	}

	public static void setDownloadStockDataTimeMillis(Stock stock, long value) {
		if (stock == null) {
			return;
		}
		Preferences.putLong(SETTING_DOWNLOAD_STOCK_DATA_TIME_MILLIS_ + stock.getSeCodeUpperCase(), value);
	}

	public static long getDownloadStockHSATimeMillis() {
		return Preferences.getLong(SETTING_DOWNLOAD_STOCK_HSA_TIME_MILLIS, 0);
	}

	public static void setDownloadStockHSATimeMillis(long value) {
		Preferences.putLong(SETTING_DOWNLOAD_STOCK_HSA_TIME_MILLIS, value);
	}

	public static String getTdxDataFileUri(Stock stock) {
		if (stock == null) {
			return "";
		}
		return Preferences.getString(SETTING_TDX_DATA_FILE_URI_ + stock.getSeCodeUpperCase(), "");
	}

	public static void setTdxDataFileUri(Stock stock, String value) {
		if (stock == null) {
			return;
		}
		Preferences.putString(SETTING_TDX_DATA_FILE_URI_ + stock.getSeCodeUpperCase(), value);
	}

	public static boolean getStockDataChanged(Stock stock) {
		if (stock == null) {
			return false;
		}
		return Preferences.getBoolean(SETTING_STOCK_DATA_CHANGED_ + stock.getSeCodeUpperCase(), false);
	}

	public static void setStockDataChanged(Stock stock, boolean value) {
		if (stock == null) {
			return;
		}
		Preferences.putBoolean(SETTING_STOCK_DATA_CHANGED_ + stock.getSeCodeUpperCase(), value);
	}
}
