package com.android.orion.provider;

import android.content.ContentValues;
import android.database.Cursor;
import android.text.TextUtils;
import android.util.ArrayMap;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.android.orion.config.Config;
import com.android.orion.data.Period;
import com.android.orion.database.DatabaseContract;
import com.android.orion.database.Stock;
import com.android.orion.database.StockData;
import com.android.orion.interfaces.IStockDataProvider;
import com.android.orion.constant.Constant;
import com.android.orion.setting.Setting;
import com.android.orion.utility.Market;
import com.android.orion.utility.StopWatch;
import com.android.orion.utility.Symbol;
import com.android.orion.utility.Utility;

import java.util.ArrayList;

import okhttp3.Request;
import okhttp3.Response;

public class QQFinance extends StockDataProvider {

	public static final String PROVIDER_NAME = "QQFinance";

	public static final String QQ_FINANCE_URL_REAL_TIME = "http://qt.gtimg.cn/q=";
	public static final String QQ_FINANCE_URL_SIMPLE = "http://qt.gtimg.cn/q=s_";
	public static final String QQ_FINANCE_URL_KLINE = "https://web.ifzq.gtimg.cn/appstock/app/fqkline/get?";
	public static final String QQ_FINANCE_URL_MKLINE = "https://proxy.finance.qq.com/ifzqgtimg/appstock/app/kline/mkline?";

	ArrayList<ContentValues> mContentValuesList = new ArrayList<>();

	private QQFinance() {
		super();
	}

	public static IStockDataProvider getInstance() {
		return InstanceHolder.INSTANCE;
	}

	private static class InstanceHolder {
		static final QQFinance INSTANCE = new QQFinance();
	}


	public String getStockRealTimeURLString(Stock stock) {
		if (stock == null) return "";
		return QQ_FINANCE_URL_REAL_TIME + stock.getSE() + stock.getCode();
	}

	public String getStockInformationURLString(Stock stock) {
		if (stock == null) return "";
		return QQ_FINANCE_URL_SIMPLE + stock.getSE() + stock.getCode();
	}

	public String getStockDataRealTimeURLString(Stock stock) {
		if (stock == null) return "";
		return QQ_FINANCE_URL_REAL_TIME + stock.getSE() + stock.getCode();
	}

	public String getStockDataHistoryURLString(Stock stock, StockData stockData, int len) {
		if (stock == null || stockData == null) return "";

		String symbol = stock.getSE() + stock.getCode();
		String period = stockData.getPeriod();
		String periodType = convertPeriodToQQType(period);
		if (TextUtils.isEmpty(periodType)) return "";

		if (Period.isMinutePeriod(period)) {
			String param = symbol + "," + periodType + ",," + len;
			return QQ_FINANCE_URL_MKLINE + "param=" + param;
		}

		String param = symbol + "," + periodType + ",,," + len + ",";
		return QQ_FINANCE_URL_KLINE + "param=" + param;
	}

	private String convertPeriodToQQType(String period) {
		if (TextUtils.equals(period, Period.DAY)) return "day";
		if (TextUtils.equals(period, Period.WEEK)) return "week";
		if (TextUtils.equals(period, Period.MONTH)) return "month";
		if (TextUtils.equals(period, Period.MIN5)) return "m5";
		return "";
	}


	@Override
	public int downloadStockRealTime(Stock stock) {
		if (stock == null) return RESULT_NONE;

		String urlString = getStockRealTimeURLString(stock);
		Log.d(urlString);

		Request request = new Request.Builder().url(urlString).build();
		try {
			Response response = mOkHttpClient.newCall(request).execute();
			if (response != null && response.body() != null) {
				String resultString = response.body().string();
				handleResponseStockRealTime(stock, resultString);
				Thread.sleep(Config.downloadSleep);
				return RESULT_SUCCESS;
			}
		} catch (Exception e) {
			e.printStackTrace();
			return RESULT_FAILED;
		}
		return RESULT_NONE;
	}

	@Override
	public int downloadStockInformation(Stock stock) {
		if (stock == null) return RESULT_NONE;

		String urlString = getStockInformationURLString(stock);
		Log.d(urlString);

		Request request = new Request.Builder().url(urlString).build();
		try {
			Response response = mOkHttpClient.newCall(request).execute();
			if (response != null && response.body() != null) {
				String resultString = response.body().string();
				handleResponseStockInformation(stock, resultString);
				Thread.sleep(Config.downloadSleep);
				return RESULT_SUCCESS;
			}
		} catch (Exception e) {
			e.printStackTrace();
			return RESULT_FAILED;
		}
		return RESULT_NONE;
	}

	@Override
	public int downloadStockDataHistory(Stock stock) {
		if (stock == null) return RESULT_NONE;

		int result = RESULT_NONE;
		for (String period : Period.PERIODS) {
			if (Setting.shouldDownloadPeriod(period)) {
				result = downloadStockDataHistory(stock, period);
			}
		}
		return result;
	}

