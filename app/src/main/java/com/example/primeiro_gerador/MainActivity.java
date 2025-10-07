package com.example.primeiro_gerador;

import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.materialswitch.MaterialSwitch;

import androidx.appcompat.app.AppCompatDelegate;

import android.os.Handler;


public class MainActivity extends AppCompatActivity {

    private Button btnStart, btnStop;
    private Spinner spinnerProtocol;

    private MaterialSwitch switchChannel1;
    private Spinner spinnerStimulus1;
    private EditText inputFrequency1, inputAmplitude1;

    private MaterialSwitch switchChannel2;
    private Spinner spinnerStimulus2;
    private EditText inputFrequency2, inputAmplitude2;

    private EditText inputHours, inputMinutes, inputSeconds;
    private TextView textTimer;

    private Handler timerHandler = new Handler();
    private Runnable timerRunnable;

    private long elapsedSeconds = 0;
    private long targetSeconds = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);

        btnStart = findViewById(R.id.btnStart);
        btnStop = findViewById(R.id.btnStop);
        spinnerProtocol = findViewById(R.id.spinnerProtocol);

        inputHours = findViewById(R.id.inputHours);
        inputMinutes = findViewById(R.id.inputMinutes);
        inputSeconds = findViewById(R.id.inputSeconds);
        textTimer = findViewById(R.id.textTimer);

        switchChannel1 = findViewById(R.id.switchChannel1);
        spinnerStimulus1 = findViewById(R.id.spinnerStimulus1);
        inputFrequency1 = findViewById(R.id.inputFrequency1);
        inputAmplitude1 = findViewById(R.id.inputAmplitude1);

        switchChannel2 = findViewById(R.id.switchChannel2);
        spinnerStimulus2 = findViewById(R.id.spinnerStimulus2);
        inputFrequency2 = findViewById(R.id.inputFrequency2);
        inputAmplitude2 = findViewById(R.id.inputAmplitude2);

        setupSpinner(spinnerProtocol, R.array.protocol_list);
        setupSpinner(spinnerStimulus1, R.array.stimulus_list);
        setupSpinner(spinnerStimulus2, R.array.stimulus_list);

        enableChannelSwitch(switchChannel1);
        enableChannelSwitch(switchChannel2);

        btnStop.setEnabled(false);
        btnStop.setAlpha(0.5f);

        btnStart.setOnClickListener(v -> onStartPressed());
        btnStop.setOnClickListener(v -> onStopPressed());
    }

    private void setupSpinner(Spinner spinner, int arrayResId) {
        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, arrayResId, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    private void onStartPressed() {
        startTimer();

        setInputsEnabled(false);

        btnStart.setEnabled(false);
        btnStart.setAlpha(0.5f);
        btnStop.setEnabled(true);
        btnStop.setAlpha(1.0f);

        disableAndResetSwitch(switchChannel1);
        disableAndResetSwitch(switchChannel2);

        String protocol = spinnerProtocol.getSelectedItem().toString();
        Toast.makeText(this, "Começou com o protocolo: " + protocol, Toast.LENGTH_SHORT).show();

        // TODO: Bluetooth
    }

    private void onStopPressed() {
        stopTimer();

        setInputsEnabled(true);

        btnStart.setEnabled(true);
        btnStart.setAlpha(1.0f);
        btnStop.setEnabled(false);
        btnStop.setAlpha(0.5f);

        enableChannelSwitch(switchChannel1);
        enableChannelSwitch(switchChannel2);

        Toast.makeText(this, "Parou", Toast.LENGTH_SHORT).show();

        // TODO: Bluetooth
    }

    private void enableChannelSwitch(MaterialSwitch sw) {
        sw.setEnabled(true);
        sw.setAlpha(1.0f);
    }

    private void disableAndResetSwitch(MaterialSwitch sw) {
        sw.setChecked(true); // Reset to ON
        sw.setEnabled(false);
        sw.setAlpha(0.5f);
    }

    private void startTimer() {
        int hours = parseTimePart(inputHours.getText().toString());
        int minutes = parseTimePart(inputMinutes.getText().toString());
        int seconds = parseTimePart(inputSeconds.getText().toString());

        targetSeconds = hours * 3600 + minutes * 60 + seconds;
        elapsedSeconds = 0;

        setTimeInputsEnabled(false);
        textTimer.setAlpha(1.0f);

        timerRunnable = new Runnable() {
            @Override
            public void run() {
                elapsedSeconds++;
                updateTimerText(elapsedSeconds);

                if (elapsedSeconds >= targetSeconds) {
                    onStopPressed();
                } else {
                    timerHandler.postDelayed(this, 1000);
                }
            }
        };

        timerHandler.postDelayed(timerRunnable, 1000);
    }

    private void stopTimer() {
        timerHandler.removeCallbacks(timerRunnable);
        updateTimerText(0);
        textTimer.setAlpha(0.5f);
        setTimeInputsEnabled(true);
    }

    private void updateTimerText(long totalSeconds) {
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        String timeStr = String.format("%02d:%02d:%02d", hours, minutes, seconds);
        textTimer.setText(timeStr);
    }

    private void setTimeInputsEnabled(boolean enabled) {
        inputHours.setEnabled(enabled);
        inputMinutes.setEnabled(enabled);
        inputSeconds.setEnabled(enabled);
        float alpha = enabled ? 1.0f : 0.5f;
        inputHours.setAlpha(alpha);
        inputMinutes.setAlpha(alpha);
        inputSeconds.setAlpha(alpha);
    }

    private void setInputsEnabled(boolean enabled) {
        spinnerProtocol.setEnabled(enabled);
        spinnerProtocol.setAlpha(enabled ? 1.0f : 0.5f);

        spinnerStimulus1.setEnabled(enabled);
        spinnerStimulus1.setAlpha(enabled ? 1.0f : 0.5f);
        inputFrequency1.setEnabled(enabled);
        inputFrequency1.setAlpha(enabled ? 1.0f : 0.5f);
        inputAmplitude1.setEnabled(enabled);
        inputAmplitude1.setAlpha(enabled ? 1.0f : 0.5f);

        spinnerStimulus2.setEnabled(enabled);
        spinnerStimulus2.setAlpha(enabled ? 1.0f : 0.5f);
        inputFrequency2.setEnabled(enabled);
        inputFrequency2.setAlpha(enabled ? 1.0f : 0.5f);
        inputAmplitude2.setEnabled(enabled);
        inputAmplitude2.setAlpha(enabled ? 1.0f : 0.5f);
    }

    private int parseTimePart(String str) {
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
