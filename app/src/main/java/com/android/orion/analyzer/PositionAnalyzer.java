package com.android.orion.analyzer;

import com.android.orion.database.Stock;
import com.android.orion.database.StockTrend;

public class PositionAnalyzer {

	private static final double ANGLE_TOLERANCE = 15d;
	private static final double BUY_ANGLE = 270d;
	private static final double SELL_ANGLE = 90d;

	private PositionAnalyzer() {
	}

	public static PositionAnalyzer getInstance() {
		return Holder.INSTANCE;
	}

	private static double normalizeAngle(double angle) {
		double normalized = angle % 360d;
		return normalized < 0 ? normalized + 360d : normalized;
	}

	private static boolean inAngleWindow(double angle, double center) {
		double normalized = normalizeAngle(angle);
		return normalized >= center - ANGLE_TOLERANCE && normalized <= center;
	}

	public static long targetHold(double signal, long hold, long locked, long quota) {
		if (quota <= locked) {
			return locked;
		}
		if (inAngleWindow(signal, BUY_ANGLE)) {
			return quota;
		}
		if (inAngleWindow(signal, SELL_ANGLE)) {
			return locked;
		}
		return hold;
	}

	public static long suggest(long targetHold, long hold, long locked, long quota, long trading) {
		long diff = targetHold - hold;
		long suggest;
		if (diff > 0) {
			suggest = trading > 0 ? Math.min(trading, diff) : diff;
			if (hold + suggest > quota) {
				suggest = quota - hold;
			}
		} else if (diff < 0) {
			suggest = trading > 0 ? -Math.min(trading, -diff) : diff;
			if (hold + suggest < locked) {
				suggest = locked - hold;
			}
		} else {
			suggest = 0;
		}
		return suggest;
	}

	public void analyze(Stock stock) {
		if (stock == null) {
			return;
		}
		boolean hasTerm = stock.getTargetTerm() != StockTrend.TERM_NONE;
		if (!stock.hasFlag(Stock.FLAG_TARGET) || !hasTerm) {
			stock.setTargetHold(0);
			stock.setSuggest(0);
			return;
		}
		long locked = stock.getLocked();
		long quota = stock.getQuota();
		if (quota <= locked) {
			stock.setTargetHold(0);
			stock.setSuggest(0);
			return;
		}
		long hold = stock.getHold();
		long trading = stock.getTrading();
		double signal = stock.getSignal();
		long target = targetHold(signal, hold, locked, quota);
		stock.setTargetHold(target);
		stock.setSuggest(suggest(target, hold, locked, quota, trading));
	}

	private static class Holder {
		private static final PositionAnalyzer INSTANCE = new PositionAnalyzer();
	}
}
