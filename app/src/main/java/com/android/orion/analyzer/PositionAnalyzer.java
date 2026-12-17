package com.android.orion.analyzer;

import com.android.orion.database.Stock;
import com.android.orion.database.StockTrend;

/**
 * 仓位提示只依据中心线当前角度（stock.signal，度，[0,360)）：
 *   角度 ∈ [270-15, 270] → 买区，加仓，目标为极限仓位 quota；
 *   角度 ∈ [90-15, 90]   → 卖区，减仓，目标为底仓 locked；
 *   其余角度不产生仓位建议。
 * 买/卖区只取目标角度"之前"的 15 度窗口，不再对称展开。
 * 目标仓位限制在 [locked, quota]，每次建议只走一个 trading 步长。
 */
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

	/** 角度是否落在 center 之前的 15 度提示窗口 [center-15, center] 内（含端点）。 */
	private static boolean inAngleWindow(double angle, double center) {
		double normalized = normalizeAngle(angle);
		return normalized >= center - ANGLE_TOLERANCE && normalized <= center;
	}

	/**
	 * 目标持仓：加仓窗口取极限仓位 quota，减仓窗口取底仓 locked，窗口外保持当前持仓。
	 */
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

	/**
	 * 建议变动股数：每次只走一个 trading 步长，朝目标持仓逐步到位，不越过目标与上下限。
	 */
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

	/** 仅对 Target 且设置了目标位波段的股票计算并写回建议字段。 */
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
			// 未配置有效的可操作区间（底仓 < 极限仓位），不产生仓位建议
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