	private int downloadStockDataHistory(Stock stock, String period) {
		StockData stockData = new StockData(period);
		stockData.setSE(stock.getSE());
		stockData.setCode(stock.getCode());
		mStockDatabaseManager.deleteInvalidStockData(stock.getSE(), stock.getCode(), period);
		mStockDatabaseManager.getStockData(stockData);
		stockData.setName(stock.getName());

		int len = getDownloadStockDataLength(stockData);
		if (len <= 0) return RESULT_NONE;

		String urlString = getStockDataHistoryURLString(stock, stockData, len);
		if (TextUtils.isEmpty(urlString)) return RESULT_NONE;

		Log.d(urlString);
		Request request = new Request.Builder().url(urlString).build();

		try {
			Response response = mOkHttpClient.newCall(request).execute();
			if (response != null && response.body() != null) {
				String resultString = response.body().string();
				handleResponseStockDataHistory(stock, stockData, resultString);
				Thread.sleep(Config.downloadSleep);
				return RESULT_SUCCESS;
			}
		} catch (Exception e) {
			e.printStackTrace();
			return RESULT_FAILED;
		}
		return RESULT_NONE;
	}

	public void handleResponseStockDataHistory(Stock stock, StockData stockData, String response) {
		StopWatch.start();
		boolean bulkInsert = false;
		int defaultValue = 0;
		JSONObject root = null;
		JSONObject data = null;
		JSONObject stockNode = null;
		JSONArray klineArray = null;
		String periodType = "";
		String timeStr = "";
		String dateStr = "";
		String dateTimeStr = "";
		String[] dateTime = null;
		ArrayMap<String, StockData> stockDataMap = new ArrayMap<>();

		mContentValuesList.clear();

		if (stock == null || stockData == null) {
			return;
		}

		if (TextUtils.isEmpty(response)) {
			Log.d("return, stock = " + stock + " stockData = " + stockData + " response = " + response);
			return;
		}

		try {
			root = JSON.parseObject(response);
			if (root == null) {
				Log.d("return, root = " + root);
				return;
			}

			data = root.getJSONObject("data");
			if (data == null) {
				Log.d("return, data = " + data);
				return;
			}

			String symbol = stock.getSE() + stock.getCode();
			stockNode = data.getJSONObject(symbol);
			if (stockNode == null) {
				stockNode = data.getJSONObject(symbol.toLowerCase());
			}
			if (stockNode == null) {
				Log.d("return, stockNode = " + stockNode);
				return;
			}

			periodType = convertPeriodToQQType(stockData.getPeriod());
			if (TextUtils.isEmpty(periodType)) {
				return;
			}

			klineArray = stockNode.getJSONArray(periodType);
			if (klineArray == null) {
				Log.d("return, klineArray = " + klineArray);
				return;
			}

			if (klineArray.size() == 0) {
				Log.d("return, klineArray.size() = " + klineArray.size());
				return;
			}

			defaultValue = getAvailableHistoryLength(stockData.getPeriod());
			if (TextUtils.isEmpty(stockData.getCreated()) || (klineArray.size() >= defaultValue)) {
				bulkInsert = true;
			}

			if (bulkInsert) {
				loadTDXDatabase(stock, stockData, mContentValuesList, stockDataMap);
			}

			boolean isMinute = Period.isMinutePeriod(stockData.getPeriod());

			for (int i = 0; i < klineArray.size(); i++) {
				JSONArray item = klineArray.getJSONArray(i);
				if (item == null || item.size() < 6) {
					continue;
				}

				if (isMinute) {
					timeStr = item.getString(0);
					if (TextUtils.isEmpty(timeStr) || timeStr.length() < 12) {
						continue;
					}
					stockData.setDate(timeStr.substring(0, 4) + Symbol.MINUS
							+ timeStr.substring(4, 6) + Symbol.MINUS
							+ timeStr.substring(6, 8));
					stockData.setTime(timeStr.substring(8, 10) + ":"
							+ timeStr.substring(10, 12) + ":00");
				} else {
					dateTimeStr = item.getString(0);
					if (!TextUtils.isEmpty(dateTimeStr)) {
						dateTime = dateTimeStr.trim().split(" ");
						switch (dateTime.length) {
							case 1:
								stockData.setDate(dateTime[0]);
								stockData.setTime("");
								break;
						case 2:
							stockData.setDate(dateTime[0]);
							if (Period.isMinutePeriod(stockData.getPeriod())) {
								stockData.setTime(dateTime[1]);
							} else {
								stockData.setTime("");
							}
							break;
							default:
								break;
						}
					}
				}

				stockData.getMacd().init();
				stockData.getCandle().init();
				stockData.getCandle().setOpen(item.getDouble(1));
				stockData.getCandle().setClose(item.getDouble(2));
				stockData.getCandle().setHigh(item.getDouble(3));
				stockData.getCandle().setLow(item.getDouble(4));
				if (stockData.getCandle().getOpen() <= 0
						|| stockData.getCandle().getClose() <= 0
						|| stockData.getCandle().getHigh() <= 0
						|| stockData.getCandle().getLow() <= 0) {
					continue;
				}

				if (i == klineArray.size() - 1) {
					mergeStockDataDay(stockData);
				}

				if (bulkInsert) {
					stockData.setCreated(Utility.getCurrentDateTimeString());
					stockData.setModified(Utility.getCurrentDateTimeString());
					String dateTimeKey = stockData.getDateTime();
					if (!stockDataMap.containsKey(dateTimeKey)) {
						stockDataMap.put(dateTimeKey, new StockData(stockData));
						mContentValuesList.add(stockData.getContentValues());
					}
				} else {
					if (!mStockDatabaseManager.isStockDataExist(stockData)) {
						stockData.setCreated(Utility.getCurrentDateTimeString());
						stockData.setModified(Utility.getCurrentDateTimeString());
						mStockDatabaseManager.insertStockData(stockData);
					} else {
						stockData.setModified(Utility.getCurrentDateTimeString());
						mStockDatabaseManager.updateStockData(stockData, stockData.getContentValues());
					}
				}
			}

			if (bulkInsert) {
				saveTDXDatabase(stock, stockData.getPeriod(), stockDataMap);

				if (mContentValuesList.size() > 0) {
					fixContentValuesList(stockData, mContentValuesList);

					ContentValues[] contentValuesArray = new ContentValues[mContentValuesList.size()];
					contentValuesArray = mContentValuesList.toArray(contentValuesArray);
					mStockDatabaseManager.bulkReplaceStockData(contentValuesArray);
				}
			}

			Setting.setStockDataChanged(stock, true);
		} catch (Exception e) {
			e.printStackTrace();
		}

		StopWatch.stop();
		Log.d(stock.toLogString() + Symbol.TAB + stockData.getPeriod() + Symbol.TAB + StopWatch.getIntervalString());
	}

