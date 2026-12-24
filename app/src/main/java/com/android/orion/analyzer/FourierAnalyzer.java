package com.android.orion.analyzer;

import com.android.orion.data.Period;
import com.android.orion.data.Radar;
import com.android.orion.constant.Constant;
import com.android.orion.database.StockTrend;
import com.android.orion.utility.Logger;

import org.apache.commons.math3.complex.Complex;
import org.apache.commons.math3.transform.DftNormalization;
import org.apache.commons.math3.transform.FastFourierTransformer;
import org.apache.commons.math3.transform.TransformType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FourierAnalyzer {
    private static String mPeriod;
    private static ArrayList<Double> mPulseList = new ArrayList<>();
    private static ArrayList<Double> mEchoList = new ArrayList<>();
    private static Radar mRadar;
    private static boolean logMore = false;
    private static int mComponentCount = 32;

    static Logger Log = Logger.getLogger();

    public static Radar getRadar() {
        return mRadar;
    }

    public static ArrayList<Double> getEchoList() {
        return new ArrayList<>(mEchoList);
    }

    public static void setComponentCount(int count) {
        mComponentCount = Math.max(1, count);
    }

    public static void analyze(String period, ArrayList<Double> pulseList) {
        if (pulseList == null || pulseList.isEmpty()) {
            return;
        }

        mPeriod = period;
        mPulseList = pulseList;

        List<PeriodAmplitude> spectrum = performFourierAnalysis(mPulseList);
        if (logMore) {
            printDominantPeriods(spectrum);
        }

        List<Double> reconstructedData = reconstructWithIFFT(mPulseList, spectrum, mComponentCount);
        mEchoList.clear();
        mEchoList.addAll(reconstructedData);
    }

    private static List<PeriodAmplitude> performFourierAnalysis(List<Double> data) {
        if (data == null) {
            Log.d("data is null");
            return new ArrayList<>();
        }

        List<Double> cleanData = new ArrayList<>();
        for (Double value : data) {
            if (value != null && !value.isNaN()) {
                cleanData.add(value);
            }
        }

        if (cleanData.size() < 2) {
            Log.d("数据不足，无法进行傅立叶分析");
            return new ArrayList<>();
        }

        int n = cleanData.size();

        int fftSize = findNextPowerOfTwo(n);

        double[] fftInput = new double[fftSize];
        for (int i = 0; i < n; i++) {
            fftInput[i] = cleanData.get(i);
        }

        FastFourierTransformer fft = new FastFourierTransformer(DftNormalization.STANDARD);
        Complex[] fftResult = fft.transform(fftInput, TransformType.FORWARD);

        List<PeriodAmplitude> spectrum = calculateSpectrum(fftResult, n);

        return spectrum;
    }

    private static List<Double> reconstructWithIFFT(List<Double> originalData,
                                                    List<PeriodAmplitude> spectrum,
                                                    int componentCount) {
        if (originalData == null || spectrum == null || spectrum.isEmpty()) {
            return new ArrayList<>();
        }

        List<Double> cleanData = new ArrayList<>();
        for (Double value : originalData) {
            if (value != null && !value.isNaN()) {
                cleanData.add(value);
            }
        }

        if (cleanData.size() < 2) {
            return new ArrayList<>();
        }

        int n = cleanData.size();

        int fftSize = findNextPowerOfTwo(n);
        double[] fftInput = new double[fftSize];
        for (int i = 0; i < n; i++) {
            fftInput[i] = cleanData.get(i);
        }

        FastFourierTransformer fft = new FastFourierTransformer(DftNormalization.STANDARD);
        Complex[] fullSpectrum = fft.transform(fftInput, TransformType.FORWARD);

        List<PeriodAmplitude> periodSortedSpectrum = new ArrayList<>(spectrum);
        Collections.sort(periodSortedSpectrum, (a, b) -> Double.compare(b.period, a.period));

        int actualCount = Math.min(componentCount, periodSortedSpectrum.size());

        if (logMore) {
            Log.d("IFFT重建 - 总共: " + spectrum.size() + ", 重建成分: " + actualCount);
        }

        Complex[] filteredSpectrum = createFilteredSpectrum(fullSpectrum, periodSortedSpectrum, actualCount, n);

        Complex[] reconstructedComplex = fft.transform(filteredSpectrum, TransformType.INVERSE);

        double lastHigh = Double.NEGATIVE_INFINITY;
        double lastLow = Double.POSITIVE_INFINITY;
        int highIndex = -1;
        int lowIndex = -1;
        boolean foundHigh = false;
        boolean foundLow = false;
        double amplitude = 0;
        double phase = 0;
        int direction = StockTrend.DIRECTION_NONE;
        int vertex = StockTrend.VERTEX_NONE;
        List<Double> reconstructedData = new ArrayList<>();
        for (int i = 0; i < n; i++) {
            reconstructedData.add(reconstructedComplex[i].getReal());

            if (reconstructedData.size() >= StockTrend.VERTEX_SIZE) {
                double value_1 = reconstructedData.get(reconstructedData.size() - 1);
                double value_2 = reconstructedData.get(reconstructedData.size() - 2);
                double value_3 = reconstructedData.get(reconstructedData.size() - 3);
                if (value_1 > value_2) {
                    direction = StockTrend.DIRECTION_UP;
                } else if (value_1 < value_2) {
                    direction = StockTrend.DIRECTION_DOWN;
                }
                if (value_2 > value_1 && value_2 > value_3) {
                    vertex = StockTrend.VERTEX_TOP;
                    lastHigh = value_2;
                    highIndex = reconstructedData.size() - 2;
                    foundHigh = true;
                } else if (value_2 < value_1 && value_2 < value_3) {
                    vertex = StockTrend.VERTEX_BOTTOM;
                    lastLow = value_2;
                    lowIndex = reconstructedData.size() - 2;
                    foundLow = true;
                }
            }
        }

        if (foundHigh && foundLow && lastHigh > lastLow) {
            double midpoint = (lastHigh + lastLow) / 2.0;
            double halfAmplitude = (lastHigh - lastLow) / 2.0;

            double currentValue = reconstructedData.get(reconstructedData.size() - 1);

            double normalizedValue;
            if (halfAmplitude > 0) {
                normalizedValue = (currentValue - midpoint) / halfAmplitude;
                normalizedValue = Math.max(-1.0, Math.min(1.0, normalizedValue));
            } else {
                normalizedValue = 0;
            }

            double asinPhase = Math.asin(normalizedValue);

            if (highIndex < lowIndex) {
                if (asinPhase >= 0) {
                    phase = asinPhase; // [0, π/2]
                } else {
                    phase = 2 * Math.PI + asinPhase;
                }
            } else if (lowIndex < highIndex) {
                if (asinPhase >= 0) {
                    phase = Math.PI - asinPhase; // [π/2, π]
                } else {
                    phase = Math.PI - asinPhase;
                }
            } else {
            }

            phase = phase % (2 * Math.PI);
            if (phase < 0) phase += 2 * Math.PI;

            if (logMore) {
                Log.d(String.format("相位计算 - 高点索引: %d(值%.4f), 低点索引: %d(值%.4f)",
                        highIndex, lastHigh, lowIndex, lastLow));
                Log.d(String.format("当前值: %.4f, 归一化: %.4f, asin结果: %.2f°, 最终相位: %.2f弧度(%.1f°)",
                        currentValue, normalizedValue, Math.toDegrees(asinPhase),
                        phase, Math.toDegrees(phase)));
            }

            amplitude = halfAmplitude * 2;
            if (amplitude > 1f) {
                amplitude = 1f;
            }
        }

        if (!periodSortedSpectrum.isEmpty()) {
            PeriodAmplitude firstComponent = periodSortedSpectrum.get(0);
            double phaseDegrees = Math.toDegrees(phase);
            if (phaseDegrees < 0) phaseDegrees += 360;
            if (phaseDegrees >= 360) phaseDegrees -= 360;

            mRadar = new Radar(amplitude, firstComponent.period, firstComponent.frequency,
                    phase, phaseDegrees, 0, direction, vertex);
        }

        if (logMore) {
            Log.d("IFFT重建完成，使用 " + actualCount + " 个主要成分");
            validateReconstruction(reconstructedData, cleanData);
        }

        return reconstructedData;
    }

    private static Complex[] createFilteredSpectrum(Complex[] fullSpectrum,
                                                    List<PeriodAmplitude> mainComponents,
                                                    int componentCount, int dataLength) {
        Complex[] filtered = new Complex[fullSpectrum.length];
        for (int i = 0; i < filtered.length; i++) {
            filtered[i] = Complex.ZERO;
        }

        filtered[0] = fullSpectrum[0];

        for (int i = 0; i < componentCount; i++) {
            PeriodAmplitude component = mainComponents.get(i);
            int frequencyIndex = findFrequencyIndexFromSpectrum(component, dataLength);

            if (frequencyIndex > 0 && frequencyIndex < fullSpectrum.length / 2) {
                filtered[frequencyIndex] = fullSpectrum[frequencyIndex];
                int negativeIndex = fullSpectrum.length - frequencyIndex;
                if (negativeIndex < fullSpectrum.length) {
                    filtered[negativeIndex] = fullSpectrum[negativeIndex];
                }
            }
        }

        if (logMore) {
            Log.d("频域滤波完成，保留了 " + componentCount + " 个主要频率成分");
        }

        return filtered;
    }

    private static void validateReconstruction(List<Double> reconstructed, List<Double> original) {
        if (reconstructed.size() != original.size()) return;

        double totalError = 0;
        for (int i = 0; i < reconstructed.size(); i++) {
            totalError += Math.abs(reconstructed.get(i) - original.get(i));
        }
        totalError /= reconstructed.size();

        int tailLength = Math.min(6, reconstructed.size());
        StringBuilder tailInfo = new StringBuilder();
        tailInfo.append("尾部数据 - 原始: ");
        for (int i = reconstructed.size() - tailLength; i < reconstructed.size(); i++) {
            tailInfo.append(String.format("%.3f", original.get(i))).append(" ");
        }
        tailInfo.append("重建: ");
        for (int i = reconstructed.size() - tailLength; i < reconstructed.size(); i++) {
            tailInfo.append(String.format("%.3f", reconstructed.get(i))).append(" ");
        }

        Log.d("重建验证 - 平均误差: " + String.format("%.4f", totalError));
        Log.d(tailInfo.toString());
    }

    private static List<PeriodAmplitude> calculateSpectrum(Complex[] fftResult, int dataLength) {
        List<PeriodAmplitude> spectrum = new ArrayList<>();
        if (fftResult == null) {
            return spectrum;
        }

        int halfLength = fftResult.length / 2;

        for (int k = 1; k < halfLength; k++) {
            Complex complex = fftResult[k];
            double amplitude = complex.abs() / dataLength * 2;
            double phase = complex.getArgument();
            double phaseDegrees = Math.toDegrees(phase);
            if (phaseDegrees < 0) phaseDegrees += 360;

            double periodInDataPoints = (double) dataLength / k;

            if (periodInDataPoints > 1 && periodInDataPoints <= dataLength / 2) {
                double periodInDays = convertPeriodToDays(periodInDataPoints, dataLength);

                if (periodInDays > 0.1 && periodInDays <= 365) {
                    double frequency = 1.0 / periodInDays;
                    spectrum.add(new PeriodAmplitude(periodInDays, amplitude, phase, phaseDegrees, frequency));
                }
            }
        }

        Collections.sort(spectrum, (a, b) -> Double.compare(b.period, a.period));
        return spectrum;
    }

    private static int findFrequencyIndexFromSpectrum(PeriodAmplitude dominantPeriod, int dataLength) {
        double targetPeriodInDataPoints = convertDaysToDataPoints(dominantPeriod.period, dataLength);
        int dominantIndex = (int) Math.round(dataLength / targetPeriodInDataPoints);
        int halfLength = dataLength / 2;
        if (dominantIndex < 1) dominantIndex = 1;
        if (dominantIndex >= halfLength) dominantIndex = halfLength - 1;
        return dominantIndex;
    }

    private static double convertDaysToDataPoints(double days, int totalDataPoints) {
        switch (mPeriod) {
            case Period.MONTH:
            case Period.WEEK:
            case Period.DAY:
                return days;

            case Period.MIN120:
                return days * Constant.MIN120_PER_TRADE_DAY;

            case Period.MIN90:
                return days * Constant.MIN90_PER_TRADE_DAY;

            case Period.MIN60:
                return days * Constant.MIN60_PER_TRADE_DAY;

            case Period.MIN30:
                return days * Constant.MIN30_PER_TRADE_DAY;

            case Period.MIN15:
                return days * Constant.MIN15_PER_TRADE_DAY;

            case Period.MIN5:
                return days * Constant.MIN5_PER_TRADE_DAY;

            default:
                return days;
        }
    }

    private static double convertPeriodToDays(double periodInDataPoints, int totalDataPoints) {
        switch (mPeriod) {
            case Period.MONTH:
            case Period.WEEK:
                return periodInDataPoints;

            case Period.DAY:
                return periodInDataPoints;

            case Period.MIN120:
                return periodInDataPoints / Constant.MIN120_PER_TRADE_DAY;

            case Period.MIN90:
                return periodInDataPoints / Constant.MIN90_PER_TRADE_DAY;

            case Period.MIN60:
                return periodInDataPoints / Constant.MIN60_PER_TRADE_DAY;

            case Period.MIN30:
                return periodInDataPoints / Constant.MIN30_PER_TRADE_DAY;

            case Period.MIN15:
                return periodInDataPoints / Constant.MIN15_PER_TRADE_DAY;

            case Period.MIN5:
                return periodInDataPoints / Constant.MIN5_PER_TRADE_DAY;

            default:
                return periodInDataPoints;
        }
    }

    private static void printDominantPeriods(List<PeriodAmplitude> spectrum) {
        if (spectrum == null) return;

        Log.d("=== 主要周期（按周期从大到小排序） ===");
        Log.d("排名 | 周期(天) | 频率(/天) | 振幅强度 | 相位(度)");
        Log.d("----|----------|-----------|----------|----------");

        int count = Math.min(10, spectrum.size());
        for (int i = 0; i < count; i++) {
            PeriodAmplitude pa = spectrum.get(i);
            Log.d(String.format("%2d  | %8.2f | %9.4f | %8.4f | %8.2f",
                    i + 1, pa.period, pa.frequency, pa.amplitude, pa.phaseDegrees));
        }
    }

    private static int findNextPowerOfTwo(int n) {
        int power = 1;
        while (power < n) {
            power <<= 1;
        }
        return power;
    }

    private static class PeriodAmplitude {
        double period;
        double amplitude;
        double phase;
        double phaseDegrees;
        double frequency;

        PeriodAmplitude(double period, double amplitude) {
            this.period = period;
            this.amplitude = amplitude;
        }

        PeriodAmplitude(double period, double amplitude, double phase, double phaseDegrees) {
            this.period = period;
            this.amplitude = amplitude;
            this.phase = phase;
            this.phaseDegrees = phaseDegrees;
        }

        PeriodAmplitude(double period, double amplitude, double phase, double phaseDegrees, double frequency) {
            this.period = period;
            this.amplitude = amplitude;
            this.phase = phase;
            this.phaseDegrees = phaseDegrees;
            this.frequency = frequency;
        }
    }
}
