package com.android.orion.activity;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;

import com.android.orion.R;
import com.android.orion.data.Period;
import com.android.orion.database.DatabaseContract;
import com.android.orion.database.Stock;
import com.android.orion.database.StockTrend;
import com.android.orion.constant.Constant;
import com.android.orion.setting.Setting;
import com.android.orion.utility.Utility;
import com.android.orion.widget.LevelPicker;

import java.util.Locale;

public class StockActivity extends StorageActivity implements OnClickListener {

	long mHoldA = 0;
	long mHoldB = 0;
	long mHoldC = 0;
	double mDividendA = 0.0;
	double mDividendB = 0.0;
	double mDividendC = 0.0;
	CheckBox mCheckBoxTarget;
	RadioButton mRadioShort;
	RadioButton mRadioMedium;
	RadioButton mRadioLong;
	RadioGroup mRadioGroupTerm;
	EditText mEditTextStockName;
	EditText mEditTextStockCode;
	EditText mEditTextStockLocked;
	EditText mEditTextStockQuota;
	EditText mEditTextStockTrading;
	TextView mTextViewStockTeeValue;
	TextView mTextViewStockHoldLabel;
	TextView mTextViewStockHoldValue;
	TextView mTextViewStockYieldLabel;
	TextView mTextViewStockYieldValue;
	TextView mTextViewStockBonusLabel;
	TextView mTextViewStockBonusValue;
	TextView mTextViewStockAccountALabel;
	TextView mTextViewStockAccountAValue;
	TextView mTextViewStockDividendALabel;
	TextView mTextViewStockDividendAValue;
	TextView mTextViewStockAccountBLabel;
	TextView mTextViewStockAccountBValue;
	TextView mTextViewStockDividendBLabel;
	TextView mTextViewStockDividendBValue;
	TextView mTextViewStockAccountCLabel;
	TextView mTextViewStockAccountCValue;
	TextView mTextViewStockDividendCLabel;
	TextView mTextViewStockDividendCValue;
	TextView mTextViewMonthNet;
	TextView mTextViewWeekNet;
	TextView mTextViewDayNet;
	TextView mTextViewMin120Net;
	TextView mTextViewMin90Net;
	TextView mTextViewMin60Net;
	TextView mTextViewMin30Net;
	TextView mTextViewMin15Net;
	TextView mTextViewMin5Net;
	LevelPicker mLevelPickerMonth;
	LevelPicker mLevelPickerWeek;
	LevelPicker mLevelPickerDay;
	LevelPicker mLevelPickerMin120;
	LevelPicker mLevelPickerMin90;
	LevelPicker mLevelPickerMin60;
	LevelPicker mLevelPickerMin30;
	LevelPicker mLevelPickerMin15;
	LevelPicker mLevelPickerMin5;
	ImageView mImageViewMonthTarget;
	ImageView mImageViewWeekTarget;
	ImageView mImageViewDayTarget;
	ImageView mImageViewMin120Target;
	ImageView mImageViewMin90Target;
	ImageView mImageViewMin60Target;
	ImageView mImageViewMin30Target;
	ImageView mImageViewMin15Target;
	ImageView mImageViewMin5Target;
	Button mButtonOk;
	Button mButtonCancel;

	TextView mTextViewLockedHint;
	TextView mTextViewQuotaHint;
	TextView mTextViewTradingHint;
	TextView mTextViewHoldConsistencyHint;

	LinearLayout mLayoutLevelPickers;
	LinearLayout mLayoutMonthPicker;
	LinearLayout mLayoutWeekPicker;
	LinearLayout mLayoutDayPicker;
	LinearLayout mLayoutMin120Picker;
	LinearLayout mLayoutMin90Picker;
	LinearLayout mLayoutMin60Picker;
	LinearLayout mLayoutMin30Picker;
	LinearLayout mLayoutMin15Picker;
	LinearLayout mLayoutMin5Picker;

	LinearLayout mLayoutStockNameCodeDisplay;
	LinearLayout mLayoutStockNameCodeEdit;
	TextView mTextViewDisplayStockName;
	TextView mTextViewDisplayStockCode;

	// 用于临时存储配额的变量
	private boolean mIsQuotaEditable = false;

