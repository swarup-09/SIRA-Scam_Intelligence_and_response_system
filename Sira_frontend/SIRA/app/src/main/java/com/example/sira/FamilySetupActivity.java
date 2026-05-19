package com.example.sira;

import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.util.Log;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class FamilySetupActivity extends AppCompatActivity {

    EditText etNumber, etOtp;
    Button btnSendOtp, btnVerify, btnDelete;

    LinearLayout layoutRegistered;
    TextView txtRegisteredNumber;

    int generatedOtp;
    String enteredNumber;

    SharedPreferences pref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_family_setup);

        etNumber = findViewById(R.id.et_number);
        etOtp = findViewById(R.id.et_otp);
        btnSendOtp = findViewById(R.id.btn_send_otp);
        btnVerify = findViewById(R.id.btn_verify);

        layoutRegistered = findViewById(R.id.layout_registered);
        txtRegisteredNumber = findViewById(R.id.txt_registered_number);
        btnDelete = findViewById(R.id.btn_delete);

        pref = getSharedPreferences("family_protection", MODE_PRIVATE);

        checkRegistrationState();

        // Permission
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS}, 101);
        }

        // SEND OTP
        btnSendOtp.setOnClickListener(v -> {

            enteredNumber = etNumber.getText().toString().trim();

            if (enteredNumber.isEmpty()) {
                Toast.makeText(this, "Enter number", Toast.LENGTH_SHORT).show();
                return;
            }

            generatedOtp = (int) (Math.random() * 9000) + 1000;

            sendOtp(enteredNumber, generatedOtp);

            Toast.makeText(this, "OTP Sent", Toast.LENGTH_SHORT).show();

            etOtp.setVisibility(View.VISIBLE);
            btnVerify.setVisibility(View.VISIBLE);
        });

        // VERIFY OTP
        btnVerify.setOnClickListener(v -> {

            String userOtp = etOtp.getText().toString().trim();

            if (userOtp.isEmpty()) {
                Toast.makeText(this, "Enter OTP", Toast.LENGTH_SHORT).show();
                return;
            }

            if (Integer.parseInt(userOtp) == generatedOtp) {

                saveNumber(enteredNumber);

                Toast.makeText(this, "Number Verified", Toast.LENGTH_SHORT).show();

                clearOtpFields();

                checkRegistrationState();

            } else {
                Toast.makeText(this, "Invalid OTP", Toast.LENGTH_SHORT).show();
            }
        });

        // DELETE NUMBER
        btnDelete.setOnClickListener(v -> {

            pref.edit().remove("emergency_number")
                    .remove("enabled")
                    .apply();

            Toast.makeText(this, "Emergency Number Removed", Toast.LENGTH_SHORT).show();

            showInputLayout();
        });
    }

    // 🔍 CHECK STATE
    private void checkRegistrationState() {

        boolean enabled = pref.getBoolean("enabled", false);
        String number = pref.getString("emergency_number", "");

        if (enabled && !number.isEmpty()) {

            layoutRegistered.setVisibility(View.VISIBLE);
            txtRegisteredNumber.setText("Registered: " + number);

            hideInputLayout();

        } else {
            showInputLayout();
        }
    }

    // 🔽 HIDE INPUT
    private void hideInputLayout() {
        etNumber.setVisibility(View.GONE);
        btnSendOtp.setVisibility(View.GONE);
        etOtp.setVisibility(View.GONE);
        btnVerify.setVisibility(View.GONE);
    }

    // 🔼 SHOW INPUT
    private void showInputLayout() {
        layoutRegistered.setVisibility(View.GONE);

        etNumber.setVisibility(View.VISIBLE);
        btnSendOtp.setVisibility(View.VISIBLE);

        etOtp.setVisibility(View.GONE);
        btnVerify.setVisibility(View.GONE);
    }

    // 🧹 CLEAR OTP UI
    private void clearOtpFields() {
        etOtp.setText("");
        etOtp.setVisibility(View.GONE);
        btnVerify.setVisibility(View.GONE);
        etNumber.setText("");
    }

    // 📩 SEND OTP
    private void sendOtp(String number, int otp) {
        try {
            SmsManager smsManager = SmsManager.getDefault();
            smsManager.sendTextMessage(number, null,
                    "Your OTP is: " + otp,
                    null, null);
        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Failed to send OTP", Toast.LENGTH_SHORT).show();
        }
    }

    // 💾 SAVE NUMBER
    private void saveNumber(String number) {

        if (number == null || number.trim().isEmpty()) return;

        number = number.trim();

        pref.edit()
                .putString("emergency_number", number)
                .putBoolean("enabled", true)
                .apply();

        Log.d("SIRA_DEBUG",     "Saved emergency number = " + number);
    }
}