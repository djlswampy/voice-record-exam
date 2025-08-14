package com.example.voicerecordexam;

import android.content.Context;
import android.media.MediaRecorder;
import android.os.SystemClock;
import android.widget.Chronometer;

import java.io.IOException;

public class AudioRecorderManager {
    private MediaRecorder mediaRecorder;
    private String audioFilePath;
    private Context context;
    private boolean isRecording = false;

    public AudioRecorderManager(Context context, String audioFilePath) {
        this.context = context;
        this.audioFilePath = audioFilePath;
    }

    public void startRecording() {
        if (isRecording) {
            return;
        }

        mediaRecorder = new MediaRecorder(context);
        // 오디오 입력 소스를 기기의 마이크로 설정
        mediaRecorder.setAudioSource(MediaRecorder.AudioSource.MIC);
        // 출력 파일의 형식을 THREE_GPP로 설정
        mediaRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP);
        // 오디오 인코딩 방식을 AMR_NB로 설정
        mediaRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB);
        // 녹음된 오디오가 저장될 파일 경로를 설정
        mediaRecorder.setOutputFile(audioFilePath);


        try {
            mediaRecorder.prepare();
            mediaRecorder.start();
            isRecording = true;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void stopRecording() {
        if (isRecording) {
            mediaRecorder.stop();
            mediaRecorder.release();
            mediaRecorder = null;
            isRecording = false;
        }
    }

    public boolean isRecording() {
        return isRecording;
    }
}

