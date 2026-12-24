package com.android.orion.database;

import android.content.ContentValues;
import android.database.Cursor;
import android.text.TextUtils;
import android.util.ArrayMap;

import com.android.orion.data.DCF;
import com.android.orion.data.Period;
import com.android.orion.data.Radar;
import com.android.orion.constant.Constant;
import com.android.orion.setting.Setting;
import com.android.orion.utility.Symbol;
import com.android.orion.utility.Utility;

import java.util.ArrayList;

public class Stock extends DatabaseTable {

	public static final String ACCOUNT_A = "A";
	public static final String ACCOUNT_B = "B";
	public static final String ACCOUNT_C = "C";

	public static final String CLASS_A = "A";
	public static final String CLASS_E = "E";
	public static final String CLASS_I = "I";

	public static final String CODE_PREFIX_0 = "0";
	public static final String CODE_PREFIX_3 = "3";
	public static final String CODE_PREFIX_5 = "5";
	public static final String CODE_PREFIX_6 = "6";

	public static final String SE_SH = "sh";
	public static final String SE_SZ = "sz";

	public static final String SE_SH_URL_BASE = "https://www.sse.com.cn/assortment/stock/list/info/company/index.shtml?COMPANY_CODE=";
	public static final String SE_SZ_URL_BASE = "http://www.szse.cn/certificate/individual/index.html?code=";

	public static final String STATUS_SUSPENSION = "--";

	public static final int CODE_LENGTH = 6;

	public static final int FLAG_NONE = 0;
	public static final int FLAG_FAVORITE = 1 << 0;
	public static final int FLAG_TARGET = 1 << 1;

	public static final double ROI_COEFFICIENT = 10;

	ArrayList<StockFinancial> mStockFinancialList = new ArrayList<>();
	ArrayList<StockShare> mStockShareList = new ArrayList<>();
	ArrayList<StockBonus> mStockBonusList = new ArrayList<>();

	ArrayList<StockDeal> mStockDealList = new ArrayList<>();
	ArrayMap<String, StockTrend> mStockTrendMap = new ArrayMap<>();

	private final ArrayMap<String, Period> mPeriodMap = new ArrayMap<>();
	{
		for (String period : Period.PERIODS) {
			mPeriodMap.put(period, new Period(period));
		}
	}
	private int mFlag;
	private int mTargetTerm;
	private int mViewTerm;

	private String mClasses;
	private String mSE;
	private String mCode;
	private String mName;
	private String mPinyin;

	private double mPrice;
	private double mChange;
	private double mNet;
	private long mVolume;
	private double mValue;

	private double mRoi;
	private double mDcfOptimistic;
	private double mDcfPessimistic;
	private double mRoe;
	private double mPe;
	private double mPb;
	private long mLocked;
	private long mQuota;
	private long mTrading;
	private long mHold;
	private double mProfit;
	private double mBonus;
	private double mBonusInYear;
	private double mValuation;
	private double mCost;
	private double mShare;
	private double mMarketValue;
	private double mMainBusinessIncome;
	private double mNetProfit;
	private double mNetProfitInYear;
	private double mMainBusinessIncomeInYear;
	private double mNetProfitMargin;
	private double mDebtToNetAssetsRatio;
	private double mBookValuePerShare;
	private double mCashFlowPerShare;
	private double mCashFlowPerShareInYear;
	private double mHistoricalGrowthRate;
	private boolean mHasHistoricalGrowthRate;
	private double mNetProfitPerShare;
	private double mNetProfitPerShareInYear;
	private double mRate;
	private double mDividend;
	private double mDividendInYear;
	private double mYield;
	private double mYieldInYear;
	private double mDividendRatio;
	private double mDividendRatioInYear;
	private String mRDate;
	private String mStatus;
	private long mBuyVolume;
	private double mBuyProfit;
	private long mSellVolume;
	private double mSellProfit;
	private byte[] mShortTrendThumbnail;
	private byte[] mShortRadarThumbnail;
	private byte[] mMediumTrendThumbnail;
	private byte[] mMediumRadarThumbnail;
	private byte[] mLongTrendThumbnail;
	private byte[] mLongRadarThumbnail;
	private double mSignal;
	private long mTargetHold;
	private long mSuggest;
	private double mTee;
	private long mHedgeable;

	public Stock() {
		init();
	}

	public Stock(Stock stock) {
		set(stock);
	}

	public Stock(Cursor cursor) {
		set(cursor);
	}

	public void init() {
		super.init();

		setTableName(DatabaseContract.Stock.TABLE_NAME);

		mClasses = "";
		mSE = "";
		mCode = "";
		mName = "";
		mPinyin = "";

		mFlag = FLAG_NONE;
		mTargetTerm = StockTrend.TERM_NONE;
		mViewTerm = StockTrend.TERM_NONE;
		mLocked = 0;
		mQuota = 0;
		mTrading = 0;
		mHold = 0;

		reset();
	}

	public void reset() {
		super.reset();

		mPrice = 0;
		mChange = 0;
		mNet = 0;
		mVolume = 0;
		mValue = 0;

		mRoi = 0;
		mDcfOptimistic = 0;
		mDcfPessimistic = 0;
		mRoe = 0;
		mPe = 0;
		mPb = 0;
		mProfit = 0;
		mBonus = 0;
		mBonusInYear = 0;
		mValuation = 0;
		mCost = 0;
		mShare = 0;
		mMarketValue = 0;
		mMainBusinessIncome = 0;
		mMainBusinessIncomeInYear = 0;
		mNetProfit = 0;
		mNetProfitInYear = 0;
		mNetProfitMargin = 0;
		mDebtToNetAssetsRatio = 0;
		mBookValuePerShare = 0;
		mCashFlowPerShare = 0;
		mCashFlowPerShareInYear = 0;
		mHistoricalGrowthRate = 0;
		mHasHistoricalGrowthRate = false;
		mNetProfitPerShare = 0;
		mNetProfitPerShareInYear = 0;
		mRate = 0;
		mDividend = 0;
		mDividendInYear = 0;
		mYield = 0;
		mYieldInYear = 0;
		mDividendRatio = 0;
		mDividendRatioInYear = 0;
		mRDate = "";
		mStatus = "";
		mBuyVolume = 0;
		mBuyProfit = 0;
		mSellVolume = 0;
		mSellProfit = 0;
		mSignal = 0;
		mTargetHold = 0;
		mSuggest = 0;
		mTee = 0;
		mHedgeable = 0;
	}

