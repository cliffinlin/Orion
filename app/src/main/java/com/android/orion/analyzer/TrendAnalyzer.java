package com.android.orion.analyzer;

import android.graphics.Color;
import android.text.TextUtils;

import com.android.orion.chart.CurveThumbnail;
import com.android.orion.config.Config;
import com.android.orion.data.Period;
import com.android.orion.data.Radar;
import com.android.orion.database.Stock;
import com.android.orion.database.StockData;
import com.android.orion.database.StockRadar;
import com.android.orion.database.StockTrend;
import com.android.orion.manager.StockDatabaseManager;
import com.android.orion.manager.StockNotificationManager;
import com.android.orion.constant.Constant;
import com.android.orion.setting.Setting;
import com.android.orion.utility.Logger;
import com.android.orion.utility.Utility;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

public class TrendAnalyzer {
	public static final int THUMBNAIL_SIZE = 160;
	public static final int THUMBNAIL_WIDTH = THUMBNAIL_SIZE;
	public static final int THUMBNAIL_HEIGHT = THUMBNAIL_SIZE;
	public static final int THUMBNAIL_STROKE_WIDTH = 1;
	public static final int THUMBNAIL_TARGET_BAR_WIDTH = 12 * THUMBNAIL_STROKE_WIDTH;
	public static final int THUMBNAIL_AXIS_WIDTH = 6 * THUMBNAIL_STROKE_WIDTH;
	public static final int THUMBNAIL_STROKE_COLOR = Color.GRAY;
	public static final int THUMBNAIL_MARKER_SIZE = 20;
	public static final int THUMBNAIL_MARKER_STROKE_WIDTH = 5;
	public static final int THUMBNAIL_SCATTER_SIZE_LOW_LEVEL = 5;
	public static final int THUMBNAIL_SCATTER_SIZE_TARGET = 10;
	public static final int THUMBNAIL_SCATTER_SIZE_HIGH_LEVEL = 5;
	public static final int THUMBNAIL_TREND_COLOR_UP = Config.COLOR_DARK_RED;
	public static final int THUMBNAIL_TREND_COLOR_DOWN = Config.COLOR_DARK_GREEN;
	public static final int THUMBNAIL_RADA_COLOR_TARGET = Color.BLACK;
	public static final int THUMBNAIL_RADA_COLOR_TARGET_LOW_LEVEL = Color.GRAY;
	public static final int THUMBNAIL_RADA_COLOR_TARGET_HIGH_LEVEL = Color.BLACK;
	public static final int THUMBNAIL_RADA_COLOR_DAY = Color.RED;
	public static final int THUMBNAIL_RADA_COLOR_WEEK = Color.GREEN;
	public static final int THUMBNAIL_RADA_COLOR_MONTH = Color.BLUE;

	int mPeriods;
	Logger Log = Logger.getLogger();
	Stock mStock;
	String mPeriod;
	List<Float>[] mXValues = new List[StockTrend.LEVELS.length];
	List<Float>[] mYValues = new List[StockTrend.LEVELS.length];
	ArrayList<CurveThumbnail.LineConfig> mLineConfigList = new ArrayList<>();
	ArrayList<CurveThumbnail.ScatterConfig> mScatterConfigList = new ArrayList<>();
	ArrayList<CurveThumbnail.CircleConfig> mCircleConfigList = new ArrayList<>();
	ArrayList<CurveThumbnail.SectorConfig> mSectorConfigList = new ArrayList<>();
	ArrayList<StockData> mStockDataList = new ArrayList<>();
	StockDatabaseManager mStockDatabaseManager = StockDatabaseManager.getInstance();

	private TrendAnalyzer() {
	}

	public static TrendAnalyzer getInstance() {
		return Holder.INSTANCE;
	}

	void setup(Stock stock) {
		mStock = stock;
		mStockDatabaseManager.getStockTrendMap(mStock, mStock.getStockTrendMap());
		mPeriods = 0;
		for (String period : Period.PERIODS) {
			if (Setting.getPeriod(period)) {
				mPeriods++;
			}
		}
	}

	void setup(Stock stock, String period) {
		mStock = stock;
		mPeriod = period;
		mStockDataList = mStock.getStockDataList(period, StockTrend.LEVEL_NONE);
	}

