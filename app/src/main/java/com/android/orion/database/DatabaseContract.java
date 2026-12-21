package com.android.orion.database;

import android.content.ContentResolver;
import android.net.Uri;
import android.provider.BaseColumns;

import com.android.orion.data.Period;

public class DatabaseContract {
	public static final String AUTHORITY = "com.android.orion";
	public static final Uri CONTENT_URI = Uri.parse("content://" + AUTHORITY);

	public static final long INVALID_ID = 0;

	public static final int DATABASE_VERSION = 5;
	public static final String DATABASE_NAME = "orion";
	public static final String DATABASE_EXT = ".db";
	public static final String DATABASE_FILE_NAME = DATABASE_NAME + DATABASE_EXT;

	public static final String COLUMN_ID = BaseColumns._ID;
	public static final String COLUMN_SE = "se";
	public static final String COLUMN_CODE = "code";
	public static final String COLUMN_NAME = "name";
	public static final String COLUMN_PINYIN = "pinyin";
	public static final String COLUMN_CLASSES = "classes";
	public static final String COLUMN_FLAG = "flag";
	// 目标位波段（短/中/长）：用于操作、仓位通知与雷达缩略图着色
	public static final String COLUMN_TARGET_TERM = "target_term";
	// 当前查看的趋势图波段（短/中/长），仅记录用户想看的档位
	public static final String COLUMN_VIEW_TERM = "view_term";
	public static final String COLUMN_PRICE = "price";
	public static final String COLUMN_CHANGE = "change";
	public static final String COLUMN_TURN = "turn";
	public static final String COLUMN_PREV_NET = "prev_net";
	public static final String COLUMN_NET = "net";
	public static final String COLUMN_NEXT_NET = "next_net";
	public static final String COLUMN_VOLUME = "volume";
	public static final String COLUMN_VALUE = "value";
	public static final String COLUMN_TEXT = "text";
	public static final String COLUMN_TARGET = "target";
	public static final String COLUMN_SHORT = "short";
	public static final String COLUMN_MEDIUM = "medium";
	public static final String COLUMN_LONG = "long";
	public static final String COLUMN_LEVEL = "level";
	public static final String COLUMN_SHORT_LEVEL = COLUMN_SHORT + "_" + COLUMN_LEVEL;
	public static final String COLUMN_MEDIUM_LEVEL = COLUMN_MEDIUM + "_" + COLUMN_LEVEL;
	public static final String COLUMN_LONG_LEVEL = COLUMN_LONG + "_" + COLUMN_LEVEL;
	public static final String COLUMN_ECHO = "echo";
	public static final String COLUMN_TREND = "trend";
	public static final String COLUMN_RADAR = "radar";
	public static final String COLUMN_THUMBNAIL = "thumbnail";
	public static final String COLUMN_SHORT_TREND_THUMBNAIL = COLUMN_SHORT + "_" + COLUMN_TREND + "_" + COLUMN_THUMBNAIL;
	public static final String COLUMN_SHORT_RADAR_THUMBNAIL = COLUMN_SHORT + "_" + COLUMN_RADAR + "_" + COLUMN_THUMBNAIL;
	public static final String COLUMN_MEDIUM_TREND_THUMBNAIL = COLUMN_MEDIUM + "_" + COLUMN_TREND + "_" + COLUMN_THUMBNAIL;
	public static final String COLUMN_MEDIUM_RADAR_THUMBNAIL = COLUMN_MEDIUM + "_" + COLUMN_RADAR + "_" + COLUMN_THUMBNAIL;
	public static final String COLUMN_LONG_TREND_THUMBNAIL = COLUMN_LONG + "_" + COLUMN_TREND + "_" + COLUMN_THUMBNAIL;
	public static final String COLUMN_LONG_RADAR_THUMBNAIL = COLUMN_LONG + "_" + COLUMN_RADAR + "_" + COLUMN_THUMBNAIL;
	public static final String COLUMN_SIGNAL = "signal";
	public static final String COLUMN_TEE = "tee";
	public static final String COLUMN_HEDGEABLE = "hedgeable";

	public static final String COLUMN_MONTH = Period.MONTH;
	public static final String COLUMN_WEEK = Period.WEEK;
	public static final String COLUMN_DAY = Period.DAY;
	public static final String COLUMN_MIN120 = Period.MIN120;
	public static final String COLUMN_MIN90 = Period.MIN90;
	public static final String COLUMN_MIN60 = Period.MIN60;
	public static final String COLUMN_MIN30 = Period.MIN30;
	public static final String COLUMN_MIN15 = Period.MIN15;
	public static final String COLUMN_MIN5 = Period.MIN5;

	public static final String COLUMN_MONTH_THUMBNAIL = COLUMN_PERIOD_THUMBNAIL(Period.MONTH);
	public static final String COLUMN_WEEK_THUMBNAIL = COLUMN_PERIOD_THUMBNAIL(Period.WEEK);
	public static final String COLUMN_DAY_THUMBNAIL = COLUMN_PERIOD_THUMBNAIL(Period.DAY);
	public static final String COLUMN_MIN120_THUMBNAIL = COLUMN_PERIOD_THUMBNAIL(Period.MIN120);
	public static final String COLUMN_MIN90_THUMBNAIL = COLUMN_PERIOD_THUMBNAIL(Period.MIN90);
	public static final String COLUMN_MIN60_THUMBNAIL = COLUMN_PERIOD_THUMBNAIL(Period.MIN60);
	public static final String COLUMN_MIN30_THUMBNAIL = COLUMN_PERIOD_THUMBNAIL(Period.MIN30);
	public static final String COLUMN_MIN15_THUMBNAIL = COLUMN_PERIOD_THUMBNAIL(Period.MIN15);
	public static final String COLUMN_MIN5_THUMBNAIL = COLUMN_PERIOD_THUMBNAIL(Period.MIN5);

