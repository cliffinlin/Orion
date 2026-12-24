package com.android.orion.widget;

import android.content.Context;
import android.graphics.Color;
import android.media.MediaPlayer;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.os.Message;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.NumberPicker;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

public class LevelPicker extends NumberPicker {

    private static final String TAG = "LevelPicker";
    private static final int MSG_PLAY_SOUND = 1;

    private MediaPlayer mediaPlayer;
    private Handler soundHandler;

    private int lastPlayedValue = -1;

    private List<OnValueChangeListener> valueChangeListeners = new ArrayList<>();
    private boolean isSoundEnabled = true;

    private int targetValue = 0;
    private OnValueChangeListener externalValueChangeListener;

    private class SoundHandler extends Handler {
        SoundHandler(Looper looper) {
            super(looper);
        }

        @Override
        public void handleMessage(Message msg) {
            if (msg.what == MSG_PLAY_SOUND) {
                playSound();
            }
        }
    }

    public LevelPicker(Context context) {
        super(context);
        init();
    }

    public LevelPicker(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public LevelPicker(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setOnLongPressUpdateInterval(0);

        initMediaPlayer();

        soundHandler = new SoundHandler(Looper.getMainLooper());

        super.setOnValueChangedListener(new OnValueChangeListener() {
            @Override
            public void onValueChange(NumberPicker picker, int oldVal, int newVal) {

                updateTextColor(newVal);

                if (oldVal != newVal && isSoundEnabled) {
                    if (newVal != lastPlayedValue) {
                        lastPlayedValue = newVal;
                        sendPlayMessage();
                    } else {
                    }
                }

                for (OnValueChangeListener listener : valueChangeListeners) {
                    if (listener != null) {
                        listener.onValueChange(picker, oldVal, newVal);
                    }
                }

                if (externalValueChangeListener != null) {
                    externalValueChangeListener.onValueChange(picker, oldVal, newVal);
                }
            }
        });
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();

        switch (action) {
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                lastPlayedValue = -1;
                break;
        }

        try {
            Field field = NumberPicker.class.getDeclaredField("mInputText");
            field.setAccessible(true);
            EditText inputText = (EditText) field.get(this);

            if (inputText != null && inputText.isFocused()) {
                inputText.clearFocus();
            }
        } catch (Exception e) {
        }

        return super.onTouchEvent(event);
    }

    private void disableInputEditText() {
        try {
            Field field = NumberPicker.class.getDeclaredField("mInputText");
            field.setAccessible(true);
            EditText inputText = (EditText) field.get(this);

            if (inputText != null) {
                inputText.setClickable(false);
                inputText.setFocusable(false);
                inputText.setFocusableInTouchMode(false);
                inputText.setLongClickable(false);
                inputText.setCursorVisible(false);
                inputText.setSoundEffectsEnabled(false);

                inputText.setBackgroundColor(Color.TRANSPARENT);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                    inputText.setShowSoftInputOnFocus(false);
                }

                inputText.setOnTouchListener(new View.OnTouchListener() {
                    @Override
                    public boolean onTouch(View v, MotionEvent event) {
                        return true;
                    }
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public boolean onInterceptTouchEvent(MotionEvent event) {
        clearFocus();
        return super.onInterceptTouchEvent(event);
    }

    @Override
    public void addView(View child) {
        super.addView(child);
        updateView(child);
        disableChildView(child);
    }

    @Override
    public void addView(View child, int index, ViewGroup.LayoutParams params) {
        super.addView(child, index, params);
        updateView(child);
        disableChildView(child);
    }

    @Override
    public void addView(View child, ViewGroup.LayoutParams params) {
        super.addView(child, params);
        updateView(child);
        disableChildView(child);
    }

    private void disableChildView(View child) {
        if (child instanceof EditText) {
            EditText editText = (EditText) child;
            editText.setClickable(false);
            editText.setFocusable(false);
            editText.setFocusableInTouchMode(false);
            editText.setLongClickable(false);
            editText.setCursorVisible(false);

            editText.setOnTouchListener(new View.OnTouchListener() {
                @Override
                public boolean onTouch(View v, MotionEvent event) {
                    return true;
                }
            });

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
                editText.setShowSoftInputOnFocus(false);
            }
        }
    }

    @Override
    public void setValue(int value) {
        int oldValue = getValue();
        super.setValue(value);

        updateTextColor(value);

        if (oldValue != value) {
            for (OnValueChangeListener listener : valueChangeListeners) {
                if (listener != null) {
                    listener.onValueChange(this, oldValue, value);
                }
            }

            if (externalValueChangeListener != null) {
                externalValueChangeListener.onValueChange(this, oldValue, value);
            }
        }
    }

    @Override
    public void setOnValueChangedListener(OnValueChangeListener onValueChangedListener) {
        if (onValueChangedListener != null && !valueChangeListeners.contains(onValueChangedListener)) {
            valueChangeListeners.add(onValueChangedListener);
        }
        this.externalValueChangeListener = onValueChangedListener;
    }

    public void addOnValueChangedListener(OnValueChangeListener listener) {
        if (listener != null && !valueChangeListeners.contains(listener)) {
            valueChangeListeners.add(listener);
        }
    }

    public void removeOnValueChangedListener(OnValueChangeListener listener) {
        valueChangeListeners.remove(listener);
    }

    public void setTargetValue(int target) {
        this.targetValue = target;
        updateTextColor(getValue());
    }

    public int getTargetValue() {
        return targetValue;
    }

    private void updateTextColor(int currentValue) {
        if (currentValue > 0 && currentValue == targetValue) {
            setTextColor(Color.RED);
        } else {
            setTextColor(Color.BLACK);
        }

        updateAllChildViews();
    }

    private void updateAllChildViews() {
        for (int i = 0; i < getChildCount(); i++) {
            View child = getChildAt(i);
            if (child instanceof EditText) {
                EditText editText = (EditText) child;
                if (getValue() > 0 && getValue() == targetValue) {
                    editText.setTextColor(Color.RED);
                } else {
                    editText.setTextColor(Color.BLACK);
                }
            }
        }
    }

    public void setSoundEnabled(boolean enabled) {
        this.isSoundEnabled = enabled;
    }

    public boolean isSoundEnabled() {
        return isSoundEnabled;
    }

    private void initMediaPlayer() {
        try {
            int soundResourceId = getResources().getIdentifier("sound_picker", "raw", getContext().getPackageName());
            if (soundResourceId == 0) {
                isSoundEnabled = false;
                return;
            }

            mediaPlayer = MediaPlayer.create(getContext(), soundResourceId);
            if (mediaPlayer != null) {
                mediaPlayer.setVolume(0.3f, 0.3f);
            } else {
                isSoundEnabled = false;
            }
        } catch (Exception e) {
            e.printStackTrace();
            isSoundEnabled = false;
        }
    }

    private void sendPlayMessage() {
        if (soundHandler == null || mediaPlayer == null || !isSoundEnabled) return;

        soundHandler.removeMessages(MSG_PLAY_SOUND);
        soundHandler.sendEmptyMessage(MSG_PLAY_SOUND);
    }

    private void playSound() {
        if (mediaPlayer == null || !isSoundEnabled) {
            return;
        }

        try {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.seekTo(0);
            } else {
                mediaPlayer.start();
            }
        } catch (IllegalStateException e) {
            e.printStackTrace();
            reinitMediaPlayer();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void reinitMediaPlayer() {
        releaseMediaPlayer();
        initMediaPlayer();
    }

    private void releaseMediaPlayer() {
        if (mediaPlayer != null) {
            try {
                if (mediaPlayer.isPlaying()) {
                    mediaPlayer.stop();
                }
                mediaPlayer.release();
            } catch (Exception e) {
                e.printStackTrace();
            }
            mediaPlayer = null;
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        updateTextColor(getValue());
        disableInputEditText();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        releaseMediaPlayer();
        if (soundHandler != null) {
            soundHandler.removeCallbacksAndMessages(null);
        }
        valueChangeListeners.clear();
    }

    private void updateView(View view) {
        if (view instanceof EditText) {
            EditText editText = (EditText) view;
            if (getValue() > 0 && getValue() == targetValue) {
                editText.setTextColor(Color.RED);
            } else {
                editText.setTextColor(Color.BLACK);
            }
            editText.setTextSize(16);
        }
    }

    public void testSound() {
        if (soundHandler != null) {
            soundHandler.post(new Runnable() {
                @Override
                public void run() {
                    playSound();
                }
            });
        }
    }

    public void setSoundVolume(float volume) {
        if (mediaPlayer != null && volume >= 0.0f && volume <= 1.0f) {
            mediaPlayer.setVolume(volume, volume);
        }
    }
}