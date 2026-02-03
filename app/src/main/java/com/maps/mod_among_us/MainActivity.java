package com.maps.mod_among_us;

import android.app.TimePickerDialog;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.TimePicker;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;

import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private TextView textTime, textTimeAddResult;
    private EditText editTextMinutes;
    private AppCompatButton btnPickTime, btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private Calendar calendarTime;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        textTime = findViewById(R.id.textTime);
        editTextMinutes = findViewById(R.id.editTextMinutes);
        btnPickTime = findViewById(R.id.btnPickTime);
        btnCalculate = findViewById(R.id.btnCalculateTimeAdd);
        btnCopy = findViewById(R.id.btnCopyTimeAdd);
        btnShare = findViewById(R.id.btnShareTimeAdd);
        btnReset = findViewById(R.id.btnResetTimeAdd);
        resultCard = findViewById(R.id.resultCardTimeAdd);
        textTimeAddResult = findViewById(R.id.textTimeAddResult);

        // Initialize to current time
        calendarTime = Calendar.getInstance();

        textTime.setText("Pick Time");
        resultCard.setVisibility(View.VISIBLE);
        textTimeAddResult.setText("New time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnPickTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showTimePicker();
            }
        });

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                calculateNewTime();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void showTimePicker() {
        int hour = calendarTime.get(Calendar.HOUR_OF_DAY);
        int minute = calendarTime.get(Calendar.MINUTE);
        TimePickerDialog dialog = new TimePickerDialog(this, (view, hourOfDay, minuteOfDay) -> {
            calendarTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
            calendarTime.set(Calendar.MINUTE, minuteOfDay);
            calendarTime.set(Calendar.SECOND, 0);
            String timeString = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minuteOfDay);
            textTime.setText("Time: " + timeString);
        }, hour, minute, true);
        dialog.show();
    }

    private void calculateNewTime() {
        String minutesStr = editTextMinutes.getText().toString().trim();
        if (minutesStr.isEmpty()) {
            Toast.makeText(this, "Enter minutes to add.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int addMinutes = Integer.parseInt(minutesStr);
            Calendar newTime = (Calendar) calendarTime.clone();
            newTime.add(Calendar.MINUTE, addMinutes);

            String oldTime =
                    String.format(Locale.getDefault(), "%02d:%02d", calendarTime.get(Calendar.HOUR_OF_DAY), calendarTime.get(Calendar.MINUTE));
            String newTimeStr =
                    String.format(Locale.getDefault(), "%02d:%02d", newTime.get(Calendar.HOUR_OF_DAY), newTime.get(Calendar.MINUTE));

            resultText = String.format("Old time: %s\n+%d min\nNew time: %s", oldTime, addMinutes, newTimeStr);
            textTimeAddResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Please enter a valid number.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("TimeAdd Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        calendarTime = Calendar.getInstance();
        textTime.setText("Pick Time");
        editTextMinutes.setText("");
        resultText = "";
        textTimeAddResult.setText("New time will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}