	public static final String COLUMN_STATUS = "status";
	public static final String COLUMN_BUY = "buy";
	public static final String COLUMN_SELL = "sell";
	public static final String COLUMN_LOCKED = "locked";
	public static final String COLUMN_QUOTA = "quota";
	public static final String COLUMN_TRADING = "trading";
	public static final String COLUMN_HOLD = "hold";
	public static final String COLUMN_COST = "cost";
	public static final String COLUMN_PROFIT = "profit";
	public static final String COLUMN_FEE = "fee";
	public static final String COLUMN_VALUATION = "valuation";
	public static final String COLUMN_SHARE = "share";
	public static final String COLUMN_MARKET_VALUE = "market_value";
	public static final String COLUMN_RATE = "rate";
	public static final String COLUMN_ROI = "roi";
	public static final String COLUMN_IR = "ir";
	public static final String COLUMN_IRR = "irr";
	public static final String COLUMN_ROE = "roe";
	public static final String COLUMN_PE = "pe";
	public static final String COLUMN_PB = "pb";
	public static final String COLUMN_BONUS = "bonus";
	public static final String COLUMN_BONUS_IN_YEAR = "bonus_in_year";
	public static final String COLUMN_DIVIDEND = "dividend";
	public static final String COLUMN_DIVIDEND_IN_YEAR = "dividend_in_year";
	public static final String COLUMN_DIVIDEND_RATIO = "dividend_ratio";
	public static final String COLUMN_DIVIDEND_RATIO_IN_YEAR = "dividend_ratio_in_year";
	public static final String COLUMN_YIELD = "yield";
	public static final String COLUMN_YIELD_IN_YEAR = "yield_in_year";
	public static final String COLUMN_CREATED = "created";
	public static final String COLUMN_MODIFIED = "modified";

	public static final String COLUMN_DATE = "date";
	public static final String COLUMN_TIME = "time";
	public static final String COLUMN_PERIOD = "period";
	public static final String COLUMN_OPEN = "open";
	public static final String COLUMN_TOP = "top";
	public static final String COLUMN_HIGH = "high";
	public static final String COLUMN_LOW = "low";
	public static final String COLUMN_BOTTOM = "bottom";
	public static final String COLUMN_CLOSE = "close";
	public static final String COLUMN_DIRECTION = "direction";
	public static final String COLUMN_VERTEX = "vertex";
	public static final String COLUMN_DIF = "dif";
	public static final String COLUMN_DEA = "dea";
	public static final String COLUMN_HISTOGRAM = "histogram";
	public static final String COLUMN_ACCOUNT = "account";

	public static final String COLUMN_BUY_PROFIT = "buy_profit";
	public static final String COLUMN_SELL_PROFIT = "sell_profit";

	public static final String COLUMN_TYPE = "type";
	public static final String COLUMN_CONTENT = "content";

	// http://money.finance.sina.com.cn/corp/go.php/vFD_FinanceSummary/stockid/600900.phtml
	public static final String COLUMN_BOOK_VALUE_PER_SHARE = "book_value_per_share";
	public static final String COLUMN_CASH_FLOW_PER_SHARE = "cash_flow_per_share";
	public static final String COLUMN_MAIN_BUSINESS_INCOME = "main_business_income";
	public static final String COLUMN_FINANCIAL_EXPENSES = "financial_expenses";
	public static final String COLUMN_NET_PROFIT = "net_profit";
	public static final String COLUMN_MAIN_BUSINESS_INCOME_IN_YEAR = "main_business_income_in_year";
	public static final String COLUMN_NET_PROFIT_IN_YEAR = "net_profit_in_year";
	public static final String COLUMN_NET_PROFIT_MARGIN = "net_profit_margin";
	public static final String COLUMN_NET_PROFIT_PER_SHARE = "net_profit_per_share";
	public static final String COLUMN_NET_PROFIT_PER_SHARE_IN_YEAR = "net_profit_per_share_in_year";
	public static final String COLUMN_DEBT_TO_NET_ASSETS_RATIO = "debt_to_net_assets_ratio";
	// http://vip.stock.finance.sina.com.cn/corp/go.php/vISSUE_ShareBonus/stockid/600900.phtml
	public static final String COLUMN_R_DATE = "r_date";
	public static final String COLUMN_TIME_TO_MARKET = "time_to_market";

	public static final String ORDER_BY = " ORDER BY ";
	public static final String ORDER_ASC = " ASC ";
	public static final String ORDER_DESC = " DESC ";
	public static final String TEXT_TYPE = " TEXT";
	public static final String INTEGER_TYPE = " INTEGER";
	public static final String DOUBLE_TYPE = " DOUBLE";
	public static final String BLOB_TYPE = " BLOB";
	public static final String UNIQUE_TYPE = " UNIQUE";
	public static final String COMMA_SEP = ",";
	public static final String DROP_TABLE_IF_EXISTS = "DROP TABLE IF EXISTS ";

