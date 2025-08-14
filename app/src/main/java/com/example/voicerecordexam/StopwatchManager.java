package com.example.voicerecordexam;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;

public class StopwatchManager {
    private long startTime = 0L;
    private long timeInMilliseconds = 0L;
    private long updatedTime = 0L;
    private long pausedTime = 0L;
    private boolean isRunning = false;
    private Handler handler;
    private UpdateTimeRunnable updateTimeRunnable;

    public interface OnTimeUpdatedListener {
        void onTimeUpdated(String time);
    }

    private OnTimeUpdatedListener listener;

    public StopwatchManager(OnTimeUpdatedListener listener) {
        this.listener = listener;
        handler = new Handler(Looper.getMainLooper());
        updateTimeRunnable = new UpdateTimeRunnable();
    }

    public void start() {
        if (!isRunning) {
            startTime = SystemClock.elapsedRealtime() - pausedTime;
            handler.post(updateTimeRunnable);
            isRunning = true;
        }
    }

    public void pause() {
        if (isRunning) {
            handler.removeCallbacks(updateTimeRunnable);
            pausedTime = SystemClock.elapsedRealtime() - startTime;
            isRunning = false;
        }
    }

    public void stop() {
        handler.removeCallbacks(updateTimeRunnable);
        startTime = 0L;
        timeInMilliseconds = 0L;
        updatedTime = 0L;
        pausedTime = 0L;
        isRunning = false;
//        updateDisplay();
    }

    private void updateDisplay() {
        updatedTime = timeInMilliseconds;
        int minutes = (int) (updatedTime / 60000);
        int seconds = (int) (updatedTime % 60000 / 1000);
        String timeString = String.format("%02d:%02d", minutes, seconds);
        listener.onTimeUpdated(timeString);
    }

    private class UpdateTimeRunnable implements Runnable {
        @Override
        public void run() {
            timeInMilliseconds = SystemClock.elapsedRealtime() - startTime;
            updateDisplay();
            // 10ms 후에 러너블 객체 다시 실행 (10ms마다 타이머 업데이트)
            handler.postDelayed(this, 10);
        }
    }
}
