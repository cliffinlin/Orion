package com.android.orion.data;

/**
 * 自由现金流折现（Discounted Cash Flow, DCF）估值算法。
 *
 * <p>模型采用两阶段线性衰减：
 * <ol>
 *   <li>显式预测期（默认 {@value #DEFAULT_PROJECTION_YEARS} 年）：每股自由现金流以可持续增长率 g1
 *       起步，逐年线性衰减至永续增长率 g∞；</li>
 *   <li>终值：第 N 年末按戈登增长模型计算
 *       TV = FCF_N × (1 + g∞) / (r - g∞)，其中 r 为折现率；</li>
 *   <li>每股内在价值 = Σ FCF_t / (1 + r)^t + TV / (1 + r)^N。</li>
 * </ol>
 *
 * <p>参数口径：FCF 基数取每股经营现金流（OPNCFPS，滚动 12 个月），因数据源未提供资本开支明细，
 * 默认以经营现金流近似自由现金流；g1 采用历史统计平均增长率（上限 15%），无历史统计值时不算估值。
 *
 * <p>提供乐观与悲观两种情景：
 * <ul>
 *   <li>乐观：折现率更低、永续增长率更高、现金流按经营现金流全额计入、增长率全额采用；</li>
 *   <li>悲观：折现率更高、永续增长率更低、现金流按 70% 折算（预留资本开支）、增长率减半；</li>
 *   <li>分红口径悲观（{@link #pessimisticDividend}）：适用于以可持续分红折现的金融企业，
 *       分红本身已属保守现金口径，不再重复折算现金流，仅下调增长率与提高折现率。</li>
 * </ul>
 */
public class DCF {
	public static final double DEFAULT_DISCOUNT_RATE = 0.10;
	public static final double DEFAULT_TERMINAL_GROWTH_RATE = 0.03;
	public static final int DEFAULT_PROJECTION_YEARS = 10;

	public static final double OPTIMISTIC_DISCOUNT_RATE = 0.08;
	public static final double OPTIMISTIC_TERMINAL_GROWTH_RATE = 0.04;
	public static final double OPTIMISTIC_FCF_RATIO = 1.00;
	public static final double OPTIMISTIC_GROWTH_FACTOR = 1.00;

	public static final double PESSIMISTIC_DISCOUNT_RATE = 0.12;
	public static final double PESSIMISTIC_TERMINAL_GROWTH_RATE = 0.02;
	public static final double PESSIMISTIC_FCF_RATIO = 0.70;
	public static final double PESSIMISTIC_GROWTH_FACTOR = 0.50;

	/** 分红型金融企业悲观情景：分红本身已是保守现金口径，不再重复折算自由现金流。 */
	public static final double PESSIMISTIC_DIVIDEND_DISCOUNT_RATE = 0.10;
	public static final double PESSIMISTIC_DIVIDEND_TERMINAL_GROWTH_RATE = 0.02;
	public static final double PESSIMISTIC_DIVIDEND_FCF_RATIO = 1.00;
	public static final double PESSIMISTIC_DIVIDEND_GROWTH_FACTOR = 0.50;

	private static final double MIN_GROWTH_RATE = -0.50;
	private static final double MAX_GROWTH_RATE = 0.30;
	private static final double MAX_DISCOUNT_RATE = 1.00;
	private static final double EPSILON = 1e-9;
	private static final int MAX_ITERATION = 1000;

	private final double[] mFreeCashFlows;
	private final double mDiscountRate;
	private final double mTerminalGrowthRate;
	private final double mExplicitPresentValue;
	private final double mTerminalValue;
	private final double mTerminalPresentValue;
	private final double mIntrinsicValue;
	private final double mCurrentPrice;

	private DCF(double[] freeCashFlows, double discountRate, double terminalGrowthRate,
			double explicitPresentValue, double terminalValue, double terminalPresentValue,
			double currentPrice) {
		mFreeCashFlows = freeCashFlows;
		mDiscountRate = discountRate;
		mTerminalGrowthRate = terminalGrowthRate;
		mExplicitPresentValue = explicitPresentValue;
		mTerminalValue = terminalValue;
		mTerminalPresentValue = terminalPresentValue;
		mIntrinsicValue = explicitPresentValue + terminalPresentValue;
		mCurrentPrice = currentPrice;
	}