	public static final String ORDER_BUY_ASC = COLUMN_BUY + ORDER_ASC;
	public static final String ORDER_BUY_DESC = COLUMN_BUY + ORDER_DESC;
	public static final String ORDER_DATE_ASC = COLUMN_DATE + ORDER_ASC;
	public static final String ORDER_DATE_DESC = COLUMN_DATE + ORDER_DESC;
	public static final String ORDER_DATE_TIME_ASC = COLUMN_DATE + ORDER_ASC + "," + COLUMN_TIME + ORDER_ASC;
	public static final String ORDER_DATE_TIME_DESC = COLUMN_DATE + ORDER_DESC + "," + COLUMN_TIME + ORDER_DESC;
	public static final String ORDER_NET_ASC = COLUMN_NET + ORDER_ASC;
	public static final String ORDER_NET_DESC = COLUMN_NET + ORDER_DESC;
	public static final String ORDER_PERIOD_ASC = COLUMN_PERIOD + ORDER_ASC;
	public static final String ORDER_PERIOD_DESC = COLUMN_PERIOD + ORDER_DESC;
	public static final String ORDER_PERIOD_LEVEL_ASC = COLUMN_PERIOD + ORDER_ASC + "," + COLUMN_LEVEL + ORDER_ASC;
	public static final String ORDER_PERIOD_LEVEL_DESC = COLUMN_PERIOD + ORDER_DESC + "," + COLUMN_LEVEL + ORDER_DESC;

	// To prevent someone from accidentally instantiating the contract class,
	// give it an empty constructor.
	private DatabaseContract() {
	}

	public static final String COLUMN_PERIOD_THUMBNAIL(String period) {
		return period + "_" + COLUMN_THUMBNAIL;
	}

	public static final String SELECTION_ACCOUNT(String value) {
		return COLUMN_ACCOUNT + " = " + "'" + value + "'";
	}

	public static final String SELECTION_CLASSES(String value) {
		return COLUMN_CLASSES + " = " + "'" + value + "'";
	}

	public static final String SELECTION_DATE(String value) {
		return COLUMN_DATE + " = " + "'" + value + "'";
	}

	public static final String SELECTION_DATE_AFTER(String date) {
		return COLUMN_DATE + " > '" + date + "'";
	}

	public static final String SELECTION_DATE_BEFORE(String date) {
		return COLUMN_DATE + " < '" + date + "'";
	}

	public static final String SELECTION_DATE_NOT_AFTER(String date) {
		return COLUMN_DATE + " <= '" + date + "'";
	}

	public static final String SELECTION_DATE_NOT_BEFORE(String date) {
		return COLUMN_DATE + " >= '" + date + "'";
	}

	public static final String SELECTION_FLAG(String key, int value) {
		return " (" + key + " & " + value + ") = " + value;
	}

	public static final String SELECTION_FLAG(int value) {
		return SELECTION_FLAG(COLUMN_FLAG, value);
	}

	public static final String SELECTION_HOLD() {
		return COLUMN_HOLD + " > " + 0;
	}

	public static final String SELECTION_ID(long value) {
		return DatabaseContract.COLUMN_ID + "=" + value;
	}

	public static final String SELECTION_LEVEL(int value) {
		return DatabaseContract.COLUMN_LEVEL + " = " + value;
	}

	public static final String SELECTION_PERIOD(String value) {
		return DatabaseContract.COLUMN_PERIOD + " = " + "'" + value + "'";
	}

	public static final String SELECTION_PERIOD_LEVEL_TYPE(String period, int level, String type) {
		return SELECTION_PERIOD(period)
				+ " AND " + SELECTION_LEVEL(level)
				+ " AND " + SELECTION_TYPE(type);
	}

	public static final String SELECTION_STOCK(String se, String code) {
		return DatabaseContract.COLUMN_SE + " = " + "'" + se + "'"
				+ " AND " + DatabaseContract.COLUMN_CODE + " = " + "'" + code + "'";
	}

	public static final String SELECTION_STOCK_ACCOUNT(String se, String code, String account) {
		return SELECTION_STOCK(se, code)
				+ " AND " + SELECTION_ACCOUNT(account);
	}

	public static final String SELECTION_STOCK_DATE(String se, String code, String date) {
		return SELECTION_STOCK(se, code)
				+ " AND " + SELECTION_DATE(date);
	}

	public static final String SELECTION_STOCK_PERIOD(String se, String code, String period) {
		return SELECTION_STOCK(se, code)
				+ " AND " + SELECTION_PERIOD(period);
	}

	public static final String SELECTION_STOCK_PERIOD_LEVEL(String se, String code, String period, int level) {
		return SELECTION_STOCK(se, code)
				+ " AND " + SELECTION_PERIOD(period)
				+ " AND " + SELECTION_LEVEL(level);
	}

	public static final String SELECTION_STOCK_PERIOD_DATE(String se, String code, String period, String date) {
		return SELECTION_STOCK(se, code)
				+ " AND " + SELECTION_PERIOD(period)
				+ " AND " + SELECTION_DATE(date);
	}

	public static final String SELECTION_STOCK_PERIOD_DATE_NOT_BEFORE(String se, String code, String period, String date) {
		return SELECTION_STOCK(se, code)
				+ " AND " + SELECTION_PERIOD(period)
				+ " AND " + SELECTION_DATE_NOT_BEFORE(date);
	}

	public static final String SELECTION_STOCK_PERIOD_DATE_TIME(String se, String code, String period, String date, String time) {
		String selection = SELECTION_STOCK(se, code)
				+ " AND " + SELECTION_PERIOD(period)
				+ " AND " + SELECTION_DATE(date);
		if (Period.isMinutePeriod(period)) {
			selection += " AND " + SELECTION_TIME(time);
		}
		return selection;
	}

	public static final String SELECTION_TIME(String value) {
		return DatabaseContract.COLUMN_TIME + " = " + "'" + value + "'";
	}

