package com.android.orion.provider;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.Message;
import android.os.PowerManager;
import android.os.Process;
import android.text.TextUtils;
import android.util.ArrayMap;

import androidx.annotation.NonNull;

import com.android.orion.analyzer.StockAnalyzer;
import com.android.orion.application.MainApplication;
import com.android.orion.config.Config;
import com.android.orion.data.Period;
import com.android.orion.database.DatabaseContract;
import com.android.orion.database.Stock;
import com.android.orion.database.StockData;
import com.android.orion.database.TDXData;
import com.android.orion.interfaces.AnalyzeListener;
import com.android.orion.interfaces.DownloadListener;
import com.android.orion.interfaces.IStockDataProvider;
import com.android.orion.interfaces.StockListener;
import com.android.orion.manager.StockDatabaseManager;
import com.android.orion.manager.StockManager;
import com.android.orion.manager.StockNotificationManager;
import com.android.orion.service.StockService;
import com.android.orion.constant.Constant;
import com.android.orion.setting.Setting;
import com.android.orion.utility.Logger;
import com.android.orion.utility.Market;
import com.android.orion.utility.Utility;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.Collections;

import okhttp3.OkHttpClient;

public class StockDataProvider implements StockListener, IStockDataProvider {

	public static final int MESSAGE_TYPE_DOWNLOAD = 100;
	public static final int MESSAGE_TYPE_ANALYZE = 200;
	public static final int RESULT_SUCCESS = 1;
	public static final int RESULT_NONE = 0;
	public static final int RESULT_FAILED = -1;
	public static final int SEND_MESSAGE_DELAY_DOWNLOAD = 500;
	public static final int SEND_MESSAGE_DELAY_ANALYZE = 500;

	protected static volatile IStockDataProvider mInstance;
	ArrayMap<String, Stock> mStockArrayMap = new ArrayMap<>();
	Context mContext = MainApplication.getContext();
	StockAnalyzer mStockAnalyzer = StockAnalyzer.getInstance();
	StockDatabaseManager mStockDatabaseManager = StockDatabaseManager.getInstance();
	OkHttpClient mOkHttpClient = new OkHttpClient();

	PowerManager mPowerManager;
	PowerManager.WakeLock mWakeLock;
	HandlerThread mHandlerThread;
	ServiceHandler mHandler;

	ArrayList<AnalyzeListener> mAnalyzeListenerList = new ArrayList<>();
	ArrayList<DownloadListener> mDownloadListenerList = new ArrayList<>();

	Logger Log = Logger.getLogger();

	public StockDataProvider() {
		mPowerManager = (PowerManager) mContext
				.getSystemService(Context.POWER_SERVICE);
		mWakeLock = mPowerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK,
				Config.TAG + ":" + StockDataProvider.class.getSimpleName());
		mHandlerThread = new HandlerThread(StockDataProvider.class.getSimpleName(),
				Process.THREAD_PRIORITY_LOWEST);
		mHandlerThread.start();
		mHandler = new ServiceHandler(mHandlerThread.getLooper());