	@Override
	public ContentValues getContentValues() {
		ContentValues contentValues = super.getContentValues();

		contentValues.put(DatabaseContract.COLUMN_FLAG, mFlag);
		contentValues.put(DatabaseContract.COLUMN_TARGET_TERM, mTargetTerm);
		contentValues.put(DatabaseContract.COLUMN_VIEW_TERM, mViewTerm);

		contentValues.put(DatabaseContract.COLUMN_CLASSES, mClasses);
		contentValues.put(DatabaseContract.COLUMN_SE, mSE);
		contentValues.put(DatabaseContract.COLUMN_CODE, mCode);
		contentValues.put(DatabaseContract.COLUMN_NAME, mName);
		contentValues.put(DatabaseContract.COLUMN_PINYIN, mPinyin);

		contentValues.put(DatabaseContract.COLUMN_PRICE, mPrice);
		contentValues.put(DatabaseContract.COLUMN_CHANGE, mChange);
		contentValues.put(DatabaseContract.COLUMN_NET, mNet);
		contentValues.put(DatabaseContract.COLUMN_VOLUME, mVolume);
		contentValues.put(DatabaseContract.COLUMN_VALUE, mValue);

		for (String period : Period.PERIODS) {
			contentValues.put(DatabaseContract.COLUMN_PERIOD_THUMBNAIL(period), getPeriod(period).getThumbnail());
		}
		contentValues.put(DatabaseContract.COLUMN_SHORT_LEVEL, getShortLevelString());
		contentValues.put(DatabaseContract.COLUMN_MEDIUM_LEVEL, getMediumLevelString());
		contentValues.put(DatabaseContract.COLUMN_LONG_LEVEL, getLongLevelString());
		contentValues.put(DatabaseContract.COLUMN_TREND, getTrendString());

		contentValues.put(DatabaseContract.COLUMN_ROI, mRoi);
		contentValues.put(DatabaseContract.COLUMN_DCF_OPTIMISTIC, mDcfOptimistic);
		contentValues.put(DatabaseContract.COLUMN_DCF_PESSIMISTIC, mDcfPessimistic);
		contentValues.put(DatabaseContract.COLUMN_ROE, mRoe);
		contentValues.put(DatabaseContract.COLUMN_PE, mPe);
		contentValues.put(DatabaseContract.COLUMN_PB, mPb);

		contentValues.put(DatabaseContract.COLUMN_LOCKED, mLocked);
		contentValues.put(DatabaseContract.COLUMN_QUOTA, mQuota);
		contentValues.put(DatabaseContract.COLUMN_TRADING, mTrading);
		contentValues.put(DatabaseContract.COLUMN_HOLD, mHold);
		contentValues.put(DatabaseContract.COLUMN_PROFIT, mProfit);
		contentValues.put(DatabaseContract.COLUMN_BONUS, mBonus);
		contentValues.put(DatabaseContract.COLUMN_BONUS_IN_YEAR, mBonusInYear);
		contentValues.put(DatabaseContract.COLUMN_VALUATION, mValuation);
		contentValues.put(DatabaseContract.COLUMN_COST, mCost);
		contentValues.put(DatabaseContract.COLUMN_SHARE, mShare);
		contentValues.put(DatabaseContract.COLUMN_MARKET_VALUE, mMarketValue);
		contentValues.put(DatabaseContract.COLUMN_MAIN_BUSINESS_INCOME, mMainBusinessIncome);
		contentValues.put(DatabaseContract.COLUMN_MAIN_BUSINESS_INCOME_IN_YEAR, mMainBusinessIncomeInYear);
		contentValues.put(DatabaseContract.COLUMN_NET_PROFIT, mNetProfit);
		contentValues.put(DatabaseContract.COLUMN_NET_PROFIT_IN_YEAR, mNetProfitInYear);
		contentValues.put(DatabaseContract.COLUMN_NET_PROFIT_MARGIN, mNetProfitMargin);
		contentValues.put(DatabaseContract.COLUMN_DEBT_TO_NET_ASSETS_RATIO, mDebtToNetAssetsRatio);
		contentValues.put(DatabaseContract.COLUMN_BOOK_VALUE_PER_SHARE, mBookValuePerShare);
		contentValues.put(DatabaseContract.COLUMN_CASH_FLOW_PER_SHARE, mCashFlowPerShare);
		contentValues.put(DatabaseContract.COLUMN_NET_PROFIT_PER_SHARE, mNetProfitPerShare);
		contentValues.put(DatabaseContract.COLUMN_NET_PROFIT_PER_SHARE_IN_YEAR, mNetProfitPerShareInYear);

		contentValues.put(DatabaseContract.COLUMN_RATE, mRate);
		contentValues.put(DatabaseContract.COLUMN_DIVIDEND, mDividend);
		contentValues.put(DatabaseContract.COLUMN_DIVIDEND_IN_YEAR, mDividendInYear);
		contentValues.put(DatabaseContract.COLUMN_YIELD, mYield);
		contentValues.put(DatabaseContract.COLUMN_YIELD_IN_YEAR, mYieldInYear);
		contentValues.put(DatabaseContract.COLUMN_DIVIDEND_RATIO, mDividendRatio);
		contentValues.put(DatabaseContract.COLUMN_DIVIDEND_RATIO_IN_YEAR, mDividendRatioInYear);
		contentValues.put(DatabaseContract.COLUMN_R_DATE, mRDate);
		contentValues.put(DatabaseContract.COLUMN_STATUS, mStatus);
		contentValues.put(DatabaseContract.COLUMN_BUY_PROFIT, mBuyProfit);
		contentValues.put(DatabaseContract.COLUMN_SELL_PROFIT, mSellProfit);
		contentValues.put(DatabaseContract.COLUMN_SHORT_TREND_THUMBNAIL, mShortTrendThumbnail);
		contentValues.put(DatabaseContract.COLUMN_SHORT_RADAR_THUMBNAIL, mShortRadarThumbnail);
		contentValues.put(DatabaseContract.COLUMN_MEDIUM_TREND_THUMBNAIL, mMediumTrendThumbnail);
		contentValues.put(DatabaseContract.COLUMN_MEDIUM_RADAR_THUMBNAIL, mMediumRadarThumbnail);
		contentValues.put(DatabaseContract.COLUMN_LONG_TREND_THUMBNAIL, mLongTrendThumbnail);
		contentValues.put(DatabaseContract.COLUMN_LONG_RADAR_THUMBNAIL, mLongRadarThumbnail);
		contentValues.put(DatabaseContract.COLUMN_SIGNAL, mSignal);
		contentValues.put(DatabaseContract.COLUMN_TEE, mTee);
		contentValues.put(DatabaseContract.COLUMN_HEDGEABLE, mHedgeable);
		return contentValues;
	}

	public ContentValues getContentValuesInformation() {
		ContentValues contentValues = super.getContentValues();

		contentValues.put(DatabaseContract.COLUMN_CLASSES, mClasses);
		contentValues.put(DatabaseContract.COLUMN_PINYIN, mPinyin);
		contentValues.put(DatabaseContract.COLUMN_SHARE, mShare);
		return contentValues;
	}

	public ContentValues getContentValuesRealTime() {
		ContentValues contentValues = super.getContentValues();

		contentValues.put(DatabaseContract.COLUMN_NAME, mName);
		contentValues.put(DatabaseContract.COLUMN_PRICE, mPrice);
		contentValues.put(DatabaseContract.COLUMN_CHANGE, mChange);
		contentValues.put(DatabaseContract.COLUMN_NET, mNet);
		contentValues.put(DatabaseContract.COLUMN_VOLUME, mVolume);
		contentValues.put(DatabaseContract.COLUMN_VALUE, mValue);
		return contentValues;
	}