	public static final String SELECTION_TYPE(String value) {
		return DatabaseContract.COLUMN_TYPE + " = " + "'" + value + "'";
	}

	public static boolean isPeriodThumbnailColumn(String columnName) {
		return 	DatabaseContract.COLUMN_MONTH_THUMBNAIL.equals(columnName) ||
				DatabaseContract.COLUMN_WEEK_THUMBNAIL.equals(columnName) ||
				DatabaseContract.COLUMN_DAY_THUMBNAIL.equals(columnName) ||
				DatabaseContract.COLUMN_MIN120_THUMBNAIL.equals(columnName) ||
				DatabaseContract.COLUMN_MIN90_THUMBNAIL.equals(columnName) ||
				DatabaseContract.COLUMN_MIN60_THUMBNAIL.equals(columnName) ||
				DatabaseContract.COLUMN_MIN30_THUMBNAIL.equals(columnName) ||
				DatabaseContract.COLUMN_MIN15_THUMBNAIL.equals(columnName) ||
				DatabaseContract.COLUMN_MIN5_THUMBNAIL.equals(columnName);
	}

	public static abstract class Stock implements BaseColumns {
		public static final String TABLE_NAME = "stock";

		public static final Uri CONTENT_URI = Uri.withAppendedPath(
				DatabaseContract.CONTENT_URI, TABLE_NAME);
		public static final String CONTENT_TYPE = ContentResolver.CURSOR_DIR_BASE_TYPE
				+ "/" + DATABASE_NAME + "/" + TABLE_NAME;
		public static final String CONTENT_ITEM_TYPE = ContentResolver.CURSOR_ITEM_BASE_TYPE
				+ "/" + DATABASE_NAME + "/" + TABLE_NAME;
		public static final String[] PROJECTION_ALL = {_ID,
				COLUMN_CLASSES, COLUMN_SE, COLUMN_CODE, COLUMN_NAME, COLUMN_PINYIN,
				COLUMN_PRICE, COLUMN_CHANGE, COLUMN_NET, COLUMN_VOLUME, COLUMN_VALUE,
				COLUMN_BUY_PROFIT, COLUMN_SELL_PROFIT,
				COLUMN_SHORT_TREND_THUMBNAIL,COLUMN_SHORT_RADAR_THUMBNAIL,
				COLUMN_MEDIUM_TREND_THUMBNAIL, COLUMN_MEDIUM_RADAR_THUMBNAIL,
				COLUMN_LONG_TREND_THUMBNAIL,COLUMN_LONG_RADAR_THUMBNAIL,
				COLUMN_MONTH_THUMBNAIL, COLUMN_WEEK_THUMBNAIL, COLUMN_DAY_THUMBNAIL,
				COLUMN_MIN120_THUMBNAIL, COLUMN_MIN90_THUMBNAIL,
				COLUMN_MIN60_THUMBNAIL, COLUMN_MIN30_THUMBNAIL, COLUMN_MIN15_THUMBNAIL, COLUMN_MIN5_THUMBNAIL,
				COLUMN_SHORT_LEVEL, COLUMN_MEDIUM_LEVEL, COLUMN_LONG_LEVEL, COLUMN_TREND, COLUMN_SIGNAL, COLUMN_TEE, COLUMN_HEDGEABLE,
				COLUMN_FLAG, COLUMN_TARGET_TERM, COLUMN_VIEW_TERM,
				COLUMN_ROI, COLUMN_IR, COLUMN_IRR, COLUMN_ROE, COLUMN_PE, COLUMN_PB,
				COLUMN_LOCKED, COLUMN_QUOTA, COLUMN_TRADING, COLUMN_HOLD, COLUMN_PROFIT, COLUMN_BONUS, COLUMN_BONUS_IN_YEAR, COLUMN_VALUATION, COLUMN_COST,
				COLUMN_SHARE, COLUMN_MARKET_VALUE,
				COLUMN_MAIN_BUSINESS_INCOME, COLUMN_MAIN_BUSINESS_INCOME_IN_YEAR,
				COLUMN_NET_PROFIT, COLUMN_NET_PROFIT_IN_YEAR,
				COLUMN_NET_PROFIT_MARGIN,
				COLUMN_DEBT_TO_NET_ASSETS_RATIO,
				COLUMN_BOOK_VALUE_PER_SHARE,
				COLUMN_CASH_FLOW_PER_SHARE,
				COLUMN_NET_PROFIT_PER_SHARE,
				COLUMN_NET_PROFIT_PER_SHARE_IN_YEAR,
				COLUMN_RATE,
				COLUMN_DIVIDEND, COLUMN_DIVIDEND_IN_YEAR,
				COLUMN_YIELD, COLUMN_YIELD_IN_YEAR,
				COLUMN_DIVIDEND_RATIO, COLUMN_DIVIDEND_RATIO_IN_YEAR,
				COLUMN_R_DATE, COLUMN_STATUS,
				COLUMN_CREATED, COLUMN_MODIFIED};
		static final String DELETE_TABLE = DROP_TABLE_IF_EXISTS
				+ TABLE_NAME;
		private static final String CREATE_TABLE_CONTENT = " (" + _ID
				+ " INTEGER PRIMARY KEY,"
				+ COLUMN_CLASSES + TEXT_TYPE + COMMA_SEP
				+ COLUMN_SE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_CODE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_NAME + TEXT_TYPE + COMMA_SEP
				+ COLUMN_PINYIN + TEXT_TYPE + COMMA_SEP
				+ COLUMN_PRICE + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_CHANGE + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_NET + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_VOLUME + INTEGER_TYPE + COMMA_SEP
				+ COLUMN_VALUE + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_BUY_PROFIT + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_SELL_PROFIT + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_SHORT_TREND_THUMBNAIL + BLOB_TYPE + COMMA_SEP
				+ COLUMN_SHORT_RADAR_THUMBNAIL + BLOB_TYPE + COMMA_SEP
				+ COLUMN_MEDIUM_TREND_THUMBNAIL + BLOB_TYPE + COMMA_SEP
				+ COLUMN_MEDIUM_RADAR_THUMBNAIL + BLOB_TYPE + COMMA_SEP
				+ COLUMN_LONG_TREND_THUMBNAIL + BLOB_TYPE + COMMA_SEP
				+ COLUMN_LONG_RADAR_THUMBNAIL + BLOB_TYPE + COMMA_SEP
				+ COLUMN_MONTH_THUMBNAIL + BLOB_TYPE + COMMA_SEP
				+ COLUMN_WEEK_THUMBNAIL + BLOB_TYPE + COMMA_SEP
				+ COLUMN_DAY_THUMBNAIL + BLOB_TYPE + COMMA_SEP
				+ COLUMN_MIN120_THUMBNAIL + BLOB_TYPE + COMMA_SEP
				+ COLUMN_MIN90_THUMBNAIL + BLOB_TYPE + COMMA_SEP
				+ COLUMN_MIN60_THUMBNAIL + BLOB_TYPE + COMMA_SEP
				+ COLUMN_MIN30_THUMBNAIL + BLOB_TYPE + COMMA_SEP
				+ COLUMN_MIN15_THUMBNAIL + BLOB_TYPE + COMMA_SEP
				+ COLUMN_MIN5_THUMBNAIL + BLOB_TYPE + COMMA_SEP
				+ COLUMN_SHORT_LEVEL + TEXT_TYPE + COMMA_SEP
				+ COLUMN_MEDIUM_LEVEL + TEXT_TYPE + COMMA_SEP
				+ COLUMN_LONG_LEVEL + TEXT_TYPE + COMMA_SEP
				+ COLUMN_TREND + TEXT_TYPE + COMMA_SEP
				+ COLUMN_SIGNAL + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_TEE + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_HEDGEABLE + INTEGER_TYPE + COMMA_SEP
				+ COLUMN_FLAG + INTEGER_TYPE + COMMA_SEP
				+ COLUMN_TARGET_TERM + INTEGER_TYPE + COMMA_SEP
				+ COLUMN_VIEW_TERM + INTEGER_TYPE + COMMA_SEP
				+ COLUMN_ROI + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_IR + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_IRR + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_ROE + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_PE + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_PB + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_LOCKED + INTEGER_TYPE + COMMA_SEP
				+ COLUMN_QUOTA + INTEGER_TYPE + COMMA_SEP
				+ COLUMN_TRADING + INTEGER_TYPE + COMMA_SEP
				+ COLUMN_HOLD + INTEGER_TYPE + COMMA_SEP
				+ COLUMN_PROFIT + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_BONUS + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_BONUS_IN_YEAR + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_VALUATION + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_COST + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_SHARE + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_MARKET_VALUE + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_MAIN_BUSINESS_INCOME + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_MAIN_BUSINESS_INCOME_IN_YEAR + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_NET_PROFIT + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_NET_PROFIT_IN_YEAR + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_NET_PROFIT_MARGIN + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_DEBT_TO_NET_ASSETS_RATIO + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_BOOK_VALUE_PER_SHARE + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_CASH_FLOW_PER_SHARE + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_NET_PROFIT_PER_SHARE + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_NET_PROFIT_PER_SHARE_IN_YEAR + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_RATE + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_DIVIDEND + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_DIVIDEND_IN_YEAR + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_YIELD + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_YIELD_IN_YEAR + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_DIVIDEND_RATIO + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_DIVIDEND_RATIO_IN_YEAR + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_R_DATE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_STATUS + TEXT_TYPE + COMMA_SEP
				+ COLUMN_CREATED + TEXT_TYPE + COMMA_SEP
				+ COLUMN_MODIFIED + TEXT_TYPE + " )";
		static final String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME
				+ CREATE_TABLE_CONTENT;
	}

