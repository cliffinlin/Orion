package com.android.orion.analyzer;

import com.android.orion.constant.Constant;
import com.android.orion.database.StockData;
import com.android.orion.database.StockTrend;
import com.android.orion.utility.Utility;

import java.util.ArrayList;

/**
 * Echo 计算器：按指定 level 的顶点序列构建脉冲信号，再用傅立叶变换重建 echo。
 *
 * <p>分析阶段（StockAnalyzer）与图表展示阶段共用这里的脉冲构建逻辑，保证两者一致。
 * 数据库里只保存了 TargetTerm 对应 level 的那一份 echo，图表按当前查看波段
 * （ViewTerm → level）展示副图时，需要按该 level 现算 echo，才能与主图高亮的
 * 趋势线处于同一波段。</p>
 */
public final class EchoCalculator {

	/** 脉冲序列与重建时使用的成分数；componentCount 为 -1 表示没有有效脉冲 */
	public static class PulseResult {
		public final ArrayList<Double> pulseList;
		public final int componentCount;

		PulseResult(ArrayList<Double> pulseList, int componentCount) {
			this.pulseList = pulseList;
			this.componentCount = componentCount;
		}
	}

	private EchoCalculator() {
	}

	/**
	 * 按指定 level 从顶点序列插值出脉冲信号，并返回重建所需的成分数。
	 */
	public static PulseResult buildPulseList(ArrayList<StockData> stockDataList, int level) {
		ArrayList<Double> pulseList = new ArrayList<>();
		if (stockDataList == null || stockDataList.isEmpty()) {
			return new PulseResult(pulseList, -1);
		}

		ArrayList<StockData> vertexDataList = new ArrayList<>();
		ArrayList<Double> vertexValueList = new ArrayList<>();
		setupVertexList(stockDataList, level, vertexDataList, vertexValueList);
		if (vertexDataList.size() < StockTrend.VERTEX_SIZE
				|| vertexDataList.size() != vertexValueList.size()) {
			return new PulseResult(pulseList, -1);
		}

		for (int i = 1; i < vertexValueList.size(); i++) {
			int startIndex = vertexDataList.get(i - 1).getIndex();
			double startValue = vertexValueList.get(i - 1);
			int endIndex = vertexDataList.get(i).getIndex();
			double endValue = vertexValueList.get(i);
			for (int j = startIndex; j < endIndex; j++) {
				pulseList.add(Utility.interpolate(startIndex, startValue, endIndex, endValue, j));
			}
			if (i == vertexValueList.size() - 1) {
				pulseList.add(vertexValueList.get(i));
			}
		}
		return new PulseResult(pulseList, vertexValueList.size());
	}

	/**
	 * 计算指定 level 的 echo。
	 * FourierAnalyzer 用静态字段保存分析结果，后台分析与图表刷新可能同时触发，
	 * 用分析器实例作为同一把锁，保护「设置成分数 -> 变换 -> 取 echo」整个过程。
	 */
	public static ArrayList<Double> calculate(String period, ArrayList<StockData> stockDataList, int level) {
		synchronized (StockAnalyzer.getInstance()) {
			PulseResult result = buildPulseList(stockDataList, level);
			if (result.pulseList.isEmpty()) {
				return new ArrayList<>();
			}
			FourierAnalyzer.setComponentCount(result.componentCount);
			FourierAnalyzer.analyze(period, result.pulseList);
			return FourierAnalyzer.getEchoList();
		}
	}

	private static void setupVertexList(ArrayList<StockData> stockDataList, int level,
	                                    ArrayList<StockData> vertexDataList,
	                                    ArrayList<Double> vertexValueList) {
		int size = stockDataList.size();
		StockData vertexData = null;
		StockData extendData;
		boolean inserted = false;

		for (int i = 0; i < size; i++) {
			StockData stockData = stockDataList.get(i);
			if (isVertex(stockData, level)) {
				vertexData = new StockData(stockData);
				vertexDataList.add(vertexData);
				vertexValueList.add(vertexValue(vertexData, level));

				if (!inserted) {
					inserted = true;
					extendData = new StockData(stockDataList.get(0));
					extendVertexData(level, vertexData, extendData);
					vertexDataList.add(0, extendData);
					vertexValueList.add(0, vertexValue(extendData, level));
				}
			}

			if (i == size - 1 && vertexData != null) {
				extendData = new StockData(stockData);
				extendVertexData(level, vertexData, extendData);
				vertexDataList.add(extendData);
				vertexValueList.add(vertexValue(extendData, level));
			}
		}
	}

	private static void extendVertexData(int level, StockData vertexData, StockData extendData) {
		if (vertexData.vertexOf(StockTrend.getVertexTOP(level))) {
			extendData.addVertex(StockTrend.getVertexBottom(level));
		} else if (vertexData.vertexOf(StockTrend.getVertexBottom(level))) {
			extendData.addVertex(StockTrend.getVertexTOP(level));
		}
	}

	private static double vertexValue(StockData vertexData, int level) {
		if (vertexData.vertexOf(StockTrend.getVertexTOP(level))) {
			return Constant.PULSE_HIGH;
		}
		if (vertexData.vertexOf(StockTrend.getVertexBottom(level))) {
			return Constant.PULSE_LOW;
		}
		return 0;
	}

	private static boolean isVertex(StockData stockData, int level) {
		return stockData.vertexOf(StockTrend.getVertexTOP(level))
				|| stockData.vertexOf(StockTrend.getVertexBottom(level));
	}
}
