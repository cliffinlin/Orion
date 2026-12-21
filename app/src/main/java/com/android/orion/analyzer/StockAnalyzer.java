package com.android.orion.analyzer;

import android.content.Context;
import android.text.TextUtils;
import android.util.ArrayMap;

import com.android.orion.application.MainApplication;
import com.android.orion.data.Macd;
import com.android.orion.data.Period;
import com.android.orion.database.Stock;
import com.android.orion.database.StockData;
import com.android.orion.database.StockRadar;
import com.android.orion.database.StockTrend;
import com.android.orion.manager.StockDatabaseManager;
import com.android.orion.setting.Setting;
import com.android.orion.utility.Logger;
import com.android.orion.utility.StopWatch;
import com.android.orion.utility.Symbol;
import com.android.orion.utility.Utility;

import java.util.ArrayList;


public class StockAnalyzer {
	Stock mStock;
	ArrayMap<String, StockRadar> mStockRadarMap;
	ArrayList<StockData> mStockDataList;
	ArrayList<Double> mPulseList = new ArrayList<>();

	Context mContext = MainApplication.getContext();
	StockDatabaseManager mStockDatabaseManager = StockDatabaseManager.getInstance();
	FinancialAnalyzer mFinancialAnalyzer = FinancialAnalyzer.getInstance();
	PositionAnalyzer mPositionAnalyzer = PositionAnalyzer.getInstance();
	TradeAnalyzer mTradeAnalyzer = TradeAnalyzer.getInstance();
	TrendAnalyzer mTrendAnalyzer = TrendAnalyzer.getInstance();
	Logger Log = Logger.getLogger();

	private StockAnalyzer() {
	}

	public static StockAnalyzer getInstance() {
		return SingletonHolder.INSTANCE;
	}

	void analyze(String period) {
		if (mStock == null) {
			return;
		}

		StopWatch.start();

		try {
			loadStockRadarMap(period);
			loadStockDataList(period);
			if (Period.indexOf(period) <= Period.indexOf(Period.MONTH)) {
				mFinancialAnalyzer.setNetProfileInYear(mStock, mStockDataList);
			}
			analyzeStockData(period);
			analyzeMACD(period);
			mStockDatabaseManager.updateStockData(mStock, period, mStockDataList);
			mStock.setModified(Utility.getCurrentDateTimeString());
			mStockDatabaseManager.updateStock(mStock, mStock.getContentValues());
		} catch (Exception e) {
			e.printStackTrace();
		}

		StopWatch.stop();
		Log.d(mStock.toLogString() + Symbol.TAB + period + Symbol.TAB + StopWatch.getIntervalString());
	}

	public void analyze(Stock stock) {
		if (stock == null) {
			return;
		}

		StopWatch.start();
		try {
			mStock = stock;
			mStockDatabaseManager.getStock(mStock);
			mFinancialAnalyzer.analyzeFinancial(mStock);
			mFinancialAnalyzer.setupFinancial(mStock);
			mFinancialAnalyzer.setupStockBonus(mStock);
			for (String period : Period.PERIODS) {
				if (Setting.getPeriod(period)) {
					analyze(period);
				}
			}
			mTrendAnalyzer.setupThumbnail(mStock);
			mTradeAnalyzer.analyzeProfit(mStock);
			mPositionAnalyzer.analyze(mStock);
			mFinancialAnalyzer.analyzeFinancial(mStock);
			mFinancialAnalyzer.setupFinancial(mStock);
			mFinancialAnalyzer.setupStockBonus(mStock);
			mStock.setModified(Utility.getCurrentDateTimeString());
			mStockDatabaseManager.updateStock(mStock, mStock.getContentValues());
		} catch (Exception e) {
			e.printStackTrace();
		}

		StopWatch.stop();
		Log.d(mStock.toLogString() + Symbol.TAB + "total" + Symbol.TAB + StopWatch.getIntervalString());
	}