	public static abstract class StockData implements BaseColumns {
		public static final String TABLE_NAME = "stock_data";

		public static final Uri CONTENT_URI = Uri.withAppendedPath(
				DatabaseContract.CONTENT_URI, TABLE_NAME);
		// 原子操作：UPSERT 在同事务内先删同业务键再插入；REPLACE 在同事务内先删整周期再批量插入。
		public static final Uri UPSERT_URI = Uri.withAppendedPath(CONTENT_URI, "upsert");
		public static final Uri REPLACE_PERIOD_URI = Uri.withAppendedPath(CONTENT_URI, "replace_period");
		public static final String CONTENT_TYPE = ContentResolver.CURSOR_DIR_BASE_TYPE
				+ "/" + DATABASE_NAME + "/" + TABLE_NAME;
		public static final String CONTENT_ITEM_TYPE = ContentResolver.CURSOR_ITEM_BASE_TYPE
				+ "/" + DATABASE_NAME + "/" + TABLE_NAME;
		public static final String[] PROJECTION_ALL = {_ID,
				COLUMN_SE, COLUMN_CODE, COLUMN_NAME,
				COLUMN_PERIOD, COLUMN_DATE, COLUMN_TIME, COLUMN_TEXT,
				COLUMN_OPEN, COLUMN_TOP, COLUMN_HIGH, COLUMN_LOW, COLUMN_BOTTOM, COLUMN_CLOSE, COLUMN_CHANGE, COLUMN_NET,
				COLUMN_DIRECTION, COLUMN_VERTEX,
				COLUMN_DIF, COLUMN_DEA, COLUMN_HISTOGRAM, COLUMN_ECHO,
				COLUMN_CREATED, COLUMN_MODIFIED};
		static final String DELETE_TABLE = DROP_TABLE_IF_EXISTS
				+ TABLE_NAME;
		private static final String CREATE_TABLE_CONTENT = " (" + _ID
				+ " INTEGER PRIMARY KEY,"
				+ COLUMN_SE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_CODE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_NAME + TEXT_TYPE + COMMA_SEP
				+ COLUMN_PERIOD + TEXT_TYPE + COMMA_SEP
				+ COLUMN_DATE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_TIME + TEXT_TYPE + COMMA_SEP
				+ COLUMN_TEXT + TEXT_TYPE + COMMA_SEP
				+ COLUMN_OPEN + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_TOP + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_HIGH + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_LOW + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_BOTTOM + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_CLOSE + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_CHANGE + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_NET + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_DIRECTION + INTEGER_TYPE + COMMA_SEP
				+ COLUMN_VERTEX + INTEGER_TYPE + COMMA_SEP
				+ COLUMN_DIF + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_DEA + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_HISTOGRAM + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_ECHO + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_CREATED + TEXT_TYPE + COMMA_SEP
				+ COLUMN_MODIFIED + TEXT_TYPE + " )";
		static final String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME
				+ CREATE_TABLE_CONTENT;

