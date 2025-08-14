package com.example.voicerecordexam;

import android.content.Context;
import android.media.MediaPlayer;
import android.os.Handler;
import android.os.Looper;

import java.io.IOException;
import java.util.Locale;

public class AudioPlayerManager {
    private final String TAG = this.getClass().getSimpleName();
    private MediaPlayer mediaPlayer;
    private String audioFilePath;
    private boolean isPlaying = false;
    private Context context;
    private Handler handler= new Handler(Looper.getMainLooper());
    private Runnable updateTimeRunnable;

    public interface OnCompletePlayListener {
        void onCompleted();
    }

    public interface OnTimeUpdateListener {
        void onTimeUpdate(String currentTime, String totalTime);
    }

    private OnCompletePlayListener completeListener;
    private OnTimeUpdateListener timeUpdateListener;


    public AudioPlayerManager(OnCompletePlayListener completeListener, OnTimeUpdateListener timeUpdateListener, String audioFilePath) {
        this.completeListener = completeListener;
        this.timeUpdateListener = timeUpdateListener;
        this.audioFilePath = audioFilePath;
        updateTimeRunnable = new Runnable() {
            @Override
            public void run() {
                if (mediaPlayer != null && isPlaying) {
                    int currentPosition = mediaPlayer.getCurrentPosition();
                    int duration = mediaPlayer.getDuration();
                    updateTime(currentPosition, duration);
                    handler.postDelayed(this, 10); // 1초마다 업데이트
                }
            }
        };
    }

    public void play() {
        if (isPlaying) {
            return;
        }

        if (mediaPlayer == null) {
            mediaPlayer = new MediaPlayer();
            try {
                mediaPlayer.setDataSource(audioFilePath);
                mediaPlayer.prepare();
                mediaPlayer.setOnCompletionListener(mp -> {
                    // 재생 완료 시 필요한 UI 업데이트 작업 수행
                    isPlaying = false;
                    handler.removeCallbacks(updateTimeRunnable);
                    updateTime(mediaPlayer.getDuration(), mediaPlayer.getDuration());
                    completeListener.onCompleted();
                });
            } catch (IOException e) {
                e.printStackTrace();
                return;
            }
        }

        mediaPlayer.start();
        isPlaying = true;
        handler.post(updateTimeRunnable);

    }

    public void pause() {
        if (mediaPlayer != null && mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
            isPlaying = false;
        }
    }

    public void stop() {
        if (mediaPlayer != null) {
            mediaPlayer.stop();
            mediaPlayer.reset();
            isPlaying = false;
        }
    }

    public void seekTo(int position) {
        if (mediaPlayer != null) {
            mediaPlayer.seekTo(position);
        }
    }

    // getCurrentPosition() 메서드는 현재 재생 중인 위치를 밀리초 단위로 반환
    private int getCurrentPosition() {
        return mediaPlayer != null ? mediaPlayer.getCurrentPosition() : 0;
    }

    // getDuration() 메서드는 오디오 파일의 총 길이를 밀리초 단위로 반환
    private int getDuration() {
        return mediaPlayer != null ? mediaPlayer.getDuration() : 0;
    }

    public boolean isPlaying() {
        return isPlaying;
    }

    public void release() {
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
        }
        isPlaying = false;
        handler.removeCallbacks(updateTimeRunnable);

    }


    private void updateTime(int currentPosition, int duration) {
        String currentTime = formatTime(currentPosition);
        String totalTime = formatTime(duration);
        timeUpdateListener.onTimeUpdate(currentTime, totalTime);
    }

    private String formatTime(int milliseconds) {
        int seconds = milliseconds / 1000;
        int minutes = seconds / 60;
        seconds = seconds % 60;
        return String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
    }
}
