package com.android.orion.analyzer;

import com.android.orion.constant.Constant;
import com.android.orion.database.StockData;
import com.android.orion.database.StockTrend;
import com.android.orion.utility.Utility;

import java.util.ArrayList;

public final class EchoCalculator {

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