		// 业务唯一键：同一只股票、同一周期、同一天、同一时间只保留一根 K 线。
		public static final String UNIQUE_INDEX_NAME = "idx_stock_data_unique";
		public static final String CREATE_UNIQUE_INDEX = "CREATE UNIQUE INDEX IF NOT EXISTS "
				+ UNIQUE_INDEX_NAME + " ON " + TABLE_NAME + " ("
				+ COLUMN_SE + ", " + COLUMN_CODE + ", " + COLUMN_PERIOD
				+ ", " + COLUMN_DATE + ", " + COLUMN_TIME + ")";
	}

	public static abstract class StockRadar implements BaseColumns {
		public static final String TABLE_NAME = "stock_radar";

		public static final Uri CONTENT_URI = Uri.withAppendedPath(
				DatabaseContract.CONTENT_URI, TABLE_NAME);
		public static final String CONTENT_TYPE = ContentResolver.CURSOR_DIR_BASE_TYPE
				+ "/" + DATABASE_NAME + "/" + TABLE_NAME;
		public static final String CONTENT_ITEM_TYPE = ContentResolver.CURSOR_ITEM_BASE_TYPE
				+ "/" + DATABASE_NAME + "/" + TABLE_NAME;
		public static final String[] PROJECTION_ALL = {_ID,
				COLUMN_SE, COLUMN_CODE, COLUMN_NAME,
				COLUMN_PERIOD, COLUMN_DATE, COLUMN_TIME,
				COLUMN_SIGNAL,
				COLUMN_CREATED, COLUMN_MODIFIED};
		static final String DELETE_TABLE = DROP_TABLE_IF_EXISTS
				+ TABLE_NAME;
		private static final String CREATE_TABLE_CONTENT = " (" + _ID
				+ " INTEGER PRIMARY KEY,"
				+ COLUMN_SE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_CODE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_NAME + TEXT_TYPE + COMMA_SEP
				+ COLUMN_PERIOD + TEXT_TYPE + COMMA_SEP
				+ COLUMN_DATE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_TIME + TEXT_TYPE + COMMA_SEP
				+ COLUMN_SIGNAL + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_CREATED + TEXT_TYPE + COMMA_SEP
				+ COLUMN_MODIFIED + TEXT_TYPE + " )";
		static final String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME
				+ CREATE_TABLE_CONTENT;
	}

	public static abstract class StockTrend implements BaseColumns {
		public static final String TABLE_NAME = "stock_trend";

		public static final Uri CONTENT_URI = Uri.withAppendedPath(
				DatabaseContract.CONTENT_URI, TABLE_NAME);
		public static final String CONTENT_TYPE = ContentResolver.CURSOR_DIR_BASE_TYPE
				+ "/" + DATABASE_NAME + "/" + TABLE_NAME;
		public static final String CONTENT_ITEM_TYPE = ContentResolver.CURSOR_ITEM_BASE_TYPE
				+ "/" + DATABASE_NAME + "/" + TABLE_NAME;
		public static final String[] PROJECTION_ALL = {_ID,
				COLUMN_SE, COLUMN_CODE, COLUMN_NAME,
				COLUMN_PERIOD, COLUMN_DATE, COLUMN_TIME,
				COLUMN_LEVEL, COLUMN_TYPE, COLUMN_FLAG, COLUMN_DIRECTION,
				COLUMN_TURN, COLUMN_PREV_NET, COLUMN_NET, COLUMN_NEXT_NET,
				COLUMN_CREATED, COLUMN_MODIFIED};
		static final String DELETE_TABLE = DROP_TABLE_IF_EXISTS
				+ TABLE_NAME;
		private static final String CREATE_TABLE_CONTENT = " (" + _ID
				+ " INTEGER PRIMARY KEY,"
				+ COLUMN_SE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_CODE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_NAME + TEXT_TYPE + COMMA_SEP
				+ COLUMN_PERIOD + TEXT_TYPE + COMMA_SEP
				+ COLUMN_DATE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_TIME + TEXT_TYPE + COMMA_SEP
				+ COLUMN_LEVEL + INTEGER_TYPE + COMMA_SEP
				+ COLUMN_TYPE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_FLAG + INTEGER_TYPE + COMMA_SEP
				+ COLUMN_DIRECTION + INTEGER_TYPE + COMMA_SEP
				+ COLUMN_TURN + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_PREV_NET + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_NET + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_NEXT_NET + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_CREATED + TEXT_TYPE + COMMA_SEP
				+ COLUMN_MODIFIED + TEXT_TYPE + " )";
		static final String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME
				+ CREATE_TABLE_CONTENT;
	}