	public static DCF calculate(double baseFreeCashFlowPerShare, double growthRate, double currentPrice) {
		return calculate(baseFreeCashFlowPerShare, growthRate, currentPrice,
				DEFAULT_DISCOUNT_RATE, DEFAULT_TERMINAL_GROWTH_RATE, DEFAULT_PROJECTION_YEARS);
	}

	/** 乐观情景估值：低折现率、高永续增长、经营现金流全额计入。 */
	public static DCF optimistic(double baseFreeCashFlowPerShare, double sustainableGrowthRate,
			double currentPrice) {
		return calculate(baseFreeCashFlowPerShare * OPTIMISTIC_FCF_RATIO,
				sustainableGrowthRate * OPTIMISTIC_GROWTH_FACTOR, currentPrice,
				OPTIMISTIC_DISCOUNT_RATE, OPTIMISTIC_TERMINAL_GROWTH_RATE, DEFAULT_PROJECTION_YEARS);
	}

	/** 悲观情景估值：高折现率、低永续增长、现金流折算并下调增长率。 */
	public static DCF pessimistic(double baseFreeCashFlowPerShare, double sustainableGrowthRate,
			double currentPrice) {
		return calculate(baseFreeCashFlowPerShare * PESSIMISTIC_FCF_RATIO,
				pessimisticGrowth(sustainableGrowthRate, PESSIMISTIC_GROWTH_FACTOR), currentPrice,
				PESSIMISTIC_DISCOUNT_RATE, PESSIMISTIC_TERMINAL_GROWTH_RATE, DEFAULT_PROJECTION_YEARS);
	}

	/** 分红口径悲观情景估值：适用于以可持续分红折现的金融企业，只下调增长率与提高折现率。 */
	public static DCF pessimisticDividend(double dividendPerShare, double sustainableGrowthRate,
			double currentPrice) {
		return calculate(dividendPerShare * PESSIMISTIC_DIVIDEND_FCF_RATIO,
				pessimisticGrowth(sustainableGrowthRate, PESSIMISTIC_DIVIDEND_GROWTH_FACTOR),
				currentPrice,
				PESSIMISTIC_DIVIDEND_DISCOUNT_RATE, PESSIMISTIC_DIVIDEND_TERMINAL_GROWTH_RATE,
				DEFAULT_PROJECTION_YEARS);
	}

	/**
	 * 悲观情景增长率调整：正增长率按系数下调表示增长放缓；负增长率按系数放大表示加速衰减，
	 * 避免亏损企业因负增长率被减半而出现「悲观估值高于乐观估值」的倒挂。
	 */
	private static double pessimisticGrowth(double sustainableGrowthRate, double factor) {
		return sustainableGrowthRate >= 0
				? sustainableGrowthRate * factor
				: sustainableGrowthRate / factor;
	}

	/**
	 * 计算 DCF 估值结果。
	 *
	 * @param baseFreeCashFlowPerShare 基期每股自由现金流（必须大于 0）
	 * @param growthRate               预测期初始增长率（可持续增长率，会自动限幅）
	 * @param currentPrice             当前股价，用于计算安全边际与隐含回报率
	 * @param discountRate             折现率（必须大于永续增长率）
	 * @param terminalGrowthRate       永续增长率（不得为负）
	 * @param projectionYears          显式预测年数（至少 1 年）
	 * @return 估值结果；参数无效时返回全 0 结果
	 */
	public static DCF calculate(double baseFreeCashFlowPerShare, double growthRate, double currentPrice,
			double discountRate, double terminalGrowthRate, int projectionYears) {
		if (baseFreeCashFlowPerShare <= 0
				|| terminalGrowthRate < 0
				|| discountRate <= terminalGrowthRate
				|| projectionYears < 1) {
			return new DCF(new double[0], discountRate, terminalGrowthRate, 0, 0, 0, currentPrice);
		}

		double initialGrowthRate = Math.max(MIN_GROWTH_RATE, Math.min(MAX_GROWTH_RATE, growthRate));
		double[] freeCashFlows = new double[projectionYears + 1];
		freeCashFlows[0] = baseFreeCashFlowPerShare;

		for (int year = 1; year <= projectionYears; year++) {
			double yearGrowthRate = projectionYears > 1
					? initialGrowthRate + (terminalGrowthRate - initialGrowthRate)
							* (year - 1) / (projectionYears - 1)
					: terminalGrowthRate;
			freeCashFlows[year] = freeCashFlows[year - 1] * (1 + yearGrowthRate);
		}

		double explicitPresentValue = presentValueOfForecast(freeCashFlows, discountRate);
		int lastYear = freeCashFlows.length - 1;
		double terminalValue = freeCashFlows[lastYear] * (1 + terminalGrowthRate)
				/ (discountRate - terminalGrowthRate);
		double terminalPresentValue = terminalValue / Math.pow(1 + discountRate, lastYear);

		return new DCF(freeCashFlows, discountRate, terminalGrowthRate,
				explicitPresentValue, terminalValue, terminalPresentValue, currentPrice);
	}

