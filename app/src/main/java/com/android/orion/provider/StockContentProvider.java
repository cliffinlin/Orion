package com.android.orion.provider;

import android.content.ContentProvider;
import android.content.ContentProviderOperation;
import android.content.ContentProviderResult;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.content.OperationApplicationException;
import android.content.UriMatcher;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteQueryBuilder;
import android.net.Uri;
import android.provider.BaseColumns;
import android.text.TextUtils;

import com.android.orion.database.DatabaseContract;
import com.android.orion.manager.StockDatabaseManager;

import java.util.ArrayList;

public class StockContentProvider extends ContentProvider {

	public static final int STOCK = 100;
	public static final int STOCK_ID = 101;

	public static final int STOCK_DATA = 200;
	public static final int STOCK_DATA_ID = 201;
	public static final int STOCK_DATA_UPSERT = 202;
	public static final int STOCK_DATA_REPLACE_PERIOD = 203;

	public static final int STOCK_DEAL = 300;
	public static final int STOCK_DEAL_ID = 301;

	public static final int STOCK_FINANCIAL = 400;
	public static final int STOCK_FINANCIAL_ID = 401;

	public static final int STOCK_BONUS = 500;
	public static final int STOCK_BONUS_ID = 501;

	public static final int STOCK_SHARE = 600;
	public static final int STOCK_SHARE_ID = 601;

	public static final int STOCK_TREND = 700;
	public static final int STOCK_TREND_ID = 701;

	public static final int TDX_DATA = 900;
	public static final int TDX_DATA_ID = 901;

	public static final int STOCK_RADAR = 1000;
	public static final int STOCK_RADAR_ID = 1001;

	private static final UriMatcher mUriMatcher = new UriMatcher(
			UriMatcher.NO_MATCH);

	static {
		mUriMatcher.addURI(DatabaseContract.AUTHORITY,
				DatabaseContract.Stock.TABLE_NAME, STOCK);
		mUriMatcher.addURI(DatabaseContract.AUTHORITY,
				DatabaseContract.Stock.TABLE_NAME + "/#", STOCK_ID);

		mUriMatcher.addURI(DatabaseContract.AUTHORITY,
				DatabaseContract.StockData.TABLE_NAME, STOCK_DATA);
		mUriMatcher.addURI(DatabaseContract.AUTHORITY,
				DatabaseContract.StockData.TABLE_NAME + "/#", STOCK_DATA_ID);
		mUriMatcher.addURI(DatabaseContract.AUTHORITY,
				DatabaseContract.StockData.TABLE_NAME + "/upsert", STOCK_DATA_UPSERT);
		mUriMatcher.addURI(DatabaseContract.AUTHORITY,
				DatabaseContract.StockData.TABLE_NAME + "/replace_period", STOCK_DATA_REPLACE_PERIOD);

		mUriMatcher.addURI(DatabaseContract.AUTHORITY,
				DatabaseContract.StockDeal.TABLE_NAME, STOCK_DEAL);
		mUriMatcher.addURI(DatabaseContract.AUTHORITY,
				DatabaseContract.StockDeal.TABLE_NAME + "/#", STOCK_DEAL_ID);

		mUriMatcher.addURI(DatabaseContract.AUTHORITY,
				DatabaseContract.StockFinancial.TABLE_NAME, STOCK_FINANCIAL);
		mUriMatcher.addURI(DatabaseContract.AUTHORITY,
				DatabaseContract.StockFinancial.TABLE_NAME + "/#",
				STOCK_FINANCIAL_ID);

		mUriMatcher.addURI(DatabaseContract.AUTHORITY,
				DatabaseContract.StockBonus.TABLE_NAME, STOCK_BONUS);
		mUriMatcher.addURI(DatabaseContract.AUTHORITY,
				DatabaseContract.StockBonus.TABLE_NAME + "/#", STOCK_BONUS_ID);

		mUriMatcher.addURI(DatabaseContract.AUTHORITY,
				DatabaseContract.StockShare.TABLE_NAME, STOCK_SHARE);
		mUriMatcher.addURI(DatabaseContract.AUTHORITY,
				DatabaseContract.StockShare.TABLE_NAME + "/#", STOCK_SHARE_ID);

		mUriMatcher.addURI(DatabaseContract.AUTHORITY,
				DatabaseContract.StockTrend.TABLE_NAME, STOCK_TREND);
		mUriMatcher.addURI(DatabaseContract.AUTHORITY,
				DatabaseContract.StockTrend.TABLE_NAME + "/#", STOCK_TREND_ID);

		mUriMatcher.addURI(DatabaseContract.AUTHORITY,
				DatabaseContract.TDXData.TABLE_NAME, TDX_DATA);
		mUriMatcher.addURI(DatabaseContract.AUTHORITY,
				DatabaseContract.TDXData.TABLE_NAME + "/#", TDX_DATA_ID);

		mUriMatcher.addURI(DatabaseContract.AUTHORITY,
				DatabaseContract.StockRadar.TABLE_NAME, STOCK_RADAR);
		mUriMatcher.addURI(DatabaseContract.AUTHORITY,
				DatabaseContract.StockRadar.TABLE_NAME + "/#", STOCK_RADAR_ID);
	}