	// TextWatcher引用
	private TextWatcher mLockedTextWatcher;
	private TextWatcher mQuotaTextWatcher;
	private TextWatcher mTradingTextWatcher;

	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		setContentView(R.layout.activity_stock);
		if (mStock == null) {
			mStock = new Stock();
		}
		initView();
		setupLevelPickers();
		updateView();
	}

	void initView() {
		mCheckBoxTarget = findViewById(R.id.checkbox_target);
		mRadioShort = findViewById(R.id.radio_short);
		mRadioMedium = findViewById(R.id.radio_medium);
		mRadioLong = findViewById(R.id.radio_long);
		mRadioGroupTerm = findViewById(R.id.radiogroup_term);
		mEditTextStockName = findViewById(R.id.edittext_stock_name);
		mEditTextStockCode = findViewById(R.id.edittext_stock_code);
		mEditTextStockLocked = findViewById(R.id.edittext_stock_locked);
		mEditTextStockQuota = findViewById(R.id.edittext_stock_quota);
		mEditTextStockTrading = findViewById(R.id.edittext_stock_trading);
		mTextViewStockTeeValue = findViewById(R.id.textview_stock_tee_value);
		mTextViewStockHoldLabel = findViewById(R.id.textview_stock_hold_label);
		mTextViewStockHoldValue = findViewById(R.id.textview_stock_hold_value);
		mTextViewStockYieldLabel = findViewById(R.id.textview_stock_yield_label);
		mTextViewStockYieldValue = findViewById(R.id.textview_stock_yield_value);
		mTextViewStockBonusLabel = findViewById(R.id.textview_stock_bonus_label);
		mTextViewStockBonusValue = findViewById(R.id.textview_stock_bonus_value);
		mTextViewStockAccountALabel = findViewById(R.id.textview_stock_account_a_label);
		mTextViewStockAccountAValue = findViewById(R.id.textview_stock_account_a_value);
		mTextViewStockDividendALabel = findViewById(R.id.textview_stock_dividend_a_label);
		mTextViewStockDividendAValue = findViewById(R.id.textview_stock_dividend_a_value);
		mTextViewStockAccountBLabel = findViewById(R.id.textview_stock_account_b_label);
		mTextViewStockAccountBValue = findViewById(R.id.textview_stock_account_b_value);
		mTextViewStockDividendBLabel = findViewById(R.id.textview_stock_dividend_b_label);
		mTextViewStockDividendBValue = findViewById(R.id.textview_stock_dividend_b_value);
		mTextViewStockAccountCLabel = findViewById(R.id.textview_stock_account_c_label);
		mTextViewStockAccountCValue = findViewById(R.id.textview_stock_account_c_value);
		mTextViewStockDividendCLabel = findViewById(R.id.textview_stock_dividend_c_label);
		mTextViewStockDividendCValue = findViewById(R.id.textview_stock_dividend_c_value);
		mTextViewMonthNet = findViewById(R.id.textview_month_net);
		mTextViewWeekNet = findViewById(R.id.textview_week_net);
		mTextViewDayNet = findViewById(R.id.textview_day_net);
		mTextViewMin120Net = findViewById(R.id.textview_min120_net);
		mTextViewMin90Net = findViewById(R.id.textview_min90_net);
		mTextViewMin60Net = findViewById(R.id.textview_min60_net);
		mTextViewMin30Net = findViewById(R.id.textview_min30_net);
		mTextViewMin15Net = findViewById(R.id.textview_min15_net);
		mTextViewMin5Net = findViewById(R.id.textview_min5_net);
		mLevelPickerMonth = findViewById(R.id.target_level_picker_month);
		mLevelPickerWeek = findViewById(R.id.target_level_picker_week);
		mLevelPickerDay = findViewById(R.id.target_level_picker_day);
		mLevelPickerMin120 = findViewById(R.id.target_level_picker_min120);
		mLevelPickerMin90 = findViewById(R.id.target_level_picker_min90);
		mLevelPickerMin60 = findViewById(R.id.target_level_picker_min60);
		mLevelPickerMin30 = findViewById(R.id.target_level_picker_min30);
		mLevelPickerMin15 = findViewById(R.id.target_level_picker_min15);
		mLevelPickerMin5 = findViewById(R.id.target_level_picker_min5);
		mImageViewMonthTarget = findViewById(R.id.imageview_month_target);
		mImageViewWeekTarget = findViewById(R.id.imageview_week_target);
		mImageViewDayTarget = findViewById(R.id.imageview_day_target);
		mImageViewMin120Target = findViewById(R.id.imageview_min120_target);
		mImageViewMin90Target = findViewById(R.id.imageview_min90_target);
		mImageViewMin60Target = findViewById(R.id.imageview_min60_target);
		mImageViewMin30Target = findViewById(R.id.imageview_min30_target);
		mImageViewMin15Target = findViewById(R.id.imageview_min15_target);
		mImageViewMin5Target = findViewById(R.id.imageview_min5_target);
		mButtonOk = findViewById(R.id.button_ok);
		mButtonCancel = findViewById(R.id.button_cancel);

		mTextViewLockedHint = findViewById(R.id.textview_locked_hint);
		mTextViewQuotaHint = findViewById(R.id.textview_quota_hint);
		mTextViewTradingHint = findViewById(R.id.textview_trading_hint);

		mTextViewHoldConsistencyHint = findViewById(R.id.textview_hold_consistency_hint);

		mLayoutLevelPickers = findViewById(R.id.layout_target_level_pickers);
		mLayoutMonthPicker = findViewById(R.id.layout_month_picker);
		mLayoutWeekPicker = findViewById(R.id.layout_week_picker);
		mLayoutDayPicker = findViewById(R.id.layout_day_picker);
		mLayoutMin120Picker = findViewById(R.id.layout_min120_picker);
		mLayoutMin90Picker = findViewById(R.id.layout_min90_picker);
		mLayoutMin60Picker = findViewById(R.id.layout_min60_picker);
		mLayoutMin30Picker = findViewById(R.id.layout_min30_picker);
		mLayoutMin15Picker = findViewById(R.id.layout_min15_picker);
		mLayoutMin5Picker = findViewById(R.id.layout_min5_picker);

		mLayoutStockNameCodeDisplay = findViewById(R.id.layout_stock_name_code_display);
		mLayoutStockNameCodeEdit = findViewById(R.id.layout_stock_name_code_edit);
		mTextViewDisplayStockName = findViewById(R.id.textview_display_stock_name);
		mTextViewDisplayStockCode = findViewById(R.id.textview_display_stock_code);

		mCheckBoxTarget.setOnClickListener(this);
		mEditTextStockName.setOnClickListener(this);
		mEditTextStockCode.setOnClickListener(this);
		mEditTextStockLocked.setOnClickListener(this);
		mEditTextStockQuota.setOnClickListener(this);
		mEditTextStockTrading.setOnClickListener(this);
		mImageViewMonthTarget.setOnClickListener(this);
		mImageViewWeekTarget.setOnClickListener(this);
		mImageViewDayTarget.setOnClickListener(this);
		mImageViewMin120Target.setOnClickListener(this);
		mImageViewMin90Target.setOnClickListener(this);
		mImageViewMin60Target.setOnClickListener(this);
		mImageViewMin30Target.setOnClickListener(this);
		mImageViewMin15Target.setOnClickListener(this);
		mImageViewMin5Target.setOnClickListener(this);
		mButtonOk.setOnClickListener(this);
		mButtonCancel.setOnClickListener(this);

		// 取消勾选 Target 时，清空三个波段单选框 + 三套 Level 清零
		mCheckBoxTarget.setOnCheckedChangeListener((buttonView, isChecked) -> {
			updateQuotaEditState(isChecked);

			if (!isChecked) {
				// 1) 三套 Level 全部清零（使用三参数重载，无副作用）
				clearAllTargetLevels();

				// 2) 清除短/中/长期单选框
				//    clearCheck() 会回调 RadioGroup 监听器，移除 FLAG_SHORT/MEDIUM/LONG
				mRadioGroupTerm.clearCheck();

				// 3) 兜底：确保三个波段 flag 全部移除（防止监听器未回调等版本差异）
				mStock.removeFlag(Stock.FLAG_SHORT);
				mStock.removeFlag(Stock.FLAG_MEDIUM);
				mStock.removeFlag(Stock.FLAG_LONG);

				// 4) 刷新 picker / net 文本 / 准星图标
				refreshLevelViews();
			}
		});

		mRadioGroupTerm.setOnCheckedChangeListener((group, checkedId) -> {
			if (checkedId == R.id.radio_short) {
				mStock.removeFlag(Stock.FLAG_MEDIUM);
				mStock.removeFlag(Stock.FLAG_LONG);
				mStock.addFlag(Stock.FLAG_SHORT);
			} else if (checkedId == R.id.radio_medium) {
				mStock.removeFlag(Stock.FLAG_SHORT);
				mStock.removeFlag(Stock.FLAG_LONG);
				mStock.addFlag(Stock.FLAG_MEDIUM);
			} else if (checkedId == R.id.radio_long) {
				mStock.removeFlag(Stock.FLAG_SHORT);
				mStock.removeFlag(Stock.FLAG_MEDIUM);
				mStock.addFlag(Stock.FLAG_LONG);
			} else {
				mStock.removeFlag(Stock.FLAG_SHORT);
				mStock.removeFlag(Stock.FLAG_MEDIUM);
				mStock.removeFlag(Stock.FLAG_LONG);
			}
			refreshLevelViews();
		});

		// 创建并添加Locked EditText的文本变化监听器
		mLockedTextWatcher = new TextWatcher() {
			@Override
			public void beforeTextChanged(CharSequence s, int start, int count, int after) {
			}

			@Override
			public void onTextChanged(CharSequence s, int start, int before, int count) {
			}

			@Override
			public void afterTextChanged(Editable s) {
				// 检查输入是否为100的整数倍
				validateLockedInput(s);
			}
		};

		mEditTextStockLocked.addTextChangedListener(mLockedTextWatcher);

		// 创建并添加配额EditText的文本变化监听器
		mQuotaTextWatcher = new TextWatcher() {
			@Override
			public void beforeTextChanged(CharSequence s, int start, int count, int after) {
			}

			@Override
			public void onTextChanged(CharSequence s, int start, int before, int count) {
			}

			@Override
			public void afterTextChanged(Editable s) {
				// 检查输入是否为100的整数倍
				validateQuotaInput(s);
			}
		};

		mEditTextStockQuota.addTextChangedListener(mQuotaTextWatcher);

		// 创建并添加Trading EditText的文本变化监听器
		mTradingTextWatcher = new TextWatcher() {
			@Override
			public void beforeTextChanged(CharSequence s, int start, int count, int after) {
			}

			@Override
			public void onTextChanged(CharSequence s, int start, int before, int count) {
			}

			@Override
			public void afterTextChanged(Editable s) {
				// 检查输入是否为100的整数倍
				validateTradingInput(s);
			}
		};

		mEditTextStockTrading.addTextChangedListener(mTradingTextWatcher);

		if (TextUtils.equals(mAction, Constant.ACTION_STOCK_EDIT)) {
			mLayoutStockNameCodeDisplay.setOnClickListener(this);
		}

		mEditTextStockCode.addTextChangedListener(new TextWatcher() {

			@Override
			public void afterTextChanged(Editable arg0) {

			}

			@Override
			public void beforeTextChanged(CharSequence arg0, int arg1,
			                              int arg2, int arg3) {

			}

			@Override
			public void onTextChanged(CharSequence s, int start, int before,
			                          int count) {
				if (TextUtils.equals(mAction, Constant.ACTION_STOCK_EDIT)) {
					return;
				}

				if ((s != null) && (s.length() > 0)) {
					if (s.toString().startsWith(Stock.CODE_PREFIX_0) || s.toString().startsWith(Stock.CODE_PREFIX_3)) {
						mStock.setClasses(Stock.CLASS_A);
						mStock.setSE(Stock.SE_SZ);
					} else if (s.toString().startsWith(Stock.CODE_PREFIX_5) || s.toString().startsWith(Stock.CODE_PREFIX_6)) {
						mStock.setClasses(Stock.CLASS_A);
						mStock.setSE(Stock.SE_SH);
					} else {
						mStock.setClasses(Stock.CLASS_I);
						mStock.setSE(Stock.SE_SH);
					}
					mStock.setCode(s.toString());
				}
			}
		});

		if (TextUtils.equals(mAction, Constant.ACTION_STOCK_NEW)) {
			setTitle(R.string.stock_insert);
			mStock.addFlag(Stock.FLAG_FAVORITE);
			// 去掉缺省为中期：新建时不默认任何波段
			mLayoutStockNameCodeDisplay.setVisibility(View.GONE);
			mLayoutStockNameCodeEdit.setVisibility(View.VISIBLE);
		} else if (TextUtils.equals(mAction, Constant.ACTION_STOCK_EDIT)) {
			setTitle(R.string.stock_edit);
			mEditTextStockCode.setEnabled(false);
			mStock.setId(mIntent.getLongExtra(Constant.EXTRA_STOCK_ID,
					DatabaseContract.INVALID_ID));
			mStockDatabaseManager.getStockById(mStock);
			mHoldA = mStockDatabaseManager.getStockDealBuy(mStock, Stock.ACCOUNT_A);
			mHoldB = mStockDatabaseManager.getStockDealBuy(mStock, Stock.ACCOUNT_B);
			mHoldC = mStockDatabaseManager.getStockDealBuy(mStock, Stock.ACCOUNT_C);

			// 检查持仓一致性
			checkHoldConsistency();

			if (mHoldB > 0 || mHoldC > 0) {
				findViewById(R.id.layout_stock_hold_account).setVisibility(View.VISIBLE);
			}
			calculateDividends();
			updateAccountViews();

			mStockDatabaseManager.getStockTrendMap(mStock, mStock.getStockTrendMap());
			mLayoutStockNameCodeDisplay.setVisibility(View.VISIBLE);
			mLayoutStockNameCodeEdit.setVisibility(View.GONE);
			mTextViewDisplayStockName.setText(mStock.getName());
			mTextViewDisplayStockCode.setText(mStock.getCode());
		}
	}

	/**
	 * 将 SHORT / MEDIUM / LONG 三套所有周期的 Target Level 全部清零。
	 * 使用 setTargetLevel(period, level, flag) 三参数重载，
	 * 直接指定波段，不依赖也不改变当前 flag，无副作用。
	 */
	private void clearAllTargetLevels() {
		final int[] flags = { Stock.FLAG_SHORT, Stock.FLAG_MEDIUM, Stock.FLAG_LONG };
		for (int flag : flags) {
			for (String period : Period.PERIODS) {
				mStock.setTargetLevel(period, StockTrend.LEVEL_NONE, flag);
			}
		}
	}

	/**
	 * 返回当前波段对应的 flag；无任何波段时返回 FLAG_NONE。
	 */
	private int getCurrentTermFlag() {
		if (mStock.hasFlag(Stock.FLAG_SHORT)) return Stock.FLAG_SHORT;
		if (mStock.hasFlag(Stock.FLAG_MEDIUM)) return Stock.FLAG_MEDIUM;
		if (mStock.hasFlag(Stock.FLAG_LONG)) return Stock.FLAG_LONG;
		return Stock.FLAG_NONE;
	}

	/**
	 * 检查持仓数量与分账户总和是否一致
	 */
	private void checkHoldConsistency() {
		long totalAccountHold = mHoldA + mHoldB + mHoldC;
		long mainHold = mStock.getHold();

		// 计算差值
		long diff = Math.abs(mainHold - totalAccountHold);

		if (diff != 0) {
			// 显示提示
			mTextViewHoldConsistencyHint.setVisibility(View.VISIBLE);

			// 计算差值百分比
			double diffPercentage = 0;
			if (mainHold > 0) {
				diffPercentage = (double) diff / mainHold * 100;
			}

			// 设置提示文字
			if (mainHold > totalAccountHold) {
				// 主持仓大于分账户总和
				mTextViewHoldConsistencyHint.setText(String.format(Locale.getDefault(),
						"持仓不一致: 主持仓(%d) > 分账户总和(%d) 差值: %d (%.2f%%)",
						mainHold, totalAccountHold, diff, diffPercentage));
			} else if (mainHold < totalAccountHold) {
				// 主持仓小于分账户总和
				mTextViewHoldConsistencyHint.setText(String.format(Locale.getDefault(),
						"持仓不一致: 主持仓(%d) < 分账户总和(%d) 差值: %d (%.2f%%)",
						mainHold, totalAccountHold, diff, diffPercentage));
			}
		} else {
			// 隐藏提示
			mTextViewHoldConsistencyHint.setVisibility(View.GONE);
		}
	}

	/**
	 * 检查Locked输入是否为100的整数倍
	 */
	private void validateLockedInput(Editable s) {
		if (TextUtils.isEmpty(s)) {
			// 隐藏提示
			mTextViewLockedHint.setVisibility(View.GONE);
			return;
		}

		try {
			String input = s.toString();
			long value = Long.parseLong(input);

			// 检查是否为100的整数倍
			if (value % 100 != 0) {
				// 显示提示文字，并提示最接近的100的整数倍
				long nearestMultiple = Math.round(value / 100.0) * 100;
				if (nearestMultiple < 0) nearestMultiple = 0;

				mTextViewLockedHint.setVisibility(View.VISIBLE);
				mTextViewLockedHint.setText(String.format(Locale.getDefault(),
						"Locked必须是100的整数倍 (建议: %d)", nearestMultiple));
			} else {
				// 隐藏提示文字
				mTextViewLockedHint.setVisibility(View.GONE);
			}
		} catch (NumberFormatException e) {
			// 如果不是数字，显示错误提示
			mTextViewLockedHint.setVisibility(View.VISIBLE);
			mTextViewLockedHint.setText("请输入有效的数字");
		}
	}

	/**
	 * 检查配额输入是否为100的整数倍
	 */
	private void validateQuotaInput(Editable s) {
		if (TextUtils.isEmpty(s)) {
			// 隐藏提示
			mTextViewQuotaHint.setVisibility(View.GONE);
			return;
		}

		try {
			String input = s.toString();
			long value = Long.parseLong(input);

			// 检查是否为100的整数倍
			if (value % 100 != 0) {
				// 显示提示文字，并提示最接近的100的整数倍
				long nearestMultiple = Math.round(value / 100.0) * 100;
				if (nearestMultiple < 0) nearestMultiple = 0;

				mTextViewQuotaHint.setVisibility(View.VISIBLE);
				mTextViewQuotaHint.setText(String.format(Locale.getDefault(),
						"配额必须是100的整数倍 (建议: %d)", nearestMultiple));
			} else {
				// 隐藏提示文字
				mTextViewQuotaHint.setVisibility(View.GONE);
			}
		} catch (NumberFormatException e) {
			// 如果不是数字，显示错误提示
			mTextViewQuotaHint.setVisibility(View.VISIBLE);
			mTextViewQuotaHint.setText("请输入有效的数字");
		}
	}

	/**
	 * 检查Trading输入是否为100的整数倍
	 */
	private void validateTradingInput(Editable s) {
		if (TextUtils.isEmpty(s)) {
			// 隐藏提示
			mTextViewTradingHint.setVisibility(View.GONE);
			return;
		}

		try {
			String input = s.toString();
			long value = Long.parseLong(input);

			// 检查是否为100的整数倍
			if (value % 100 != 0) {
				// 显示提示文字，并提示最接近的100的整数倍
				long nearestMultiple = Math.round(value / 100.0) * 100;
				if (nearestMultiple < 0) nearestMultiple = 0;

				mTextViewTradingHint.setVisibility(View.VISIBLE);
				mTextViewTradingHint.setText(String.format(Locale.getDefault(),
						"Trading必须是100的整数倍 (建议: %d)", nearestMultiple));
			} else {
				// 隐藏提示文字
				mTextViewTradingHint.setVisibility(View.GONE);
			}
		} catch (NumberFormatException e) {
			// 如果不是数字，显示错误提示
			mTextViewTradingHint.setVisibility(View.VISIBLE);
			mTextViewTradingHint.setText("请输入有效的数字");
		}
	}

	/**
	 * 根据Target复选框状态更新Quota的可编辑状态
	 */
	private void updateQuotaEditState(boolean isTargetChecked) {
		mIsQuotaEditable = isTargetChecked;

		mEditTextStockLocked.setEnabled(isTargetChecked);
		mEditTextStockQuota.setEnabled(isTargetChecked);
		mEditTextStockTrading.setEnabled(isTargetChecked);

		// 更新显示样式
		if (isTargetChecked) {
			// Target勾选时，显示正常颜色和背景
			mEditTextStockLocked.setTextColor(Color.BLACK);
			mEditTextStockLocked.setBackgroundResource(android.R.drawable.editbox_background_normal);

			mEditTextStockQuota.setTextColor(Color.BLACK);
			mEditTextStockQuota.setBackgroundResource(android.R.drawable.editbox_background_normal);

			mEditTextStockTrading.setTextColor(Color.BLACK);
			mEditTextStockTrading.setBackgroundResource(android.R.drawable.editbox_background_normal);

			// 检查当前Locked值是否符合要求
			try {
				String lockedText = mEditTextStockLocked.getText().toString();
				if (!TextUtils.isEmpty(lockedText)) {
					long locked = Long.parseLong(lockedText);
					if (locked % 100 != 0) {
						mTextViewLockedHint.setVisibility(View.VISIBLE);
						mTextViewLockedHint.setText(String.format(Locale.getDefault(),
								"Locked必须是100的整数倍 (建议: %d)", Math.round(locked / 100.0) * 100));
					} else {
						mTextViewLockedHint.setVisibility(View.GONE);
					}
				}
			} catch (Exception e) {
				mTextViewLockedHint.setVisibility(View.GONE);
			}

			// 检查当前配额值是否符合要求
			try {
				String quotaText = mEditTextStockQuota.getText().toString();
				if (!TextUtils.isEmpty(quotaText)) {
					long quota = Long.parseLong(quotaText);
					if (quota % 100 != 0) {
						mTextViewQuotaHint.setVisibility(View.VISIBLE);
						mTextViewQuotaHint.setText(String.format(Locale.getDefault(),
								"配额必须是100的整数倍 (建议: %d)", Math.round(quota / 100.0) * 100));
					} else {
						mTextViewQuotaHint.setVisibility(View.GONE);
					}
				}

				// 检查当前Trading值是否符合要求
				String tradingText = mEditTextStockTrading.getText().toString();
				if (!TextUtils.isEmpty(tradingText)) {
					long trading = Long.parseLong(tradingText);
					if (trading % 100 != 0) {
						mTextViewTradingHint.setVisibility(View.VISIBLE);
						mTextViewTradingHint.setText(String.format(Locale.getDefault(),
								"Trading必须是100的整数倍 (建议: %d)", Math.round(trading / 100.0) * 100));
					} else {
						mTextViewTradingHint.setVisibility(View.GONE);
					}
				}
			} catch (Exception e) {
				mTextViewQuotaHint.setVisibility(View.GONE);
				mTextViewTradingHint.setVisibility(View.GONE);
			}
		} else {
			// Target未勾选时，显示灰色表示不可编辑
			mEditTextStockLocked.setTextColor(Color.GRAY);
			mEditTextStockLocked.setBackgroundResource(android.R.drawable.editbox_background);

			mEditTextStockQuota.setTextColor(Color.GRAY);
			mEditTextStockQuota.setBackgroundResource(android.R.drawable.editbox_background);

			mEditTextStockTrading.setTextColor(Color.GRAY);
			mEditTextStockTrading.setBackgroundResource(android.R.drawable.editbox_background);

			// 隐藏提示文字
			mTextViewLockedHint.setVisibility(View.GONE);
			mTextViewQuotaHint.setVisibility(View.GONE);
			mTextViewTradingHint.setVisibility(View.GONE);

			mEditTextStockLocked.removeTextChangedListener(mLockedTextWatcher);
			mEditTextStockLocked.addTextChangedListener(mLockedTextWatcher);

			mEditTextStockQuota.removeTextChangedListener(mQuotaTextWatcher);
			mEditTextStockQuota.addTextChangedListener(mQuotaTextWatcher);

			mEditTextStockTrading.removeTextChangedListener(mTradingTextWatcher);
			mEditTextStockTrading.addTextChangedListener(mTradingTextWatcher);
		}
	}

	private void calculateDividends() {
		double dividendInYear = mStock.getDividendInYear() / 10.0;

		mDividendA = mHoldA * dividendInYear;
		mDividendB = mHoldB * dividendInYear;
		mDividendC = mHoldC * dividendInYear;

		// 更新分红显示
		updateDividendViews();
	}

	/**
	 * 更新分红显示
	 */
	private void updateDividendViews() {
		String dividendFormat = "%.2f";
		mTextViewStockDividendAValue.setText(String.format(Locale.getDefault(), dividendFormat, mDividendA));
		mTextViewStockDividendBValue.setText(String.format(Locale.getDefault(), dividendFormat, mDividendB));
		mTextViewStockDividendCValue.setText(String.format(Locale.getDefault(), dividendFormat, mDividendC));

		if (mDividendA > 0) {
			mTextViewStockDividendAValue.setTextColor(Color.RED);
		} else {
			mTextViewStockDividendAValue.setTextColor(Color.BLACK);
		}

		if (mDividendB > 0) {
			mTextViewStockDividendBValue.setTextColor(Color.RED);
		} else {
			mTextViewStockDividendBValue.setTextColor(Color.BLACK);
		}

		if (mDividendC > 0) {
			mTextViewStockDividendCValue.setTextColor(Color.RED);
		} else {
			mTextViewStockDividendCValue.setTextColor(Color.BLACK);
		}
	}

	private void updateAccountViews() {
		mTextViewStockAccountAValue.setText(String.valueOf(mHoldA));
		mTextViewStockAccountBValue.setText(String.valueOf(mHoldB));
		mTextViewStockAccountCValue.setText(String.valueOf(mHoldC));

		// 更新分红显示
		updateDividendViews();
	}

	/**
	 * 确保Locked值是100的整数倍
	 */
	private long ensureLockedMultipleOf100(long value) {
		// 如果已经是100的整数倍，直接返回
		if (value % 100 == 0) {
			return value;
		}

		// 如果不是100的整数倍，调整为最接近的100的整数倍
		return Math.round(value / 100.0) * 100;
	}

	/**
	 * 确保配额值是100的整数倍
	 */
	private long ensureQuotaMultipleOf100(long value) {
		// 如果已经是100的整数倍，直接返回
		if (value % 100 == 0) {
			return value;
		}

		// 如果不是100的整数倍，调整为最接近的100的整数倍
		return Math.round(value / 100.0) * 100;
	}

	/**
	 * 确保Trading值是100的整数倍
	 */
	private long ensureTradingMultipleOf100(long value) {
		// 如果已经是100的整数倍，直接返回
		if (value % 100 == 0) {
			return value;
		}

		// 如果不是100的整数倍，调整为最接近的100的整数倍
		return Math.round(value / 100.0) * 100;
	}

	private void setupLevelPickers() {
		mLevelPickerMonth.setMinValue(StockTrend.LEVEL_NONE);
		mLevelPickerMonth.setMaxValue(StockTrend.LEVEL_TREND_LINE);
		mLevelPickerMonth.setTargetValue(mStock.getTargetLevel(Period.MONTH));

		mLevelPickerWeek.setMinValue(StockTrend.LEVEL_NONE);
		mLevelPickerWeek.setMaxValue(StockTrend.LEVEL_TREND_LINE);
		mLevelPickerWeek.setTargetValue(mStock.getTargetLevel(Period.WEEK));

		mLevelPickerDay.setMinValue(StockTrend.LEVEL_NONE);
		mLevelPickerDay.setMaxValue(StockTrend.LEVEL_TREND_LINE);
		mLevelPickerDay.setTargetValue(mStock.getTargetLevel(Period.DAY));

		mLevelPickerMin120.setMinValue(StockTrend.LEVEL_NONE);
		mLevelPickerMin120.setMaxValue(StockTrend.LEVEL_TREND_LINE);
		mLevelPickerMin120.setTargetValue(mStock.getTargetLevel(Period.MIN120));

		mLevelPickerMin90.setMinValue(StockTrend.LEVEL_NONE);
		mLevelPickerMin90.setMaxValue(StockTrend.LEVEL_TREND_LINE);
		mLevelPickerMin90.setTargetValue(mStock.getTargetLevel(Period.MIN90));

		mLevelPickerMin60.setMinValue(StockTrend.LEVEL_NONE);
		mLevelPickerMin60.setMaxValue(StockTrend.LEVEL_TREND_LINE);
		mLevelPickerMin60.setTargetValue(mStock.getTargetLevel(Period.MIN60));

		mLevelPickerMin30.setMinValue(StockTrend.LEVEL_NONE);
		mLevelPickerMin30.setMaxValue(StockTrend.LEVEL_TREND_LINE);
		mLevelPickerMin30.setTargetValue(mStock.getTargetLevel(Period.MIN30));

		mLevelPickerMin15.setMinValue(StockTrend.LEVEL_NONE);
		mLevelPickerMin15.setMaxValue(StockTrend.LEVEL_TREND_LINE);
		mLevelPickerMin15.setTargetValue(mStock.getTargetLevel(Period.MIN15));

		mLevelPickerMin5.setMinValue(StockTrend.LEVEL_NONE);
		mLevelPickerMin5.setMaxValue(StockTrend.LEVEL_TREND_LINE);
		mLevelPickerMin5.setTargetValue(mStock.getTargetLevel(Period.MIN5));

		setupLevelPickerListener(mLevelPickerMonth, Period.MONTH, mTextViewMonthNet, mImageViewMonthTarget);
		setupLevelPickerListener(mLevelPickerWeek, Period.WEEK, mTextViewWeekNet, mImageViewWeekTarget);
		setupLevelPickerListener(mLevelPickerDay, Period.DAY, mTextViewDayNet, mImageViewDayTarget);
		setupLevelPickerListener(mLevelPickerMin120, Period.MIN120, mTextViewMin120Net, mImageViewMin120Target);
		setupLevelPickerListener(mLevelPickerMin90, Period.MIN90, mTextViewMin90Net, mImageViewMin90Target);
		setupLevelPickerListener(mLevelPickerMin60, Period.MIN60, mTextViewMin60Net, mImageViewMin60Target);
		setupLevelPickerListener(mLevelPickerMin30, Period.MIN30, mTextViewMin30Net, mImageViewMin30Target);
		setupLevelPickerListener(mLevelPickerMin15, Period.MIN15, mTextViewMin15Net, mImageViewMin15Target);
		setupLevelPickerListener(mLevelPickerMin5, Period.MIN5, mTextViewMin5Net, mImageViewMin5Target);
	}

	private void setupLevelPickerListener(LevelPicker picker, final String period,
	                                      final TextView netTextView, final ImageView targetImageView) {
		if (picker == null) {
			return;
		}
		picker.setOnValueChangedListener(new android.widget.NumberPicker.OnValueChangeListener() {
			@Override
			public void onValueChange(android.widget.NumberPicker numberPicker, int oldVal, int newVal) {
				updateNetTextView(period, newVal, netTextView);
				updateTargetImageView(period, newVal, targetImageView);
			}
		});
	}

	private void updateNetTextView(String period, int level, TextView netTextView) {
		StockTrend stockTrend = mStock.getStockTrend(period, level);
		if (stockTrend != null) {
			setNetTextView(netTextView, stockTrend.getNextNet());
		} else {
			setNetTextView(netTextView, 0);
		}
	}

	private void updateTargetImageView(String period, int currentLevel, ImageView targetImageView) {
		int target = mStock.getTargetLevel(period);
		if (target > StockTrend.LEVEL_NONE && target == currentLevel) {
			targetImageView.setImageResource(R.drawable.ic_crosshair_checked);
		} else {
			targetImageView.setImageResource(R.drawable.ic_crosshair_unchecked);
		}
	}

	void updateView() {
		boolean isTargetChecked = mStock.hasFlag(Stock.FLAG_TARGET);
		mCheckBoxTarget.setChecked(isTargetChecked);

		boolean isShort = mStock.hasFlag(Stock.FLAG_SHORT);
		boolean isMedium = mStock.hasFlag(Stock.FLAG_MEDIUM);
		boolean isLong = mStock.hasFlag(Stock.FLAG_LONG);
		if (isShort) {
			mRadioGroupTerm.check(R.id.radio_short);
		} else if (isMedium) {
			mRadioGroupTerm.check(R.id.radio_medium);
		} else if (isLong) {
			mRadioGroupTerm.check(R.id.radio_long);
		} else {
			// 去掉缺省为长期的初始化设置：无波段时不选中任何单选框
			mRadioGroupTerm.clearCheck();
		}

		// 根据Target状态更新Quota的显示状态
		updateQuotaEditState(isTargetChecked);

		mEditTextStockName.setText(mStock.getName());
		mEditTextStockCode.setText(mStock.getCode());

		// 设置 Locked 的值（确保是100的整数倍）
		long lockedValue = mStock.getLocked();
		lockedValue = ensureLockedMultipleOf100(lockedValue);
		mEditTextStockLocked.removeTextChangedListener(mLockedTextWatcher);
		mEditTextStockLocked.setText(String.valueOf(lockedValue));
		mEditTextStockLocked.addTextChangedListener(mLockedTextWatcher);

		// 设置配额的值（确保是100的整数倍）
		long quotaValue = mStock.getQuota();
		quotaValue = ensureQuotaMultipleOf100(quotaValue);
		mEditTextStockQuota.removeTextChangedListener(mQuotaTextWatcher);
		mEditTextStockQuota.setText(String.valueOf(quotaValue));
		mEditTextStockQuota.addTextChangedListener(mQuotaTextWatcher);

		// 设置Trading的值（确保是100的整数倍）
		long tradingValue = mStock.getTrading();
		tradingValue = ensureTradingMultipleOf100(tradingValue);
		mEditTextStockTrading.removeTextChangedListener(mTradingTextWatcher);
		mEditTextStockTrading.setText(String.valueOf(tradingValue));
		mEditTextStockTrading.addTextChangedListener(mTradingTextWatcher);

		mTextViewStockTeeValue.setText(String.format(Locale.getDefault(), "%.2f", mStock.getTee()));

		mTextViewStockHoldValue.setText(String.valueOf(mStock.getHold()));

		String yieldValue = String.format(Locale.getDefault(), "%.2f%%", mStock.getYield());
		mTextViewStockYieldValue.setText(yieldValue);
		if (mStock.getYield() > 0) {
			mTextViewStockYieldValue.setTextColor(Color.RED);
		} else {
			mTextViewStockYieldValue.setTextColor(Color.BLACK);
		}

		String bonusValue = String.format(Locale.getDefault(), "%.2f", mStock.getBonus());
		mTextViewStockBonusValue.setText(bonusValue);
		if (mStock.getBonus() > 0) {
			mTextViewStockBonusValue.setTextColor(Color.RED);
		} else {
			mTextViewStockBonusValue.setTextColor(Color.BLACK);
		}

		// 检查持仓一致性（在编辑模式下）
		if (TextUtils.equals(mAction, Constant.ACTION_STOCK_EDIT)) {
			checkHoldConsistency();
		}

		// 更新账户和分红显示
		if (mHoldA > 0 || mHoldB > 0 || mHoldC > 0) {
			calculateDividends();
			updateAccountViews();
		}

		refreshLevelViews();

		updateLevelPickerVisibility();
		if (TextUtils.equals(mAction, Constant.ACTION_STOCK_EDIT)) {
			mTextViewDisplayStockName.setText(mStock.getName());
			mTextViewDisplayStockCode.setText(mStock.getCode());
		}
	}

	private void updateLevelPickerVisibility() {
		mLayoutMonthPicker.setVisibility(Setting.getPeriod(Period.MONTH) ? View.VISIBLE : View.GONE);
		mLayoutWeekPicker.setVisibility(Setting.getPeriod(Period.WEEK) ? View.VISIBLE : View.GONE);
		mLayoutDayPicker.setVisibility(Setting.getPeriod(Period.DAY) ? View.VISIBLE : View.GONE);
		mLayoutMin120Picker.setVisibility(Setting.getPeriod(Period.MIN120) ? View.VISIBLE : View.GONE);
		mLayoutMin90Picker.setVisibility(Setting.getPeriod(Period.MIN90) ? View.VISIBLE : View.GONE);
		mLayoutMin60Picker.setVisibility(Setting.getPeriod(Period.MIN60) ? View.VISIBLE : View.GONE);
		mLayoutMin30Picker.setVisibility(Setting.getPeriod(Period.MIN30) ? View.VISIBLE : View.GONE);
		mLayoutMin15Picker.setVisibility(Setting.getPeriod(Period.MIN15) ? View.VISIBLE : View.GONE);
		mLayoutMin5Picker.setVisibility(Setting.getPeriod(Period.MIN5) ? View.VISIBLE : View.GONE);

		boolean hasVisiblePeriod = Setting.getPeriod(Period.MONTH) ||
				Setting.getPeriod(Period.WEEK) ||
				Setting.getPeriod(Period.DAY) ||
				Setting.getPeriod(Period.MIN120) ||
				Setting.getPeriod(Period.MIN90) ||
				Setting.getPeriod(Period.MIN60) ||
				Setting.getPeriod(Period.MIN30) ||
				Setting.getPeriod(Period.MIN15) ||
				Setting.getPeriod(Period.MIN5);
		mLayoutLevelPickers.setVisibility(hasVisiblePeriod ? View.VISIBLE : View.GONE);
	}

	void setNetTextView(TextView textView, double nextNet) {
		if (textView == null) {
			return;
		}
		textView.setText(String.valueOf(nextNet));
		textView.setTextColor(nextNet > 0 ? Color.RED : Color.BLACK);
	}

	@Override
	public boolean onCreateOptionsMenu(Menu menu) {
		getMenuInflater().inflate(R.menu.stock_deal_edit, menu);
		return super.onCreateOptionsMenu(menu);
	}

	@Override
	public void onClick(@NonNull View view) {
		int viewId = view.getId();

		switch (viewId) {
			case R.id.layout_stock_name_code_display:
				if (TextUtils.equals(mAction, Constant.ACTION_STOCK_EDIT)) {
					openStockUrl();
				}
				break;

			case R.id.checkbox_target:
				break;

			case R.id.imageview_month_target:
				toggleTargetImageView(Period.MONTH, mLevelPickerMonth.getValue(), mImageViewMonthTarget);
				break;

			case R.id.imageview_week_target:
				toggleTargetImageView(Period.WEEK, mLevelPickerWeek.getValue(), mImageViewWeekTarget);
				break;

			case R.id.imageview_day_target:
				toggleTargetImageView(Period.DAY, mLevelPickerDay.getValue(), mImageViewDayTarget);
				break;

			case R.id.imageview_min120_target:
				toggleTargetImageView(Period.MIN120, mLevelPickerMin120.getValue(), mImageViewMin120Target);
				break;

			case R.id.imageview_min90_target:
				toggleTargetImageView(Period.MIN90, mLevelPickerMin90.getValue(), mImageViewMin90Target);
				break;

			case R.id.imageview_min60_target:
				toggleTargetImageView(Period.MIN60, mLevelPickerMin60.getValue(), mImageViewMin60Target);
				break;

			case R.id.imageview_min30_target:
				toggleTargetImageView(Period.MIN30, mLevelPickerMin30.getValue(), mImageViewMin30Target);
				break;

			case R.id.imageview_min15_target:
				toggleTargetImageView(Period.MIN15, mLevelPickerMin15.getValue(), mImageViewMin15Target);
				break;

			case R.id.imageview_min5_target:
				toggleTargetImageView(Period.MIN5, mLevelPickerMin5.getValue(), mImageViewMin5Target);
				break;

			case R.id.button_ok:
				// 如果是编辑模式，检查持仓一致性
				if (TextUtils.equals(mAction, Constant.ACTION_STOCK_EDIT)) {
					long totalAccountHold = mHoldA + mHoldB + mHoldC;
					long mainHold = mStock.getHold();

					if (totalAccountHold != mainHold) {
						// 显示提示但不阻止保存
						mTextViewHoldConsistencyHint.setVisibility(View.VISIBLE);
						long diff = Math.abs(mainHold - totalAccountHold);
						double diffPercentage = mainHold > 0 ? (double) diff / mainHold * 100 : 0;

						mTextViewHoldConsistencyHint.setText(String.format(Locale.getDefault(),
								"持仓不一致: 主持仓(%d) ≠ 分账户总和(%d) 差值: %d (%.2f%%)",
								mainHold, totalAccountHold, diff, diffPercentage));

						// 可以添加一个Toast提示用户检查
						Toast.makeText(this, "请注意：持仓数量与分账户总和不一致", Toast.LENGTH_SHORT).show();
					}
				}

				if (mCheckBoxTarget.isChecked()) {
					mStock.addFlag(Stock.FLAG_TARGET);

					// 保存Locked值（确保是100的整数倍）
					try {
						String lockedText = mEditTextStockLocked.getText().toString();
						if (!TextUtils.isEmpty(lockedText)) {
							long locked = Long.parseLong(lockedText);

							// 检查是否为100的整数倍
							if (locked % 100 != 0) {
								// 显示提示并返回，不保存
								mTextViewLockedHint.setVisibility(View.VISIBLE);
								mTextViewLockedHint.setText(String.format(Locale.getDefault(),
										"Locked必须是100的整数倍 (建议: %d)", Math.round(locked / 100.0) * 100));
								Toast.makeText(this, "请修正Locked值", Toast.LENGTH_SHORT).show();
								return; // 不保存，返回
							}

							locked = ensureLockedMultipleOf100(locked);
							mStock.setLocked(locked);
						}
					} catch (Exception e) {
						e.printStackTrace();
					}

					// 保存配额值（确保是100的整数倍）
					try {
						String quotaText = mEditTextStockQuota.getText().toString();
						if (!TextUtils.isEmpty(quotaText)) {
							long quota = Long.parseLong(quotaText);

							// 检查是否为100的整数倍
							if (quota % 100 != 0) {
								// 显示提示并返回，不保存
								mTextViewQuotaHint.setVisibility(View.VISIBLE);
								mTextViewQuotaHint.setText(String.format(Locale.getDefault(),
										"配额必须是100的整数倍 (建议: %d)", Math.round(quota / 100.0) * 100));
								Toast.makeText(this, "请修正配额值", Toast.LENGTH_SHORT).show();
								return; // 不保存，返回
							}

							quota = ensureQuotaMultipleOf100(quota);
							mStock.setQuota(quota);
						}
					} catch (Exception e) {
						e.printStackTrace();
					}

					// 保存Trading值（确保是100的整数倍）
					try {
						String tradingText = mEditTextStockTrading.getText().toString();
						if (!TextUtils.isEmpty(tradingText)) {
							long trading = Long.parseLong(tradingText);

							// 检查是否为100的整数倍
							if (trading % 100 != 0) {
								// 显示提示并返回，不保存
								mTextViewTradingHint.setVisibility(View.VISIBLE);
								mTextViewTradingHint.setText(String.format(Locale.getDefault(),
										"Trading必须是100的整数倍 (建议: %d)", Math.round(trading / 100.0) * 100));
								Toast.makeText(this, "请修正Trading值", Toast.LENGTH_SHORT).show();
								return; // 不保存，返回
							}

							trading = ensureTradingMultipleOf100(trading);
							mStock.setTrading(trading);
						}
					} catch (Exception e) {
						e.printStackTrace();
					}
				} else {
					mStock.removeFlag(Stock.FLAG_TARGET);
					mStock.setBuyProfit(0);
					mStock.setSellProfit(0);
				}

				if (mRadioShort.isChecked()) {
					mStock.removeFlag(Stock.FLAG_MEDIUM);
					mStock.removeFlag(Stock.FLAG_LONG);
					mStock.addFlag(Stock.FLAG_SHORT);
				} else if (mRadioMedium.isChecked()) {
					mStock.removeFlag(Stock.FLAG_SHORT);
					mStock.removeFlag(Stock.FLAG_LONG);
					mStock.addFlag(Stock.FLAG_MEDIUM);
				} else if (mRadioLong.isChecked()) {
					mStock.removeFlag(Stock.FLAG_SHORT);
					mStock.removeFlag(Stock.FLAG_MEDIUM);
					mStock.addFlag(Stock.FLAG_LONG);
				} else {
					mStock.removeFlag(Stock.FLAG_SHORT);
					mStock.removeFlag(Stock.FLAG_MEDIUM);
					mStock.removeFlag(Stock.FLAG_LONG);
				}

				String name = mEditTextStockName.getText().toString();
				String code = mEditTextStockCode.getText().toString();

				if (!TextUtils.isEmpty(name)) {
					mStock.setName(name);
				}

				if (!TextUtils.isEmpty(code) && code.length() == Stock.CODE_LENGTH) {
					mStock.setCode(code);
				} else {
					Toast.makeText(mContext, R.string.stock_code_empty,
							Toast.LENGTH_LONG).show();
					return;
				}

				if (TextUtils.equals(mAction, Constant.ACTION_STOCK_NEW)) {
					if (!mStockDatabaseManager.isStockExist(mStock)) {
						mStock.setCreated(Utility.getCurrentDateTimeString());
						Uri uri = mStockDatabaseManager.insertStock(mStock);
						mStockDatabaseManager.getStock(uri, mStock);
						mStockDatabaseManager.updateStock(mStock, mStock.getContentValuesEdit());
						Setting.setDownloadStockTimeMillis(mStock, 0);
						Setting.setDownloadStockDataTimeMillis(mStock, 0);
						mStockDataProvider.download(mStock);
					} else {
						mStockDatabaseManager.getStock(mStock);
						updateView();
						Toast.makeText(mContext, R.string.stock_exist,
								Toast.LENGTH_LONG).show();
						return;
					}
				} else if (TextUtils.equals(mAction, Constant.ACTION_STOCK_EDIT)) {
					mStock.setModified(Utility.getCurrentDateTimeString());
					mStockDatabaseManager.updateStock(mStock,
							mStock.getContentValuesEdit());
					mStockDataProvider.analyze(mStock);
				}
				mBackgroundHandler.downloadStockData(mStock);
				getIntent().putExtra(Constant.EXTRA_STOCK_ID, mStock.getId());
				setResult(RESULT_OK, getIntent());
				finish();
				break;

			case R.id.button_cancel:
				finish();
				break;

			default:
				break;
		}
	}

	private void openStockUrl() {
		String code = mEditTextStockCode.getText().toString();
		if (!TextUtils.isEmpty(code) && code.length() == Stock.CODE_LENGTH) {
			String url = mStock.getSeUrl();
			if (!TextUtils.isEmpty(url)) {
				try {
					Intent intent = new Intent(Intent.ACTION_VIEW);
					intent.setData(Uri.parse(url));
					startActivity(intent);
				} catch (Exception e) {
					e.printStackTrace();
				}
			}
		}
	}

	private void toggleTargetImageView(String period, int target, ImageView imageView) {
		// 无波段时直接返回：不提示、不改变图标、不写数据
		int flag = getCurrentTermFlag();
		if (flag == Stock.FLAG_NONE) {
			return;
		}

		LevelPicker picker = getLevelPickerByPeriod(period);

		if (isCrosshairIconShow(imageView)) {
			imageView.setImageResource(R.drawable.ic_crosshair_unchecked);
			mStock.setTargetLevel(period, StockTrend.LEVEL_NONE, flag);
			if (picker != null) {
				picker.setTargetValue(StockTrend.LEVEL_NONE);
			}
		} else {
			imageView.setImageResource(R.drawable.ic_crosshair_checked);
			mStock.setTargetLevel(period, target, flag);
			if (picker != null) {
				picker.setTargetValue(target);
			}
		}
	}

	private LevelPicker getLevelPickerByPeriod(String period) {
		switch (period) {
			case Period.MONTH:
				return mLevelPickerMonth;
			case Period.WEEK:
				return mLevelPickerWeek;
			case Period.DAY:
				return mLevelPickerDay;
			case Period.MIN120:
				return mLevelPickerMin120;
			case Period.MIN90:
				return mLevelPickerMin90;
			case Period.MIN60:
				return mLevelPickerMin60;
			case Period.MIN30:
				return mLevelPickerMin30;
			case Period.MIN15:
				return mLevelPickerMin15;
			case Period.MIN5:
				return mLevelPickerMin5;
			default:
				return null;
		}
	}

	private boolean isCrosshairIconShow(ImageView imageView) {
		try {
			return imageView.getDrawable().getConstantState().equals(
					getResources().getDrawable(R.drawable.ic_crosshair_checked).getConstantState());
		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}

	/**
	 * 按当前波段(SHORT/MEDIUM/LONG)刷新各周期的 LevelPicker、net文本与准星图标。
	 * 无当前波段时，一律显示 LEVEL_NONE（不触发 getTargetLevel(period) 的自动加 FLAG_LONG 副作用）。
	 */
	private void refreshLevelViews() {
		int flag = getCurrentTermFlag();
		boolean noTerm = (flag == Stock.FLAG_NONE);

		int monthLevel = noTerm ? StockTrend.LEVEL_NONE : mStock.getTargetLevel(Period.MONTH, flag);
		int weekLevel  = noTerm ? StockTrend.LEVEL_NONE : mStock.getTargetLevel(Period.WEEK, flag);
		int dayLevel   = noTerm ? StockTrend.LEVEL_NONE : mStock.getTargetLevel(Period.DAY, flag);
		int min120Level = noTerm ? StockTrend.LEVEL_NONE : mStock.getTargetLevel(Period.MIN120, flag);
		int min90Level = noTerm ? StockTrend.LEVEL_NONE : mStock.getTargetLevel(Period.MIN90, flag);
		int min60Level = noTerm ? StockTrend.LEVEL_NONE : mStock.getTargetLevel(Period.MIN60, flag);
		int min30Level = noTerm ? StockTrend.LEVEL_NONE : mStock.getTargetLevel(Period.MIN30, flag);
		int min15Level = noTerm ? StockTrend.LEVEL_NONE : mStock.getTargetLevel(Period.MIN15, flag);
		int min5Level  = noTerm ? StockTrend.LEVEL_NONE : mStock.getTargetLevel(Period.MIN5, flag);

		mLevelPickerMonth.setTargetValue(monthLevel);
		mLevelPickerWeek.setTargetValue(weekLevel);
		mLevelPickerDay.setTargetValue(dayLevel);
		mLevelPickerMin120.setTargetValue(min120Level);
		mLevelPickerMin90.setTargetValue(min90Level);
		mLevelPickerMin60.setTargetValue(min60Level);
		mLevelPickerMin30.setTargetValue(min30Level);
		mLevelPickerMin15.setTargetValue(min15Level);
		mLevelPickerMin5.setTargetValue(min5Level);

		mLevelPickerMonth.setValue(monthLevel);
		mLevelPickerWeek.setValue(weekLevel);
		mLevelPickerDay.setValue(dayLevel);
		mLevelPickerMin120.setValue(min120Level);
		mLevelPickerMin90.setValue(min90Level);
		mLevelPickerMin60.setValue(min60Level);
		mLevelPickerMin30.setValue(min30Level);
		mLevelPickerMin15.setValue(min15Level);
		mLevelPickerMin5.setValue(min5Level);

		mLevelPickerMonth.invalidate();
		mLevelPickerWeek.invalidate();
		mLevelPickerDay.invalidate();
		mLevelPickerMin120.invalidate();
		mLevelPickerMin90.invalidate();
		mLevelPickerMin60.invalidate();
		mLevelPickerMin30.invalidate();
		mLevelPickerMin15.invalidate();
		mLevelPickerMin5.invalidate();

		updateNetTextView(Period.MONTH, monthLevel, mTextViewMonthNet);
		updateNetTextView(Period.WEEK, weekLevel, mTextViewWeekNet);
		updateNetTextView(Period.DAY, dayLevel, mTextViewDayNet);
		updateNetTextView(Period.MIN120, min120Level, mTextViewMin120Net);
		updateNetTextView(Period.MIN90, min90Level, mTextViewMin90Net);
		updateNetTextView(Period.MIN60, min60Level, mTextViewMin60Net);
		updateNetTextView(Period.MIN30, min30Level, mTextViewMin30Net);
		updateNetTextView(Period.MIN15, min15Level, mTextViewMin15Net);
		updateNetTextView(Period.MIN5, min5Level, mTextViewMin5Net);

		updateTargetImageView(Period.MONTH, monthLevel, mImageViewMonthTarget);
		updateTargetImageView(Period.WEEK, weekLevel, mImageViewWeekTarget);
		updateTargetImageView(Period.DAY, dayLevel, mImageViewDayTarget);
		updateTargetImageView(Period.MIN120, min120Level, mImageViewMin120Target);
		updateTargetImageView(Period.MIN90, min90Level, mImageViewMin90Target);
		updateTargetImageView(Period.MIN60, min60Level, mImageViewMin60Target);
		updateTargetImageView(Period.MIN30, min30Level, mImageViewMin30Target);
		updateTargetImageView(Period.MIN15, min15Level, mImageViewMin15Target);
		updateTargetImageView(Period.MIN5, min5Level, mImageViewMin5Target);
	}
}