		StockManager.getInstance().registerStockListener(this);
	}

	public static IStockDataProvider getInstance() {
		if (TextUtils.equals(Config.stockDataProvider, SinaFinance.PROVIDER_NAME)) {
			mInstance = SinaFinance.getInstance();
		} else {
			if (mInstance == null) {
				synchronized (StockDataProvider.class) {
					if (mInstance == null) {
						mInstance = new StockDataProvider();
					}
				}
			}
		}
		return mInstance;
	}

	@NonNull
	public static ArrayList<String> getDatetimeMin60List() {
		ArrayList<String> datetimeList = new ArrayList<>();
		datetimeList.add("10:30:00");
		datetimeList.add("11:30:00");
		datetimeList.add("14:00:00");
		datetimeList.add("15:00:00");
		return datetimeList;
	}

	@NonNull
	public static ArrayList<String> getDatetimeMinL30ist() {
		ArrayList<String> datetimeList = new ArrayList<>();
		datetimeList.add("10:00:00");
		datetimeList.add("10:30:00");
		datetimeList.add("11:00:00");
		datetimeList.add("11:30:00");
		datetimeList.add("13:30:00");
		datetimeList.add("14:00:00");
		datetimeList.add("14:30:00");
		datetimeList.add("15:00:00");
		return datetimeList;
	}

	@NonNull
	public static ArrayList<String> getDatetimeMin15List() {
		ArrayList<String> datetimeList = new ArrayList<>();
		datetimeList.add("09:45:00");
		datetimeList.add("10:00:00");
		datetimeList.add("10:15:00");
		datetimeList.add("10:30:00");
		datetimeList.add("10:45:00");
		datetimeList.add("11:00:00");
		datetimeList.add("11:15:00");
		datetimeList.add("11:30:00");
		datetimeList.add("13:15:00");
		datetimeList.add("13:30:00");
		datetimeList.add("13:45:00");
		datetimeList.add("14:00:00");
		datetimeList.add("14:15:00");
		datetimeList.add("14:30:00");
		datetimeList.add("14:45:00");
		datetimeList.add("15:00:00");
		return datetimeList;
	}

	@NonNull
	public static ArrayList<String> getDatetimeMin90List() {
		ArrayList<String> datetimeList = new ArrayList<>();
		datetimeList.add("11:00:00");
		datetimeList.add("14:00:00");
		datetimeList.add("15:00:00");
		return datetimeList;
	}

	@NonNull
	public static ArrayList<String> getDatetimeMin120List() {
		ArrayList<String> datetimeList = new ArrayList<>();
		datetimeList.add("11:30:00");
		datetimeList.add("15:00:00");
		return datetimeList;
	}

	private static int getMin5BarCount(String period, String time) {
		if (TextUtils.equals(period, Period.MIN120)) {
			return Period.MIN120_IN_MINUTES / Period.MIN5_IN_MINUTES;
		}
		if (TextUtils.equals(period, Period.MIN90)) {
			return TextUtils.equals(time, "15:00:00")
					? 12 : Period.MIN90_IN_MINUTES / Period.MIN5_IN_MINUTES;
		}
		if (TextUtils.equals(period, Period.MIN60)) {
			return Period.MIN60_IN_MINUTES / Period.MIN5_IN_MINUTES;
		}
		if (TextUtils.equals(period, Period.MIN30)) {
			return Period.MIN30_IN_MINUTES / Period.MIN5_IN_MINUTES;
		}
		if (TextUtils.equals(period, Period.MIN15)) {
			return Period.MIN15_IN_MINUTES / Period.MIN5_IN_MINUTES;
		}
		return 0;
	}

	@Override
	public void onDestroy() {
		releaseWakeLock();
		for (Stock stock : mStockArrayMap.values()) {
			removeDownloadMessage(stock);
			mStockArrayMap.remove(stock.getCode());
		}
		if (mHandlerThread != null && mHandlerThread.isAlive()) {
			mHandlerThread.quitSafely();
			mHandlerThread = null;
		}
	}

	@Override
	public void registerAnalyzeListener(AnalyzeListener listener) {
		if (listener == null) {
			return;
		}
		if (!mAnalyzeListenerList.contains(listener)) {
			mAnalyzeListenerList.add(listener);
		}
	}

	@Override
	public void unRegisterAnalyzeListener(AnalyzeListener listener) {
		mAnalyzeListenerList.remove(listener);
	}

	@Override
	public void registerDownloadListener(DownloadListener listener) {
		if (listener == null) {
			return;
		}
		if (!mDownloadListenerList.contains(listener)) {
			mDownloadListenerList.add(listener);
		}
	}

	@Override
	public void unRegisterDownloadListener(DownloadListener listener) {
		mDownloadListenerList.remove(listener);
	}

	void onAnalyzeStart(String stockCode) {
		for (AnalyzeListener listener : mAnalyzeListenerList) {
			listener.onAnalyzeStart(stockCode);
		}
	}

	void onAnalyzeFinish(String stockCode) {
		for (AnalyzeListener listener : mAnalyzeListenerList) {
			listener.onAnalyzeFinish(stockCode);
		}
	}

	void onDownloadStart(String stockCode) {
		for (DownloadListener listener : mDownloadListenerList) {
			listener.onDownloadStart(stockCode);
		}
	}

	void onDownloadComplete(String stockCode) {
		for (DownloadListener listener : mDownloadListenerList) {
			listener.onDownloadComplete(stockCode);
		}
	}

	public void acquireWakeLock() {
		if (!mWakeLock.isHeld()) {
			mWakeLock.acquire(Config.wakelockTimeout);
			Log.d("mWakeLock acquired.");
		}
	}

	public void releaseWakeLock() {
		if (mWakeLock.isHeld()) {
			mWakeLock.release();
			Log.d("mWakeLock released.");
		}
	}

	public void fixContentValuesList(StockData stockData, ArrayList<ContentValues> contentValuesList) {
		if (stockData == null || contentValuesList == null) {
			return;
		}

		int size = contentValuesList.size();
		int n = 0;

		switch (stockData.getPeriod()) {
			case Period.MIN120:
				n = size - Config.HISTORY_LENGTH_MIN120;
				break;
			case Period.MIN90:
				n = size - Config.HISTORY_LENGTH_MIN90;
				break;
			case Period.MIN5:
				n = size - Config.HISTORY_LENGTH_MIN5;
				break;
			case Period.MIN15:
				n = size - Config.HISTORY_LENGTH_MIN15;
				break;
			case Period.MIN30:
				n = size - Config.HISTORY_LENGTH_MIN30;
				break;
			case Period.MIN60:
				n = size - Config.HISTORY_LENGTH_MIN60;
				break;
			default:
				break;
		}

		for (int i = 0; i < n; i++) {
			contentValuesList.remove(0);
		}
	}

	private ArrayList<StockData> loadMin5ListForSynthesis(Stock stock) {
		ArrayList<StockData> result = new ArrayList<>();
		if (stock == null) {
			return result;
		}

		ArrayMap<String, StockData> min5Map = new ArrayMap<>();

		Cursor cursor = null;
		try {
			String selection = DatabaseContract.SELECTION_STOCK_PERIOD(
					stock.getSE(), stock.getCode(), Period.MIN5);
			cursor = mStockDatabaseManager.queryStockData(selection, null,
					DatabaseContract.ORDER_DATE_TIME_ASC);
			if (cursor != null && cursor.moveToFirst()) {
				do {
					StockData bar = new StockData(cursor);
					if (bar.getCandle().isEmpty()) {
						continue;
					}
					String key = bar.getDateTime();
					if (!min5Map.containsKey(key)) {
						min5Map.put(key, bar);
					}
				} while (cursor.moveToNext());
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			mStockDatabaseManager.closeCursor(cursor);
		}

		ArrayList<String> contentList = new ArrayList<>();
		mStockDatabaseManager.getTDXDataContentList(stock, Period.MIN5, contentList);
		for (String content : contentList) {
			if (TextUtils.isEmpty(content)) {
				continue;
			}
			StockData bar = new StockData();
			if (bar.fromTDXContent(content) == null || bar.getCandle().isEmpty()) {
				continue;
			}
			bar.setPeriod(Period.MIN5);
			bar.setSE(stock.getSE());
			bar.setCode(stock.getCode());
			bar.setName(stock.getName());
			String key = bar.getDateTime();
			if (!min5Map.containsKey(key)) {
				min5Map.put(key, bar);
			}
		}

		result.addAll(min5Map.values());
		Collections.sort(result, StockData.comparator);
		if (result.size() > Config.HISTORY_LENGTH_MIN5) {
			result.subList(0, result.size() - Config.HISTORY_LENGTH_MIN5).clear();
		}
		return result;
	}

	void synthesizeDerivedMinuteData(Stock stock) {
		if (stock == null) {
			return;
		}

		String[] minutePeriods = {
				Period.MIN120, Period.MIN90, Period.MIN60, Period.MIN30, Period.MIN15
		};
		ArrayMap<String, ArrayList<StockData>> synthesizedMap = new ArrayMap<>();
		ArrayMap<String, ArrayList<String>> closeTimesMap = new ArrayMap<>();
		for (String period : minutePeriods) {
			if (Setting.getPeriod(period)) {
				synthesizedMap.put(period, new ArrayList<StockData>());
				closeTimesMap.put(period, getDerivedBarCloseTimes(period));
			}
		}
		if (synthesizedMap.isEmpty()) {
			return;
		}

		try {
			ArrayList<StockData> allMin5 = loadMin5ListForSynthesis(stock);
			if (allMin5.isEmpty()) {
				return;
			}

			ArrayList<StockData> growingMin5List = new ArrayList<>();
			for (StockData stockDataMin5 : allMin5) {
				growingMin5List.add(stockDataMin5);

				for (String period : minutePeriods) {
					ArrayList<String> closeTimes = closeTimesMap.get(period);
					if (closeTimes == null || !closeTimes.contains(stockDataMin5.getTime())) {
						continue;
					}
					int count = getMin5BarCount(period, stockDataMin5.getTime());
					if (count <= 0) {
						continue;
					}
					StockData merged = mergeStockDataMin(growingMin5List, count);
					if (merged != null) {
						initMergedStockData(stock, merged, period);
						synthesizedMap.get(period).add(merged);
					}
				}
			}

			for (String period : minutePeriods) {
				saveSynthesizedStockData(stock, period, synthesizedMap.get(period));
			}
			Setting.setStockDataChanged(stock, true);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	void synthesizeLatestBarsFromMin5(Stock stock) {
		if (stock == null) {
			return;
		}

		try {
			ArrayList<StockData> allMin5 = loadMin5ListForSynthesis(stock);
			if (allMin5.isEmpty()) {
				return;
			}

			StockData lastMin5 = allMin5.get(allMin5.size() - 1);
			for (String period : Period.SYNTHESIS_LATEST_PERIODS) {
				if (!Setting.getPeriod(period)) {
					continue;
				}
				StockData latest = buildLatestBarFromMin5(stock, allMin5, period, lastMin5);
				if (latest != null) {
					mStockDatabaseManager.upsertStockData(latest);
				}
			}
			Setting.setStockDataChanged(stock, true);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private StockData buildLatestBarFromMin5(Stock stock, ArrayList<StockData> allMin5,
	                                          String period, StockData lastMin5) {
		String closeTime = "";
		if (Period.isMinutePeriod(period)) {
			closeTime = getDerivedBarCloseTime(period, lastMin5.getTime());
			if (TextUtils.isEmpty(closeTime)) {
				return null;
			}
		}

		ArrayList<StockData> bucketList = new ArrayList<>();
		for (int i = allMin5.size() - 1; i >= 0; i--) {
			StockData bar = allMin5.get(i);
			if (!isInLatestBucket(period, bar, lastMin5, closeTime)) {
				break;
			}
			bucketList.add(bar);
		}
		if (bucketList.isEmpty()) {
			return null;
		}
		Collections.reverse(bucketList);

		StockData merged = mergeStockDataMin(bucketList, bucketList.size());
		if (merged == null || merged.getCandle().isEmpty()) {
			return null;
		}
		merged.setDate(lastMin5.getDate());
		merged.setTime(closeTime);
		initMergedStockData(stock, merged, period);
		return merged;
	}

	private boolean isInLatestBucket(String period, StockData bar, StockData lastMin5,
	                                  String closeTime) {
		if (Period.isMinutePeriod(period)) {
			return TextUtils.equals(bar.getDate(), lastMin5.getDate())
					&& TextUtils.equals(getDerivedBarCloseTime(period, bar.getTime()), closeTime);
		}
		if (TextUtils.equals(period, Period.DAY)) {
			return TextUtils.equals(bar.getDate(), lastMin5.getDate());
		}
		if (TextUtils.equals(period, Period.WEEK)) {
			return TextUtils.equals(bar.getYear(), lastMin5.getYear())
					&& TextUtils.equals(bar.getWeek(), lastMin5.getWeek());
		}
		if (TextUtils.equals(period, Period.MONTH)) {
			return TextUtils.equals(bar.getYear(), lastMin5.getYear())
					&& TextUtils.equals(bar.getMonth(), lastMin5.getMonth());
		}
		return false;
	}

	private static ArrayList<String> getDerivedBarCloseTimes(String period) {
		if (TextUtils.equals(period, Period.MIN120)) {
			return getDatetimeMin120List();
		}
		if (TextUtils.equals(period, Period.MIN90)) {
			return getDatetimeMin90List();
		}
		if (TextUtils.equals(period, Period.MIN60)) {
			return getDatetimeMin60List();
		}
		if (TextUtils.equals(period, Period.MIN30)) {
			return getDatetimeMinL30ist();
		}
		if (TextUtils.equals(period, Period.MIN15)) {
			return getDatetimeMin15List();
		}
		return null;
	}

	private static String getDerivedBarCloseTime(String period, String time) {
		if (TextUtils.isEmpty(time)) {
			return "";
		}
		ArrayList<String> closeTimes = getDerivedBarCloseTimes(period);
		if (closeTimes == null || closeTimes.isEmpty()) {
			return "";
		}
		for (String closeTime : closeTimes) {
			if (time.compareTo(closeTime) <= 0) {
				return closeTime;
			}
		}
		return closeTimes.get(closeTimes.size() - 1);
	}

	private static void initMergedStockData(Stock stock, StockData stockData, String period) {
		stockData.setPeriod(period);
		stockData.setSE(stock.getSE());
		stockData.setCode(stock.getCode());
		stockData.setName(stock.getName());
		String now = Utility.getCurrentDateTimeString();
		stockData.setCreated(now);
		stockData.setModified(now);
	}

	private void saveSynthesizedStockData(Stock stock, String period,
	                                       ArrayList<StockData> stockDataList) {
		if (stockDataList == null || stockDataList.isEmpty()) {
			return;
		}

		ArrayList<ContentValues> contentValuesList = new ArrayList<>();
		for (StockData stockData : stockDataList) {
			contentValuesList.add(stockData.getContentValues());
		}
		fixContentValuesList(new StockData(period), contentValuesList);

		mStockDatabaseManager.deleteStockData(stock.getSE(), stock.getCode(), period);
		if (!contentValuesList.isEmpty()) {
			mStockDatabaseManager.bulkInsertStockData(
					contentValuesList.toArray(new ContentValues[contentValuesList.size()]));
		}
		saveTDXDatabase(stock, period, stockDataList);
	}

	public void onSharedPreferenceChanged(SharedPreferences sharedPreferences,
	                                      @NonNull String key) {
		if (TextUtils.equals(key, Setting.SETTING_PROVIDER)) {
			Setting.applyProvider();
			mStockDatabaseManager.loadStockArrayMap(mStockArrayMap);
			for (Stock stock : mStockArrayMap.values()) {
				Setting.setDownloadStockDataTimeMillis(stock, 0);
			}
			download();
			return;
		}

		if (key.contains(Setting.SETTING_PERIOD_)) {
			if (!sharedPreferences.getBoolean(key, false)) {
				return;
			}

			mStockDatabaseManager.loadStockArrayMap(mStockArrayMap);
			for (Stock stock : mStockArrayMap.values()) {
				Setting.setDownloadStockDataTimeMillis(stock, 0);
			}
			download();
		}
	}

	void sendAnalyzeMessage(Stock stock, boolean delayed) {
		if (stock == null) {
			return;
		}
		int messageID = stock.getCode().hashCode();
		if (mHandler.hasMessages(messageID)) {
			Log.d("return, mHandler.hasMessages " + stock.toLogString());
			return;
		}
		Message msg = mHandler.obtainMessage(messageID, stock);
		msg.arg1 = MESSAGE_TYPE_ANALYZE;
		if (delayed) {
			mHandler.sendMessageDelayed(msg, SEND_MESSAGE_DELAY_ANALYZE);
		} else {
			mHandler.sendMessageAtFrontOfQueue(msg);
		}
	}

	void removeDownloadMessage(Stock stock) {
		if (stock == null) {
			return;
		}
		int messageID = stock.getCode().hashCode();
		if (mHandler.hasMessages(messageID)) {
			Log.d(stock.toLogString());
			mHandler.removeMessages(messageID);
		}
	}

	void sendDownloadMessage(Stock stock, boolean delayed) {
		if (stock == null) {
			return;
		}
		int messageID = stock.getCode().hashCode();
		if (mHandler.hasMessages(messageID)) {
			Log.d("return, mHandler.hasMessages " + stock.toLogString());
			return;
		}
		Message msg = mHandler.obtainMessage(messageID, stock);
		msg.arg1 = MESSAGE_TYPE_DOWNLOAD;
		if (delayed) {
			mHandler.sendMessageDelayed(msg, SEND_MESSAGE_DELAY_DOWNLOAD);
		} else {
			mHandler.sendMessageAtFrontOfQueue(msg);
		}
	}

	@Override
	public void analyze() {
		if (!Utility.isNetworkConnected(mContext)) {
			Log.d("return, No network connection");
			return;
		}

		mStockDatabaseManager.loadStockArrayMap(mStockArrayMap);
		if (mStockArrayMap.isEmpty()) {
			Log.d("return, Stock array map is empty");
			return;
		}

		int index = 0;
		for (Stock stock : mStockArrayMap.values()) {
			if (stock != null) {
				Log.d("index=" + index++ + " " + stock.toLogString());
				sendAnalyzeMessage(stock, true);
			}
		}
	}

	@Override
	public void analyze(Stock stock) {
		if (stock == null) {
			return;
		}
		sendAnalyzeMessage(stock, false);
	}

	@Override
	public void download() {
		if (!Utility.isNetworkConnected(mContext)) {
			Log.d("return, No network connection");
			return;
		}

		mStockDatabaseManager.loadStockArrayMap(mStockArrayMap);
		if (mStockArrayMap.isEmpty()) {
			Log.d("return, Stock array map is empty");
			return;
		}

		int index = 0;
		for (Stock stock : mStockArrayMap.values()) {
			if (stock != null) {
				Log.d("index=" + index++ + " " + stock.toLogString());
				sendDownloadMessage(stock, true);
			}
		}
	}

	@Override
	public void download(Stock stock) {
		if (!Utility.isNetworkConnected(mContext)) {
			Log.d("return, isNetworkConnected=" + Utility.isNetworkConnected(mContext));
			return;
		}

		if (stock == null || TextUtils.isEmpty(stock.getCode())) {
			return;
		}

		removeDownloadMessage(stock);
		sendDownloadMessage(stock, false);
	}

	void mergeStockDataDay(StockData stockData) {
		if (stockData == null) {
			return;
		}

		if (stockData.getPeriod().equals(Period.MONTH) || stockData.getPeriod().equals(Period.WEEK)) {
			StockData stockDataDay = new StockData(stockData);
			stockDataDay.setPeriod(Period.DAY);
			mStockDatabaseManager.getStockData(stockDataDay);
			if (TextUtils.equals(stockDataDay.getMonth(), stockData.getMonth()) || TextUtils.equals(stockDataDay.getWeek(), stockData.getWeek())) {
				if (stockDataDay.getCalendar().after(stockData.getCalendar())) {
					stockData.setDate(stockDataDay.getDate());
					stockData.getCandle().merge(stockDataDay.getCandle());
				}
			}
		}
	}

	StockData mergeStockDataMin(ArrayList<StockData> stockDataList, int size) {
		if (stockDataList == null || stockDataList.isEmpty() || size <= 0) {
			return null;
		}

		StockData result = new StockData();
		double high = 0;
		double low = 0;
		int j = 0;
		for (int i = stockDataList.size() - 1; i >= 0; i--, j++) {
			if (j >= size) {
				break;
			}

			StockData stockData = stockDataList.get(i);

			if (i == stockDataList.size() - 1) {
				high = stockData.getCandle().getHigh();
				low = stockData.getCandle().getLow();

				result.setDate(stockData.getDate());
				result.setTime(stockData.getTime());
			}

			result.getCandle().setOpen(stockData.getCandle().getOpen());

			if (stockData.getCandle().getHigh() > high) {
				high = stockData.getCandle().getHigh();
			}
			result.getCandle().setHigh(high);

			if (stockData.getCandle().getLow() < low) {
				low = stockData.getCandle().getLow();
			}
			result.getCandle().setLow(low);

			if (i == stockDataList.size() - 1) {
				result.getCandle().setClose(stockData.getCandle().getClose());
			}
		}

		return result;
	}

	void loadTDXDataFile(Uri uri, ArrayList<String> contentList) {
		if (contentList == null) {
			return;
		}
		InputStream inputStream = null;
		String fileName = "";
		try {
			if (uri.getScheme().equals("file")) {
				fileName = uri.getPath();
				Utility.readFile(fileName, contentList);
			} else if (uri.getScheme().equals("content")) {
				inputStream = mContext.getContentResolver().openInputStream(uri);
				if (inputStream != null) {
					BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
					String content;
					while ((content = bufferedReader.readLine()) != null) {
						contentList.add(content);
					}
				}
			}
			if (contentList.size() > Config.HISTORY_LENGTH_MIN5) {
				int n = contentList.size() - Config.HISTORY_LENGTH_MIN5;
				for (int i = 0; i < n; i++) {
					contentList.remove(0);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			Utility.closeQuietly(inputStream);
		}
	}

	void setupStockData(Stock stock, Uri uri) {
		if (stock == null) {
			return;
		}

		ArrayList<String> contentList = new ArrayList<>();
		loadTDXDataFile(uri, contentList);
		if (contentList.isEmpty()) {
			return;
		}

		try {
			ArrayList<StockData> stockDataMin5List = new ArrayList<>();
			for (String content : contentList) {
				if (TextUtils.isEmpty(content)) {
					continue;
				}

				StockData stockDataMin5 = new StockData();
				if (stockDataMin5.fromTDXContent(content) == null) {
					continue;
				}

				stockDataMin5List.add(stockDataMin5);
			}
			saveTDXDatabase(stock, Period.MIN5, stockDataMin5List);

			mStockDatabaseManager.deleteStockData(stock);
			mStockDatabaseManager.deleteStockTrend(stock);
			Setting.setDownloadStockTimeMillis(stock, 0);
			Setting.setDownloadStockDataTimeMillis(stock, 0);
			download(stock);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void importTDXDataFile(ArrayList<Uri> uriList) {
		if (uriList == null || uriList.isEmpty()) {
			return;
		}

		try {
			for (Uri uri : uriList) {
				if (uri == null) {
					continue;
				}

				String fileName = Utility.getFileNameFromContentUri(mContext, uri);
				if (TextUtils.isEmpty(fileName)) {
					continue;
				}

				Log.d("uri = " + uri + " fileName = " + fileName);
				String[] stockInfo = fileName.split(("[#.]"));
				if (stockInfo == null || stockInfo.length < 3) {
					continue;
				}

				Stock stock = new Stock();
				stock.setClasses(Stock.CLASS_A);
				stock.setSE(stockInfo[0].toLowerCase());
				stock.setCode(stockInfo[1]);
				Setting.setTdxDataFileUri(stock, uri.toString());
				if (!mStockDatabaseManager.isStockExist(stock)) {
					stock.setCreated(Utility.getCurrentDateTimeString());
					mStockDatabaseManager.insertStock(stock);
				} else {
					mStockDatabaseManager.getStock(stock);
				}
				setupStockData(stock, uri);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	void loadTDXDatabase(Stock stock, StockData stockData,
						 ArrayList<ContentValues> contentValuesList,
						 ArrayMap<String, StockData> stockDataMap) {
		if (stock == null || stockData == null || contentValuesList == null || stockDataMap == null) {
			return;
		}

		if (!Period.isMinutePeriod(stockData.getPeriod())) {
			return;
		}

		try {
			ArrayList<String> contentList = new ArrayList<>();
			mStockDatabaseManager.getTDXDataContentList(stock, stockData.getPeriod(), contentList);
			for (int i = 0; i < contentList.size(); i++) {
				String content = contentList.get(i);
				if (TextUtils.isEmpty(content)) {
					continue;
				}
				if (stockData.fromTDXContent(content) != null) {
					String dateTimeKey = stockData.getDateTime();
					if (!stockDataMap.containsKey(dateTimeKey)) {
						stockDataMap.put(dateTimeKey, new StockData(stockData));
						contentValuesList.add(stockData.getContentValues());
					}
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	void saveTDXDatabase(Stock stock, String period, ArrayMap<String, StockData> stockDataMap) {
		if (stock == null || stockDataMap == null || stockDataMap.isEmpty()) {
			Log.d("saveTDXDatabase return");
			return;
		}

		if (!Period.isMinutePeriod(period)) {
			Log.d("saveTDXDatabase return, period=" + period);
			return;
		}

		ArrayList<StockData> stockDataList = new ArrayList<>(stockDataMap.values());
		Collections.sort(stockDataList, StockData.comparator);
		saveTDXDatabase(stock, period, stockDataList);
		if (period.equals(Period.MIN5)) {
			ArrayList<String> contentList = new ArrayList<>();
			if (stockDataList.size() < Config.HISTORY_LENGTH_MIN5) {
				String uriString = Setting.getTdxDataFileUri(stock);
				if (TextUtils.isEmpty(uriString)) {
					Log.d("saveTDXDatabase return, uriString=" + uriString);
					return;
				}
				Uri uri = Uri.parse(uriString);
				loadTDXDataFile(uri, contentList);
				if (contentList.isEmpty()) {
					Log.d("saveTDXDatabase return, contentList=" + contentList);
					return;
				}
				for (String content : contentList) {
					StockData stockData = new StockData();
					if (stockData.fromTDXContent(content) != null) {
						stockDataMap.put(stockData.getDateTime(), stockData);
					}
				}
				stockDataList = new ArrayList<>(stockDataMap.values());
				Collections.sort(stockDataList, StockData.comparator);
				contentList.clear();
				for (StockData stockData : stockDataList) {
					String TDXContent = stockData.toTDXContent();
					if (!TextUtils.isEmpty(TDXContent)) {
						contentList.add(TDXContent);
					}
				}
			} else {
				mStockDatabaseManager.getTDXDataContentList(stock, period, contentList);
			}
		}
	}

	void saveTDXDatabase(Stock stock, String period, ArrayList<StockData> stockDataList) {
		if (stock == null || stockDataList == null || stockDataList.isEmpty()) {
			return;
		}

		if (!Period.isMinutePeriod(period)) {
			return;
		}

		try {
			TDXData tdxData = new TDXData();
			mStockDatabaseManager.deleteTDXData(stock.getSE(), stock.getCode(), period);
			ContentValues[] contentValuesArray = new ContentValues[stockDataList.size()];
			for (int i = 0; i < stockDataList.size(); i++) {
				StockData stockData = stockDataList.get(i);
				if (stockData == null) {
					continue;
				}
				tdxData.init();
				tdxData.setSE(stock.getSE());
				tdxData.setCode(stock.getCode());
				tdxData.setName(stock.getName());
				tdxData.setPeriod(period);
				tdxData.setContent(stockData.toTDXContent());
				tdxData.setCreated(Utility.getCurrentDateTimeString());
				contentValuesArray[i] = tdxData.getContentValues();
			}
			mStockDatabaseManager.bulkInsertTDXData(contentValuesArray);
			Log.d("bulkInsertTDXData " + stock.toLogString() + " " + period);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	void exportTDXDataFile(Stock stock, String period, ArrayList<String> contentList) {
		if (stock == null || contentList == null || contentList.size() < Config.HISTORY_LENGTH_MIN5) {
			Log.d("exportTDXDataFile return, contentList.size()=" + contentList.size());
			return;
		}
		OutputStream outputStream = null;
		BufferedWriter writer = null;
		try {
			String uriString = Setting.getTdxDataFileUri(stock);
			if (TextUtils.isEmpty(uriString)) {
				Log.d("exportTDXDataFile return, uriString=" + uriString);
				return;
			}
			Uri uri = Uri.parse(uriString);
			outputStream = mContext.getContentResolver().openOutputStream(uri, "wt");
			writer = new BufferedWriter(new OutputStreamWriter(outputStream));
			int index = 0;
			for (String content : contentList) {
				writer.write(content);
				index++;
			}
			Log.d("exportTDXDataFile " + stock.toLogString() + " " + period + " index=" + index);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			Utility.closeQuietly(writer);
			Utility.closeQuietly(outputStream);
		}
	}

	@Override
	public void onAddFavorite(Stock stock) {
		if (stock == null) {
			return;
		}

		Setting.setDownloadStockTimeMillis(stock, 0);
		Setting.setDownloadStockDataTimeMillis(stock, 0);
		download(stock);
	}

	@Override
	public void onRemoveFavorite(Stock stock) {
		if (stock == null) {
			return;
		}
		removeDownloadMessage(stock);
		mStockArrayMap.remove(stock.getCode());
	}

	@Override
	public void onAddNotify(Stock stock) {
		if (stock == null) {
			return;
		}

		Setting.setDownloadStockTimeMillis(stock, 0);
		Setting.setDownloadStockDataTimeMillis(stock, 0);
		download(stock);
	}

	@Override
	public void onRemoveNotify(Stock stock) {
		if (stock == null) {
			return;
		}
		removeDownloadMessage(stock);
		mStockArrayMap.remove(stock.getCode());
	}

	@Override
	public void onAddStock(Stock stock) {
		if (stock == null) {
			return;
		}

		Setting.setDownloadStockTimeMillis(stock, 0);
		Setting.setDownloadStockDataTimeMillis(stock, 0);
		download(stock);
	}

	@Override
	public void onRemoveStock(Stock stock) {
		if (stock == null) {
			return;
		}
		removeDownloadMessage(stock);
		mStockArrayMap.remove(stock.getCode());
	}

	@Override
	public int downloadStockHSA() {
		return 0;
	}

	@Override
	public int downloadStockInformation(Stock stock) {
		return 0;
	}

	@Override
	public int downloadStockFinancial(Stock stock) {
		return 0;
	}

	@Override
	public int downloadStockBonus(Stock stock) {
		return 0;
	}

	@Override
	public int downloadStockShare(Stock stock) {
		return 0;
	}

	@Override
	public int downloadStockDataHistory(Stock stock) {
		return 0;
	}

	@Override
	public int downloadStockRealTime(Stock stock) {
		return 0;
	}

	@Override
	public int downloadStockDataRealTime(Stock stock) {
		return 0;
	}

	private final class ServiceHandler extends Handler {
		ServiceHandler(Looper looper) {
			super(looper);
		}

		@Override
		public void handleMessage(Message msg) {
			try {
				acquireWakeLock();

				if (msg == null) {
					return;
				}

				Stock stock = (Stock) msg.obj;

				if (stock == null) {
					return;
				}

				if (TextUtils.isEmpty(stock.getSE()) || TextUtils.isEmpty(stock.getCode())) {
					return;
				}

				if (msg.arg1 == MESSAGE_TYPE_ANALYZE) {
					handleAnalyzeMessage((Stock) msg.obj);
				} else if (msg.arg1 == MESSAGE_TYPE_DOWNLOAD) {
					handleDownloadMessage((Stock) msg.obj);

					if (Setting.getStockDataChanged(stock)) {
						Setting.setStockDataChanged(stock, false);
						handleAnalyzeMessage(stock);
					}
				}

				if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
					if (getLooper().getQueue().isIdle()) {
						if (Market.isTradingHours()) {
							download();
						}
					}
				}
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				releaseWakeLock();
			}
		}
	}

	private void handleAnalyzeMessage(Stock stock) {
		if (stock == null) {
			return;
		}

		try {
			onAnalyzeStart(stock.getCode());
			mStockAnalyzer.analyze(stock);
			StockNotificationManager.getInstance().notifyPosition(stock);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			onAnalyzeFinish(stock.getCode());
		}
	}

	private void handleDownloadMessage(Stock stock) {
		if (stock == null) {
			return;
		}

		if (!Utility.isNetworkConnected(mContext)) {
			Log.d("return, isNetworkConnected=" + Utility.isNetworkConnected(mContext));
			return;
		}

		if (TextUtils.equals(stock.getClasses(), Stock.CLASS_I)) {
			Log.d("return, stock.getClasses() ==" + Stock.CLASS_I);
			return;
		}

		try {
			onDownloadStart(stock.getCode());
			long interval = System.currentTimeMillis() - Setting.getDownloadStockTimeMillis(stock);
			if ((Market.isTradingHours() && interval > Constant.HOUR_IN_MILLIS) || interval > Config.downloadStockInterval) {
				if (downloadStockInformation(stock) == RESULT_FAILED) {
					StockService.getInstance().onDisconnected();
					return;
				}

				if (downloadStockFinancial(stock) == RESULT_FAILED) {
					StockService.getInstance().onDisconnected();
					return;
				}

				if (downloadStockBonus(stock) == RESULT_FAILED) {
					StockService.getInstance().onDisconnected();
					return;
				}

				if (downloadStockShare(stock) == RESULT_FAILED) {
					StockService.getInstance().onDisconnected();
					return;
				}

				Setting.setDownloadStockTimeMillis(stock, System.currentTimeMillis());
			}

			interval = System.currentTimeMillis() - Setting.getDownloadStockDataTimeMillis(stock);
			if (Market.isTradingHours() || (interval > Config.downloadStockDataInterval)) {

				if (TextUtils.equals(Config.klineDataProvider, QQFinance.PROVIDER_NAME)) {
					if (QQFinance.getInstance().downloadStockDataHistory(stock) == RESULT_FAILED) {
						StockService.getInstance().onDisconnected();
						return;
					}
				} else {
					if (downloadStockDataHistory(stock) == RESULT_FAILED) {
						StockService.getInstance().onDisconnected();
						return;
					}
				}

				synthesizeDerivedMinuteData(stock);

				if (TextUtils.equals(Config.klineDataProvider, QQFinance.PROVIDER_NAME)) {
					if (QQFinance.getInstance().downloadStockDataRealTime(stock) == RESULT_FAILED) {
						StockService.getInstance().onDisconnected();
						return;
					}
				} else {
					if (downloadStockDataRealTime(stock) == RESULT_FAILED) {
						StockService.getInstance().onDisconnected();
						return;
					}
				}

				synthesizeLatestBarsFromMin5(stock);

				if (TextUtils.equals(Config.klineDataProvider, QQFinance.PROVIDER_NAME)) {
					if (QQFinance.getInstance().downloadStockRealTime(stock) == RESULT_FAILED) {
						StockService.getInstance().onDisconnected();
						return;
					}
				} else {
					if (downloadStockRealTime(stock) == RESULT_FAILED) {
						StockService.getInstance().onDisconnected();
						return;
					}
				}

				if (Market.isTradingHours()) {
					Setting.setDownloadStockDataTimeMillis(stock, 0);
				} else {
					Setting.setDownloadStockDataTimeMillis(stock, System.currentTimeMillis());
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			onDownloadComplete(stock.getCode());
		}
	}
}