	void analyzeVertex(int level) {
		ArrayList<StockData> dataList = mStock.getStockDataList(mPeriod, level);
		ArrayList<StockData> vertexList = mStock.getVertexList(mPeriod, level);
		if (dataList == null || vertexList == null) {
			return;
		}

		ArrayList<StockData> lowLevelDataList = mStock.getStockDataList(mPeriod, level - 1);
		if (lowLevelDataList == null || lowLevelDataList.size() < StockTrend.VERTEX_SIZE) {
			return;
		}

		dataList.clear();
		for (StockData stockData : lowLevelDataList) {
			stockData.getCandle().setTop(stockData.getCandle().getHigh());
			stockData.getCandle().setBottom(stockData.getCandle().getLow());
			if (level == StockTrend.LEVEL_DRAW) {
				stockData.setDirection(StockTrend.DIRECTION_NONE);
				stockData.setVertex(StockTrend.VERTEX_NONE);
			}
			dataList.add(new StockData(stockData));
		}

		vertexList.clear();
		StockData prev = new StockData();
		StockData current = new StockData();
		StockData next = new StockData();

		int direction = StockTrend.DIRECTION_NONE;
		int vertex;
		try {
			for (int i = 1; i < dataList.size() - 1; i++) {
				if (prev.isEmpty()) {
					prev.set(dataList.get(i - 1));
				}

				if (current.isEmpty()) {
					current.set(dataList.get(i));
				}

				if (next.isEmpty()) {
					next.set(dataList.get(i + 1));
				}

				if (current.include(prev) || current.includedBy(prev)) {
					prev.merge(direction, current);
					current.merge(direction, prev);

					dataList.get(i - 1).set(prev);
					dataList.get(i).set(current);

					prev.set(current);
					current.init();
					next.init();
					continue;
				}

				direction = current.directionTo(prev);
				vertex = current.vertexTo(level, prev, next);

				dataList.get(i).setDirection(direction);
				if ((vertex == StockTrend.getVertexTOP(level))
						|| (vertex == StockTrend.getVertexBottom(level))) {
					dataList.get(i).setDirection(StockTrend.DIRECTION_NONE);
					dataList.get(i).addVertex(vertex);
					vertexList.add(dataList.get(i));

					mStockDataList.get(current.getIndex()).addVertex(vertex);
					mStockDataList.get(current.getIndex()).getCandle().setTop(dataList.get(i).getCandle().getTop());
					mStockDataList.get(current.getIndex()).getCandle().setBottom(dataList.get(i).getCandle().getBottom());
				}

				if (current.include(next) || current.includedBy(next)) {
					current.merge(direction, next);
					next.merge(direction, current);

					dataList.get(i).set(current);
					dataList.get(i + 1).set(next);

					current.set(next);
					next.init();
					continue;
				}

				prev.set(current);
				current.set(next);
				next.init();
			}
			extendVertexList(dataList, vertexList);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	void analyzeVertexExt(int level) {
		ArrayList<StockData> dataList = mStock.getStockDataList(mPeriod, level);
		ArrayList<StockData> vertexList = mStock.getVertexList(mPeriod, level);
		if (dataList == null || vertexList == null) {
			return;
		}

		ArrayList<StockData> lowLevelDataList = mStock.getStockDataList(mPeriod, level - 1);
		if (lowLevelDataList == null || lowLevelDataList.size() < StockTrend.VERTEX_SIZE) {
			return;
		}

		dataList.clear();
		for (StockData stockData : lowLevelDataList) {
			dataList.add(new StockData(stockData));
		}

		vertexList.clear();
		StockData prev = new StockData();
		StockData current = new StockData();
		StockData next = new StockData();

		int direction = StockTrend.DIRECTION_NONE;
		int vertex;
		try {
			for (int i = 1; i < dataList.size() - 1; i++) {
				if (prev.isEmpty()) {
					prev.set(dataList.get(i - 1));
				}

				if (current.isEmpty()) {
					current.set(dataList.get(i));
				}

				if (next.isEmpty()) {
					next.set(dataList.get(i + 1));
				}

				if (current.include(prev) || current.includedBy(prev)) {
					prev.merge(direction, current);
					current.merge(direction, prev);

					dataList.get(i - 1).set(prev);
					dataList.get(i).set(current);

					prev.set(current);
					current.init();
					next.init();
					continue;
				}

				direction = current.directionTo(prev);
				vertex = current.vertexTo(level, prev, next);

				dataList.get(i).setDirection(direction);
				if ((vertex == StockTrend.getVertexTOP(level))
						|| (vertex == StockTrend.getVertexBottom(level))) {
					dataList.get(i).setDirection(StockTrend.DIRECTION_NONE);
					dataList.get(i).addVertex(vertex);
					vertexList.add(dataList.get(i));

					mStockDataList.get(current.getIndexStart()).addVertex(vertex);
					mStockDataList.get(current.getIndexStart()).getCandle().setTop(dataList.get(i).getCandle().getTop());
					mStockDataList.get(current.getIndexStart()).getCandle().setBottom(dataList.get(i).getCandle().getBottom());
				}

				if (current.include(next) || current.includedBy(next)) {
					current.merge(direction, next);
					next.merge(direction, current);

					dataList.get(i).set(current);
					dataList.get(i + 1).set(next);

					current.set(next);
					next.init();
					continue;
				}

				prev.set(current);
				current.set(next);
				next.init();
			}
			extendVertexList(dataList, vertexList);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	void addStockDataList(ArrayList<StockData> vertexList, ArrayList<StockData> dataList) {
		if (vertexList == null || vertexList.size() < 2 || dataList == null) {
			return;
		}

		StockData prev = StockData.getLast(vertexList, 1);
		StockData current = StockData.getLast(vertexList, 0);

		if (prev == null || current == null) {
			return;
		}

		StockData stockData = new StockData(current);
		stockData.setIndexStart(prev.getIndexStart());
		stockData.setIndexEnd(current.getIndexEnd());
		stockData.getCandle().setOpen(prev.getCandle().getOpen());
		stockData.getCandle().setClose(current.getCandle().getClose());
		stockData.merge(StockTrend.DIRECTION_NONE, prev);

		int direction = StockTrend.DIRECTION_NONE;
		if (prev.vertexOf(StockTrend.VERTEX_TOP)) {
			direction = current.vertexOf(StockTrend.VERTEX_BOTTOM) ? StockTrend.DIRECTION_DOWN : StockTrend.DIRECTION_UP;
		} else if (prev.vertexOf(StockTrend.VERTEX_BOTTOM)) {
			direction = current.vertexOf(StockTrend.VERTEX_TOP) ? StockTrend.DIRECTION_UP : StockTrend.DIRECTION_DOWN;
		}
		stockData.setDirection(direction);
		stockData.setupNet();
		dataList.add(stockData);
	}

	void addStockTrendList(boolean finished, int level, String type, StockData prev, StockData current, StockData next, ArrayList<StockTrend> stockTrendList) {
		if (prev == null || current == null || next == null || stockTrendList == null) {
			return;
		}

		StockTrend stockTrend = new StockTrend();
		stockTrend.setSE(mStock.getSE());
		stockTrend.setCode(mStock.getCode());
		stockTrend.setName(mStock.getName());
		stockTrend.setPeriod(mPeriod);
		stockTrend.setDate(current.getDate());
		stockTrend.setTime(current.getTime());

		stockTrend.setLevel(level - 1);
		stockTrend.setType(type);
		stockTrend.setDirection(current.getDirection());

		double turn = 0;
		if (current.getDirection() == StockTrend.DIRECTION_UP) {
			turn = current.getCandle().getTop();
			if (!finished) {
				turn = next.getCandle().getTop();
			}
		} else if (current.getDirection() == StockTrend.DIRECTION_DOWN) {
			turn = current.getCandle().getBottom();
			if (!finished) {
				turn = next.getCandle().getBottom();
			}
		}
		stockTrend.setTurn(turn);

		stockTrend.setPrevNet(prev.getNet());
		stockTrend.setNet(current.getNet());
		stockTrend.setNextNet(next.getNet());
		if (!finished && turn > 0) {
			double nextNet = Utility.Round2(100.0 * (mStock.getPrice() - turn) / turn);
			stockTrend.setNextNet(nextNet);
		}
		stockTrendList.add(stockTrend);
	}

	void extendVertexList(ArrayList<StockData> dataList, ArrayList<StockData> vertexList) {
		if (dataList == null || dataList.size() < StockTrend.VERTEX_SIZE || vertexList == null || vertexList.isEmpty()) {
			return;
		}

		extendVertexList(0, dataList, vertexList);
		extendVertexList(dataList.size() - 1, dataList, vertexList);
	}

	private void extendVertexList(int index, ArrayList<StockData> dataList, ArrayList<StockData> vertexList) {
		if (dataList == null || dataList.isEmpty() || vertexList == null || vertexList.isEmpty() || index < 0 || index >= dataList.size()) {
			return;
		}

		try {
			StockData vertex = new StockData(dataList.get(index));
			StockData current = index == 0 ? vertexList.get(0) : vertexList.get(vertexList.size() - 1);

			if (current.vertexOf(StockTrend.VERTEX_TOP)) {
				vertex.setVertex(StockTrend.VERTEX_BOTTOM);
				if (vertex.getCandle().getTop() > current.getCandle().getTop()) {
					vertex.setVertex(StockTrend.VERTEX_TOP);
				}
			} else if (current.vertexOf(StockTrend.VERTEX_BOTTOM)) {
				vertex.setVertex(StockTrend.VERTEX_TOP);
				if (vertex.getCandle().getBottom() < current.getCandle().getBottom()) {
					vertex.setVertex(StockTrend.VERTEX_BOTTOM);
				}
			}

			if (index == 0) {
				vertexList.add(0, vertex);
			} else {
				vertexList.add(vertex);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	void analyzeLine(int level) {
		ArrayList<StockData> prevDataList = mStock.getStockDataList(mPeriod, level - 1);
		ArrayList<StockData> vertexList = mStock.getVertexList(mPeriod, level);
		ArrayList<StockData> dataList = mStock.getStockDataList(mPeriod, level);
		ArrayList<StockTrend> stockTrendList = mStock.getStockTrendList(mPeriod, level);
		if (prevDataList == null || vertexList == null || dataList == null || stockTrendList == null) {
			return;
		}

		int size = prevDataList.size();
		if (size < StockTrend.VERTEX_SIZE) {
			return;
		}

		try {
			int direction = prevDataList.get(0).getDirection();
			int baseDirection = direction;
			vertexList.clear();
			dataList.clear();
			stockTrendList.clear();
			for (int i = 1; i < size - 1; i++) {
				StockData prev = prevDataList.get(i - 1);
				StockData current = prevDataList.get(i);
				StockData next = prevDataList.get(i + 1);

				if (next == null || current == null || prev == null) {
					continue;
				}

				StockData prev_start = StockData.getSafely(mStockDataList, prev.getIndexStart());
				StockData prev_end = StockData.getSafely(mStockDataList, prev.getIndexEnd());
				StockData current_start = StockData.getSafely(mStockDataList, current.getIndexStart());
				StockData current_end = StockData.getSafely(mStockDataList, current.getIndexEnd());
				if (prev_start == null || prev_end == null || current_start == null || current_end == null) {
					continue;
				}

				boolean finished = i < size - 2;
				int directionTo = next.directionTo(prev);
				String type;
				switch (directionTo) {
					case StockTrend.DIRECTION_UP:
						if (direction == StockTrend.DIRECTION_DOWN) {
							StockData vertexData = chooseVertex(prev_start, prev_end, StockTrend.VERTEX_BOTTOM);
							type = StockTrend.TYPE_DOWN_UP;
							addStockTrendList(finished, level, type, prev, current, next, stockTrendList);
							if (upgradeVertex(vertexData, level, vertexList)) {
								addStockDataList(vertexList, dataList);
							}
						} else if (direction == StockTrend.DIRECTION_NONE) {
							StockData vertexData = chooseVertex(prev_start, prev_end, StockTrend.VERTEX_BOTTOM);
							if (baseDirection == StockTrend.DIRECTION_UP) {
								type = StockTrend.TYPE_UP_NONE_UP;
								addStockTrendList(finished, level, type, prev, current, next, stockTrendList);
								if (upgradeVertex(vertexData, level, vertexList)) {
									addStockDataList(vertexList, dataList);
								}
							} else if (baseDirection == StockTrend.DIRECTION_DOWN) {
								type = StockTrend.TYPE_DOWN_NONE_UP;
								addStockTrendList(finished, level, type, prev, current, next, stockTrendList);
							}
						} else if (direction == StockTrend.DIRECTION_UP) {
							type = StockTrend.TYPE_UP_UP;
							addStockTrendList(finished, level, type, prev, current, next, stockTrendList);
						}
						break;
					case StockTrend.DIRECTION_DOWN:
						if (direction == StockTrend.DIRECTION_UP) {
							StockData vertexData = chooseVertex(prev_start, prev_end, StockTrend.VERTEX_TOP);
							type = StockTrend.TYPE_UP_DOWN;
							addStockTrendList(finished, level, type, prev, current, next, stockTrendList);
							if (upgradeVertex(vertexData, level, vertexList)) {
								addStockDataList(vertexList, dataList);
							}
						} else if (direction == StockTrend.DIRECTION_NONE) {
							StockData vertexData = chooseVertex(prev_start, prev_end, StockTrend.VERTEX_TOP);
							if (baseDirection == StockTrend.DIRECTION_UP) {
								type = StockTrend.TYPE_UP_NONE_DOWN;
								addStockTrendList(finished, level, type, prev, current, next, stockTrendList);
							} else if (baseDirection == StockTrend.DIRECTION_DOWN) {
								type = StockTrend.TYPE_DOWN_NONE_DOWN;
								addStockTrendList(finished, level, type, prev, current, next, stockTrendList);
								if (upgradeVertex(vertexData, level, vertexList)) {
									addStockDataList(vertexList, dataList);
								}
							}
						} else if (direction == StockTrend.DIRECTION_DOWN) {
							type = StockTrend.TYPE_DOWN_DOWN;
							addStockTrendList(finished, level, type, prev, current, next, stockTrendList);
						}
						break;
					case StockTrend.DIRECTION_NONE:
						if (direction == StockTrend.DIRECTION_UP) {
							baseDirection = StockTrend.DIRECTION_UP;
							type = StockTrend.TYPE_UP_NONE;
							addStockTrendList(finished, level, type, prev, current, next, stockTrendList);
							StockData vertexData = chooseVertex(current_start, current_end, StockTrend.VERTEX_TOP);
							if (upgradeVertex(vertexData, level, vertexList)) {
								addStockDataList(vertexList, dataList);
							}
						} else if (direction == StockTrend.DIRECTION_DOWN) {
							baseDirection = StockTrend.DIRECTION_DOWN;
							type = StockTrend.TYPE_DOWN_NONE;
							addStockTrendList(finished, level, type, prev, current, next, stockTrendList);
							StockData vertexData = chooseVertex(current_start, current_end, StockTrend.VERTEX_BOTTOM);
							if (upgradeVertex(vertexData, level, vertexList)) {
								addStockDataList(vertexList, dataList);
							}
						} else if (direction == StockTrend.DIRECTION_NONE) {
							type = StockTrend.TYPE_NONE_NONE;
							addStockTrendList(finished, level, type, prev, current, next, stockTrendList);

							StockData last = StockData.getLast(vertexList, 0);
							if (last != null) {
								if (last.vertexOf(StockTrend.getVertexTOP(level))) {
									StockData vertexData = chooseVertex(current_start, current_end, StockTrend.VERTEX_TOP);
									if ((vertexData != last) && (vertexData.getCandle().getTop() > last.getCandle().getTop())) {
										last.removeVertex(StockTrend.getVertexTOP(level));
										vertexList.remove(last);
										if (upgradeVertex(vertexData, level, vertexList)) {
										}
									}
								} else if (last.vertexOf(StockTrend.getVertexBottom(level))) {
									StockData vertexData = chooseVertex(current_start, current_end, StockTrend.VERTEX_BOTTOM);
									if ((vertexData != last) && (vertexData.getCandle().getBottom() < last.getCandle().getBottom())) {
										last.removeVertex(StockTrend.getVertexBottom(level));
										vertexList.remove(last);
										if (upgradeVertex(vertexData, level, vertexList)) {
										}
									}
								}
							}
						}
						break;
				}
				direction = directionTo;
			}
			extendVertexList(mStockDataList.size() - 1, mStockDataList, vertexList);
			addStockDataList(vertexList, dataList);

			if (stockTrendList.size() == 0) {
				return;
			}

			mStockDatabaseManager.beginTransaction();
			StockTrend stockTrend = stockTrendList.get(stockTrendList.size() - 1);
			if (mStockDatabaseManager.isStockTrendExist(stockTrend)) {
				StockTrend stockTrendFromDB = new StockTrend(stockTrend);
				mStockDatabaseManager.getStockTrend(stockTrendFromDB);
				stockTrend.setId(stockTrendFromDB.getId());
				if (TextUtils.equals(stockTrend.getType(), stockTrendFromDB.getType())) {
					stockTrend.removeFlag(StockTrend.FLAG_CHANGED);
					stockTrend.setModified(Utility.getCurrentDateTimeString());
					mStockDatabaseManager.updateStockTrend(stockTrend, stockTrend.getContentValues());
					StockNotificationManager.getInstance().cancel((int) stockTrend.getId());
				} else {
					stockTrend.addFlag(StockTrend.FLAG_CHANGED);
					stockTrend.setModified(Utility.getCurrentDateTimeString());
					mStockDatabaseManager.updateStockTrend(stockTrend, stockTrend.getContentValues());
					StockNotificationManager.getInstance().notify(mStock, stockTrend);
				}
			} else {
				stockTrend.setFlag(StockTrend.FLAG_NONE);
				stockTrend.setCreated(Utility.getCurrentDateTimeString());
				mStockDatabaseManager.insertStockTrend(stockTrend);
			}
			mStockDatabaseManager.setTransactionSuccessful();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			mStockDatabaseManager.endTransaction();
		}
	}

	private StockData chooseVertex(StockData start, StockData end, int vertexType) {
		if (start == null || end == null) {
			return null;
		}
		return start.vertexOf(vertexType) ? start : end;
	}

	private boolean upgradeVertex(StockData stockData, int level, ArrayList<StockData> vertexList) {
		if (stockData == null || vertexList == null) {
			return false;
		}

		if (vertexList.size() > 0) {
			StockData lastVertex = StockData.getLast(vertexList, 0);
			if (lastVertex != null) {
				Calendar lastCalendar = Utility.getCalendar(lastVertex.getDateTime(),
						Utility.CALENDAR_DATE_TIME_FORMAT);
				Calendar calendar = Utility.getCalendar(stockData.getDateTime(),
						Utility.CALENDAR_DATE_TIME_FORMAT);
				if (calendar.before(lastCalendar)) {
					return false;
				}
			}
		}

		stockData.upgradeVertex(level);
		vertexList.add(stockData);
		if (vertexList.size() == 1) {
			extendVertexList(0, mStockDataList, vertexList);
		}
		return true;
	}

	void vertexListToDataList(int level, ArrayList<StockData> vertexList, ArrayList<StockData> dataList) {
		if (vertexList == null || vertexList.size() < StockTrend.VERTEX_SIZE || dataList == null) {
			return;
		}

		dataList.clear();
		for (int i = 1; i < vertexList.size(); i++) {
			StockData prev = vertexList.get(i - 1);
			StockData current = vertexList.get(i);

			if (prev == null || current == null) {
				return;
			}

			StockData stockData = new StockData(current);
			stockData.setIndexStart(prev.getIndexStart());
			stockData.setIndexEnd(current.getIndexEnd());
			stockData.merge(StockTrend.DIRECTION_NONE, prev);

			int direction = StockTrend.DIRECTION_NONE;
			if (current.vertexOf(StockTrend.getVertexTOP(level))) {
				direction = prev.vertexOf(StockTrend.getVertexBottom(level)) ? StockTrend.DIRECTION_UP : StockTrend.DIRECTION_DOWN;
			} else if (current.vertexOf(StockTrend.getVertexBottom(level))) {
				direction = prev.vertexOf(StockTrend.getVertexTOP(level)) ? StockTrend.DIRECTION_DOWN : StockTrend.DIRECTION_UP;
			}
			stockData.setDirection(direction);
			stockData.setupNet();
			dataList.add(stockData);
		}
	}

	public void setupThumbnail(Stock stock) {
		try {
			setup(stock);
			setupTrendThumbnail(StockTrend.TERM_SHORT);
			setupTrendThumbnail(StockTrend.TERM_MEDIUM);
			setupTrendThumbnail(StockTrend.TERM_LONG);
			setupRadarThumbnail(StockTrend.TERM_SHORT);
			setupRadarThumbnail(StockTrend.TERM_MEDIUM);
			setupRadarThumbnail(StockTrend.TERM_LONG);
			setupPeriodThumbnail();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}


	public void setupPeriodThumbnail() {
		if (!Setting.getDisplayThumbnail()) {
			return;
		}

		for (String period : Period.PERIODS) {
			if (Setting.getPeriod(period)) {
				setupRadarThumbnail(period);
			}
		}
	}

	public void setupPeriodThumbnail(String period) {
		mStockDataList = mStock.getStockDataList(period, StockTrend.LEVEL_NONE);
		if (mStockDataList.isEmpty()) {
			return;
		}

		for (int i = 0; i < StockTrend.LEVELS.length; i++) {
			if (mXValues[i] != null) {
				mXValues[i].clear();
			} else {
				mXValues[i] = new ArrayList<>();
			}
			if (mYValues[i] != null) {
				mYValues[i].clear();
			} else {
				mYValues[i] = new ArrayList<>();
			}
		}

		for (int index = 0; index < mStockDataList.size(); index++) {
			StockData stockData = mStockDataList.get(index);
			for (int level = StockTrend.LEVEL_DRAW; level < StockTrend.LEVELS.length; level++) {
				if (level != StockTrend.LEVEL_DRAW && level != mStock.getTargetLevel(period) && level != mStock.getTargetLevel(period) + 1) {
					continue;
				}
				if (stockData.vertexOf(StockTrend.getVertexTOP(level))) {
					mXValues[level].add((float) index);
					mYValues[level].add((float) stockData.getCandle().getTop());
				} else if (stockData.vertexOf(StockTrend.getVertexBottom(level))) {
					mXValues[level].add((float) index);
					mYValues[level].add((float) stockData.getCandle().getBottom());
				}
			}
		}

		mLineConfigList.clear();
		for (int level = StockTrend.LEVEL_DRAW; level < StockTrend.LEVELS.length; level++) {
			if (level != StockTrend.LEVEL_DRAW && level != mStock.getTargetLevel(period) && level != mStock.getTargetLevel(period) + 1) {
				continue;
			}
			float strokeWidth = THUMBNAIL_STROKE_WIDTH;
			if (level > StockTrend.LEVEL_DRAW) {
				strokeWidth = THUMBNAIL_STROKE_WIDTH * 6;
			}
			mLineConfigList.add(new CurveThumbnail.LineConfig(mXValues[level], mYValues[level], StockTrend.COLORS[level], strokeWidth));
		}

		mStock.setPeriodThumbnail(period, Utility.thumbnailToBytes(new CurveThumbnail(THUMBNAIL_SIZE, Color.TRANSPARENT, mLineConfigList, null)));
	}

	public void setupTrendThumbnail(int term) {
		mLineConfigList.clear();

		if (mPeriods == 0) {
			return;
		}

		int i = 0;
		float totalWidth = THUMBNAIL_WIDTH;
		float segmentWidth = totalWidth / mPeriods;
		float spacing = segmentWidth * 0.1f;
		float lineWidth = segmentWidth - spacing;

		for (String period : Period.PERIODS) {
			if (Setting.getPeriod(period)) {
				float startX = i * segmentWidth + spacing / 2f;
				float endX = startX + lineWidth;
				float centerY = THUMBNAIL_HEIGHT / 2f;
				float centerX = (startX + endX) / 2f;
				int targetLevel = mStock.getTargetLevel(period, term);
				StockTrend targetTrend = mStock.getStockTrend(period, targetLevel);
				drawSingleBar(startX, endX, centerX, centerY, getAxisColor(targetLevel), targetTrend,
						getTargetBarColor(targetTrend.getNextNet()), THUMBNAIL_TARGET_BAR_WIDTH);
				i++;
			}
		}

		mStock.setTrendThumbnail(Utility.thumbnailToBytes(
				new CurveThumbnail(THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT,
						Color.TRANSPARENT, mLineConfigList, null)), term);
	}

	private void drawSingleBar(float startX, float endX, float centerX, float centerY, int axisColor,
	                           StockTrend trend, int barColor, float barWidth) {
		if (trend == null) {
			return;
		}
		List<Float> xValuesBar = Arrays.asList(centerX, centerX);
		List<Float> yValuesBar = Arrays.asList(centerY, centerY + (float) trend.getNextNet());

		List<Float> xValuesAxis = Arrays.asList(startX, endX);
		List<Float> yValuesAxis = Arrays.asList(centerY, centerY);

		addToLineConfigList(xValuesBar, yValuesBar,
				xValuesAxis, yValuesAxis, barColor, barWidth, axisColor);
	}

	private void addToLineConfigList(List<Float> xValuesBar, List<Float> yValuesBar,
	                                 List<Float> xValuesAxis, List<Float> yValuesAxis,
	                                 int barColor, float barWidth, int axisColor) {
		mLineConfigList.add(new CurveThumbnail.LineConfig(
				xValuesBar, yValuesBar, barColor, barWidth));

		mLineConfigList.add(new CurveThumbnail.LineConfig(
				xValuesAxis, yValuesAxis, axisColor, THUMBNAIL_AXIS_WIDTH));
	}

	private int getAxisColor(int level) {
		return StockTrend.getColor(level);
	}

	private int getTargetBarColor(double value) {
		if (value > 0) {
			return THUMBNAIL_TREND_COLOR_UP;
		} else {
			return THUMBNAIL_TREND_COLOR_DOWN;
		}
	}

	public void setupRadarThumbnail(int term) {
		mLineConfigList.clear();
		mScatterConfigList.clear();
		mCircleConfigList.clear();
		mSectorConfigList.clear();

		// 只有 TargetTerm 的雷达缩略图使用彩色：十字线与大小圆为红色，扫描扇形按角度分色；
		// 其余波段整体使用灰黑色。
		int targetTerm = mStock.getTargetTerm();
		boolean activeTerm = term == targetTerm && term != StockTrend.TERM_NONE;
		int color = activeTerm ? Color.RED : Color.DKGRAY;
		float strokeWidth = activeTerm ? THUMBNAIL_STROKE_WIDTH * 2 : THUMBNAIL_STROKE_WIDTH;

		setupBaseLines(color, strokeWidth, activeTerm);

		Radar radar;
		int signalCount = 0;
		double xSum = 0;
		double ySum = 0;
		for (String period : Period.PERIODS_R) {
			if (Setting.getPeriod(period)) {
				// 短/中/长各档按本档目标点求质心，保证三档射线角度各自独立
				int targetLevel = mStock.getTargetLevel(period, term);
				for (int level = StockTrend.LEVEL_DRAW; level < StockTrend.LEVELS.length; level++) {
					radar = mStock.getRadar(period, level);
					if (radar != null) {
						setupRadarPoint(radar, period, level, term, activeTerm);
						// 按本档 targetLevel 对应的相位点缩略图坐标累加，用于求质心
						if (level == targetLevel) {
							float[] xy = computeRadarPointXY(radar);
							xSum += xy[0];
							ySum += xy[1];
							signalCount++;
						}
					}
				}
			}
		}

		float centerX = (float) THUMBNAIL_SIZE / 2f;
		float centerY = (float) THUMBNAIL_SIZE / 2f;
		double centroidX = 0;
		double centroidY = 0;
		boolean hasCentroid = signalCount > 0;
		if (hasCentroid) {
			centroidX = xSum / signalCount;
			centroidY = ySum / signalCount;
		}

		// Target 股票：从雷达中心过质心画一条射线，颜色、粗细均与坐标轴一致；
		// 并填充从底部(270°)逆时针到射线之间的扇形，表示已扫过的区域，终点必须止于射线。
		// 只有 TargetTerm 的扫描区域按角度使用红绿配色，其余波段用灰黑色。
		if (mStock.hasFlag(Stock.FLAG_TARGET) && hasCentroid) {
			addCentroidRay(centerX, centerY, (float) centroidX, (float) centroidY, color, strokeWidth);
			addSweepFill(centerX, centerY, (float) centroidX, (float) centroidY, color, activeTerm);
		}

		// 非 Target 股票 signal 恒为 0；Target 股票只按 TargetTerm 计算：反算质心相对缩略图中心的角度
		// （度，[0,360)，0° 沿 +x），其他档调用不再覆盖。
		if (!mStock.hasFlag(Stock.FLAG_TARGET)) {
			mStock.setSignal(0);
		} else if (targetTerm != StockTrend.TERM_NONE && term == targetTerm) {
			double signal = 0;
			if (hasCentroid) {
				double angleRad = Math.atan2(centroidY - centerY, centroidX - centerX);
				double angleDeg = Math.toDegrees(angleRad);
				if (angleDeg < 0) {
					angleDeg += 360;
				}
				signal = Utility.Round2(angleDeg);
			}
			mStock.setSignal(signal);
		}

		// StockRadar 历史记录不受档位限制，每次 thumbnail 调用都写入
		for (String period : Period.PERIODS) {
			if (Setting.getPeriod(period)) {
				mStockDataList = mStock.getStockDataList(period, StockTrend.LEVEL_NONE);
				if (mStockDataList == null || mStockDataList.isEmpty()) {
					continue;
				}
				StockData stockData = mStockDataList.get(mStockDataList.size() - 1);
				StockRadar stockRadar = new StockRadar();
				stockRadar.setSE(stockData.getSE());
				stockRadar.setCode(stockData.getCode());
				stockRadar.setName(stockData.getName());
				stockRadar.setPeriod(period);
				stockRadar.setDate(stockData.getDate());
				stockRadar.setTime(stockData.getTime());
				stockRadar.setSignal(mStock.getSignal());
				if (!mStockDatabaseManager.isStockRadarExist(stockRadar)) {
					mStockDatabaseManager.insertStockRadar(stockRadar);
				} else {
					mStockDatabaseManager.updateStockRadar(stockRadar, stockRadar.getContentValues());
				}
			}
		}

		CurveThumbnail.AxisConfig axisConfig = CurveThumbnail.AxisConfig.createRadarAxis(
				color, strokeWidth
		);

		CurveThumbnail thumbnail = new CurveThumbnail(
				THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT, Color.TRANSPARENT,
				mLineConfigList,      // 折线配置 - 包含径向线
				mScatterConfigList,   // 散点配置 - 雷达点
				mCircleConfigList,    // 圆圈配置 - 同心圆
				mSectorConfigList,    // 扇形配置 - 象限
				null,                 // 十字标记 - 不需要
				axisConfig            // 坐标轴配置 - 新的横纵轴
		);

		byte[] thumbnailBytes = Utility.thumbnailToBytes(thumbnail);
		mStock.setRadarThumbnail(thumbnailBytes, term);
	}

	public void setupRadarThumbnail(String period) {
		mLineConfigList.clear();
		mScatterConfigList.clear();
		mCircleConfigList.clear();
		mSectorConfigList.clear();

		int color = Color.BLACK;
		float strokeWidth = THUMBNAIL_STROKE_WIDTH;

		// 周期雷达图不属于短/中/长波段，沿用原有的象限配色
		setupBaseLines(color, strokeWidth, true);

		Radar radar;
		if (Setting.getPeriod(period)) {
			for (int level = StockTrend.LEVEL_DRAW; level < StockTrend.LEVELS.length; level++) {
				radar = mStock.getRadar(period, level);
				if (radar != null) {
					setupRadarPoint(radar, period, level);
				}
			}
		}

		CurveThumbnail.AxisConfig axisConfig = CurveThumbnail.AxisConfig.createRadarAxis(
				color, strokeWidth
		);

		CurveThumbnail thumbnail = new CurveThumbnail(
				THUMBNAIL_WIDTH, THUMBNAIL_HEIGHT, Color.TRANSPARENT,
				mLineConfigList,      // 折线配置 - 包含径向线
				mScatterConfigList,   // 散点配置 - 雷达点
				mCircleConfigList,    // 圆圈配置 - 同心圆
				mSectorConfigList,    // 扇形配置 - 象限
				null,                 // 十字标记 - 不需要
				axisConfig            // 坐标轴配置 - 新的横纵轴
		);
		mStock.setPeriodThumbnail(period, Utility.thumbnailToBytes(thumbnail));
	}

	private void setupBaseLines(int color, float strokeWidth, boolean activeTerm) {
		float centerX = (float) THUMBNAIL_SIZE / 2f;
		float centerY = (float) THUMBNAIL_SIZE / 2f;
		float radiusSmall = THUMBNAIL_SIZE / 4.5f;  // 小圆半径
		float radiusLarge = THUMBNAIL_SIZE / 2.5f;  // 大圆半径

		int colorQuadrant1 = Color.RED;
		int colorQuadrant2 = Color.GREEN;
		int colorQuadrant3 = Color.LTGRAY;
		int colorQuadrant4 = Color.MAGENTA;
		if (!activeTerm) {
			// 非 TargetTerm：象限扇形也统一为灰黑色
			colorQuadrant1 = Color.DKGRAY;
			colorQuadrant2 = Color.GRAY;
			colorQuadrant3 = Color.LTGRAY;
			colorQuadrant4 = Color.DKGRAY;
		}

		if (mStock.hasFlag(Stock.FLAG_TARGET)) {
			float sweepAngle1 = 0f;
			float sweepAngle2 = 0f;
			float sweepAngle3 = 0f;
			float sweepAngle4 = 0f;
			float ratio = mStock.getHoldRatio();
			float angle = ratio * 360f / 2f % 90;

			if (ratio > 2f) {
				colorQuadrant4 = activeTerm ? Color.CYAN : Color.DKGRAY;
				sweepAngle4 = 90f;
				sweepAngle1 = 90f;
				sweepAngle2 = 90f;
				sweepAngle3 = 90f;
			} else if (ratio == 2.0f) {
				sweepAngle4 = 90f;
				sweepAngle1 = 90f;
				sweepAngle2 = 90f;
				sweepAngle3 = 90f;
			} else if (ratio > 1.5f) {
				sweepAngle4 = angle;
				sweepAngle1 = 90f;
				sweepAngle2 = 90f;
				sweepAngle3 = 90f;
			} else if (ratio > 1f) {
				sweepAngle1 = angle;
				sweepAngle2 = 90f;
				sweepAngle3 = 90f;
			} else if (ratio > 0.5f) {
				sweepAngle2 = angle;
				sweepAngle3 = 90f;
			} else if (ratio > 0f) {
				sweepAngle3 = angle;
			}

			// 第一象限 - 从90度开始，顺时针扫描
			mSectorConfigList.add(new CurveThumbnail.SectorConfig(
					centerX, centerY, radiusSmall,
					90f, sweepAngle1,  // startAngle从90度开始
					colorQuadrant1, true));

			// 第二象限 - 从180度开始，顺时针扫描
			mSectorConfigList.add(new CurveThumbnail.SectorConfig(
					centerX, centerY, radiusSmall,
					180f, sweepAngle2,  // startAngle从180度开始
					colorQuadrant2, true));

			// 第三象限 - 从270度开始，顺时针扫描
			mSectorConfigList.add(new CurveThumbnail.SectorConfig(
					centerX, centerY, radiusSmall,
					270f, sweepAngle3,  // startAngle从270度开始
					colorQuadrant3, true));

			// 第四象限 - 从0度开始，顺时针扫描
			mSectorConfigList.add(new CurveThumbnail.SectorConfig(
					centerX, centerY, radiusSmall,
					0f, sweepAngle4,  // startAngle从0度开始
					colorQuadrant4, true));
		}

		mCircleConfigList.add(new CurveThumbnail.CircleConfig(
				centerX, centerY, color,
				radiusSmall, strokeWidth));
		mCircleConfigList.add(new CurveThumbnail.CircleConfig(
				centerX, centerY, color,
				radiusLarge, strokeWidth));
	}

	/**
	 * 计算雷达点在缩略图上的坐标 (x, y)：以缩略图中心为原点，半径由振幅决定，方向由相位决定。
	 */
	private float[] computeRadarPointXY(Radar radar) {
		float centerX = (float) THUMBNAIL_SIZE / 2f;
		float centerY = (float) THUMBNAIL_SIZE / 2f;
		float radius = (float) (THUMBNAIL_SIZE / 2.5f * Math.abs(radar.amplitude));
		double angle = radar.phase;
		float x = centerX + (float) (radius * Math.cos(angle));
		float y = centerY + (float) (radius * Math.sin(angle));
		return new float[]{x, y};
	}

	private void setupRadarPoint(Radar radar, String period, int level) {
		if (radar == null) {
			return;
		}

		float[] xy = computeRadarPointXY(radar);
		float x = xy[0];
		float y = xy[1];
		float radius;
		float lineRadius;
		float strokeWidth;

        int color = StockTrend.COLORS[level];
		radius = THUMBNAIL_SCATTER_SIZE_TARGET;
		int shape = CurveThumbnail.ScatterConfig.SHAPE_CIRCLE;

		mScatterConfigList.add(new CurveThumbnail.ScatterConfig(
				x, y, color, radius, shape
		));

		if (level == mStock.getTargetLevel(period)) {
			lineRadius = THUMBNAIL_SIZE / 5f;
			strokeWidth = 4f * THUMBNAIL_STROKE_WIDTH;
			addTargetRadialLine(period, x, y, lineRadius, color, strokeWidth);
		}
	}

	// 各分钟周期在缩略图上使用不同方向的目标标记，避免新增周期与已有标记重合。
	private void addTargetRadialLine(String period, float x, float y, float lineRadius,
	                                 int color, float strokeWidth) {
		int angleDegrees = -1;
		if (TextUtils.equals(period, Period.MIN60)) {
			addRadialLine(x, y, 0, lineRadius, color, strokeWidth);
			return;
		} else if (TextUtils.equals(period, Period.MIN30)) {
			addRadialLine(x, y, 0, -lineRadius, color, strokeWidth);
			return;
		} else if (TextUtils.equals(period, Period.MIN15)) {
			addRadialLine(x, y, lineRadius, 0, color, strokeWidth);
			return;
		} else if (TextUtils.equals(period, Period.MIN120)) {
			angleDegrees = 60;
		} else if (TextUtils.equals(period, Period.MIN90)) {
			angleDegrees = 120;
		} else if (TextUtils.equals(period, Period.MIN5)) {
			angleDegrees = (int) ((float) Constant.MIN5 / (float) Constant.MIN60 * 360f);
		}

		if (angleDegrees >= 0) {
			double angle = Math.toRadians(angleDegrees);
			float deltaX = (float) (lineRadius * Math.sin(angle));
			float deltaY = (float) (lineRadius * Math.cos(angle));
			addRadialLine(x, y, deltaX, deltaY, color, strokeWidth);
		}
	}

	private void setupRadarPoint(Radar radar, String period, int level, int term, boolean activeTerm) {
		if (radar == null) {
			return;
		}

		float[] xy = computeRadarPointXY(radar);
		float x = xy[0];
		float y = xy[1];
		float radius;
		float lineRadius;
		float strokeWidth;

		int color = THUMBNAIL_RADA_COLOR_TARGET;
		if (TextUtils.equals(period, Period.DAY)) {
			color = THUMBNAIL_RADA_COLOR_DAY;
		} else if (TextUtils.equals(period, Period.WEEK)) {
			color = THUMBNAIL_RADA_COLOR_WEEK;
		} else if (TextUtils.equals(period, Period.MONTH)) {
			color = THUMBNAIL_RADA_COLOR_MONTH;
		}
		if (!activeTerm) {
			color = Color.DKGRAY;
		}

		radius = THUMBNAIL_SCATTER_SIZE_TARGET;

		int shape = CurveThumbnail.ScatterConfig.SHAPE_CIRCLE;
		if (TextUtils.equals(period, Period.MONTH)) {
			shape = CurveThumbnail.ScatterConfig.SHAPE_TRIANGLE;
		} else if (TextUtils.equals(period, Period.WEEK)) {
			shape = CurveThumbnail.ScatterConfig.SHAPE_SQUARE;
		}

		if (level == mStock.getTargetLevel(period, term)) {
			mScatterConfigList.add(new CurveThumbnail.ScatterConfig(
					x, y, color, radius, shape
			));
			lineRadius = THUMBNAIL_SIZE / 5f;
			strokeWidth = 4f * THUMBNAIL_STROKE_WIDTH;
			addTargetRadialLine(period, x, y, lineRadius, color, strokeWidth);
		}
	}

	private void addRadialLine(float startX, float startY, float deltaX, float deltaY, int color, float strokeWidth) {
		mLineConfigList.add(createLineConfig(
				Arrays.asList(startX, startX + deltaX),
				Arrays.asList(startY, startY + deltaY),
				color, strokeWidth
		));
	}

	/**
	 * 从雷达中心出发、过质心点画一条射线，终点落在最外圈圆环上。
	 */
	private void addCentroidRay(float centerX, float centerY, float throughX, float throughY,
	                            int color, float strokeWidth) {
		float dx = throughX - centerX;
		float dy = throughY - centerY;
		if (dx == 0f && dy == 0f) {
			return;
		}
		float radiusLarge = (float) (THUMBNAIL_SIZE / 2.5f);
		double len = Math.sqrt(dx * dx + dy * dy);
		float endX = centerX + (float) (dx / len * radiusLarge);
		float endY = centerY + (float) (dy / len * radiusLarge);
		mLineConfigList.add(createLineConfig(
				Arrays.asList(centerX, endX),
				Arrays.asList(centerY, endY),
				color, strokeWidth
		));
	}

	/**
	 * 从底部(数学 270°，即三四象限之间)逆时针到质心射线之间的扫描扇形填充（大圆半径），
	 * 表示信号已扫过的区域。按象限分色：一/四象限红色透明、二/三象限绿色透明；
	 * 射线进入买区([255°,270°])的那一段加深绿，进入卖区([75°,90°])的那一段加深红。
	 * 当前角度落在第二/第三象限（[90°,270°)，买入方向）时，卖区不画深红而用绿透明补齐，扫过的所有段统一绿透明；
	 * 角度落在第四象限（[270°,360°)）时，从 270° 重新扫出红色透明扇形；
	 * 角度落在第一象限（[0°,90°)）时，保持一/四象限红透明并画出卖区深红。
	 * 注意：这是大圆扫描扇形，与 setupBaseLines 中按持仓比例绘制的小圆扇形无关。
	 * activeTerm 为 false（该波段的缩略图不是当前 Target 波段）时整段使用灰色透明填充。
	 */
	private void addSweepFill(float centerX, float centerY, float throughX, float throughY, int color,
	                          boolean activeTerm) {
		float dx = throughX - centerX;
		float dy = throughY - centerY;
		if (dx == 0f && dy == 0f) {
			return;
		}
		// 质心射线的数学角度（0°右，90°上，180°左，270°下，逆时针为正），
		// 必须与 signal 的计算口径一致（atan2(dy, dx)），否则经 SectorConfig 内部取负后会二次翻转，
		// 导致扇形终点成为射线的镜像而超出射线。
		double rayMath = Math.toDegrees(Math.atan2(dy, dx));
		if (rayMath < 0) {
			rayMath += 360;
		}
		// 从底部 270° 逆时针（数学角递增）到射线的扫过角度
		double sweep = (rayMath - 270 + 360) % 360;
		if (sweep <= 0) {
			return;
		}
		float radiusLarge = (float) (THUMBNAIL_SIZE / 2.5f);
		// 扫描区间展开为数学角 [270°, 270°+sweep]（可超过 360°），按象限/买卖区切段分别着色。
		double endMath = 270d + sweep;

		int redTransparent = (color & 0x00FFFFFF) | (90 << 24);        // 现有红透明（坐标轴色 + alpha90）
		int greenTransparent = (Color.GREEN & 0x00FFFFFF) | (90 << 24); // 绿透明，同透明度
		int deepRed = Config.COLOR_DARK_RED;       // 卖区深红
		int deepGreen = Config.COLOR_DARK_GREEN;   // 买区深绿

		// 非当前 Target 波段：不区分象限/买卖区，整段灰色透明，避免已切换走的波段仍显示红绿扫描区。
		if (!activeTerm) {
			int grayTransparent = (Color.DKGRAY & 0x00FFFFFF) | (90 << 24);
			addSweepSegment(centerX, centerY, radiusLarge, 270d, Math.min(endMath, 360d), grayTransparent);
			addSweepSegment(centerX, centerY, radiusLarge, 360d, Math.min(endMath, 450d), grayTransparent);
			addSweepSegment(centerX, centerY, radiusLarge, 450d, Math.min(endMath, 540d), grayTransparent);
			addSweepSegment(centerX, centerY, radiusLarge, 540d, Math.min(endMath, 630d), grayTransparent);
			return;
		}

		// 当前角度在第二/第三象限（买入方向）时，整体扫过区域用绿透明，卖区段也用绿透明补齐（不留空白）；
		// 角度在第四象限时保持默认象限配色，即从 270° 重新扫出红色透明扇形。
		boolean buySide = rayMath >= 90d && rayMath < 270d;
		int quadrant14Color = buySide ? greenTransparent : redTransparent;

		// 第四象限 270°~360°
		addSweepSegment(centerX, centerY, radiusLarge, 270d, Math.min(endMath, 360d), quadrant14Color);
		// 第一象限 0°~90°：默认 quadrant14Color，其中卖区 75°~90° 单独着色：
		// 买入方向用绿透明补齐（与整体一致、不留空白），否则加深红。
		addSweepSegment(centerX, centerY, radiusLarge, 360d, Math.min(endMath, 435d), quadrant14Color);
		addSweepSegment(centerX, centerY, radiusLarge, 435d, Math.min(endMath, 450d),
				buySide ? greenTransparent : deepRed);
		// 第二象限 90°~180°：绿透明
		addSweepSegment(centerX, centerY, radiusLarge, 450d, Math.min(endMath, 540d), greenTransparent);
		// 第三象限 180°~270°：绿透明，其中买区 255°~270° 单独加深绿
		addSweepSegment(centerX, centerY, radiusLarge, 540d, Math.min(endMath, 615d), greenTransparent);
		addSweepSegment(centerX, centerY, radiusLarge, 615d, Math.min(endMath, 630d), deepGreen);
	}

	/**
	 * 画扫描扇形的一段：数学角 [startMath, endMath]（逆时针递增，单位为度，可超过 360°）。
	 */
	private void addSweepSegment(float centerX, float centerY, float radius,
	                             double startMath, double endMath, int fillColor) {
		if (endMath <= startMath) {
			return;
		}
		// 数学角递增=逆时针；SectorConfig 的 sweepAngleMath 正数表示顺时针，故取负值。
		float startAngleMath = (float) (startMath % 360d);
		float sweepAngleMath = (float) -(endMath - startMath);
		mSectorConfigList.add(new CurveThumbnail.SectorConfig(
				centerX, centerY, radius, startAngleMath, sweepAngleMath, fillColor, true));
	}

	private CurveThumbnail.LineConfig createLineConfig(List<Float> xValues, List<Float> yValues,
	                                                   int color, float strokeWidth) {
		return new CurveThumbnail.LineConfig(xValues, yValues, color, strokeWidth);
	}

	private static class Holder {
		private static final TrendAnalyzer INSTANCE = new TrendAnalyzer();
	}
}