	public ContentValues getContentValuesEdit() {
		ContentValues contentValues = super.getContentValues();

		contentValues.put(DatabaseContract.COLUMN_FLAG, mFlag);
		contentValues.put(DatabaseContract.COLUMN_TARGET_TERM, mTargetTerm);
		contentValues.put(DatabaseContract.COLUMN_VIEW_TERM, mViewTerm);
		contentValues.put(DatabaseContract.COLUMN_CLASSES, mClasses);
		contentValues.put(DatabaseContract.COLUMN_SE, mSE);
		contentValues.put(DatabaseContract.COLUMN_CODE, mCode);
		contentValues.put(DatabaseContract.COLUMN_NAME, mName);
		contentValues.put(DatabaseContract.COLUMN_SHORT_LEVEL, getShortLevelString());
		contentValues.put(DatabaseContract.COLUMN_MEDIUM_LEVEL, getMediumLevelString());
		contentValues.put(DatabaseContract.COLUMN_LONG_LEVEL, getLongLevelString());
		contentValues.put(DatabaseContract.COLUMN_LOCKED, mLocked);
		contentValues.put(DatabaseContract.COLUMN_QUOTA, mQuota);
		contentValues.put(DatabaseContract.COLUMN_TRADING, mTrading);
		contentValues.put(DatabaseContract.COLUMN_TEE, mTee);
		contentValues.put(DatabaseContract.COLUMN_HEDGEABLE, mHedgeable);
		return contentValues;
	}

	public void set(Stock stock) {
		if (stock == null) {
			return;
		}

		init();

		super.set(stock);

		setClasses(stock.mClasses);
		setSE(stock.mSE);
		setCode(stock.mCode);
		setName(stock.mName);
		setPinyin(stock.mPinyin);

		setPrice(stock.mPrice);
		setChange(stock.mChange);
		setNet(stock.mNet);
		setVolume(stock.mVolume);
		setValue(stock.mValue);

		for (String period : Period.PERIODS) {
			getPeriod(period).setThumbnail(stock.getPeriod(period).getThumbnail());
			getPeriod(period).setShortLevel(stock.getPeriod(period).getShortLevel());
			getPeriod(period).setMediumLevel(stock.getPeriod(period).getMediumLevel());
			getPeriod(period).setLongLevel(stock.getPeriod(period).getLongLevel());
			getPeriod(period).setTrend(stock.getPeriod(period).getTrend());
		}

		setFlag(stock.mFlag);
		setTargetTerm(stock.mTargetTerm);
		setViewTerm(stock.mViewTerm);

		setRoi(stock.mRoi);
		setDcfOptimistic(stock.mDcfOptimistic);
		setDcfPessimistic(stock.mDcfPessimistic);
		setRoe(stock.mRoe);
		setPe(stock.mPe);
		setPb(stock.mPb);
		setLocked(stock.mLocked);
		setQuota(stock.mQuota);
		setTrading(stock.mTrading);
		setHold(stock.mHold);
		setProfit(stock.mProfit);
		setBonus(stock.mBonus);
		setBonusInYear(stock.mBonusInYear);
		setValuation(stock.mValuation);
		setCost(stock.mCost);
		setShare(stock.mShare);
		setMarketValue(stock.mMarketValue);
		setMainBusinessIncome(stock.mMainBusinessIncome);
		setMainBusinessIncomeInYear(stock.mMainBusinessIncomeInYear);
		setNetProfit(stock.mNetProfit);
		setNetProfitInYear(stock.mNetProfitInYear);
		setNetProfitMargin(stock.mNetProfitMargin);
		setDebtToNetAssetsRatio(stock.mDebtToNetAssetsRatio);
		setBookValuePerShare(stock.mBookValuePerShare);
		setCashFlowPerShare(stock.mCashFlowPerShare);
		setNetProfitPerShare(stock.mNetProfitPerShare);
		setNetProfitPerShareInYear(stock.mNetProfitPerShareInYear);
		setRate(stock.mRate);
		setDividend(stock.mDividend);
		setDividendInYear(stock.mDividendInYear);
		setYield(stock.mYield);
		setYieldInYear(stock.mYieldInYear);
		setDividendRatio(stock.mDividendRatio);
		setDividendRatioInYear(stock.mDividendRatioInYear);
		setRDate(stock.mRDate);
		setStatus(stock.mStatus);
		setBuyVolume(stock.mBuyVolume);
		setBuyProfit(stock.mBuyProfit);
		setSellVolume(stock.mSellVolume);
		setSellProfit(stock.mSellProfit);
		setShortTrendThumbnail(stock.mShortTrendThumbnail);
		setShortRadarThumbnail(stock.mShortRadarThumbnail);
		setMediumTrendThumbnail(stock.mMediumTrendThumbnail);
		setMediumRadarThumbnail(stock.mMediumRadarThumbnail);
		setLongTrendThumbnail(stock.mLongTrendThumbnail);
		setLongRadarThumbnail(stock.mLongRadarThumbnail);
		setSignal(stock.mSignal);
		setTee(stock.mTee);
		setHedgeable(stock.mHedgeable);
	}

	@Override
	public void set(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		init();

		super.set(cursor);

		setClasses(cursor);
		setSE(cursor);
		setCode(cursor);
		setName(cursor);
		setPinyin(cursor);
		setPrice(cursor);
		setChange(cursor);
		setNet(cursor);
		setVolume(cursor);
		setValue(cursor);

		for (String period : Period.PERIODS) {
			getPeriod(period).setThumbnail(cursor);
			getPeriod(period).setShortLevel(cursor);
			getPeriod(period).setMediumLevel(cursor);
			getPeriod(period).setLongLevel(cursor);
			getPeriod(period).setTrend(cursor);
		}

		setFlag(cursor);
		setTargetTerm(cursor);
		setViewTerm(cursor);

		setRoi(cursor);
		setDcfOptimistic(cursor);
		setDcfPessimistic(cursor);
		setRoe(cursor);
		setPe(cursor);
		setPb(cursor);
		setLocked(cursor);
		setQuota(cursor);
		setTrading(cursor);
		setHold(cursor);
		setProfit(cursor);
		setBonus(cursor);
		setBonusInYear(cursor);
		setValuation(cursor);
		setCost(cursor);
		setShare(cursor);
		setMarketValue(cursor);
		setMainBusinessIncome(cursor);
		setMainBusinessIncomeInYear(cursor);
		setNetProfit(cursor);
		setNetProfitInYear(cursor);
		setNetProfitMargin(cursor);
		setDebtToNetAssetsRatio(cursor);
		setBookValuePerShare(cursor);
		setCashFlowPerShare(cursor);
		setNetProfitPerShare(cursor);
		setNetProfitPerShareInYear(cursor);

		setRate(cursor);
		setDividend(cursor);
		setDividendInYear(cursor);
		setYield(cursor);
		setYieldInYear(cursor);
		setDividendRatio(cursor);
		setDividendRatioInYear(cursor);
		setRDate(cursor);
		setStatus(cursor);
		setBuyProfit(cursor);
		setSellProfit(cursor);
		setShortTrendThumbnail(cursor);
		setShortRadarThumbnail(cursor);
		setMediumTrendThumbnail(cursor);
		setMediumRadarThumbnail(cursor);
		setLongTrendThumbnail(cursor);
		setLongRadarThumbnail(cursor);
		setSignal(cursor);
		setTee(cursor);
		setHedgeable(cursor);
	}

	public String getClasses() {
		return mClasses;
	}

	public void setClasses(String classes) {
		mClasses = classes;
	}