	ContentResolver mContentResolver;
	StockDatabaseManager mStockDatabaseManager;

	@Override
	public boolean onCreate() {
		mContentResolver = getContext().getContentResolver();
		//before Application onCreate
		mStockDatabaseManager = StockDatabaseManager.getInstance(getContext());
		mStockDatabaseManager.openDatabase();

		return true;
	}

	@Override
	public String getType(Uri uri) {
		String type = null;

		switch (mUriMatcher.match(uri)) {
			case STOCK:
				type = DatabaseContract.Stock.CONTENT_TYPE;
				break;
			case STOCK_ID:
				type = DatabaseContract.Stock.CONTENT_ITEM_TYPE;
				break;

			case STOCK_DATA:
				type = DatabaseContract.StockData.CONTENT_TYPE;
				break;
			case STOCK_DATA_ID:
				type = DatabaseContract.StockData.CONTENT_ITEM_TYPE;
				break;

			case STOCK_DEAL:
				type = DatabaseContract.StockDeal.CONTENT_TYPE;
				break;
			case STOCK_DEAL_ID:
				type = DatabaseContract.StockDeal.CONTENT_ITEM_TYPE;
				break;

			case STOCK_FINANCIAL:
				type = DatabaseContract.StockFinancial.CONTENT_TYPE;
				break;
			case STOCK_FINANCIAL_ID:
				type = DatabaseContract.StockFinancial.CONTENT_ITEM_TYPE;
				break;

			case STOCK_BONUS:
				type = DatabaseContract.StockBonus.CONTENT_TYPE;
				break;
			case STOCK_BONUS_ID:
				type = DatabaseContract.StockBonus.CONTENT_ITEM_TYPE;
				break;

			case STOCK_SHARE:
				type = DatabaseContract.StockShare.CONTENT_TYPE;
				break;
			case STOCK_SHARE_ID:
				type = DatabaseContract.StockShare.CONTENT_ITEM_TYPE;
				break;

			case STOCK_TREND:
				type = DatabaseContract.StockTrend.CONTENT_TYPE;
				break;
			case STOCK_TREND_ID:
				type = DatabaseContract.StockTrend.CONTENT_ITEM_TYPE;
				break;

			case TDX_DATA:
				type = DatabaseContract.TDXData.CONTENT_TYPE;
				break;
			case TDX_DATA_ID:
				type = DatabaseContract.TDXData.CONTENT_ITEM_TYPE;
				break;

			case STOCK_RADAR:
				type = DatabaseContract.StockRadar.CONTENT_TYPE;
				break;
			case STOCK_RADAR_ID:
				type = DatabaseContract.StockRadar.CONTENT_ITEM_TYPE;
				break;
			default:
				break;
		}

		return type;
	}

