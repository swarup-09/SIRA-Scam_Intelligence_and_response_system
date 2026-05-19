package com.example.sira;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Body;
import retrofit2.http.POST;

public class ManualCheckActivity extends AppCompatActivity {

    private EditText etMessage;
    private Button btnCheck;
    private TextView txtResult;
    private SiraApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manual_check);

        // Initialize UI components
        etMessage = findViewById(R.id.et_message);
        btnCheck = findViewById(R.id.btn_check);
        txtResult = findViewById(R.id.txt_result);

        // 1. Initialize Retrofit via Global RetrofitClient
        apiService = RetrofitClient.getClient().create(SiraApiService.class);

        btnCheck.setOnClickListener(v -> performDetection());
    }

    private void performDetection() {
        String msg = etMessage.getText().toString().trim();

        if (msg.isEmpty()) {
            txtResult.setText("⚠ Enter message first");
            return;
        }

        // Disable button to prevent spamming the API
        btnCheck.setEnabled(false);
        txtResult.setText("Scanning message...");
        txtResult.setTextColor(Color.WHITE);

        // 2. Prepare the Request based on Module 1 schema
        DetectionRequest request = new DetectionRequest(msg);

        // 3. Make the Asynchronous API Call to /api/v1/advanced_detect[cite: 1]
        apiService.detectScam(request).enqueue(new Callback<DetectionResponse>() {
            @Override
            public void onResponse(Call<DetectionResponse> call, Response<DetectionResponse> response) {
                btnCheck.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {
                    DetectionResponse result = response.body();

                    // Update UI based on the ML model's decision[cite: 1]
                    if (result.scamDetected) {
                        txtResult.setText("🚨 " + result.scamType.toUpperCase());
                        txtResult.setTextColor(Color.RED);
                        // Optional: clear input if it's a confirmed scam
                        // etMessage.setText("");
                    } else {
                        txtResult.setText(
                                "✅ NORMAL MESSAGE\nConfidence: " + (int) (result.FinalConfidenceScore * 100) + "%");
                        txtResult.setTextColor(Color.GREEN);
                    }
                } else {
                    txtResult.setText("❌ Server Error: " + response.code());
                    txtResult.setTextColor(Color.YELLOW);
                }
            }

            @Override
            public void onFailure(Call<DetectionResponse> call, Throwable t) {
                btnCheck.setEnabled(true);
                txtResult.setText("❌ Connection Failed");
                Toast.makeText(ManualCheckActivity.this, t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    // --- API SUPPORT CLASSES ---

    // Interface for Retrofit Endpoints[cite: 1]
    public interface SiraApiService {
        @POST("/api/v1/advanced_detect")
        Call<DetectionResponse> detectScam(@Body DetectionRequest request);
    }

    // Request Model matching S.I.R.A OAS 3.1[cite: 1]
    public static class DetectionRequest {
        public String text;
        public List<Object> conversationHistory;
        public BehavioralMetrics behavioral_metrics;

        public DetectionRequest(String text) {
            this.text = text;
            this.conversationHistory = new ArrayList<>(); // Empty for manual single-check
            this.behavioral_metrics = new BehavioralMetrics();
        }

        public static class BehavioralMetrics {
            public int typing_speed_wpm = 40;
            public boolean is_copy_pasted = false;
            public String sender_id = "manual_check_user";
        }
    }

    // Response Model matching S.I.R.A API[cite: 1]
    public static class DetectionResponse {
        public boolean scamDetected;
        public double FinalConfidenceScore;
        public String scamType;
    }
}