	public static abstract class StockDeal implements BaseColumns {
		public static final String TABLE_NAME = "stock_deal";

		public static final Uri CONTENT_URI = Uri.withAppendedPath(
				DatabaseContract.CONTENT_URI, TABLE_NAME);
		public static final String CONTENT_TYPE = ContentResolver.CURSOR_DIR_BASE_TYPE
				+ "/" + DATABASE_NAME + "/" + TABLE_NAME;
		public static final String CONTENT_ITEM_TYPE = ContentResolver.CURSOR_ITEM_BASE_TYPE
				+ "/" + DATABASE_NAME + "/" + TABLE_NAME;
		public static final String[] PROJECTION_ALL = {_ID,
				COLUMN_SE, COLUMN_CODE, COLUMN_NAME, COLUMN_PRICE, COLUMN_NET,
				COLUMN_BUY, COLUMN_SELL, COLUMN_VOLUME, COLUMN_VALUE, COLUMN_PROFIT,
				COLUMN_FEE, COLUMN_BONUS, COLUMN_YIELD,
				COLUMN_ACCOUNT, COLUMN_DATE, COLUMN_TYPE,
				COLUMN_CREATED, COLUMN_MODIFIED};
		static final String DELETE_TABLE = DROP_TABLE_IF_EXISTS
				+ TABLE_NAME;
		private static final String CREATE_TABLE_CONTENT = " (" + _ID
				+ " INTEGER PRIMARY KEY,"
				+ COLUMN_SE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_CODE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_NAME + TEXT_TYPE + COMMA_SEP
				+ COLUMN_PRICE + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_NET + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_BUY + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_SELL + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_VOLUME + INTEGER_TYPE + COMMA_SEP
				+ COLUMN_VALUE + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_PROFIT + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_FEE + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_BONUS + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_YIELD + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_ACCOUNT + TEXT_TYPE + COMMA_SEP
				+ COLUMN_DATE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_TYPE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_CREATED + TEXT_TYPE + COMMA_SEP
				+ COLUMN_MODIFIED + TEXT_TYPE + " )";
		static final String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME
				+ CREATE_TABLE_CONTENT;
	}

	public static abstract class StockFinancial implements BaseColumns {
		public static final String TABLE_NAME = "stock_financial";

		public static final Uri CONTENT_URI = Uri.withAppendedPath(
				DatabaseContract.CONTENT_URI, TABLE_NAME);
		public static final String CONTENT_TYPE = ContentResolver.CURSOR_DIR_BASE_TYPE
				+ "/" + DATABASE_NAME + "/" + TABLE_NAME;
		public static final String CONTENT_ITEM_TYPE = ContentResolver.CURSOR_ITEM_BASE_TYPE
				+ "/" + DATABASE_NAME + "/" + TABLE_NAME;
		public static final String[] PROJECTION_ALL = {_ID,
				COLUMN_SE, COLUMN_CODE, COLUMN_NAME,
				COLUMN_DATE, COLUMN_BOOK_VALUE_PER_SHARE,
				COLUMN_CASH_FLOW_PER_SHARE,
				COLUMN_MAIN_BUSINESS_INCOME, COLUMN_FINANCIAL_EXPENSES,
				COLUMN_NET_PROFIT, COLUMN_SHARE,
				COLUMN_MAIN_BUSINESS_INCOME_IN_YEAR, COLUMN_NET_PROFIT_IN_YEAR, COLUMN_NET_PROFIT_MARGIN,
				COLUMN_DEBT_TO_NET_ASSETS_RATIO, COLUMN_NET_PROFIT_PER_SHARE,
				COLUMN_NET_PROFIT_PER_SHARE_IN_YEAR, COLUMN_RATE, COLUMN_ROE,
				COLUMN_DIVIDEND_RATIO, COLUMN_CREATED, COLUMN_MODIFIED};
		static final String DELETE_TABLE = DROP_TABLE_IF_EXISTS
				+ TABLE_NAME;
		private static final String CREATE_TABLE_CONTENT = " (" + _ID
				+ " INTEGER PRIMARY KEY,"
				+ COLUMN_SE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_CODE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_NAME + TEXT_TYPE + COMMA_SEP
				+ COLUMN_DATE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_BOOK_VALUE_PER_SHARE + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_CASH_FLOW_PER_SHARE + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_MAIN_BUSINESS_INCOME + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_FINANCIAL_EXPENSES + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_NET_PROFIT + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_SHARE + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_MAIN_BUSINESS_INCOME_IN_YEAR + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_NET_PROFIT_IN_YEAR + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_NET_PROFIT_MARGIN + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_DEBT_TO_NET_ASSETS_RATIO + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_NET_PROFIT_PER_SHARE + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_NET_PROFIT_PER_SHARE_IN_YEAR + DOUBLE_TYPE + COMMA_SEP
				+ COLUMN_RATE + DOUBLE_TYPE + COMMA_SEP + COLUMN_ROE
				+ DOUBLE_TYPE + COMMA_SEP + COLUMN_DIVIDEND_RATIO + DOUBLE_TYPE
				+ COMMA_SEP + COLUMN_CREATED + TEXT_TYPE + COMMA_SEP
				+ COLUMN_MODIFIED + TEXT_TYPE + " )";
		static final String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME
				+ CREATE_TABLE_CONTENT;
	}