	void setClasses(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setClasses(cursor.getString(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_CLASSES)));
	}

	public String getSE() {
		return mSE;
	}

	public void setSE(String se) {
		mSE = se;
	}

	public void setSE(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setSE(cursor.getString(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_SE)));
	}

	public String getCode() {
		return mCode;
	}

	public void setCode(String code) {
		mCode = code;
	}

	public void setCode(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setCode(cursor.getString(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_CODE)));
	}

	public String getSeCode() {
		return mSE + mCode;
	}

	public String getSeCodeUpperCase() {
		return mSE.toUpperCase() + mCode;
	}

	public String getName() {
		return mName;
	}

	public void setName(String name) {
		mName = name;
	}

	public void setName(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setName(cursor.getString(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_NAME)));
	}

	public String getPinyin() {
		return mPinyin;
	}

	public void setPinyin(String pinyin) {
		mPinyin = pinyin;
	}

	void setPinyin(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setPinyin(cursor.getString(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_PINYIN)));
	}

	public int getFlag() {
		return mFlag;
	}

	public void setFlag(int flag) {
		mFlag = flag;
	}

	void setFlag(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setFlag(cursor.getInt(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_FLAG)));
	}

	public double getPrice() {
		return mPrice;
	}

	public void setPrice(double price) {
		mPrice = price;
	}

	void setPrice(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setPrice(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_PRICE)));
	}

	public double getChange() {
		return mChange;
	}

	public void setChange(double change) {
		mChange = change;
	}

	void setChange(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setChange(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_CHANGE)));
	}

	public double getNet() {
		return mNet;
	}

	public void setNet(double net) {
		mNet = net;
	}

	void setNet(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setNet(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_NET)));
	}

	public long getVolume() {
		return mVolume;
	}

	public void setVolume(long volume) {
		mVolume = volume;
	}

	void setVolume(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setVolume(cursor.getLong(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_VOLUME)));
	}

	public double getValue() {
		return mValue;
	}

	public void setValue(double value) {
		mValue = value;
	}

	void setValue(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setValue(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_VALUE)));
	}

	public long getLocked() {
		return mLocked;
	}

	public void setLocked(long locked) {
		mLocked = locked;
	}

	void setLocked(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setLocked(cursor.getLong(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_LOCKED)));
	}

	public long getQuota() {
		return mQuota;
	}

	public void setQuota(long quota) {
		mQuota = quota;
	}

	void setQuota(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setQuota(cursor.getLong(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_QUOTA)));
	}

	public  long getTrading() {
		return mTrading;
	}

	public void setTrading(long trading) {
		mTrading = trading;
	}

	void setTrading(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setTrading(cursor.getLong(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_TRADING)));
	}

	public long getHold() {
		return mHold;
	}

	public void setHold(long hold) {
		mHold = hold;
	}

	void setHold(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setHold(cursor.getLong(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_HOLD)));
	}

	public double getCost() {
		return mCost;
	}

	public void setCost(double cost) {
		mCost = cost;
	}

	void setCost(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setCost(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_COST)));
	}

	public double getProfit() {
		return mProfit;
	}

	public void setProfit(double profit) {
		mProfit = profit;
	}

	void setProfit(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setProfit(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_PROFIT)));
	}

	public double getBonus() {
		return mBonus;
	}

	public void setBonus(double bonus) {
		mBonus = bonus;
	}

	void setBonus(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setBonus(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_BONUS)));
	}

	public double getBonusInYear() {
		return mBonusInYear;
	}

	public void setBonusInYear(double bonusInYear) {
		mBonusInYear = bonusInYear;
	}

	void setBonusInYear(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setBonusInYear(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_BONUS_IN_YEAR)));
	}

	public double getValuation() {
		return mValuation;
	}

	public void setValuation(double valuation) {
		mValuation = valuation;
	}

	void setValuation(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setValuation(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_VALUATION)));
	}

	public double getShare() {
		return mShare;
	}

	public void setShare(double share) {
		mShare = share;
	}

	void setShare(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setShare(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_SHARE)));
	}

	public double getMarkerValue() {
		return mMarketValue;
	}

	public void setMarketValue(double marketValue) {
		mMarketValue = marketValue;
	}

	void setMarketValue(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setMarketValue(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_MARKET_VALUE)));
	}

	public double getMainBusinessIncome() {
		return mMainBusinessIncome;
	}

	public void setMainBusinessIncome(double mainBusinessIncome) {
		mMainBusinessIncome = mainBusinessIncome;
	}

	void setMainBusinessIncome(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setMainBusinessIncome(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_MAIN_BUSINESS_INCOME)));
	}

	public double getMainBusinessIncomeInYear() {
		return mMainBusinessIncomeInYear;
	}

	public void setMainBusinessIncomeInYear(double mainBusinessIncomeInYear) {
		mMainBusinessIncomeInYear = mainBusinessIncomeInYear;
	}

	void setMainBusinessIncomeInYear(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setMainBusinessIncomeInYear(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_MAIN_BUSINESS_INCOME_IN_YEAR)));
	}

	public double getDebtToNetAssetsRatio() {
		return mDebtToNetAssetsRatio;
	}

	public void setDebtToNetAssetsRatio(double debtToNetAssetsRatio) {
		mDebtToNetAssetsRatio = debtToNetAssetsRatio;
	}

	void setDebtToNetAssetsRatio(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setDebtToNetAssetsRatio(cursor
				.getDouble(cursor
						.getColumnIndexOrThrow(DatabaseContract.COLUMN_DEBT_TO_NET_ASSETS_RATIO)));
	}

	public double getBookValuePerShare() {
		return mBookValuePerShare;
	}

	public void setBookValuePerShare(double bookValuePerShare) {
		mBookValuePerShare = bookValuePerShare;
	}

	void setBookValuePerShare(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setBookValuePerShare(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_BOOK_VALUE_PER_SHARE)));
	}

	public double getCashFlowPerShare() {
		return mCashFlowPerShare;
	}

	public void setCashFlowPerShare(double cashFlowPerShare) {
		mCashFlowPerShare = cashFlowPerShare;
	}

	void setCashFlowPerShare(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setCashFlowPerShare(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_CASH_FLOW_PER_SHARE)));
	}

	public double getNetProfit() {
		return mNetProfit;
	}

	public void setNetProfit(double netProfit) {
		mNetProfit = netProfit;
	}

	void setNetProfit(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setNetProfit(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_NET_PROFIT)));
	}

	public double getNetProfitInYear() {
		return mNetProfitInYear;
	}

	public void setNetProfitInYear(double netProfitInYear) {
		mNetProfitInYear = netProfitInYear;
	}

	void setNetProfitInYear(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setNetProfitInYear(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_NET_PROFIT_IN_YEAR)));
	}

	public double getNetProfitMargin() {
		return mNetProfitMargin;
	}

	public void setNetProfitMargin(double netProfitMargin) {
		mNetProfitMargin = netProfitMargin;
	}

	void setNetProfitMargin(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setNetProfitMargin(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_NET_PROFIT_MARGIN)));
	}

	public double getNetProfitPerShare() {
		return mNetProfitPerShare;
	}

	public void setNetProfitPerShare(double netProfitPerShare) {
		mNetProfitPerShare = netProfitPerShare;
	}

	void setNetProfitPerShare(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setNetProfitPerShare(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_NET_PROFIT_PER_SHARE)));
	}

	public double getNetProfitPerShareInYear() {
		return mNetProfitPerShareInYear;
	}

	public void setNetProfitPerShareInYear(double netProfitPerShareInYear) {
		mNetProfitPerShareInYear = netProfitPerShareInYear;
	}

	void setNetProfitPerShareInYear(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setNetProfitPerShareInYear(cursor
				.getDouble(cursor
						.getColumnIndexOrThrow(DatabaseContract.COLUMN_NET_PROFIT_PER_SHARE_IN_YEAR)));
	}

	public double getRate() {
		return mRate;
	}

	public void setRate(double rate) {
		mRate = rate;
	}

	void setRate(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setRate(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_RATE)));
	}

	public double getRoi() {
		return mRoi;
	}

	public void setRoi(double roi) {
		mRoi = roi;
	}

	void setRoi(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setRoi(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_ROI)));
	}

	public double getDcfOptimistic() {
		return mDcfOptimistic;
	}

	public void setDcfOptimistic(double dcfOptimistic) {
		mDcfOptimistic = dcfOptimistic;
	}

	void setDcfOptimistic(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setDcfOptimistic(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_DCF_OPTIMISTIC)));
	}

	public double getDcfPessimistic() {
		return mDcfPessimistic;
	}

	public void setDcfPessimistic(double dcfPessimistic) {
		mDcfPessimistic = dcfPessimistic;
	}

	void setDcfPessimistic(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setDcfPessimistic(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_DCF_PESSIMISTIC)));
	}

	public double getRoe() {
		return mRoe;
	}

	public void setRoe(double roe) {
		mRoe = roe;
	}

	void setRoe(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setRoe(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_ROE)));
	}

	public double getPe() {
		return mPe;
	}

	public void setPe(double pe) {
		mPe = pe;
	}

	void setPe(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setPe(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_PE)));
	}

	public double getPb() {
		return mPb;
	}

	public void setPb(double pb) {
		mPb = pb;
	}

	void setPb(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setPb(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_PB)));
	}

	public double getDividend() {
		return mDividend;
	}

	public void setDividend(double dividend) {
		mDividend = dividend;
	}

	void setDividend(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setDividend(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_DIVIDEND)));
	}

	public double getDividendInYear() {
		return mDividendInYear;
	}

	public void setDividendInYear(double dividendInYear) {
		mDividendInYear = dividendInYear;
	}

	void setDividendInYear(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setDividendInYear(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_DIVIDEND_IN_YEAR)));
	}

	public double getYield() {
		return mYield;
	}

	public void setYield(double yield) {
		mYield = yield;
	}

	void setYield(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setYield(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_YIELD)));
	}

	public double getYieldInYear() {
		return mYieldInYear;
	}

	public void setYieldInYear(double yieldInYear) {
		mYieldInYear = yieldInYear;
	}

	void setYieldInYear(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setYieldInYear(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_YIELD_IN_YEAR)));
	}

	public double getDividendRatio() {
		return mDividendRatio;
	}

	public void setDividendRatio(double dividendRatio) {
		mDividendRatio = dividendRatio;
	}

	void setDividendRatio(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setDividendRatio(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_DIVIDEND_RATIO)));
	}

	public double getDividendRatioInYear() {
		return mDividendRatioInYear;
	}

	public void setDividendRatioInYear(double dividendRatioInYear) {
		mDividendRatioInYear = dividendRatioInYear;
	}

	void setDividendRatioInYear(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setDividendRatioInYear(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_DIVIDEND_RATIO_IN_YEAR)));
	}

	public String getRDate() {
		return mRDate;
	}

	public void setRDate(String rDate) {
		mRDate = rDate;
	}

	void setRDate(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setRDate(cursor.getString(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_R_DATE)));
	}

	public String getStatus() {
		return mStatus;
	}

	public void setStatus(String status) {
		mStatus = status;
	}

	void setStatus(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setStatus(cursor.getString(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_STATUS)));
	}

	public long getBuyVolume() {
		return mBuyVolume;
	}

	public void setBuyVolume(long buyVolume) {
		mBuyVolume = buyVolume;
	}

	public double getBuyProfit() {
		return mBuyProfit;
	}

	public void setBuyProfit(double buyProfit) {
		mBuyProfit = buyProfit;
	}

	void setBuyProfit(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setBuyProfit(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_BUY_PROFIT)));
	}

	public long getSellVolume() {
		return mSellVolume;
	}

	public void setSellVolume(long sellVolume) {
		mSellVolume = sellVolume;
	}

	public double getSellProfit() {
		return mSellProfit;
	}

	public void setSellProfit(double sellProfit) {
		mSellProfit = sellProfit;
	}

	void setSellProfit(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setSellProfit(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_SELL_PROFIT)));
	}

	public void setTrendThumbnail(byte[] trendThumbnail, int term) {
		if (term == StockTrend.TERM_SHORT) {
			setShortTrendThumbnail(trendThumbnail);
		} else if (term == StockTrend.TERM_MEDIUM) {
			setMediumTrendThumbnail(trendThumbnail);
		} else if (term == StockTrend.TERM_LONG) {
			setLongTrendThumbnail(trendThumbnail);
		}
	}

	public void setRadarThumbnail(byte[] radarThumbnail, int term) {
		if (term == StockTrend.TERM_SHORT) {
			setShortRadarThumbnail(radarThumbnail);
		} else if (term == StockTrend.TERM_MEDIUM) {
			setMediumRadarThumbnail(radarThumbnail);
		} else if (term == StockTrend.TERM_LONG) {
			setLongRadarThumbnail(radarThumbnail);
		}
	}

	public byte[] getShortTrendThumbnail() {
		return mShortTrendThumbnail;
	}

	public void setShortTrendThumbnail(byte[] trendThumbnail) {
		mShortTrendThumbnail = trendThumbnail;
	}

	public void setShortTrendThumbnail(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}
		setShortTrendThumbnail(cursor.getBlob(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_SHORT_TREND_THUMBNAIL)));
	}

	public byte[] getShortRadarThumbnail() {
		return mShortRadarThumbnail;
	}

	public void setShortRadarThumbnail(byte[] radarThumbnail) {
		mShortRadarThumbnail = radarThumbnail;
	}

	public void setShortRadarThumbnail(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}
		setShortRadarThumbnail(cursor.getBlob(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_SHORT_RADAR_THUMBNAIL)));
	}

	public byte[] getMediumTrendThumbnail() {
		return mMediumTrendThumbnail;
	}

	public void setMediumTrendThumbnail(byte[] trendThumbnail) {
		mMediumTrendThumbnail = trendThumbnail;
	}

	public void setMediumTrendThumbnail(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}
		setMediumTrendThumbnail(cursor.getBlob(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_MEDIUM_TREND_THUMBNAIL)));
	}

	public byte[] getMediumRadarThumbnail() {
		return mMediumRadarThumbnail;
	}

	public void setMediumRadarThumbnail(byte[] radarThumbnail) {
		mMediumRadarThumbnail = radarThumbnail;
	}

	public void setMediumRadarThumbnail(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}
		setMediumRadarThumbnail(cursor.getBlob(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_MEDIUM_RADAR_THUMBNAIL)));
	}

	public byte[] getLongTrendThumbnail() {
		return mLongTrendThumbnail;
	}

	public void setLongTrendThumbnail(byte[] trendThumbnail) {
		mLongTrendThumbnail = trendThumbnail;
	}

	public void setLongTrendThumbnail(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}
		setLongTrendThumbnail(cursor.getBlob(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_LONG_TREND_THUMBNAIL)));
	}

	public byte[] getLongRadarThumbnail() {
		return mLongRadarThumbnail;
	}

	public void setLongRadarThumbnail(byte[] radarThumbnail) {
		mLongRadarThumbnail = radarThumbnail;
	}

	public void setLongRadarThumbnail(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}
		setLongRadarThumbnail(cursor.getBlob(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_LONG_RADAR_THUMBNAIL)));
	}

	public byte[] getPeriodThumbnail(String period) {
		return getPeriod(period).getThumbnail();
	}

	public void setPeriodThumbnail(String period, byte[] thumbnail) {
		getPeriod(period).setThumbnail(thumbnail);
	}

	public double getSignal() {
		return mSignal;
	}

	public void setSignal(double signal) {
		mSignal = signal;
	}

	void setSignal(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setSignal(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_SIGNAL)));
	}

	public long getTargetHold() {
		return mTargetHold;
	}

	public void setTargetHold(long targetHold) {
		mTargetHold = targetHold;
	}

	public long getSuggest() {
		return mSuggest;
	}

	public void setSuggest(long suggest) {
		mSuggest = suggest;
	}

	public double getTee() {
		return mTee;
	}

	public void setTee(double tee) {
		mTee = Utility.Round2(tee);
	}

	void setTee(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setTee(cursor.getDouble(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_TEE)));
	}

	public long getHedgeable() {
		return mHedgeable;
	}

	public void setHedgeable(long hedgeable) {
		mHedgeable = hedgeable;
	}

	void setHedgeable(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}

		setHedgeable(cursor.getLong(cursor
				.getColumnIndexOrThrow(DatabaseContract.COLUMN_HEDGEABLE)));
	}

	public void addFlag(int flag) {
		mFlag |= flag;
	}

	public void removeFlag(int flag) {
		if (hasFlag(flag)) {
			mFlag &= ~flag;
		}
	}

	public boolean hasFlag(int flag) {
		return (mFlag & flag) == flag;
	}

	public int getTargetTerm() {
		return mTargetTerm;
	}

	public void setTargetTerm(int term) {
		mTargetTerm = normalizeTerm(term);
	}

	void setTargetTerm(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}
		int index = cursor.getColumnIndex(DatabaseContract.COLUMN_TARGET_TERM);
		setTargetTerm(index >= 0 ? cursor.getInt(index) : StockTrend.TERM_NONE);
	}

	public int getViewTerm() {
		return mViewTerm;
	}

	public void setViewTerm(int term) {
		mViewTerm = normalizeTerm(term);
	}

	void setViewTerm(Cursor cursor) {
		if (cursor == null || cursor.isClosed()) {
			return;
		}
		int index = cursor.getColumnIndex(DatabaseContract.COLUMN_VIEW_TERM);
		setViewTerm(index >= 0 ? cursor.getInt(index) : StockTrend.TERM_NONE);
	}

	private static int normalizeTerm(int term) {
		if (term == StockTrend.TERM_SHORT || term == StockTrend.TERM_MEDIUM || term == StockTrend.TERM_LONG) {
			return term;
		}
		return StockTrend.TERM_NONE;
	}

	public ArrayList<StockFinancial> getFinancialList() {
		return mStockFinancialList;
	}

	public ArrayList<StockShare> getStockShareList() {
		return mStockShareList;
	}

	public ArrayList<StockBonus> getStockBonusList() {
		return mStockBonusList;
	}

	public ArrayList<StockDeal> getStockDealList() {
		return mStockDealList;
	}

	public ArrayMap<String, StockTrend> getStockTrendMap() {
		return mStockTrendMap;
	}

	public StockTrend getStockTrend(String period, int level) {
		String key = period + Symbol.L + level;
		StockTrend stockTrend = mStockTrendMap.get(key);
		if (stockTrend == null) {
			stockTrend = new StockTrend();
		}
		return stockTrend;
	}

	public Period getPeriod(String period) {
		return mPeriodMap.get(period);
	}

	public ArrayMap<String, StockRadar> getStockRadarMap(String period) {
		return getPeriod(period).getStockRadarMap();
	}

	public ArrayList<StockData> getVertexList(String period, int level) {
		return getPeriod(period).getVertexList(level);
	}

	public ArrayList<StockData> getStockDataList(String period, int level) {
		return getPeriod(period).getStockDataList(level);
	}

	public ArrayList<StockTrend> getStockTrendList(String period, int level) {
		return getPeriod(period).getStockTrendList(level);
	}

	public int getTargetLevel(String period) {
		return getTargetLevel(period, mTargetTerm);
	}

	public int getTargetLevel(String period, int term) {
		if (term == StockTrend.TERM_SHORT) {
			return getShortLevel(period);
		} else if (term == StockTrend.TERM_MEDIUM) {
			return getMediumLevel(period);
		} else if (term == StockTrend.TERM_LONG) {
			return getLongLevel(period);
		} else {
			return StockTrend.LEVEL_NONE;
		}
	}

	public void setTargetLevel(String period, int level) {
		setTargetLevel(period, level, mTargetTerm);
	}

	public void setTargetLevel(String period, int level, int term) {
		if (term == StockTrend.TERM_SHORT) {
			setShortLevel(period, level);
		} else if (term == StockTrend.TERM_MEDIUM) {
			setMediumLevel(period, level);
		} else if (term == StockTrend.TERM_LONG) {
			setLongLevel(period, level);
		}
	}

	public int getShortLevel(String period) {
		return getPeriod(period).getShortLevel();
	}

	public void setShortLevel(String period, int level) {
		getPeriod(period).setShortLevel(level);
	}

	public void setShortLevel(String levelString) {
		for (String period : Period.PERIODS) {
			getPeriod(period).setShortLevel(getPeriod(period).fromLevelString(levelString));
		}
	}

	public int getMediumLevel(String period) {
		return getPeriod(period).getMediumLevel();
	}

	public void setMediumLevel(String period, int level) {
		getPeriod(period).setMediumLevel(level);
	}

	public void setMediumLevel(String levelString) {
		for (String period : Period.PERIODS) {
			getPeriod(period).setMediumLevel(getPeriod(period).fromLevelString(levelString));
		}
	}

	public int getLongLevel(String period) {
		return getPeriod(period).getLongLevel();
	}

	public void setLongLevel(String period, int level) {
		getPeriod(period).setLongLevel(level);
	}

	public void setLongLevel(String levelString) {
		for (String period : Period.PERIODS) {
			getPeriod(period).setLongLevel(getPeriod(period).fromLevelString(levelString));
		}
	}

	public String getTrend(String period) {
		return getPeriod(period).getTrend();
	}

	public void setTrend(String period, String trend) {
		getPeriod(period).setTrend(trend);
	}

	public Radar getRadar(String period, int level) {
		return getPeriod(period).getRadar(level);
	}

	public void setRadar(String period, int level, Radar radar) {
		getPeriod(period).setRadar(level, radar);
	}

	public void setupMarketValue() {
		if (mPrice == 0) {
			mMarketValue = 0;
			return;
		}

		if (mShare == 0) {
			mMarketValue = 0;
			return;
		}

		mMarketValue = Utility.Round2(mPrice * mShare);
	}

	public void setupNetProfitMargin() {
		if ((mNetProfitInYear <= 0) || (mMainBusinessIncomeInYear <= 0)) {
			mNetProfitMargin = 0;
			return;
		}

		mNetProfitMargin = Utility.Round2(100 * mNetProfitInYear / mMainBusinessIncomeInYear);
	}

	public void setupNetProfitPerShare() {
		if (mShare == 0) {
			mNetProfitPerShare = 0;
			return;
		}

		mNetProfitPerShare = Utility.Round2(mNetProfit / mShare);
	}

	public void setupNetProfitPerShareInYear(
			ArrayList<StockFinancial> stockFinancialList) {
		double mainBusinessIncome = 0;
		double netProfit = 0;
		double netProfitPerShare = 0;

		if (mShare == 0) {
			return;
		}

		if ((stockFinancialList == null)
				|| (stockFinancialList.size() < Constant.SEASONS_IN_A_YEAR + 1)) {
			return;
		}

		mMainBusinessIncomeInYear = 0;
		mNetProfitInYear = 0;
		mNetProfitPerShareInYear = 0;

		for (int i = 0; i < Constant.SEASONS_IN_A_YEAR; i++) {
			StockFinancial stockFinancial = stockFinancialList.get(i);
			StockFinancial prev = stockFinancialList.get(i + 1);

			if (stockFinancial.getDate().contains("03-31")) {
				mainBusinessIncome = stockFinancial.getMainBusinessIncome();
				netProfit = stockFinancial.getNetProfit();
				netProfitPerShare = stockFinancial.getNetProfit() / mShare;
			} else {
				mainBusinessIncome = stockFinancial.getMainBusinessIncome() - prev.getMainBusinessIncome();
				netProfit = stockFinancial.getNetProfit() - prev.getNetProfit();
				netProfitPerShare = (stockFinancial.getNetProfit() - prev
						.getNetProfit()) / mShare;
			}

			mMainBusinessIncomeInYear += mainBusinessIncome;
			mNetProfitInYear += netProfit;
			mNetProfitPerShareInYear += netProfitPerShare;
		}

		mNetProfitPerShareInYear = Utility.Round2(mNetProfitPerShareInYear);
	}

	/**
	 * 由滚动四个季度推导 TTM 每股经营现金流（OPNCFPS），作为 DCF 的自由现金流基数。
	 * 财报现金流量表为年初至今累计值，需按季度做差；一季报直接取当期值。
	 */
	public void setupCashFlowPerShareInYear(ArrayList<StockFinancial> stockFinancialList) {
		mCashFlowPerShareInYear = mCashFlowPerShare;

		if ((stockFinancialList == null)
				|| (stockFinancialList.size() < Constant.SEASONS_IN_A_YEAR + 1)) {
			return;
		}

		double cashFlowPerShareInYear = 0;
		for (int i = 0; i < Constant.SEASONS_IN_A_YEAR; i++) {
			StockFinancial current = stockFinancialList.get(i);
			StockFinancial prev = stockFinancialList.get(i + 1);

			if (current == null || prev == null) {
				return;
			}

			if (current.getDate().contains("03-31")) {
				cashFlowPerShareInYear += current.getCashFlowPerShare();
			} else {
				cashFlowPerShareInYear += current.getCashFlowPerShare()
						- prev.getCashFlowPerShare();
			}
		}

		if (cashFlowPerShareInYear > 0) {
			mCashFlowPerShareInYear = Utility.Round2(cashFlowPerShareInYear);
		}
	}

	public void setupRate(
			ArrayList<StockFinancial> stockFinancialList) {
		double netProfitPerShare = 0;
		double netProfitPerShareLastYear = 0;

		if (mShare == 0) {
			mRate = 0;
			return;
		}

		if ((stockFinancialList == null)
				|| (stockFinancialList.size() < 2 * Constant.SEASONS_IN_A_YEAR + 1)) {
			mRate = 0;
			return;
		}

		netProfitPerShareLastYear = 0;

		for (int i = Constant.SEASONS_IN_A_YEAR; i < 2 * Constant.SEASONS_IN_A_YEAR; i++) {
			StockFinancial stockFinancial = stockFinancialList.get(i);
			StockFinancial prev = stockFinancialList.get(i + 1);

			if (stockFinancial.getDate().contains("03-31")) {
				netProfitPerShare = stockFinancial.getNetProfit() / mShare;
			} else {
				netProfitPerShare = (stockFinancial.getNetProfit() - prev
						.getNetProfit()) / mShare;
			}

			netProfitPerShareLastYear += netProfitPerShare;
		}

		if (netProfitPerShareLastYear == 0) {
			mRate = 0;
			return;
		}

		mRate = Utility.Round2(mNetProfitPerShareInYear / netProfitPerShareLastYear);
	}

	public void setupDebtToNetAssetsRatio(ArrayList<StockFinancial> stockFinancialList) {
		if ((stockFinancialList == null)
				|| (stockFinancialList.size() < Constant.SEASONS_IN_A_YEAR + 1)) {
			mDebtToNetAssetsRatio = 0;
			return;
		}

		mDebtToNetAssetsRatio = Utility.Round2(stockFinancialList.get(0).getDebtToNetAssetsRatio());
	}

	public void setupRoe(ArrayList<StockFinancial> stockFinancialList) {
		double bookValuePerShare = 0;

		if ((stockFinancialList == null)
				|| (stockFinancialList.size() < Constant.SEASONS_IN_A_YEAR + 1)) {
			mRoe = 0;
			return;
		}

		bookValuePerShare = stockFinancialList.get(Constant.SEASONS_IN_A_YEAR)
				.getBookValuePerShare();

		if (bookValuePerShare == 0) {
			mRoe = 0;
			return;
		}

		mRoe = Utility.Round2(100 * mNetProfitPerShareInYear
				/ bookValuePerShare);
	}

	public void setupPe() {
		if (mPrice == 0 || mNetProfitPerShareInYear <= 0) {
			mPe = 0;
			return;
		}

		mPe = Utility.Round2(mPrice / mNetProfitPerShareInYear);
	}

	public void setupPb() {
		if (mBookValuePerShare == 0) {
			mPb = 0;
			return;
		}

		mPb = Utility.Round2(mPrice / mBookValuePerShare);
	}

	public void setupBonus() {
		if (mHold == 0) {
			mBonus = 0;
			mBonusInYear = 0;
			return;
		}

		mBonus = mDividend / 10.0 * mHold;
		mBonusInYear = mDividendInYear / 10.0 * mHold;
	}

	public void setupYield() {
		if (mPrice == 0) {
			mYield = 0;
			mYieldInYear = 0;
			return;
		}

		mYield = Utility.Round2(100.0 * mDividend / 10.0 / mPrice);
		mYieldInYear = Utility.Round2(100.0 * mDividendInYear / 10.0 / mPrice);
	}

	public void setupDividendRatio() {
		if (mNetProfitPerShareInYear <= 0) {
			mDividendRatio = 0;
			mDividendRatioInYear = 0;
			return;
		}

		mDividendRatio = Utility.Round2((100 * mDividend / 10.0) / mNetProfitPerShareInYear);
		mDividendRatioInYear = Utility.Round2((100 * mDividendInYear / 10.0) / mNetProfitPerShareInYear);
	}

	public void setupRoi() {
		if ((mNetProfitPerShareInYear <= 0 || mPrice == 0 || mNetProfitInYear <= 0) || (mMainBusinessIncomeInYear <= 0)) {
			mRoi = 0;
			return;
		}

//		mRoi = Utility.Round(mRoe * (100.0 * 1.0 / mPe + mYield) * mNetProfitMargin * mRate * ROI_COEFFICIENT,
//				Constant.DOUBLE_FIXED_DECIMAL);
//		mRoi = Utility.Round(mRoe * ( mNetProfitPerShareInYear / mPrice) * (mNetProfitInYear / mMainBusinessIncomeInYear) * ROI_COEFFICIENT);
		mRoi = Utility.Round2(mRoe * (mNetProfitPerShareInYear / mPrice) * (mNetProfitInYear / mMainBusinessIncomeInYear) * mRate * mYieldInYear * ROI_COEFFICIENT);
	}

	// 高杠杆金融企业（银行/保险等）的识别阈值
	private static final double FINANCIAL_DEBT_RATIO_THRESHOLD = 80;
	private static final double FINANCIAL_NET_MARGIN_THRESHOLD = 0.30;
	// 增长率上限：历史统计平均值超过上限时按上限计算，否则按历史统计值计算
	private static final double MAX_GROWTH_RATE = 0.15;
	// 低利率时代股息率触及该水平会吸引收息资金买入，构成金融股悲观估值的股息率下限
	private static final double FINANCIAL_DIVIDEND_YIELD_FLOOR = 0.06;

	// 历史平均增长率统计口径：近 N 个年报的 TTM 每股收益同比倍数（几何平均）
	private static final int HISTORICAL_GROWTH_YEARS = 10;

	/**
	 * 统计近 10 年年报的每股净利润同比复合增长率，作为所有企业 DCF 的增长锚，上限 15%。
	 * 无有效年报同比数据时置 mHasHistoricalGrowthRate = false，setupDcf 不计算估值。
	 */
	public void setupHistoricalGrowthRate(ArrayList<StockFinancial> stockFinancialList) {
		mHistoricalGrowthRate = 0;
		mHasHistoricalGrowthRate = false;
		if (stockFinancialList == null || stockFinancialList.isEmpty()) {
			return;
		}

		double product = 1;
		int count = 0;
		for (int i = 0; i < stockFinancialList.size() && count < HISTORICAL_GROWTH_YEARS; i++) {
			StockFinancial stockFinancial = stockFinancialList.get(i);
			if (stockFinancial == null || stockFinancial.getDate() == null
					|| !stockFinancial.getDate().contains("12-31")) {
				continue;
			}
			double rate = stockFinancial.getRate();
			if (rate <= 0) {
				continue;
			}
			product *= rate;
			count++;
		}

		if (count > 0) {
			mHistoricalGrowthRate = Math.min(MAX_GROWTH_RATE,
					Math.pow(product, 1.0 / count) - 1);
			mHasHistoricalGrowthRate = true;
		}
	}

	/**
	 * 高杠杆金融企业的经营现金流包含存贷款及投资资产变动，不能等同于可自由分配现金流，
	 * 故以净利润率与资产负债率识别，改按可持续分红能力（EPS × 分红率）折现。
	 */
	private boolean isFinancialEnterprise() {
		if (mMainBusinessIncomeInYear <= 0 || mNetProfitPerShareInYear <= 0) {
			return false;
		}
		return mDebtToNetAssetsRatio >= FINANCIAL_DEBT_RATIO_THRESHOLD
				&& (mNetProfitInYear / mMainBusinessIncomeInYear) >= FINANCIAL_NET_MARGIN_THRESHOLD;
	}

	/** 以 TTM 每股经营现金流为自由现金流基数，计算乐观与悲观两种 DCF 每股内在价值。 */
	public void setupDcf() {
		if (mPrice <= 0 || !mHasHistoricalGrowthRate) {
			mDcfOptimistic = 0;
			mDcfPessimistic = 0;
			return;
		}

		double freeCashFlowPerShare = mCashFlowPerShareInYear;
		if (freeCashFlowPerShare <= 0) {
			freeCashFlowPerShare = mCashFlowPerShare;
		}
		if (freeCashFlowPerShare <= 0) {
			freeCashFlowPerShare = mNetProfitPerShareInYear;
		}

		// 所有企业统一采用实际统计的历史平均增长率，超过 15% 只按 15% 计算
		double growthRate = Math.min(mHistoricalGrowthRate, MAX_GROWTH_RATE);

		boolean financial = isFinancialEnterprise();
		if (financial) {
			double dividendPerShare = mNetProfitPerShareInYear * mDividendRatioInYear / 100;
			if (dividendPerShare > 0) {
				freeCashFlowPerShare = dividendPerShare;
			}
		}

		mDcfOptimistic = Utility.Round2(
				DCF.optimistic(freeCashFlowPerShare, growthRate, mPrice).getIntrinsicValue());
		double pessimisticValue = Utility.Round2((financial
				? DCF.pessimisticDividend(freeCashFlowPerShare, growthRate, mPrice)
				: DCF.pessimistic(freeCashFlowPerShare, growthRate, mPrice)).getIntrinsicValue());
		if (financial && freeCashFlowPerShare > 0) {
			// 悲观估值不低于 6% 股息率对应的收息资金托底价
			pessimisticValue = Math.max(pessimisticValue,
					Utility.Round2(freeCashFlowPerShare / FINANCIAL_DIVIDEND_YIELD_FLOOR));
		}
		mDcfPessimistic = pessimisticValue;
	}

	public String getSeUrl() {
		String result = "";
		if (TextUtils.equals(getSE(), SE_SH)) {
			result = SE_SH_URL_BASE + getCode();
		} else if (TextUtils.equals(getSE(), SE_SZ)) {
			result = SE_SZ_URL_BASE + getCode();
		}
		return result;
	}

	public float getHoldRatio() {
		float result = 0;
		if (mLocked > 0) {
			if (mQuota - mLocked > 0) {
				result = (mHold - mLocked) / (mQuota - mLocked);
			}
		}
		return result;
	}

	public String getNameCodeString(String separator) {
		StringBuilder builder = new StringBuilder();
		builder.append(getName()).append(separator);
		builder.append(getCode());
		return builder.toString();
	}

	public String getPriceNetString() {
		StringBuilder builder = new StringBuilder();
		builder.append(getPrice()).append(Symbol.WHITE_SPACE);
		builder.append(getNet()).append(Symbol.PERCENT);
		return builder.toString();
	}

	public String getNamePriceNetString(String separator) {
		StringBuilder builder = new StringBuilder();
		builder.append(getName()).append(separator);
		builder.append(getPriceNetString());
		return builder.toString();
	}

	public String getShortLevelString() {
		StringBuilder builder = new StringBuilder();
		for (String period : Period.PERIODS) {
			builder.append(getShortLevel(period));
		}
		return builder.toString();
	}

	public String getMediumLevelString() {
		StringBuilder builder = new StringBuilder();
		for (String period : Period.PERIODS) {
			builder.append(getMediumLevel(period));
		}
		return builder.toString();
	}

	public String getLongLevelString() {
		StringBuilder builder = new StringBuilder();
		for (String period : Period.PERIODS) {
			builder.append(getLongLevel(period));
		}
		return builder.toString();
	}

	public String getTrendString() {
		StringBuilder builder = new StringBuilder();
		for (String period : Period.PERIODS) {
			builder.append(getTrend(period));
		}
		return builder.toString();
	}

	public String getTrendStringBySetting() {
		StringBuilder builder = new StringBuilder();
		for (String period : Period.PERIODS) {
			if (Setting.getPeriod(period)) {
				builder.append(getTrend(period));
			}
		}
		return builder.toString();
	}

	public String toString() {
		return mName + Symbol.TAB
				+ mCode + Symbol.TAB;
	}

	public String toLogString() {
		StringBuilder builder = new StringBuilder();
		builder.append(getNameCodeString(Symbol.TAB)).append(Symbol.TAB);
		builder.append(getPriceNetString()).append(Symbol.TAB);
		builder.append(getTrendStringBySetting());
		return builder.toString();
	}
}