	private void analyzeStockData(String period) {
		mTrendAnalyzer.setup(mStock, period);

		int i = StockTrend.LEVEL_DRAW;
		mTrendAnalyzer.analyzeVertex(i);
		mTrendAnalyzer.vertexListToDataList(i, mStock.getVertexList(period, i), mStock.getStockDataList(period, i));

		for (i = StockTrend.LEVEL_STROKE; i < StockTrend.LEVELS.length; i++) {
			mTrendAnalyzer.analyzeLine(i);
//__TEST_CASE__
//			mTrendAnalyzer.analyzeVertexExt(i);
//			mTrendAnalyzer.vertexListToDataList(i, mStock.getVertexList(period, i), mStock.getStockDataList(period, i));
//__TEST_CASE__
		}
	}

	// 与 EchoCalculator 共用 FourierAnalyzer 的静态状态，用实例锁串行化
	private synchronized void analyzeMACD(String period) {
		if (mStockDataList == null || mStockDataList.size() < StockTrend.VERTEX_SIZE) {
			return;
		}

		try {
			MACDAnalyzer.calculateMACD(period, mStockDataList);
			ArrayList<Double> difList = MACDAnalyzer.getDIFList();
			ArrayList<Double> deaList = MACDAnalyzer.getDEAList();
			ArrayList<Double> histogramList = MACDAnalyzer.getHistogramList();

			int size = mStockDataList.size();
			if (difList.size() != size || deaList.size() != size || histogramList.size() != size) {
				return;
			}

			int level = mStock.getTargetLevel(period);
			setupPulseList(level);
			FourierAnalyzer.analyze(period, mPulseList);
			mStock.setRadar(period, level, FourierAnalyzer.getRadar());

			ArrayList<Double> echoList = FourierAnalyzer.getEchoList();
			if (echoList.size() != size) {
				Log.d("return, size=" + size + " echoList.size()=" + echoList.size());
				return;
			}

			for (int i = 0; i < size; i++) {
				StockData stockData = mStockDataList.get(i);
				if (stockData == null) {
					continue;
				}
				Macd macd = stockData.getMacd();
				if (macd == null) {
					continue;
				}
				macd.set(difList.get(i), deaList.get(i), histogramList.get(i), echoList.get(i));
			}

			for (level = 0; level < StockTrend.LEVELS.length; level++) {
				if (level != mStock.getTargetLevel(period)) {
					setupPulseList(level);
					FourierAnalyzer.analyze(period, mPulseList);
					mStock.setRadar(period, level, FourierAnalyzer.getRadar());
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	void setupPulseList(int level) {
		EchoCalculator.PulseResult result = EchoCalculator.buildPulseList(mStockDataList, level);
		mPulseList.clear();
		mPulseList.addAll(result.pulseList);
		if (result.componentCount > 0) {
			FourierAnalyzer.setComponentCount(result.componentCount);
		}
	}

	void loadStockRadarMap(String period) {
		mStockRadarMap = mStock.getStockRadarMap(period);
		mStockDatabaseManager.loadStockRadarMap(mStock, period, mStockRadarMap);
	}

	void loadStockDataList(String period) {
		mStockDataList = mStock.getStockDataList(period, StockTrend.LEVEL_NONE);
		mStockDatabaseManager.loadStockDataList(mStock, period, mStockDataList);

		if (mStockDataList == null || mStockDataList.isEmpty()) {
			return;
		}

		// 所有周期统一按业务键去重（月/周沿用月/周键，其余按日期+时间），
		// 防止历史脏数据被分析后再次全量写回、反复固化重复 K 线。
		boolean foundRepeated = false;
		for (int i = mStockDataList.size() - 1; i > 0; i--) {
			StockData current = mStockDataList.get(i);
			StockData prev = mStockDataList.get(i - 1);
			if (TextUtils.equals(dedupeKey(prev, period), dedupeKey(current, period))) {
				mStockDatabaseManager.deleteStockData(prev.getId());
				foundRepeated = true;
			}
		}

		if (foundRepeated) {
			mStockDatabaseManager.loadStockDataList(mStock, period, mStockDataList);
		}
	}

	private String dedupeKey(StockData stockData, String period) {
		if (Period.MONTH.equals(period)) {
			return stockData.getMonth();
		}
		if (Period.WEEK.equals(period)) {
			return stockData.getWeek();
		}
		return stockData.getDateTime();
	}

	private static class SingletonHolder {
		private static final StockAnalyzer INSTANCE = new StockAnalyzer();
	}
}
