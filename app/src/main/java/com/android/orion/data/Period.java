package com.android.orion.data;

import android.database.Cursor;
import android.text.TextUtils;
import android.util.ArrayMap;

import com.android.orion.database.DatabaseContract;
import com.android.orion.database.StockData;
import com.android.orion.database.StockRadar;
import com.android.orion.database.StockTrend;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Period {
	public static final int MONTH_IN_MINUTES = 7200;
	public static final int WEEK_IN_MINUTES = 1680;
	public static final int DAY_IN_MINUTES = 240;
	public static final int MIN120_IN_MINUTES = 120;
	public static final int MIN90_IN_MINUTES = 90;
	public static final int MIN60_IN_MINUTES = 60;
	public static final int MIN30_IN_MINUTES = 30;
	public static final int MIN15_IN_MINUTES = 15;
	public static final int MIN5_IN_MINUTES = 5;

	public static final String MONTH = "month";
	public static final String WEEK = "week";
	public static final String DAY = "day";
	public static final String MIN120 = "min120";
	public static final String MIN90 = "min90";
	public static final String MIN60 = "min60";
	public static final String MIN30 = "min30";
	public static final String MIN15 = "min15";
	public static final String MIN5 = "min5";

	public static final String[] PERIODS = {MONTH, WEEK, DAY, MIN120, MIN90, MIN60, MIN30, MIN15, MIN5};
	public static final String[] PERIODS_R = {MIN5, MIN15, MIN30, MIN60, MIN90, MIN120, DAY, WEEK, MONTH};

	// 这些周期的最新一根统一由 min5 合成。历史部分：日/周/月来自行情接口；
	// min15/min30/min60/min90/min120 全部由 min5 合成，不再直接下载。
	public static final String[] SYNTHESIS_LATEST_PERIODS =
			{MONTH, WEEK, DAY, MIN120, MIN90, MIN60, MIN30, MIN15};

	// 老版本（database version 1）持久化的等级/趋势字符串只有 7 位，且 min120/min90 尚未插入。
	// 读取时必须按老顺序解析，否则原有 target level 会整体错位。
	private static final String[] LEGACY_PERIODS = {MONTH, WEEK, DAY, MIN60, MIN30, MIN15, MIN5};
	private static final Set<String> PERIOD_SET = new HashSet<>(Arrays.asList(PERIODS));
	private static final Set<String> MINUTE_PERIOD_SET = new HashSet<>(Arrays.asList(MIN120, MIN90, MIN60, MIN30, MIN15, MIN5));
	private static final Map<String, Integer> PERIOD_IN_MINUTES_MAP = new HashMap<String, Integer>() {{
		put(MONTH, MONTH_IN_MINUTES);
		put(WEEK, WEEK_IN_MINUTES);
		put(DAY, DAY_IN_MINUTES);
		put(MIN120, MIN120_IN_MINUTES);
		put(MIN90, MIN90_IN_MINUTES);
		put(MIN60, MIN60_IN_MINUTES);
		put(MIN30, MIN30_IN_MINUTES);
		put(MIN15, MIN15_IN_MINUTES);
		put(MIN5, MIN5_IN_MINUTES);
	}};

	public String mName = "";
	public byte[] mThumbnail;
	public int mShortLevel = StockTrend.LEVEL_NONE;
	public int mMediumLevel = StockTrend.LEVEL_NONE;
	public int mLongLevel = StockTrend.LEVEL_NONE;
	public String mTrend = StockTrend.TREND_NONE;
	public Radar[] mRadar = new Radar[StockTrend.LEVELS.length];

	public ArrayMap<String, StockRadar> mStockRadarMap = new ArrayMap<>();
	public ArrayList<ArrayList<StockData>> mVertexLists = new ArrayList<>();
	public ArrayList<ArrayList<StockData>> mStockDataLists = new ArrayList<>();
	public ArrayList<ArrayList<StockTrend>> mStockTrendLists = new ArrayList<>();

	public Period(String name) {
		mName = name;

		for (int i = 0; i < StockTrend.LEVELS.length; i++) {
			mVertexLists.add(new ArrayList<>());
		}
		for (int i = 0; i < StockTrend.LEVELS.length; i++) {
			mStockDataLists.add(new ArrayList<>());
		}
		for (int i = 0; i < StockTrend.LEVELS.length; i++) {
			mStockTrendLists.add(new ArrayList<>());
		}
	}

	public static int getPeriodInMinutes(String period) {
		int result = 0;

		if (TextUtils.isEmpty(period)) {
			return result;
		}

		if (PERIOD_IN_MINUTES_MAP.containsKey(period)) {
			result = PERIOD_IN_MINUTES_MAP.get(period);
		}

		return result;
	}

	public static boolean isMinutePeriod(String period) {
		if (TextUtils.isEmpty(period)) {
			return false;
		}
		return MINUTE_PERIOD_SET.contains(period);
	}

	// 这些分钟周期统一由 5 分钟数据合成，不直接下载历史数据。
	public static boolean isSynthesizedPeriod(String period) {
		return TextUtils.equals(period, MIN120)
				|| TextUtils.equals(period, MIN90)
				|| TextUtils.equals(period, MIN60)
				|| TextUtils.equals(period, MIN30)
				|| TextUtils.equals(period, MIN15);
	}

	public static int indexOf(String period) {
		return indexOf(period, PERIODS);
	}

	private static int indexOf(String period, String[] periods) {
		int index = 0;
		if (TextUtils.isEmpty(period) || periods == null) {
			return index;
		}

		for (int i = 0; i < periods.length; i++) {
			if (TextUtils.equals(period, periods[i])) {
				index = i;
				break;
			}
		}
		return index;
	}

	public ArrayMap<String, StockRadar> getStockRadarMap() {
		return mStockRadarMap;
	}

	public ArrayList<StockData> getStockDataList(int level) {
		return mStockDataLists.get(level);
	}

	public ArrayList<StockTrend> getStockTrendList(int level) {
		return mStockTrendLists.get(level);
	}

	public ArrayList<StockData> getVertexList(int level) {
		return mVertexLists.get(level);
	}

	public byte[] getThumbnail() {
		return mThumbnail;
	}

	public void setThumbnail(byte[] thumbnail) {
		mThumbnail = thumbnail;
	}

	public void setThumbnail(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}
		setThumbnail(cursor.getBlob(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_PERIOD_THUMBNAIL(mName))));
	}

	public int getShortLevel() {
		return mShortLevel;
	}

	public void setShortLevel(int level) {
		mShortLevel = level;
	}

	public void setShortLevel(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		String levelString = cursor.getString(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_SHORT_LEVEL));

		setShortLevel(fromLevelString(levelString));
	}

	public int getMediumLevel() {
		return mMediumLevel;
	}

	public void setMediumLevel(int level) {
		mMediumLevel = level;
	}

	public void setMediumLevel(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		String levelString = cursor.getString(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_MEDIUM_LEVEL));

		setMediumLevel(fromLevelString(levelString));
	}

	public int getLongLevel() {
		return mLongLevel;
	}

	public void setLongLevel(int level) {
		mLongLevel = level;
	}

	public void setLongLevel(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		String levelString = cursor.getString(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_LONG_LEVEL));

		setLongLevel(fromLevelString(levelString));
	}

	public int fromLevelString(String levelString) {
		int result = 0;
		if (TextUtils.isEmpty(levelString)) {
			return result;
		}

		int index;
		if (levelString.length() == PERIODS.length) {
			index = indexOf(mName);
		} else if (levelString.length() == LEGACY_PERIODS.length) {
			index = indexOf(mName, LEGACY_PERIODS);
			// 老数据里没有 min120/min90，按“无目标级别”处理。
			if (!TextUtils.equals(mName, LEGACY_PERIODS[index])) {
				return result;
			}
		} else {
			return result;
		}

		try {
			result = Integer.parseInt(levelString.substring(index, index + 1));
		} catch (NumberFormatException e) {
			result = 0;
		}
		return result;
	}

	public String getTrend() {
		return mTrend;
	}

	public void setTrend(String trend) {
		mTrend = trend;
	}

	public void setTrend(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		String trendString = cursor.getString(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_TREND));

		setTrend(fromTrendString(trendString));
	}

	public String fromTrendString(String trendString) {
		String result = StockTrend.TREND_NONE;
		if (TextUtils.isEmpty(trendString)) {
			return result;
		}

		int index;
		if (trendString.length() == PERIODS.length) {
			index = indexOf(mName);
		} else if (trendString.length() == LEGACY_PERIODS.length) {
			index = indexOf(mName, LEGACY_PERIODS);
			if (!TextUtils.equals(mName, LEGACY_PERIODS[index])) {
				return result;
			}
		} else {
			return result;
		}

		return trendString.substring(index, index + 1);
	}

	public Radar getRadar(int level) {
		return mRadar[level];
	}

	public void setRadar(int level, Radar radar) {
		mRadar[level] = radar;
	}

	public static final String fromColumnName(String columnName) {
		String result = "";
		if (TextUtils.isEmpty(columnName)) {
			return result;
		}
		String[] strings = columnName.split("_");
		if (strings == null || strings.length < 2) {
			return result;
		}
		String period = strings[0];
		if (PERIOD_SET.contains(period)) {
			result = period;
		}
		return result;
	}
}