	@Override
	public Cursor query(Uri uri, String[] projection, String selection,
	                    String[] selectionArgs, String sortOrder) {
		Cursor cursor = null;

		if (mStockDatabaseManager == null) {
			return null;
		}

		if (mStockDatabaseManager.mDatabase == null) {
			return null;
		}

		SQLiteQueryBuilder builder = new SQLiteQueryBuilder();

		switch (mUriMatcher.match(uri)) {
			case STOCK:
				builder.setTables(DatabaseContract.Stock.TABLE_NAME);
				break;
			case STOCK_ID:
				builder.setTables(DatabaseContract.Stock.TABLE_NAME);
				builder.appendWhere(BaseColumns._ID + " = "
						+ uri.getLastPathSegment());
				break;

			case STOCK_DATA:
				builder.setTables(DatabaseContract.StockData.TABLE_NAME);
				break;
			case STOCK_DATA_ID:
				builder.setTables(DatabaseContract.StockData.TABLE_NAME);
				builder.appendWhere(BaseColumns._ID + " = "
						+ uri.getLastPathSegment());
				break;

			case STOCK_DEAL:
				builder.setTables(DatabaseContract.StockDeal.TABLE_NAME);
				break;
			case STOCK_DEAL_ID:
				builder.setTables(DatabaseContract.StockDeal.TABLE_NAME);
				builder.appendWhere(BaseColumns._ID + " = "
						+ uri.getLastPathSegment());
				break;

			case STOCK_FINANCIAL:
				builder.setTables(DatabaseContract.StockFinancial.TABLE_NAME);
				break;
			case STOCK_FINANCIAL_ID:
				builder.setTables(DatabaseContract.StockFinancial.TABLE_NAME);
				builder.appendWhere(BaseColumns._ID + " = "
						+ uri.getLastPathSegment());
				break;

			case STOCK_BONUS:
				builder.setTables(DatabaseContract.StockBonus.TABLE_NAME);
				break;
			case STOCK_BONUS_ID:
				builder.setTables(DatabaseContract.StockBonus.TABLE_NAME);
				builder.appendWhere(BaseColumns._ID + " = "
						+ uri.getLastPathSegment());
				break;

			case STOCK_SHARE:
				builder.setTables(DatabaseContract.StockShare.TABLE_NAME);
				break;
			case STOCK_SHARE_ID:
				builder.setTables(DatabaseContract.StockShare.TABLE_NAME);
				builder.appendWhere(BaseColumns._ID + " = "
						+ uri.getLastPathSegment());
				break;

			case STOCK_TREND:
				builder.setTables(DatabaseContract.StockTrend.TABLE_NAME);
				break;
			case STOCK_TREND_ID:
				builder.setTables(DatabaseContract.StockTrend.TABLE_NAME);
				builder.appendWhere(BaseColumns._ID + " = "
						+ uri.getLastPathSegment());
				break;

			case TDX_DATA:
				builder.setTables(DatabaseContract.TDXData.TABLE_NAME);
				break;
			case TDX_DATA_ID:
				builder.setTables(DatabaseContract.TDXData.TABLE_NAME);
				builder.appendWhere(BaseColumns._ID + " = "
						+ uri.getLastPathSegment());
				break;

			case STOCK_RADAR:
				builder.setTables(DatabaseContract.StockRadar.TABLE_NAME);
				break;
			case STOCK_RADAR_ID:
				builder.setTables(DatabaseContract.StockRadar.TABLE_NAME);
				builder.appendWhere(BaseColumns._ID + " = "
						+ uri.getLastPathSegment());
				break;
			default:
				break;
		}

		cursor = builder.query(mStockDatabaseManager.mDatabase, projection,
				selection, selectionArgs, null, null, sortOrder);

		if (cursor != null) {
			cursor.setNotificationUri(mContentResolver, uri);
		}

		return cursor;
	}

