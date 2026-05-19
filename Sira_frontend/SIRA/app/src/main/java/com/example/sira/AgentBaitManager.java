package com.example.sira;

import android.content.Context;
import android.telephony.SmsManager;
import android.util.Log;

import java.util.ArrayList;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class AgentBaitManager {

    private static AgentBaitManager instance;
    private SiraApiService apiService;

    private AgentBaitManager() {
        apiService = RetrofitClient.getClient().create(SiraApiService.class);
    }

    public static AgentBaitManager getInstance() {
        if (instance == null) {
            instance = new AgentBaitManager();
        }
        return instance;
    }

    public SiraApiService getApiService() {
        return apiService;
    }

    public void processScamMessage(Context context, String sender, String message, String scamType) {
        // 1. Save the initial scam message to SpamTracker (start conversation)
        SpamTracker.handleSpam(context, sender, message);
        SpamTracker.saveAgentConversation(context, sender, message, false);

        BaitInput baitInput = new BaitInput(new ArrayList<>(), scamType, "Old confused person");
        baitInput.conversationHistory.add(new BaitInput.Message("scammer", message));

        apiService.generateBait(baitInput).enqueue(new Callback<BaitOutput>() {
            @Override
            public void onResponse(Call<BaitOutput> call, Response<BaitOutput> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Retrieve the text and strip all double quotes
                    String rawReply = response.body().generatedText;
                    String baitReply = rawReply.replace("\"", "").trim();

                    Log.d("AgentBaitManager", "Bait Generated (Cleaned): " + baitReply);
                    sendSms(sender, baitReply);
                    SpamTracker.saveAgentConversation(context, sender, baitReply, true);

                    new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
                        extractIntelligenceData(context, sender, message);
                    }, 3000);
                } else {
                    Log.e("AgentBaitManager", "Bait generation failed: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<BaitOutput> call, Throwable t) {
                Log.e("AgentBaitManager", "API Error", t);
            }
        });

        new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(() -> {
            extractIntelligenceData(context, sender, message);
        }, 3000);
    }

    private void extractIntelligenceData(Context context, String sender, String message) {
        ExtractionInput extractionInput = new ExtractionInput(message);
        apiService.extractIntelligence(extractionInput).enqueue(new Callback<ExtractionOutput>() {
            @Override
            public void onResponse(Call<ExtractionOutput> call, Response<ExtractionOutput> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ExtractionOutput output = response.body();
                    Log.d("AgentBaitManager", "Intelligence Extracted!");
                    // Save extracted data to SharedPreferences
                    SpamTracker.saveExtractedIntelligence(context, sender, output.extractedIntelligence);
                }
            }

            @Override
            public void onFailure(Call<ExtractionOutput> call, Throwable t) {
                Log.e("AgentBaitManager", "Extraction Error", t);
            }
        });
    }

    private void sendSms(String number, String message) {
        try {
            SmsManager smsManager = SmsManager.getDefault();
            ArrayList<String> parts = smsManager.divideMessage(message);
            smsManager.sendMultipartTextMessage(number, null, parts, null, null);
            Log.d("AgentBaitManager", "Bait SMS sent to " + number);
        } catch (Exception e) {
            Log.e("AgentBaitManager", "Failed to send SMS", e);
        }
    }
}
