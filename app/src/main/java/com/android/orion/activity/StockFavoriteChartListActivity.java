package com.android.orion.activity;

import android.app.LoaderManager;
import android.content.Context;
import android.content.CursorLoader;
import android.content.Intent;
import android.content.Loader;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Matrix;
import android.os.Bundle;
import android.util.ArrayMap;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;

import com.android.orion.R;
import com.android.orion.analyzer.EchoCalculator;
import com.android.orion.chart.ChartSyncHelper;
import com.android.orion.chart.StockDataChart;
import com.android.orion.data.Period;
import com.android.orion.database.DatabaseContract;
import com.android.orion.database.Stock;
import com.android.orion.database.StockData;
import com.android.orion.database.StockTrend;
import com.android.orion.constant.Constant;
import com.android.orion.setting.Setting;
import com.github.mikephil.charting.charts.CombinedChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.XAxis.XAxisPosition;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.components.YAxis.YAxisLabelPosition;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.CandleEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.formatter.DefaultYAxisValueFormatter;
import com.github.mikephil.charting.listener.ChartTouchListener;
import com.github.mikephil.charting.listener.OnChartGestureListener;
import com.github.mikephil.charting.utils.Utils;
import com.markupartist.android.widget.PullToRefreshListView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class StockFavoriteChartListActivity extends ListActivity implements
		LoaderManager.LoaderCallbacks<Cursor>, OnChartGestureListener {

	public static final int ITEM_VIEW_TYPE_MAIN = 0;
	public static final int ITEM_VIEW_TYPE_SUB = 1;
	public static final int ITEM_VIEW_TYPE_COUNT = ITEM_VIEW_TYPE_SUB + 1;
	public static final int LOADER_ID_STOCK_LIST = Period.PERIODS.length + 1;
	public static final int REQUEST_CODE_SETTING = 0;
	private final List<Runnable> mSwitchActions = Arrays.asList(
			this::toggleFirstSwitch
	);
	boolean mShowStockDeal = false;
	// 当前查看波段（来自 Stock 的 ViewTerm；TERM_NONE 时由图表回退到 TargetTerm）
	int mViewTerm = StockTrend.TERM_NONE;
	int mStockListIndex = 0;
	Menu mMenu = null;
	String mSortOrder = null;
	StockData mStockData = new StockData();
	StockTrend mStockTrend = new StockTrend();
	PullToRefreshListView mListView = null;
	StockDataChartArrayAdapter mStockDataChartArrayAdapter = null;
	ArrayList<String> mStockIDList = new ArrayList<>();
	ArrayList<StockDataChartItem> mStockDataChartItemList = null;
	ArrayList<StockDataChartItemMain> mStockDataChartItemMainList = null;
	ArrayList<StockDataChartItemSub> mStockDataChartItemSubList = null;
	ArrayList<StockDataChart> mStockDataChartList = null;
	ArrayMap<Integer, CombinedChart> mCombinedChartMap = new ArrayMap<>();
	// 保存各图表缩放/平移状态，key 为「周期索引*2 + 主/副」，与列表位置解耦
	ArrayMap<Integer, Matrix> mChartViewPortMap = new ArrayMap<>();
	// 记录已完成视口恢复的图表：同一次后台刷新会连续多次回调 loader，
	// 新建但尚未恢复的图表矩阵仍是初始全图，不能用来覆盖已保存的视口
	ArrayMap<Integer, CombinedChart> mRestoredChartMap = new ArrayMap<>();
	boolean mRestoreListScrollPending = false;
	ChartSyncHelper mChartSyncHelper = new ChartSyncHelper();
	private int mCurrentSwitchActionIndex = 0;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		// For chart init only
		Utils.init(this);
		// For chart init only

		setContentView(R.layout.activity_stock_data_chart_list);

		onNewIntent();
		initListView();
		updateTitle();
		updateMenuAction();
	}

	@Override
	protected void onStart() {
		super.onStart();
		initLoader();
	}

	@Override
	protected void onStop() {
		super.onStop();
		destroyLoader();
	}

	void onNewIntent() {
		Intent intent = getIntent();
		if (intent == null) {
			return;
		}

		long stockId = intent.getLongExtra(Constant.EXTRA_STOCK_ID, DatabaseContract.INVALID_ID);
		mStock.setId(stockId);
		mStockDatabaseManager.getStockById(mStock);
		mStockIDList = intent.getStringArrayListExtra(Constant.EXTRA_STOCK_ID_LIST);
		if (mStockIDList != null && !mStockIDList.isEmpty()) {
			onMessageLoadStockList();
		}
		long stockTrendId = intent.getLongExtra(Constant.EXTRA_STOCK_TREND_ID, DatabaseContract.INVALID_ID);
		mStockTrend.setId(stockTrendId);
		mStockDatabaseManager.getStockTrendById(mStockTrend);

		mSortOrder = intent.getStringExtra(Constant.EXTRA_STOCK_LIST_SORT_ORDER);
		mShowStockDeal = intent.getBooleanExtra(Constant.EXTRA_SHOW_STOCK_DEAL, false);

		// 通知只针对 TargetTerm：进入图表列表时直接切换到 TargetTerm 查看，
		// 并同步写入 ViewTerm，使后续进入也停留在同一波段。
		boolean openTargetTerm = intent.getBooleanExtra(Constant.EXTRA_OPEN_TARGET_TERM, false);
		if (openTargetTerm && mStock.getTargetTerm() != StockTrend.TERM_NONE) {
			int targetTerm = mStock.getTargetTerm();
			if (mStock.getViewTerm() != targetTerm) {
				mStock.setViewTerm(targetTerm);
				mStockDatabaseManager.updateStockViewTerm(mStock);
			}
			mViewTerm = targetTerm;
		} else {
			mViewTerm = mStock.getViewTerm();
		}
	}

	@Override
	protected void onNewIntent(Intent intent) {
		super.onNewIntent(intent);

		clearChartViewPort();
		onNewIntent();
		initListView();
		restartLoader();
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		mMenu = menu;
		getMenuInflater().inflate(R.menu.stock_data_chart, menu);
		return super.onCreateOptionsMenu(menu);
	}

	@Override
	public void handleOnOptionsItemSelected(@NonNull MenuItem item) {
		switch (item.getItemId()) {
			case R.id.action_prev: {
				navigateStock(-1);
				break;
			}
			case R.id.action_next: {
				navigateStock(1);
				break;
			}
			case R.id.action_refresh: {
				mStockDatabaseManager.deleteTDXData(mStock);
				mStockDatabaseManager.deleteStockData(mStock);
				mStockDatabaseManager.deleteStockTrend(mStock);
				mBackgroundHandler.downloadStockData(mStock);
				break;
			}
			case R.id.action_setting: {
				startActivityForResult(new Intent(this,
						SettingActivity.class), REQUEST_CODE_SETTING);
				break;
			}
			case R.id.action_edit: {
				mIntent = new Intent(this, StockActivity.class);
				mIntent.setAction(Constant.ACTION_STOCK_EDIT);
				mIntent.putExtra(Constant.EXTRA_STOCK_ID, mStock.getId());
				startActivity(mIntent);
				break;
			}
			case R.id.action_deal: {
				Bundle bundle = new Bundle();
				bundle.putString(Constant.EXTRA_STOCK_SE, mStock.getSE());
				bundle.putString(Constant.EXTRA_STOCK_CODE, mStock.getCode());
				Intent intent = new Intent(this, StockDealListActivity.class);
				intent.putExtras(bundle);
				startActivity(intent);
				break;
			}
			case R.id.action_trend: {
				Bundle bundle = new Bundle();
				bundle.putString(Constant.EXTRA_STOCK_SE, mStock.getSE());
				bundle.putString(Constant.EXTRA_STOCK_CODE, mStock.getCode());
				Intent intent = new Intent(this, StockTrendListActivity.class);
				intent.putExtras(bundle);
				startActivity(intent);
				break;
			}
			case R.id.action_import: {
				performLoadFromFile(Constant.FILE_TYPE_TDX_DATA, false);
				break;
			}
			case R.id.action_export: {
				performSaveToFile(Constant.FILE_TYPE_TDX_DATA);
				break;
			}
			default:
				super.handleOnOptionsItemSelected(item);
		}
	}

	void onMessageLoadStockList() {
		mStockList.clear();
		if (mStockIDList != null) {
			for (int i = 0; i < mStockIDList.size(); i++) {
				Stock stock = new Stock();
				stock.setId(Long.parseLong(mStockIDList.get(i)));
				mStockDatabaseManager.getStockById(stock);
				if (mStock.getId() == stock.getId()) {
					mStock.set(stock);
					mStockListIndex = mStockList.size();
				}
				mStockList.add(stock);
			}
		}
	}

	@Override
	protected void onActivityResult(int requestCode, int resultCode,
	                                Intent intent) {
		super.onActivityResult(requestCode, resultCode, intent);

		if (resultCode == RESULT_OK) {
			if (requestCode == REQUEST_CODE_SETTING) {
				restartLoader();
			}
		}
	}

	@Override
	protected void onResume() {
		super.onResume();

		// 重新进入页面时丢弃已保存的视口，按全图显示
		clearChartViewPort();
		onNewIntent();
		initListView();
		updateStockDataChartItemList();
		restartLoader();
	}

	@Override
	protected void onDestroy() {
		super.onDestroy();
		mChartSyncHelper.unregisterOnChartGestureListener(this);
	}

	@Override
	public Loader<Cursor> onCreateLoader(int id, Bundle arg1) {
		CursorLoader loader;

		if (id == LOADER_ID_STOCK_LIST) {
			loader = getStockCursorLoader();
		} else {
			loader = getStockDataCursorLoader(Period.PERIODS[id]);
		}

		return loader;
	}

	@Override
	public void onLoadFinished(Loader<Cursor> loader, Cursor cursor) {
		if (loader == null) {
			return;
		}

		int id = loader.getId();
		if (id == LOADER_ID_STOCK_LIST) {
			swapStockCursor(cursor);
		} else {
			swapStockDataCursor(mStockDataChartList.get(id), cursor);
		}
	}

	@Override
	public void onLoaderReset(Loader<Cursor> loader) {
		if (loader == null) {
			return;
		}

		int id = loader.getId();
		if (id == LOADER_ID_STOCK_LIST) {
			swapStockCursor(null);
		} else {
			swapStockDataCursor(mStockDataChartList.get(id), null);
		}
	}

	void initListView() {
		mListView = findViewById(R.id.listView);

		if (mStockDataChartList == null) {
			mStockDataChartList = new ArrayList<>();
		}

		if (mStockDataChartItemList == null) {
			mStockDataChartItemList = new ArrayList<>();
		}

		if (mStockDataChartItemMainList == null) {
			mStockDataChartItemMainList = new ArrayList<>();
		}

		if (mStockDataChartItemSubList == null) {
			mStockDataChartItemSubList = new ArrayList<>();
		}

		// 图表对象按 PERIODS 顺序只构建一次；重复构建会让 loader id 与列表项错位。
		if (mStockDataChartList.isEmpty()) {
			for (int i = 0; i < Period.PERIODS.length; i++) {
				mStockDataChartList.add(new StockDataChart(mStock, Period.PERIODS[i], mViewTerm));
				mStockDataChartItemMainList.add(new StockDataChartItemMain(
						mStockDataChartList.get(i), i));
				mStockDataChartItemSubList.add(new StockDataChartItemSub(
						mStockDataChartList.get(i), i));
				mStockDataChartItemList.add(mStockDataChartItemMainList.get(i));
				mStockDataChartItemList.add(mStockDataChartItemSubList.get(i));
			}
		}

		if (mStockDataChartArrayAdapter == null && !mStockDataChartItemList.isEmpty()) {
			mStockDataChartArrayAdapter = new StockDataChartArrayAdapter(this,
					mStockDataChartItemList);
			mListView.setAdapter(mStockDataChartArrayAdapter);
		} else if (mStockDataChartArrayAdapter != null) {
			mStockDataChartArrayAdapter.notifyDataSetChanged();
		}

		mListView.setOnRefreshListener(() -> {
			mListView.onRefreshComplete();
			mBackgroundHandler.downloadStockData(mStock);
		});
		mChartSyncHelper.registerOnChartGestureListener(this);
	}

	void initLoader() {
		if (mStockIDList == null) {
			mLoaderManager.initLoader(LOADER_ID_STOCK_LIST, null, this);
		}

		for (int i = 0; i < Period.PERIODS.length; i++) {
			if (Setting.getPeriod(Period.PERIODS[i])) {
				mLoaderManager.initLoader(i, null, this);
			}
		}
	}

	void destroyLoader() {
		if (mStockIDList == null) {
			mLoaderManager.destroyLoader(LOADER_ID_STOCK_LIST);
		}

		for (int i = 0; i < Period.PERIODS.length; i++) {
			if (Setting.getPeriod(Period.PERIODS[i])) {
				mLoaderManager.destroyLoader(i);
			}
		}
	}

	void restartLoader() {
		if (mStockIDList == null) {
			mLoaderManager.restartLoader(LOADER_ID_STOCK_LIST, null, this);
		}

		for (int i = 0; i < Period.PERIODS.length; i++) {
			if (Setting.getPeriod(Period.PERIODS[i])) {
				mLoaderManager.restartLoader(i, null, this);
			}
		}
	}

	CursorLoader getStockCursorLoader() {
		String selection = DatabaseContract.SELECTION_FLAG(Stock.FLAG_FAVORITE);
		return new CursorLoader(this, DatabaseContract.Stock.CONTENT_URI,
				DatabaseContract.Stock.PROJECTION_ALL, selection, null,
				mSortOrder);
	}

	CursorLoader getStockDataCursorLoader(String period) {
		String selection = DatabaseContract.SELECTION_STOCK_PERIOD(mStock.getSE(), mStock.getCode(), period);
		String sortOrder = DatabaseContract.ORDER_DATE_TIME_ASC;
		return new CursorLoader(this, DatabaseContract.StockData.CONTENT_URI,
				DatabaseContract.StockData.PROJECTION_ALL, selection, null,
				sortOrder);
	}

	void updateMenuAction() {
		if (mMenu == null) {
			return;
		}

		MenuItem actionPrev = mMenu.findItem(R.id.action_prev);
		MenuItem actionNext = mMenu.findItem(R.id.action_next);

		int size = mStockList.size();
		if (actionPrev != null) {
			actionPrev.setEnabled(size > 1);
		}

		if (actionNext != null) {
			actionNext.setEnabled(size > 1);
		}
	}

	void updateTitle() {
		if (mStock != null) {
			setTitle(mStock.getName());
		}
	}

	public void swapStockCursor(Cursor cursor) {
		if (mStockList == null) {
			return;
		}

		mStockList.clear();

		try {
			if ((cursor != null) && (cursor.getCount() > 0)) {
				while (cursor.moveToNext()) {
					Stock stock = new Stock();
					stock.set(cursor);

					if (mStock.getId() == stock.getId()) {
						mStock.set(cursor);
						mStockListIndex = mStockList.size();
					}
					mStockList.add(stock);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			mStockDatabaseManager.closeCursor(cursor);
		}

		updateTitle();
		updateMenuAction();
	}

	public void swapStockDataCursor(StockDataChart stockDataChart, Cursor cursor) {
		if (mStockData == null || stockDataChart == null) {
			return;
		}

		try {
			stockDataChart.clear();
			// echo 按「当前查看波段」对应的 level 现算，需保留带顶点标志的数据副本；
			// 数据库里的 echo 只按 TargetTerm 算过一次，不能用于其他波段。
			ArrayList<StockData> echoSourceList = new ArrayList<>();
			if ((cursor != null) && (cursor.getCount() > 0)) {
				String dateString;
				String timeString;

				while (cursor.moveToNext()) {
					int index = stockDataChart.mXValues.size();
					mStockData.set(cursor);

					StockData echoSource = new StockData(mStockData);
					echoSource.setIndex(index);
					echoSourceList.add(echoSource);

					dateString = mStockData.getDate();
					timeString = mStockData.getTime();

					if (Period.isMinutePeriod(mStockData.getPeriod())) {
						stockDataChart.mXValues.add(dateString + " "
								+ timeString);
					} else {
						stockDataChart.mXValues.add(dateString);
					}

					CandleEntry candleEntry = new CandleEntry(index,
							(float) mStockData.getCandle().getHigh(),
							(float) mStockData.getCandle().getLow(),
							(float) mStockData.getCandle().getOpen(),
							(float) mStockData.getCandle().getClose(),
							"");
					stockDataChart.mCandleEntryList.add(candleEntry);

					if (mStockData.vertexOf(StockTrend.VERTEX_TOP)) {
						stockDataChart.mDrawVertexList.add(StockTrend.VERTEX_TOP);
					} else if (mStockData.vertexOf(StockTrend.VERTEX_BOTTOM)) {
						stockDataChart.mDrawVertexList.add(StockTrend.VERTEX_BOTTOM);
					}

					for (int i = StockTrend.LEVEL_DRAW; i < StockTrend.LEVELS.length; i++) {
						updateTrendEntryList(stockDataChart, i, index);
					}

					Entry difEntry = new Entry((float) mStockData.getMacd().getDIF(), index);
					stockDataChart.mDIFEntryList.add(difEntry);

					Entry deaEntry = new Entry((float) mStockData.getMacd().getDEA(), index);
					stockDataChart.mDEAEntryList.add(deaEntry);

					BarEntry histogramBarEntry = new BarEntry((float) mStockData.getMacd().getHistogram(), index);
					stockDataChart.mHistogramEntryList.add(histogramBarEntry);

					// 先用数据库里的 echo 兜底；若按查看波段重算成功会在下面替换。
					Entry echoEntry = new Entry((float) mStockData.getMacd().getEcho(), index);
					stockDataChart.mEchoEntryList.add(echoEntry);
				}
			}

			// 副图 echo 与主图高亮趋势线必须处于同一波段：
			// 按 stockDataChart 由 ViewTerm 解析出的 level 现算，避免始终显示 TargetTerm 的 echo。
			if (!Setting.getDisplayCandle() && !echoSourceList.isEmpty()) {
				ArrayList<Double> echoList = EchoCalculator.calculate(
						stockDataChart.getPeriod(), echoSourceList, stockDataChart.getTargetLevel());
				if (echoList.size() == stockDataChart.mXValues.size()) {
					stockDataChart.mEchoEntryList.clear();
					for (int i = 0; i < echoList.size(); i++) {
						stockDataChart.mEchoEntryList.add(
								new Entry((float) echoList.get(i).doubleValue(), i));
					}
				}
			}

			updateTitle();
			updateMenuAction();

			if (mShowStockDeal) {
				mStockDatabaseManager.getStockDealList(mStock, mStock.getStockDealList());
			} else {
				mStock.getStockDealList().clear();
			}

			stockDataChart.updateDescription(mStock);
			stockDataChart.updateLimitLines(mStock, mStock.getStockDealList());
			stockDataChart.updateExtendEntry();
			stockDataChart.updateChangedEntry();
			stockDataChart.setMainChartData();
			stockDataChart.setSubChartData();

			saveChartViewPort();
			preserveListScrollPosition();
			mStockDataChartArrayAdapter.notifyDataSetChanged();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			mStockDatabaseManager.closeCursor(cursor);
		}
	}

	void updateTrendEntryList(StockDataChart stockDataChart, int level, int index) {
		if (mStockData.vertexOf(StockTrend.getVertexTOP(level))) {
			Entry entry = new Entry((float) mStockData.getCandle().getTop(), index);
			stockDataChart.mTrendEntryList[level].add(entry);
		} else if (mStockData.vertexOf(StockTrend.getVertexBottom(level))) {
			Entry entry = new Entry((float) mStockData.getCandle().getBottom(), index);
			stockDataChart.mTrendEntryList[level].add(entry);
		}
	}

	void clearChartViewPort() {
		mChartViewPortMap.clear();
		mRestoredChartMap.clear();
	}

	void saveChartViewPort() {
		// 不清空 mChartViewPortMap：restartLoader 会连续触发多次 onLoaderReset/onLoadFinished，
		// 期间 getView 已创建新图表但 pre-draw 尚未恢复视口（矩阵仍是初始全图），
		// 若直接清空并覆盖，就会把用户之前的缩放/平移状态冲掉。
		for (int i = 0; i < mCombinedChartMap.size(); i++) {
			int key = mCombinedChartMap.keyAt(i);
			CombinedChart chart = mCombinedChartMap.valueAt(i);
			if (chart != null && mRestoredChartMap.get(key) == chart) {
				mChartViewPortMap.put(key,
						new Matrix(chart.getViewPortHandler().getMatrixTouch()));
			}
		}
	}

	void restoreChartViewPort(int key, CombinedChart chart) {
		final Matrix viewPort = mChartViewPortMap.get(key);
		if (viewPort == null || chart == null) {
			if (chart != null) {
				// 无历史视口时按全图显示，后续手势缩放/平移后的矩阵可被保存
				mRestoredChartMap.put(key, chart);
			}
			return;
		}
		// 用 OnPreDrawListener 在图表测量完成后的第一帧绘制前同步恢复视口：
		// 1) getView 时图表还没测量、视口边界为 0，直接 refresh 会把平移量夹成 0；
		// 2) 若用 chart.post() 异步恢复，图表会先以默认全视图绘制一帧再跳回，
		//    造成后台刷新时"闪一下全图"。pre-draw 时恢复可避免这一帧闪烁。
		chart.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
			@Override
			public boolean onPreDraw() {
				chart.getViewTreeObserver().removeOnPreDrawListener(this);
				// 同一帧内可能被后续 notifyDataSetChanged 替换成更新的图表，
				// 旧图表不再代表当前视口，避免覆盖已恢复的图表记录
				if (mCombinedChartMap.get(key) != chart) {
					return true;
				}
				if (chart.getWidth() > 0 && chart.getHeight() > 0) {
					Matrix matrix = chart.getViewPortHandler().getMatrixTouch();
					matrix.set(viewPort);
					chart.getViewPortHandler().refresh(matrix, chart, false);
					chart.invalidate();
				}
				mRestoredChartMap.put(key, chart);
				return true;
			}
		});
	}

	void preserveListScrollPosition() {
		if (mListView == null || mRestoreListScrollPending
				|| mListView.getFirstVisiblePosition() <= 0) {
			return;
		}
		final int first = mListView.getFirstVisiblePosition();
		final View child = mListView.getChildAt(0);
		final int top = child != null ? child.getTop() : 0;
		mRestoreListScrollPending = true;
		// 后台刷新触发 notifyDataSetChanged 后，在下一帧布局完成时检查列表滚动位置；
		// 若被拉回更靠前的位置则恢复，不干预用户主动向下滚动
		mListView.getViewTreeObserver().addOnPreDrawListener(new ViewTreeObserver.OnPreDrawListener() {
			@Override
			public boolean onPreDraw() {
				mListView.getViewTreeObserver().removeOnPreDrawListener(this);
				mRestoreListScrollPending = false;
				if (mListView.getFirstVisiblePosition() < first) {
					mListView.setSelectionFromTop(first, top);
				}
				return true;
			}
		});
	}

	void updateStockDataChartItemList() {
		mStockDatabaseManager.getStockTrendMap(mStock, mStock.getStockTrendMap());
		mStockDataChartItemList.clear();
		// 周期列表可能变化，位置到图表的映射作废，避免同步到已不在列表里的图表
		mCombinedChartMap.clear();
		for (int i = 0; i < Period.PERIODS.length; i++) {
			if (Setting.getPeriod(Period.PERIODS[i])) {
				mStockDataChartItemMainList.get(i).mStockDataChart.setViewTerm(mViewTerm);
				mStockDataChartItemMainList.get(i).mStockDataChart.setupStockTrendMap(mStock, Period.PERIODS[i], mStock.getStockTrendMap());
				mStockDataChartItemList.add(mStockDataChartItemMainList.get(i));
				mStockDataChartItemList.add(mStockDataChartItemSubList.get(i));
			}
		}
	}

	void navigateStock(int step) {
		if (mStockList == null || mStockList.size() == 0) {
			return;
		}

		mStockListIndex += step;

		if (mStockListIndex > mStockList.size() - 1) {
			mStockListIndex = 0;
		}

		if (mStockListIndex < 0) {
			mStockListIndex = mStockList.size() - 1;
		}

		mStock = mStockList.get(mStockListIndex);
		// 切换股票后数据完全不同，丢弃旧股票的缩放/平移位置
		clearChartViewPort();
		// 重新解析查看波段：取当前股票的 ViewTerm（TERM_NONE 时由图表回退到 TargetTerm）
		mViewTerm = mStock.getViewTerm();

		updateStockDataChartItemList();
		restartLoader();
	}

	void toggleFirstSwitch() {
		Setting.setDisplayCandle(!Setting.getDisplayCandle());
	}

	@Override
	public void onChartGestureStart(MotionEvent me, ChartTouchListener.ChartGesture lastPerformedGesture) {

	}

	@Override
	public void onChartGestureEnd(MotionEvent me, ChartTouchListener.ChartGesture lastPerformedGesture) {

	}

	@Override
	public void onChartLongPressed(MotionEvent me) {

	}

	@Override
	public void onChartDoubleTapped(MotionEvent me) {
		mSwitchActions.get(mCurrentSwitchActionIndex).run();
		mCurrentSwitchActionIndex = (mCurrentSwitchActionIndex + 1) % mSwitchActions.size();
		restartLoader();
	}

	@Override
	public void onChartSingleTapped(MotionEvent me) {

	}

	@Override
	public void onChartFling(MotionEvent me1, MotionEvent me2, float velocityX, float velocityY) {

	}

	@Override
	public void onChartScale(MotionEvent me, float scaleX, float scaleY) {

	}

	@Override
	public void onChartTranslate(MotionEvent me, float dX, float dY) {

	}

	class StockDataChartItem {
		int mItemViewType;
		int mResource;
		int mPeriodIndex;
		StockDataChart mStockDataChart;

		public StockDataChartItem(int itemViewType, int resource,
		                          StockDataChart stockDataChart, int periodIndex) {
			mItemViewType = itemViewType;
			mResource = resource;
			mStockDataChart = stockDataChart;
			mPeriodIndex = periodIndex;
		}

		public int getItemViewType() {
			return mItemViewType;
		}

		public int getPeriodIndex() {
			return mPeriodIndex;
		}

		public View getView(int position, Context context) {
			XAxis xAxis;
			YAxis leftYAxis;
			YAxis rightYAxis;

			// 每次刷新都新建图表：保持与首次进入一致的全新视口状态，
			// 避免复用时残留的矩阵让新数据落到可视范围外导致空白。
			View view = LayoutInflater.from(context).inflate(mResource, null);
			ViewHolder viewHolder = new ViewHolder();
			viewHolder.chart = view.findViewById(R.id.chart);
			view.setTag(viewHolder);

			viewHolder.chart.setBackgroundColor(Color.LTGRAY);
			viewHolder.chart.setGridBackgroundColor(Color.LTGRAY);

			viewHolder.chart.setMaxVisibleValueCount(0);

			xAxis = viewHolder.chart.getXAxis();
			if (xAxis != null) {
				xAxis.setPosition(XAxisPosition.BOTTOM);
			}

			leftYAxis = viewHolder.chart.getAxisLeft();
			if (leftYAxis != null) {
				leftYAxis.setPosition(YAxisLabelPosition.INSIDE_CHART);
				leftYAxis.setStartAtZero(false);
				leftYAxis.setValueFormatter(new DefaultYAxisValueFormatter(2));
				leftYAxis.removeAllLimitLines();
				if (mItemViewType == ITEM_VIEW_TYPE_MAIN) {
					for (int i = 0; i < mStockDataChart.mLimitLineList.size(); i++) {
						leftYAxis.addLimitLine(mStockDataChart.mLimitLineList
								.get(i));
					}
				}
			}

			rightYAxis = viewHolder.chart.getAxisRight();
			if (rightYAxis != null) {
				if (mItemViewType == ITEM_VIEW_TYPE_MAIN) {
					rightYAxis.setEnabled(true);
					rightYAxis.setDrawLabels(false);
					rightYAxis.setStartAtZero(false);
				} else {
					rightYAxis.setEnabled(false);
				}
			}

			if (mItemViewType == ITEM_VIEW_TYPE_MAIN) {
				viewHolder.chart.setData(mStockDataChart.mCombinedDataMain);
				viewHolder.chart.setDescription(mStockDataChart.mDescription.toString());
			} else {
				viewHolder.chart.setData(mStockDataChart.mCombinedDataSub);
				viewHolder.chart.setDescription("");
			}
			int chartKey = mPeriodIndex * ITEM_VIEW_TYPE_COUNT + mItemViewType;
			restoreChartViewPort(chartKey, viewHolder.chart);
			mCombinedChartMap.put(chartKey, viewHolder.chart);
			mChartSyncHelper.syncCharts(mCombinedChartMap);
			return view;
		}

		class ViewHolder {
			CombinedChart chart;
		}
	}

	class StockDataChartItemMain extends StockDataChartItem {
		public StockDataChartItemMain(StockDataChart stockDataChart, int periodIndex) {
			super(ITEM_VIEW_TYPE_MAIN,
					R.layout.activity_stock_data_chart_list_item_main,
					stockDataChart, periodIndex);
		}
	}

	class StockDataChartItemSub extends StockDataChartItem {
		public StockDataChartItemSub(StockDataChart stockDataChart, int periodIndex) {
			super(ITEM_VIEW_TYPE_SUB,
					R.layout.activity_stock_data_chart_list_item_sub,
					stockDataChart, periodIndex);
		}
	}

	class StockDataChartArrayAdapter extends ArrayAdapter<StockDataChartItem> {

		public StockDataChartArrayAdapter(Context context,
		                                  List<StockDataChartItem> objects) {
			super(context, 0, objects);
		}

		@Override
		public View getView(int position, View convertView, ViewGroup parent) {
			return getItem(position).getView(position, getContext());
		}

		@Override
		public int getItemViewType(int position) {
			return getItem(position).getItemViewType();
		}

		@Override
		public int getViewTypeCount() {
			return ITEM_VIEW_TYPE_COUNT;
		}

		@Override
		public int getCount() {
			return mStockDataChartItemList != null ? mStockDataChartItemList.size() : 0;
		}

		@Override
		public StockDataChartItem getItem(int position) {
			if (mStockDataChartItemList == null || position < 0 || position >= mStockDataChartItemList.size()) {
				return null;
			}
			return mStockDataChartItemList.get(position);
		}
	}
}