	public static abstract class StockBonus implements BaseColumns {
		public static final String TABLE_NAME = "stock_bonus";

		public static final Uri CONTENT_URI = Uri.withAppendedPath(
				DatabaseContract.CONTENT_URI, TABLE_NAME);
		public static final String CONTENT_TYPE = ContentResolver.CURSOR_DIR_BASE_TYPE
				+ "/" + DATABASE_NAME + "/" + TABLE_NAME;
		public static final String CONTENT_ITEM_TYPE = ContentResolver.CURSOR_ITEM_BASE_TYPE
				+ "/" + DATABASE_NAME + "/" + TABLE_NAME;
		public static final String[] PROJECTION_ALL = {_ID,
				COLUMN_SE, COLUMN_CODE, COLUMN_NAME,
				COLUMN_DATE, COLUMN_DIVIDEND, COLUMN_R_DATE, COLUMN_CREATED,
				COLUMN_MODIFIED};
		static final String DELETE_TABLE = DROP_TABLE_IF_EXISTS
				+ TABLE_NAME;
		private static final String CREATE_TABLE_CONTENT = " (" + _ID
				+ " INTEGER PRIMARY KEY,"
				+ COLUMN_SE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_CODE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_NAME + TEXT_TYPE + COMMA_SEP
				+ COLUMN_DATE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_DIVIDEND + DOUBLE_TYPE + COMMA_SEP + COLUMN_R_DATE
				+ TEXT_TYPE + COMMA_SEP + COLUMN_CREATED + TEXT_TYPE
				+ COMMA_SEP + COLUMN_MODIFIED + TEXT_TYPE + " )";
		static final String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME
				+ CREATE_TABLE_CONTENT;
	}

	public static abstract class StockShare implements BaseColumns {
		public static final String TABLE_NAME = "stock_share";

		public static final Uri CONTENT_URI = Uri.withAppendedPath(
				DatabaseContract.CONTENT_URI, TABLE_NAME);
		public static final String CONTENT_TYPE = ContentResolver.CURSOR_DIR_BASE_TYPE
				+ "/" + DATABASE_NAME + "/" + TABLE_NAME;
		public static final String CONTENT_ITEM_TYPE = ContentResolver.CURSOR_ITEM_BASE_TYPE
				+ "/" + DATABASE_NAME + "/" + TABLE_NAME;
		public static final String[] PROJECTION_ALL = {_ID,
				COLUMN_SE, COLUMN_CODE, COLUMN_NAME,
				COLUMN_DATE, COLUMN_SHARE, COLUMN_CREATED,
				COLUMN_MODIFIED};
		static final String DELETE_TABLE = DROP_TABLE_IF_EXISTS
				+ TABLE_NAME;
		private static final String CREATE_TABLE_CONTENT = " (" + _ID
				+ " INTEGER PRIMARY KEY,"
				+ COLUMN_SE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_CODE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_NAME + TEXT_TYPE + COMMA_SEP
				+ COLUMN_DATE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_SHARE + DOUBLE_TYPE + COMMA_SEP + COLUMN_CREATED
				+ TEXT_TYPE + COMMA_SEP + COLUMN_MODIFIED + TEXT_TYPE + " )";
		static final String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME
				+ CREATE_TABLE_CONTENT;
	}

	public static abstract class TDXData implements BaseColumns {
		public static final String TABLE_NAME = "tdx_data";

		public static final Uri CONTENT_URI = Uri.withAppendedPath(
				DatabaseContract.CONTENT_URI, TABLE_NAME);
		public static final String CONTENT_TYPE = ContentResolver.CURSOR_DIR_BASE_TYPE
				+ "/" + DATABASE_NAME + "/" + TABLE_NAME;
		public static final String CONTENT_ITEM_TYPE = ContentResolver.CURSOR_ITEM_BASE_TYPE
				+ "/" + DATABASE_NAME + "/" + TABLE_NAME;
		public static final String[] PROJECTION_ALL = {_ID,
				COLUMN_SE, COLUMN_CODE, COLUMN_NAME, COLUMN_PERIOD, COLUMN_CONTENT,
				COLUMN_CREATED, COLUMN_MODIFIED};
		static final String DELETE_TABLE = DROP_TABLE_IF_EXISTS
				+ TABLE_NAME;
		private static final String CREATE_TABLE_CONTENT = " (" + _ID
				+ " INTEGER PRIMARY KEY,"
				+ COLUMN_SE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_CODE + TEXT_TYPE + COMMA_SEP
				+ COLUMN_NAME + TEXT_TYPE + COMMA_SEP
				+ COLUMN_PERIOD + TEXT_TYPE + COMMA_SEP
				+ COLUMN_CONTENT + TEXT_TYPE + COMMA_SEP
				+ COLUMN_CREATED + TEXT_TYPE + COMMA_SEP + COLUMN_MODIFIED
				+ TEXT_TYPE + " )";
		static final String CREATE_TABLE = "CREATE TABLE " + TABLE_NAME
				+ CREATE_TABLE_CONTENT;
	}
}