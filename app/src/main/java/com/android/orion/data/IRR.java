package com.android.orion.data;

import com.android.orion.config.Config;

public class IRR {
	public static final int MAX_ITERATION = 1000;

	static double mIR;
	static double mIRR;

	public static double getIR() {
		return mIR;
	}

	public static double getIRR() {
		return mIRR;
	}

	private static double calculateNPV(double[] cashFlows, double rate) {
		double npv = 0.0;
		for (int t = 0; t < cashFlows.length; t++) {
			npv += cashFlows[t] / Math.pow(1 + rate, t);
		}
		return npv;
	}

	public static double calculateIRR(double[] cashFlows, double precision, int maxIterations) {
		double lowRate = -1.0;
		double highRate = 1.0;
		double irr = 0.0;

		for (int i = 0; i < maxIterations; i++) {
			irr = (lowRate + highRate) / 2;
			double npv = calculateNPV(cashFlows, irr);

			if (Math.abs(npv) < precision) {
				return irr;
			} else if (npv > 0) {
				lowRate = irr;
			} else {
				highRate = irr;
			}
		}

		return irr;
	}

	public static void calculate(double pe, double roe, double dividendPayoutRatio, double currentPrice) {
		int initialShares = 100;
		int years = 100;

		double eps = currentPrice / pe;

		double growthRate = roe * (1 - dividendPayoutRatio);

		double epsYears = eps * Math.pow(1 + growthRate, years);

		double priceYears = pe * epsYears;

		double[] cashFlows = new double[years + 1];
		cashFlows[0] = -initialShares * currentPrice;
		double totalDividend = 0;
		for (int year = 1; year <= years; year++) {
			double epsYear = eps * Math.pow(1 + growthRate, year);
			double dividendPerShare = epsYear * dividendPayoutRatio;
			double dividend = dividendPerShare * initialShares;
			cashFlows[year] = dividend;
			totalDividend += dividend;
		}

//		cashFlows[years] += initialShares * priceYears;

		mIR = totalDividend / Math.abs(cashFlows[0]);

		mIRR = calculateIRR(cashFlows, 0.00001, MAX_ITERATION);

//		for (int i = 0; i < cashFlows.length; i++) {
//			System.out.println("cashFlows[" + i + "]: " + cashFlows[i]);
//		}
	}
}