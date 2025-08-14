package com.example.voicerecordexam;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.content.pm.PackageManager;
import android.media.MediaPlayer;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Chronometer;
import android.widget.Toast;

import com.example.voicerecordexam.databinding.ActivityMainBinding;

import java.io.IOException;

public class MainActivity extends AppCompatActivity implements StopwatchManager.OnTimeUpdatedListener, AudioPlayerManager.OnCompletePlayListener, AudioPlayerManager.OnTimeUpdateListener {
    private ActivityMainBinding binding;
    private static final int PERMISSION_REQUEST_RECORD_AUDIO = 200;
    private String RECORD_STATE = "WAITING";
    private AudioPlayerManager audioPlayerManager;
    private AudioRecorderManager audioRecorderManager;
    private StopwatchManager stopwatchManager;
    private String audioFilePath;
    private final String TAG = this.getClass().getSimpleName();


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        View view = binding.getRoot();
        setContentView(view);

        stopwatchManager = new StopwatchManager(this);


        binding.ivRec.setOnClickListener(v -> {
            // 현재 상태가 WAITING인경우 녹음 시작
            if (RECORD_STATE.equals("WAITING")) {
                Log.d(TAG, "녹음 시작");

                // 권한 확인 및 요청
                checkAudioPermission();

                // UI 변경
                binding.ivRec.setImageResource(R.drawable.icon_stop);
                binding.tvRec.setVisibility(VISIBLE);
                RECORD_STATE = "RECORDING";
            } else if (RECORD_STATE.equals("RECORDING")) {
                Log.d(TAG, "녹음 종료");

                // UI 변경
                binding.ivRec.setImageResource(R.drawable.icon_play);
                binding.tvRec.setVisibility(GONE);
                binding.ivRetry.setVisibility(VISIBLE);
                binding.ivSend.setVisibility(VISIBLE);
                binding.tvPlayTime.setVisibility(VISIBLE);
                binding.tvDiv.setVisibility(VISIBLE);
                binding.tvSend.setVisibility(VISIBLE);
                binding.tvRetry.setVisibility(VISIBLE);

                audioRecorderManager.stopRecording();
                stopwatchManager.stop();

                RECORD_STATE = "FINISH";
            } else if (RECORD_STATE.equals("FINISH")) {
                Log.d(TAG, "녹음 재생");

                if (audioPlayerManager == null) {
                    audioPlayerManager = new AudioPlayerManager( this, this, audioFilePath);
                }

                if (audioPlayerManager.isPlaying()) { // 음성녹음이 재생중인 경우 pause 상태로 변경
                    // UI 변경
                    binding.ivRec.setImageResource(R.drawable.icon_play);

                    audioPlayerManager.pause();
                } else { // 음성녹음이 pause 상태인 경우 다시 재생
                    // UI 변경
                    binding.ivRec.setImageResource(R.drawable.icon_pause);

                    audioPlayerManager.play();
                }

            }
        });


        binding.ivRetry.setOnClickListener(v -> {
            resetRecord();
        });

        // TODO : 전송 버튼 클릭 이벤트 -! 해당 예제에서는 구현x

    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_RECORD_AUDIO) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                // 권한이 승인된 경우 녹음 시작
                Log.d(TAG, "onRequestPermissionsResult: 음성녹음 권한 승인");
                startRecording();
            } else {
                // 권한이 거부된 경우 사용자에게 알림
                Log.d(TAG, "onRequestPermissionsResult: 음성녹음 권한 거부");
                Toast.makeText(this, "음성 녹음 권한이 필요합니다.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onTimeUpdated(String time) {
        if (RECORD_STATE.equals("RECORDING")) { // 녹음증인 경우 tvRecTime 업데이트
            binding.tvRecTime.setText(time);
        } else if (RECORD_STATE.equals("FINISH")) { // 녹음된 음성메시지를 재생중인 경우 tvPlayTime 업데이트
            binding.tvPlayTime.setText(time);
        }
    }

    @Override
    public void onTimeUpdate(String currentTime, String totalTime) { // 오디오 실행 중 타이머 ui 업데이트를 위한 콜백
        binding.tvRecTime.setText(totalTime);
        binding.tvPlayTime.setText(currentTime);
    }

    @Override
    public void onCompleted() {
        // 재생 종료 시 tvPlayTime를 0:00으로 설정
        binding.tvPlayTime.setText("00:00");
        binding.ivRec.setImageResource(R.drawable.icon_play);
    }

    private void checkAudioPermission() {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            // 권한이 없는 경우 요청
            Log.d(TAG, "onRequestPermissionsResult: 음성녹음 권한 없음");
            ActivityCompat.requestPermissions(this,
                    new String[]{android.Manifest.permission.RECORD_AUDIO},
                    PERMISSION_REQUEST_RECORD_AUDIO);
        } else {
            // 이미 권한이 있는 경우 녹음 시작
            Log.d(TAG, "onRequestPermissionsResult: 음성녹음 권한 확인");
            startRecording();
        }
    }

    private void startRecording() {
        // 파일 임시 저장. 파일 위치/파일명
        audioFilePath = getExternalCacheDir().getAbsolutePath() + "/audio_record.mp3";
        audioRecorderManager = new AudioRecorderManager(this, audioFilePath);
        audioRecorderManager.startRecording();
        stopwatchManager.start();
    }

    private void resetRecord() {
        binding.tvRec.setVisibility(GONE);
        binding.ivRetry.setVisibility(GONE);
        binding.ivSend.setVisibility(GONE);
        binding.tvPlayTime.setVisibility(GONE);
        binding.tvDiv.setVisibility(GONE);
        binding.tvSend.setVisibility(GONE);
        binding.tvRetry.setVisibility(GONE);
        binding.ivRec.setImageResource(R.drawable.icon_mic);
        binding.tvPlayTime.setText("00:00");
        binding.tvRecTime.setText("00:00");

        stopwatchManager.stop();
        audioPlayerManager.stop();
        audioPlayerManager.release();

        RECORD_STATE = "WAITING";
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (audioPlayerManager != null) {
            audioPlayerManager.release();
        }
    }

}