	public Uri insert(Uri uri, ContentValues contentValues, boolean notifyChange) {
		long id = 0;
		Uri itemUri = null;

		if (mStockDatabaseManager == null) {
			return itemUri;
		}

		if (mStockDatabaseManager.mDatabase == null) {
			return itemUri;
		}

		try {
			mStockDatabaseManager.beginTransaction();
			switch (mUriMatcher.match(uri)) {
				case STOCK:
					id = mStockDatabaseManager.mDatabase.insert(
							DatabaseContract.Stock.TABLE_NAME, null, contentValues);
					break;

				case STOCK_DATA:
				case STOCK_DATA_REPLACE_PERIOD:
					// 唯一索引已保证业务键唯一；IGNORE 让重复插入静默跳过，
					// 避免抛约束异常导致整批 bulkInsert 失败。
					id = mStockDatabaseManager.mDatabase.insertWithOnConflict(
							DatabaseContract.StockData.TABLE_NAME, null, contentValues,
							SQLiteDatabase.CONFLICT_IGNORE);
					break;

				case STOCK_DATA_UPSERT: {
					// 与调用方在同一次 beginTransaction 内完成"先删同键 + 插入"，
					// 替代原先两次独立 ContentResolver 调用（非原子、有并发窗口）。
					String selection = DatabaseContract.SELECTION_STOCK_PERIOD_DATE_TIME(
							contentValues.getAsString(DatabaseContract.COLUMN_SE),
							contentValues.getAsString(DatabaseContract.COLUMN_CODE),
							contentValues.getAsString(DatabaseContract.COLUMN_PERIOD),
							contentValues.getAsString(DatabaseContract.COLUMN_DATE),
							contentValues.getAsString(DatabaseContract.COLUMN_TIME));
					mStockDatabaseManager.mDatabase.delete(
							DatabaseContract.StockData.TABLE_NAME, selection, null);
					id = mStockDatabaseManager.mDatabase.insertWithOnConflict(
							DatabaseContract.StockData.TABLE_NAME, null, contentValues,
							SQLiteDatabase.CONFLICT_IGNORE);
					break;
				}

				case STOCK_DEAL:
					id = mStockDatabaseManager.mDatabase.insert(
							DatabaseContract.StockDeal.TABLE_NAME, null, contentValues);
					break;

				case STOCK_FINANCIAL:
					id = mStockDatabaseManager.mDatabase.insert(
							DatabaseContract.StockFinancial.TABLE_NAME, null,
							contentValues);
					break;

				case STOCK_BONUS:
					id = mStockDatabaseManager.mDatabase
							.insert(DatabaseContract.StockBonus.TABLE_NAME, null,
									contentValues);
					break;

				case STOCK_SHARE:
					id = mStockDatabaseManager.mDatabase
							.insert(DatabaseContract.StockShare.TABLE_NAME, null,
									contentValues);
					break;

				case STOCK_TREND:
					id = mStockDatabaseManager.mDatabase.insert(
							DatabaseContract.StockTrend.TABLE_NAME, null, contentValues);
					break;

				case TDX_DATA:
					id = mStockDatabaseManager.mDatabase.insert(
							DatabaseContract.TDXData.TABLE_NAME, null, contentValues);
					break;

				case STOCK_RADAR:
					id = mStockDatabaseManager.mDatabase.insert(
							DatabaseContract.StockRadar.TABLE_NAME, null, contentValues);
					break;
				default:
					break;
			}
			mStockDatabaseManager.setTransactionSuccessful();
			if (id > 0) {
				itemUri = ContentUris.withAppendedId(uri, id);

				if (notifyChange) {
					mContentResolver.notifyChange(itemUri, null);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			mStockDatabaseManager.endTransaction();
		}

		return itemUri;
	}

	@Override
	public Uri insert(Uri uri, ContentValues contentValues) {
		return insert(uri, contentValues, true);
	}

	@Override
	public int bulkInsert(Uri uri, ContentValues[] values) {
		int result = 0;

		if (mStockDatabaseManager == null) {
			return result;
		}

		try {
			mStockDatabaseManager.beginTransaction();
			// 整周期替换：在同一个事务里先删除该股票该周期的全部旧数据，
			// 再逐条 IGNORE 插入，避免"删除"和"写入"跨两次 ContentResolver 调用。
			if ((mUriMatcher.match(uri) == STOCK_DATA_REPLACE_PERIOD)
					&& (values != null) && (values.length > 0)) {
				String se = values[0].getAsString(DatabaseContract.COLUMN_SE);
				String code = values[0].getAsString(DatabaseContract.COLUMN_CODE);
				String period = values[0].getAsString(DatabaseContract.COLUMN_PERIOD);
				mStockDatabaseManager.mDatabase.delete(
						DatabaseContract.StockData.TABLE_NAME,
						DatabaseContract.SELECTION_STOCK_PERIOD(se, code, period), null);
			}
			for (ContentValues contentValues : values) {
				if (insert(uri, contentValues, false) != null) {
					result++;
				}
			}
			mStockDatabaseManager.setTransactionSuccessful();
			if (result > 0) {
				mContentResolver.notifyChange(uri, null);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			mStockDatabaseManager.endTransaction();
		}

		return result;
	}

	@Override
	public int update(Uri uri, ContentValues values, String selection,
	                  String[] selectionArgs) {
		int result = 0;
		String whereClause;

		if (mStockDatabaseManager == null) {
			return result;
		}

		if (mStockDatabaseManager.mDatabase == null) {
			return result;
		}

		try {
			mStockDatabaseManager.beginTransaction();
			switch (mUriMatcher.match(uri)) {
				case STOCK:
					result = mStockDatabaseManager.mDatabase.update(
							DatabaseContract.Stock.TABLE_NAME, values, selection,
							selectionArgs);
					break;
				case STOCK_ID:
					whereClause = BaseColumns._ID + " = " + uri.getLastPathSegment();
					if (!TextUtils.isEmpty(selection)) {
						whereClause += " AND " + whereClause;
					}
					result = mStockDatabaseManager.mDatabase.update(
							DatabaseContract.Stock.TABLE_NAME, values, whereClause,
							selectionArgs);
					break;

				case STOCK_DATA:
					result = mStockDatabaseManager.mDatabase.update(
							DatabaseContract.StockData.TABLE_NAME, values, selection,
							selectionArgs);
					break;
				case STOCK_DATA_ID:
					whereClause = BaseColumns._ID + " = " + uri.getLastPathSegment();
					if (!TextUtils.isEmpty(selection)) {
						whereClause += " AND " + whereClause;
					}
					result = mStockDatabaseManager.mDatabase.update(
							DatabaseContract.StockData.TABLE_NAME, values, whereClause,
							selectionArgs);
					break;

				case STOCK_DEAL:
					result = mStockDatabaseManager.mDatabase.update(
							DatabaseContract.StockDeal.TABLE_NAME, values, selection,
							selectionArgs);
					break;
				case STOCK_DEAL_ID:
					whereClause = BaseColumns._ID + " = " + uri.getLastPathSegment();
					if (!TextUtils.isEmpty(selection)) {
						whereClause += " AND " + whereClause;
					}
					result = mStockDatabaseManager.mDatabase.update(
							DatabaseContract.StockDeal.TABLE_NAME, values, whereClause,
							selectionArgs);
					break;

				case STOCK_FINANCIAL:
					result = mStockDatabaseManager.mDatabase.update(
							DatabaseContract.StockFinancial.TABLE_NAME, values,
							selection, selectionArgs);
					break;
				case STOCK_FINANCIAL_ID:
					whereClause = BaseColumns._ID + " = " + uri.getLastPathSegment();
					if (!TextUtils.isEmpty(selection)) {
						whereClause += " AND " + whereClause;
					}
					result = mStockDatabaseManager.mDatabase.update(
							DatabaseContract.StockFinancial.TABLE_NAME, values,
							whereClause, selectionArgs);
					break;

				case STOCK_BONUS:
					result = mStockDatabaseManager.mDatabase.update(
							DatabaseContract.StockBonus.TABLE_NAME, values, selection,
							selectionArgs);
					break;
				case STOCK_BONUS_ID:
					whereClause = BaseColumns._ID + " = " + uri.getLastPathSegment();
					if (!TextUtils.isEmpty(selection)) {
						whereClause += " AND " + whereClause;
					}
					result = mStockDatabaseManager.mDatabase.update(
							DatabaseContract.StockBonus.TABLE_NAME, values,
							whereClause, selectionArgs);
					break;

				case STOCK_SHARE:
					result = mStockDatabaseManager.mDatabase.update(
							DatabaseContract.StockShare.TABLE_NAME, values, selection,
							selectionArgs);
					break;
				case STOCK_SHARE_ID:
					whereClause = BaseColumns._ID + " = " + uri.getLastPathSegment();
					if (!TextUtils.isEmpty(selection)) {
						whereClause += " AND " + whereClause;
					}
					result = mStockDatabaseManager.mDatabase.update(
							DatabaseContract.StockShare.TABLE_NAME, values,
							whereClause, selectionArgs);
					break;

				case STOCK_TREND:
					result = mStockDatabaseManager.mDatabase.update(
							DatabaseContract.StockTrend.TABLE_NAME, values, selection,
							selectionArgs);
					break;
				case STOCK_TREND_ID:
					whereClause = BaseColumns._ID + " = " + uri.getLastPathSegment();
					if (!TextUtils.isEmpty(selection)) {
						whereClause += " AND " + whereClause;
					}
					result = mStockDatabaseManager.mDatabase.update(
							DatabaseContract.StockTrend.TABLE_NAME, values, whereClause,
							selectionArgs);
					break;

				case TDX_DATA:
					result = mStockDatabaseManager.mDatabase.update(
							DatabaseContract.TDXData.TABLE_NAME, values, selection,
							selectionArgs);
					break;
				case TDX_DATA_ID:
					whereClause = BaseColumns._ID + " = " + uri.getLastPathSegment();
					if (!TextUtils.isEmpty(selection)) {
						whereClause += " AND " + whereClause;
					}
					result = mStockDatabaseManager.mDatabase.update(
							DatabaseContract.TDXData.TABLE_NAME, values, whereClause,
							selectionArgs);
					break;

				case STOCK_RADAR:
					result = mStockDatabaseManager.mDatabase.update(
							DatabaseContract.StockRadar.TABLE_NAME, values, selection,
							selectionArgs);
					break;
				case STOCK_RADAR_ID:
					whereClause = BaseColumns._ID + " = " + uri.getLastPathSegment();
					if (!TextUtils.isEmpty(selection)) {
						whereClause += " AND " + whereClause;
					}
					result = mStockDatabaseManager.mDatabase.update(
							DatabaseContract.StockRadar.TABLE_NAME, values, whereClause,
							selectionArgs);
					break;
				default:
					break;
			}
			mStockDatabaseManager.setTransactionSuccessful();
			if (result > 0) {
				mContentResolver.notifyChange(uri, null);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			mStockDatabaseManager.endTransaction();
		}

		return result;
	}

	@Override
	public int delete(Uri uri, String selection, String[] selectionArgs) {
		int result = 0;
		String whereClause;

		if (mStockDatabaseManager == null) {
			return result;
		}

		if (mStockDatabaseManager.mDatabase == null) {
			return result;
		}

		try {
			mStockDatabaseManager.beginTransaction();
			switch (mUriMatcher.match(uri)) {
				case STOCK:
					result = mStockDatabaseManager.mDatabase
							.delete(DatabaseContract.Stock.TABLE_NAME, selection,
									selectionArgs);
					break;
				case STOCK_ID:
					whereClause = BaseColumns._ID + " = " + uri.getLastPathSegment();
					if (!TextUtils.isEmpty(selection)) {
						whereClause += " AND " + whereClause;
					}
					result = mStockDatabaseManager.mDatabase.delete(
							DatabaseContract.Stock.TABLE_NAME, whereClause,
							selectionArgs);
					break;

				case STOCK_DATA:
					result = mStockDatabaseManager.mDatabase.delete(
							DatabaseContract.StockData.TABLE_NAME, selection,
							selectionArgs);
					break;
				case STOCK_DATA_ID:
					whereClause = BaseColumns._ID + " = " + uri.getLastPathSegment();
					if (!TextUtils.isEmpty(selection)) {
						whereClause += " AND " + whereClause;
					}
					result = mStockDatabaseManager.mDatabase.delete(
							DatabaseContract.StockData.TABLE_NAME, whereClause,
							selectionArgs);
					break;

				case STOCK_DEAL:
					result = mStockDatabaseManager.mDatabase.delete(
							DatabaseContract.StockDeal.TABLE_NAME, selection,
							selectionArgs);
					break;
				case STOCK_DEAL_ID:
					whereClause = BaseColumns._ID + " = " + uri.getLastPathSegment();
					if (!TextUtils.isEmpty(selection)) {
						whereClause += " AND " + whereClause;
					}
					result = mStockDatabaseManager.mDatabase.delete(
							DatabaseContract.StockDeal.TABLE_NAME, whereClause,
							selectionArgs);
					break;

				case STOCK_FINANCIAL:
					result = mStockDatabaseManager.mDatabase.delete(
							DatabaseContract.StockFinancial.TABLE_NAME, selection,
							selectionArgs);
					break;
				case STOCK_FINANCIAL_ID:
					whereClause = BaseColumns._ID + " = " + uri.getLastPathSegment();
					if (!TextUtils.isEmpty(selection)) {
						whereClause += " AND " + whereClause;
					}
					result = mStockDatabaseManager.mDatabase.delete(
							DatabaseContract.StockFinancial.TABLE_NAME, whereClause,
							selectionArgs);
					break;

				case STOCK_BONUS:
					result = mStockDatabaseManager.mDatabase.delete(
							DatabaseContract.StockBonus.TABLE_NAME, selection,
							selectionArgs);
					break;
				case STOCK_BONUS_ID:
					whereClause = BaseColumns._ID + " = " + uri.getLastPathSegment();
					if (!TextUtils.isEmpty(selection)) {
						whereClause += " AND " + whereClause;
					}
					result = mStockDatabaseManager.mDatabase.delete(
							DatabaseContract.StockBonus.TABLE_NAME, whereClause,
							selectionArgs);
					break;

				case STOCK_SHARE:
					result = mStockDatabaseManager.mDatabase.delete(
							DatabaseContract.StockShare.TABLE_NAME, selection,
							selectionArgs);
					break;
				case STOCK_SHARE_ID:
					whereClause = BaseColumns._ID + " = " + uri.getLastPathSegment();
					if (!TextUtils.isEmpty(selection)) {
						whereClause += " AND " + whereClause;
					}
					result = mStockDatabaseManager.mDatabase.delete(
							DatabaseContract.StockShare.TABLE_NAME, whereClause,
							selectionArgs);
					break;

				case STOCK_TREND:
					result = mStockDatabaseManager.mDatabase.delete(
							DatabaseContract.StockTrend.TABLE_NAME, selection,
							selectionArgs);
					break;
				case STOCK_TREND_ID:
					whereClause = BaseColumns._ID + " = " + uri.getLastPathSegment();
					if (!TextUtils.isEmpty(selection)) {
						whereClause += " AND " + whereClause;
					}
					result = mStockDatabaseManager.mDatabase.delete(
							DatabaseContract.StockTrend.TABLE_NAME, whereClause,
							selectionArgs);
					break;

				case TDX_DATA:
					result = mStockDatabaseManager.mDatabase.delete(
							DatabaseContract.TDXData.TABLE_NAME, selection,
							selectionArgs);
					break;
				case TDX_DATA_ID:
					whereClause = BaseColumns._ID + " = " + uri.getLastPathSegment();
					if (!TextUtils.isEmpty(selection)) {
						whereClause += " AND " + whereClause;
					}
					result = mStockDatabaseManager.mDatabase.delete(
							DatabaseContract.TDXData.TABLE_NAME, whereClause,
							selectionArgs);
					break;

				case STOCK_RADAR:
					result = mStockDatabaseManager.mDatabase.delete(
							DatabaseContract.StockRadar.TABLE_NAME, selection,
							selectionArgs);
					break;
				case STOCK_RADAR_ID:
					whereClause = BaseColumns._ID + " = " + uri.getLastPathSegment();
					if (!TextUtils.isEmpty(selection)) {
						whereClause += " AND " + whereClause;
					}
					result = mStockDatabaseManager.mDatabase.delete(
							DatabaseContract.StockRadar.TABLE_NAME, whereClause,
							selectionArgs);
					break;
				default:
					break;
			}
			mStockDatabaseManager.setTransactionSuccessful();
			if (result > 0) {
				mContentResolver.notifyChange(uri, null);
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			mStockDatabaseManager.endTransaction();
		}

		return result;
	}

	@Override
	public ContentProviderResult[] applyBatch(
			ArrayList<ContentProviderOperation> operations)
			throws OperationApplicationException {
		ContentProviderResult[] result = null;

		if (mStockDatabaseManager == null) {
			return result;
		}

		try {
			mStockDatabaseManager.beginTransaction();
			result = super.applyBatch(operations);
			mStockDatabaseManager.setTransactionSuccessful();
			return result;
		} finally {
			mStockDatabaseManager.endTransaction();
		}
	}
}