	@Override
	public int downloadStockDataRealTime(Stock stock) {
		if (stock == null) return RESULT_NONE;

		StockData stockData = new StockData(Period.DAY);
		stockData.setSE(stock.getSE());
		stockData.setCode(stock.getCode());
		mStockDatabaseManager.getStockData(stockData);
		stockData.setName(stock.getName());

		String urlString = getStockDataRealTimeURLString(stock);
		Log.d(urlString);

		Request request = new Request.Builder().url(urlString).build();
		try {
			Response response = mOkHttpClient.newCall(request).execute();
			if (response != null && response.body() != null) {
				String resultString = response.body().string();
				handleResponseStockDataRealTime(stock, stockData, resultString);
				Thread.sleep(Config.downloadSleep);
				return RESULT_SUCCESS;
			}
		} catch (Exception e) {
			e.printStackTrace();
			return RESULT_FAILED;
		}
		return RESULT_NONE;
	}

	@Override
	public int downloadStockHSA() {
		return RESULT_NONE;
	}


	public void handleResponseStockRealTime(Stock stock, String response) {
		StopWatch.start();
		if (stock == null || TextUtils.isEmpty(response)) return;

		try {
			String content = extractQuotedContent(response);
			if (TextUtils.isEmpty(content)) return;

			String[] fields = content.split("~");
			if (fields.length < 38) {
				Log.d("return, fields.length=" + fields.length);
				return;
			}

			if (!TextUtils.isEmpty(fields[1])) {
				stock.setName(fields[1]);
			}

			double price = Double.parseDouble(fields[3]);
			if (price > 0) {
				stock.setPrice(price);
			}

			stock.setChange(Double.parseDouble(fields[31]));
			stock.setNet(Double.parseDouble(fields[32]));

			if (!TextUtils.isEmpty(fields[36])) {
				stock.setVolume(Long.parseLong(fields[36]));
			}
			if (!TextUtils.isEmpty(fields[37])) {
				stock.setValue(Double.parseDouble(fields[37]) * 10000);
			}

			mStockDatabaseManager.updateStock(stock, stock.getContentValuesRealTime());
			Setting.setStockDataChanged(stock, true);

		} catch (Exception e) {
			e.printStackTrace();
		}

		StopWatch.stop();
		Log.d(stock.toLogString() + Symbol.TAB + StopWatch.getIntervalString());
	}

