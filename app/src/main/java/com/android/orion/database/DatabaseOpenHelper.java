package com.android.orion.database;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseOpenHelper extends SQLiteOpenHelper {

	public DatabaseOpenHelper(Context context) {
		super(context, DatabaseContract.DATABASE_FILE_NAME, null,
				DatabaseContract.DATABASE_VERSION);
	}

	@Override
	public void onCreate(SQLiteDatabase db) {
		if (db == null) {
			return;
		}
		try {
			db.beginTransaction();
			db.execSQL(DatabaseContract.Stock.CREATE_TABLE);
			db.execSQL(DatabaseContract.StockData.CREATE_TABLE);
			db.execSQL(DatabaseContract.StockRadar.CREATE_TABLE);
			db.execSQL(DatabaseContract.StockTrend.CREATE_TABLE);
			db.execSQL(DatabaseContract.StockDeal.CREATE_TABLE);
			db.execSQL(DatabaseContract.StockFinancial.CREATE_TABLE);
			db.execSQL(DatabaseContract.StockBonus.CREATE_TABLE);
			db.execSQL(DatabaseContract.StockShare.CREATE_TABLE);
			db.execSQL(DatabaseContract.TDXData.CREATE_TABLE);
			db.setTransactionSuccessful();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			db.endTransaction();
		}
	}

	@Override
	public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
		if (db == null) {
			return;
		}

		// v1 -> v2 只为 stock 表新增了两个周期的缩略图列，原地升级以保留用户数据。
		// 等级/趋势字符串的长度兼容由 Period.fromLevelString/fromTrendString 处理。
		if (oldVersion == 1 && newVersion >= DatabaseContract.DATABASE_VERSION) {
			try {
				db.beginTransaction();
				addColumnIfNotExists(db, DatabaseContract.Stock.TABLE_NAME,
						DatabaseContract.COLUMN_MIN120_THUMBNAIL);
				addColumnIfNotExists(db, DatabaseContract.Stock.TABLE_NAME,
						DatabaseContract.COLUMN_MIN90_THUMBNAIL);
				db.setTransactionSuccessful();
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				db.endTransaction();
			}
			return;
		}

		try {
			db.beginTransaction();
			db.execSQL(DatabaseContract.Stock.DELETE_TABLE);
			db.execSQL(DatabaseContract.StockData.DELETE_TABLE);
			db.execSQL(DatabaseContract.StockRadar.DELETE_TABLE);
			db.execSQL(DatabaseContract.StockTrend.DELETE_TABLE);
			db.execSQL(DatabaseContract.StockDeal.DELETE_TABLE);
			db.execSQL(DatabaseContract.StockFinancial.DELETE_TABLE);
			db.execSQL(DatabaseContract.StockBonus.DELETE_TABLE);
			db.execSQL(DatabaseContract.StockShare.DELETE_TABLE);
			db.execSQL(DatabaseContract.TDXData.DELETE_TABLE);
			db.setTransactionSuccessful();
			onCreate(db);
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			db.endTransaction();
		}
	}

	@Override
	public void onDowngrade(SQLiteDatabase db, int oldVersion, int newVersion) {
		onUpgrade(db, oldVersion, newVersion);
	}

	private static void addColumnIfNotExists(SQLiteDatabase db, String table, String column) {
		Cursor cursor = db.rawQuery("PRAGMA table_info(" + table + ")", null);
		try {
			if (cursor == null) {
				return;
			}
			int nameIndex = cursor.getColumnIndexOrThrow("name");
			while (cursor.moveToNext()) {
				if (column.equals(cursor.getString(nameIndex))) {
					return;
				}
			}
		} finally {
			if (cursor != null) {
				cursor.close();
			}
		}
		db.execSQL("ALTER TABLE " + table + " ADD COLUMN " + column + DatabaseContract.BLOB_TYPE);
	}
}