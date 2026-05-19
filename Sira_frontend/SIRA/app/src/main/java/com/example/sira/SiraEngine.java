package com.example.sira;

import android.content.Context;
import android.util.Log;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SiraEngine {

    public static void process(Context context, String sender, String message) {

        Log.d("SIRA", "Message Received: " + message);

        DetectionRequest request = new DetectionRequest(message);

        AgentBaitManager.getInstance().getApiService().detectScam(request).enqueue(new Callback<DetectionResponse>() {
            @Override
            public void onResponse(Call<DetectionResponse> call, Response<DetectionResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    DetectionResponse result = response.body();

                    if (result.scamDetected) {
                        Log.d("SIRA", "🚨 SPAM DETECTED: " + result.scamType);

                        // Pass to Agentic Workflow
                        AgentBaitManager.getInstance().processScamMessage(context, sender, message, result.scamType);

                    } else {
                        Log.d("SIRA", "✅ NORMAL MESSAGE");
                        writeToInbox(context, sender, message);
                    }
                } else {
                    Log.e("SIRA", "API Error: " + response.code());
                    fallbackCheck(context, sender, message);
                }
            }

            @Override
            public void onFailure(Call<DetectionResponse> call, Throwable t) {
                Log.e("SIRA", "Network Failure", t);
                fallbackCheck(context, sender, message);
            }
        });
    }

    private static void fallbackCheck(Context context, String sender, String message) {
        if (FakeClassifier.isSpam(message)) {
            Log.d("SIRA", "🚨 SPAM DETECTED BY FALLBACK");
            AgentBaitManager.getInstance().processScamMessage(context, sender, message, "Fallback Fraud");
        } else {
            Log.d("SIRA", "✅ NORMAL MESSAGE BY FALLBACK");
            writeToInbox(context, sender, message);
        }
    }

    private static void writeToInbox(Context context, String sender, String message) {
        Log.d("SIRA", "Writing to Inbox: " + sender);
        // TODO: Insert into content://sms/inbox if set as default SMS app
    }
}