	public void handleResponseStockInformation(Stock stock, String response) {
		if (stock == null || TextUtils.isEmpty(response)) return;

		try {
			String content = extractQuotedContent(response);
			if (TextUtils.isEmpty(content)) return;

			String[] fields = content.split("~");
			if (fields.length > 1 && !TextUtils.isEmpty(fields[1])) {
				stock.setName(fields[1]);
				mStockDatabaseManager.updateStock(stock, stock.getContentValuesInformation());
				Setting.setStockDataChanged(stock, true);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public void handleResponseStockDataRealTime(Stock stock, StockData stockData, String response) {
		if (stock == null || stockData == null || TextUtils.isEmpty(response)) return;

		try {
			String content = extractQuotedContent(response);
			if (TextUtils.isEmpty(content)) return;

			String[] fields = content.split("~");
			if (fields.length < 35) return;

			double price = Double.parseDouble(fields[3]);
			double open = Double.parseDouble(fields[5]);
			double high = Double.parseDouble(fields[33]);
			double low = Double.parseDouble(fields[34]);
			if (price <= 0 || open <= 0 || high <= 0 || low <= 0) {
				Log.d("return, invalid realtime OHLC: price=" + price
						+ " open=" + open + " high=" + high + " low=" + low);
				return;
			}
			stockData.getCandle().setOpen(open);
			stockData.getCandle().setClose(price);
			stockData.getCandle().setHigh(high);
			stockData.getCandle().setLow(low);

			if (fields.length > 30 && !TextUtils.isEmpty(fields[30])) {
				String timeStr = fields[30];
				if (timeStr.length() >= 8) {
					stockData.setDate(timeStr.substring(0, 4) + "-"
							+ timeStr.substring(4, 6) + "-"
							+ timeStr.substring(6, 8));
				}
			}
			if (fields.length > 31 && Period.isMinutePeriod(stockData.getPeriod())) {
				stockData.setTime(fields[31]);
			}

			if (!mStockDatabaseManager.isStockDataExist(stockData)) {
				stockData.setCreated(Utility.getCurrentDateTimeString());
				mStockDatabaseManager.insertStockData(stockData);
			} else {
				stockData.setModified(Utility.getCurrentDateTimeString());
				mStockDatabaseManager.updateStockData(stockData, stockData.getContentValues());
			}

			Setting.setStockDataChanged(stock, true);

		} catch (Exception e) {
			e.printStackTrace();
		}
	}


	private String extractQuotedContent(String response) {
		if (TextUtils.isEmpty(response)) return "";
		int start = response.indexOf('"');
		int end = response.lastIndexOf('"');
		if (start >= 0 && end > start) {
			return response.substring(start + 1, end);
		}
		return "";
	}

	private int getDownloadStockDataLength(StockData stockData) {
		int result = 0;
		if (stockData == null) return result;

		Cursor cursor = null;
		try {
			String period = stockData.getPeriod();
			int defaultValue = getAvailableHistoryLength(period);
			String selection = DatabaseContract.SELECTION_STOCK_PERIOD(
					stockData.getSE(), stockData.getCode(), period);
			cursor = mStockDatabaseManager.queryStockData(selection, null,
					DatabaseContract.ORDER_DATE_TIME_ASC);
			if (cursor == null || cursor.getCount() <= 1) {
				return defaultValue;
			}

			cursor.moveToLast();
			stockData.set(cursor);

			if (Market.isTradingHours()) {
				int scheduleMinutes = Market.getScheduleMinutes();
				if (scheduleMinutes != 0) {
					result = 1;
					switch (period) {
						case Period.MIN60:
							result += scheduleMinutes / Constant.MIN60;
							break;
						case Period.MIN30:
							result += scheduleMinutes / Constant.MIN30;
							break;
						case Period.MIN15:
							result += scheduleMinutes / Constant.MIN15;
							break;
						case Period.MIN5:
							result += scheduleMinutes / Constant.MIN5;
							break;
					}
				}
			} else {
				result = defaultValue;
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			mStockDatabaseManager.closeCursor(cursor);
		}
		return result;
	}

	private int getAvailableHistoryLength(String period) {
		if (TextUtils.equals(period, Period.MONTH)) return Config.DOWNLOAD_HISTORY_LENGTH_MONTH;
		if (TextUtils.equals(period, Period.WEEK)) return Config.DOWNLOAD_HISTORY_LENGTH_WEEK;
		if (TextUtils.equals(period, Period.DAY)) return Config.DOWNLOAD_HISTORY_LENGTH_DAY;
		if (TextUtils.equals(period, Period.MIN60)) return Config.DOWNLOAD_HISTORY_LENGTH_MIN60;
		if (TextUtils.equals(period, Period.MIN30)) return Config.DOWNLOAD_HISTORY_LENGTH_MIN30;
		if (TextUtils.equals(period, Period.MIN15)) return Config.DOWNLOAD_HISTORY_LENGTH_MIN15;
		if (TextUtils.equals(period, Period.MIN5)) return Config.DOWNLOAD_HISTORY_LENGTH_MIN5;
		return 0;
	}
}