	/** 计算现金流序列在第 0..n 期的净现值。 */
	public static double calculateNPV(double[] cashFlows, double rate) {
		if (cashFlows == null || rate <= -1) {
			return 0;
		}
		double npv = 0;
		for (int t = 0; t < cashFlows.length; t++) {
			npv += cashFlows[t] / Math.pow(1 + rate, t);
		}
		return npv;
	}

	private static double presentValueOfForecast(double[] freeCashFlows, double rate) {
		double presentValue = 0;
		for (int year = 1; year < freeCashFlows.length; year++) {
			presentValue += freeCashFlows[year] / Math.pow(1 + rate, year);
		}
		return presentValue;
	}

	private double presentValueAt(double rate) {
		if (mFreeCashFlows.length == 0 || rate <= mTerminalGrowthRate) {
			return Double.POSITIVE_INFINITY;
		}
		int lastYear = mFreeCashFlows.length - 1;
		double terminalValue = mFreeCashFlows[lastYear] * (1 + mTerminalGrowthRate)
				/ (rate - mTerminalGrowthRate);
		return presentValueOfForecast(mFreeCashFlows, rate) + terminalValue / Math.pow(1 + rate, lastYear);
	}

	/** 返回各年预测自由现金流，下标 0 为基期。 */
	public double[] getFreeCashFlows() {
		return mFreeCashFlows.clone();
	}

	public double getDiscountRate() {
		return mDiscountRate;
	}

	public double getTerminalGrowthRate() {
		return mTerminalGrowthRate;
	}

	/** 显式预测期现金流现值（元/股）。 */
	public double getExplicitPresentValue() {
		return mExplicitPresentValue;
	}

	/** 第 N 年末戈登增长终值（元/股）。 */
	public double getTerminalValue() {
		return mTerminalValue;
	}

	/** 终值折现后的现值（元/股）。 */
	public double getTerminalPresentValue() {
		return mTerminalPresentValue;
	}

	/** 终值现值占内在价值的比例。 */
	public double getTerminalValueWeight() {
		return mIntrinsicValue > 0 ? mTerminalPresentValue / mIntrinsicValue : 0;
	}

	/** 每股内在价值（元/股）。 */
	public double getIntrinsicValue() {
		return mIntrinsicValue;
	}

	/** 安全边际 = (内在价值 - 现价) / 内在价值 × 100（%）。 */
	public double getMarginOfSafety() {
		if (mCurrentPrice <= 0 || mIntrinsicValue <= 0) {
			return 0;
		}
		return 100 * (1 - mCurrentPrice / mIntrinsicValue);
	}

	/** 相对现价的理论上涨空间 = (内在价值 - 现价) / 现价 × 100（%）。 */
	public double getUpsidePercent() {
		if (mCurrentPrice <= 0) {
			return 0;
		}
		return 100 * (mIntrinsicValue / mCurrentPrice - 1);
	}

	/** 反推使 DCF 现值等于当前股价的隐含年化回报率（%）。 */
	public double getImpliedReturn() {
		if (mCurrentPrice <= 0 || mFreeCashFlows.length == 0) {
			return 0;
		}
		double low = mTerminalGrowthRate + EPSILON;
		double high = MAX_DISCOUNT_RATE;
		for (int i = 0; i < MAX_ITERATION; i++) {
			double mid = (low + high) / 2;
			if (presentValueAt(mid) > mCurrentPrice) {
				low = mid;
			} else {
				high = mid;
			}
		}
		return 100 * (low + high) / 2;
	}
}
