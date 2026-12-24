package com.android.orion.analyzer;

import com.android.orion.config.Config;
import com.android.orion.data.Period;
import com.android.orion.database.StockData;
import com.android.orion.database.StockTrend;
import com.android.orion.constant.Constant;
import com.android.orion.utility.Logger;

import java.util.ArrayList;
import java.util.List;

public class MACDAnalyzer {

    private static final int FAST = 12;
    private static final int SLOW = 26;
    private static final int NORMAL = 9;

    private static int mFast = FAST;
    private static int mSlow = SLOW;
    private static int mNormal = NORMAL;

    private static final ArrayList<Double> mPriceList = new ArrayList<>();
    private static final ArrayList<Double> mEMAFastList = new ArrayList<>();
    private static final ArrayList<Double> mEMASlowList = new ArrayList<>();
    private static final ArrayList<Double> mDEAList = new ArrayList<>();
    private static final ArrayList<Double> mDIFList = new ArrayList<>();
    private static final ArrayList<Double> mHistogramList = new ArrayList<>();

    static Logger Log = Logger.getLogger();

    public static ArrayList<Double> getDEAList() {
        return mDEAList;
    }

    public static ArrayList<Double> getDIFList() {
        return mDIFList;
    }

    public static ArrayList<Double> getHistogramList() {
        return mHistogramList;
    }

    public static void init(String period, ArrayList<StockData> stockDataList) {
        if (stockDataList == null || stockDataList.isEmpty()) {
            return;
        }
        mPriceList.clear();
        mEMAFastList.clear();
        mEMASlowList.clear();
        mDEAList.clear();
        mDIFList.clear();
        mHistogramList.clear();

        for (int i = 0; i < stockDataList.size(); i++) {
            mPriceList.add(stockDataList.get(i).getCandle().getClose());
        }

        normalizePriceList();
    }

    private static void normalizePriceList() {
        if (mPriceList.isEmpty()) return;

        double min = Double.MAX_VALUE;
        double max = -Double.MAX_VALUE;

        for (Double price : mPriceList) {
            if (price < min) min = price;
            if (price > max) max = price;
        }

        double range = max - min;

        if (range <= 0) {
            for (int i = 0; i < mPriceList.size(); i++) {
                mPriceList.set(i, 0.0);
            }
            return;
        }

        for (int i = 0; i < mPriceList.size(); i++) {
            double normalizedValue = Config.MACD_NORMALIZED_VALUE * (mPriceList.get(i) - min) / range;
            mPriceList.set(i, normalizedValue);
        }
    }

    private static double getAlpha(int n) {
        double result = 0.0;
        if (n > 0) {
            result = 2.0 / (n + 1.0);
        }
        return result;
    }

    private static void EMA(int N, List<Double> dataList, List<Double> emaList) {
        double alpha = getAlpha(N);

        if (dataList == null || dataList.isEmpty() || emaList == null) {
            return;
        }

        double result = 0.0;
        for (int i = 0; i < dataList.size(); i++) {
            if (i == 0) {
                result = dataList.get(0);
            } else {
                result = alpha * dataList.get(i) + (1.0 - alpha) * emaList.get(i - 1);
            }
            emaList.add(result);
        }
    }

    public static void calculateMACD(String period, ArrayList<StockData> stockDataList) {
        init(period, stockDataList);

        if (mPriceList.size() < StockTrend.VERTEX_SIZE) {
            return;
        }

        EMA(mFast, mPriceList, mEMAFastList);
        EMA(mSlow, mPriceList, mEMASlowList);

        int i = 0;
        while (i < mPriceList.size()) {
            mDIFList.add(mEMAFastList.get(i) - mEMASlowList.get(i));
            i++;
        }
        EMA(mNormal, mDIFList, mDEAList);

        i = 0;
        while (i < mPriceList.size()) {
            mHistogramList.add(mDIFList.get(i) - mDEAList.get(i));
            i++;
        }
    }
}