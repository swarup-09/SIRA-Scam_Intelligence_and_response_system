package com.example.sira;

import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.telephony.SmsManager;
import android.util.Log;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class SpamTracker {

    private static final String PREF_NAME = "spam_tracker";

    public static void handleSpam(Context context, String sender, String message) {

        SharedPreferences pref = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);

        String today = new SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(new Date());

        String savedDate = pref.getString("date", "");
        int count = pref.getInt("spam_count", 0);

        // RESET DAILY
        if (!today.equals(savedDate)) {
            count = 0;
            Log.d("SIRA_SPAM", "New day reset");
        }

        count++;

        pref.edit()
                .putInt("spam_count", count)
                .putString("date", today)
                .apply();

        Log.d("SIRA_SPAM", "Spam Count: " + count);

        // Save the actual message
        Gson gson = new Gson();
        String json = pref.getString("scam_messages", "[]");
        Type type = new TypeToken<ArrayList<SmsModel>>() {}.getType();
        List<SmsModel> scamMessages = gson.fromJson(json, type);

        if (scamMessages == null) {
            scamMessages = new ArrayList<>();
        }

        // Add the new message at the beginning
        scamMessages.add(0, new SmsModel(sender, message));

        // Keep only the last 10
        if (scamMessages.size() > 10) {
            scamMessages = scamMessages.subList(0, 10);
        }

        String updatedJson = gson.toJson(scamMessages);
        pref.edit().putString("scam_messages", updatedJson).apply();

        // ALERT CONDITION
        if (count >= 5) {

            Log.d("SIRA_SPAM", "🚨 ALERT CONDITION TRIGGERED");

            sendAlert(context, count);

            // reset after alert
            pref.edit().putInt("spam_count", 0).apply();
        }
    }

    private static void sendAlert(Context context, int count) {

        SharedPreferences pref = context.getSharedPreferences("family_protection", Context.MODE_PRIVATE);

        boolean enabled = pref.getBoolean("enabled", false);
        String number = pref.getString("emergency_number", "").trim();

        Log.d("SIRA_SPAM", "Alert Check → enabled=" + enabled + " number=" + number);

        if (!enabled || number.isEmpty()) {
            Log.d("SIRA_SPAM", "❌ Alert NOT sent (no emergency number)");
            return;
        }

        try {
            SmsManager smsManager = SmsManager.getDefault();

            String alertMsg =
                    "⚠ SIRA ALERT ⚠\n" +
                            "Spam messages today: " + count + "\n" +
                            "Possible scam activity detected.";

            // 🔥 SENT intent
            Intent sentIntent = new Intent("SMS_SENT");
            PendingIntent sentPI = PendingIntent.getBroadcast(
                    context, 0, sentIntent, PendingIntent.FLAG_IMMUTABLE
            );

            // 🔥 DELIVERED intent
            Intent deliveredIntent = new Intent("SMS_DELIVERED");
            PendingIntent deliveredPI = PendingIntent.getBroadcast(
                    context, 0, deliveredIntent, PendingIntent.FLAG_IMMUTABLE
            );

            smsManager.sendTextMessage(number, null, alertMsg, sentPI, deliveredPI);

            Log.d("SIRA_SPAM", "📤 Sending SMS...");

        } catch (Exception e) {
            Log.e("SIRA_SPAM", "❌ ALERT FAILED", e);
        }
    }

    public static void saveAgentConversation(Context context, String sender, String message, boolean isOutgoing) {
        SharedPreferences pref = context.getSharedPreferences("agent_conversations", Context.MODE_PRIVATE);
        Gson gson = new Gson();
        
        String json = pref.getString(sender, "[]");
        Type type = new TypeToken<ArrayList<ChatMessage>>() {}.getType();
        List<ChatMessage> chatList = gson.fromJson(json, type);
        
        if (chatList == null) {
            chatList = new ArrayList<>();
        }
        
        chatList.add(new ChatMessage(message, isOutgoing));
        pref.edit().putString(sender, gson.toJson(chatList)).apply();
    }

    public static List<String> getAllAgentConversationKeys(Context context) {
        SharedPreferences pref = context.getSharedPreferences("agent_conversations", Context.MODE_PRIVATE);
        return new ArrayList<>(pref.getAll().keySet());
    }

    public static List<ChatMessage> getAgentConversation(Context context, String sender) {
        SharedPreferences pref = context.getSharedPreferences("agent_conversations", Context.MODE_PRIVATE);
        String json = pref.getString(sender, "[]");
        Type type = new TypeToken<ArrayList<ChatMessage>>() {}.getType();
        List<ChatMessage> chatList = new Gson().fromJson(json, type);
        if (chatList == null) return new ArrayList<>();
        return chatList;
    }

    public static void saveExtractedIntelligence(Context context, String sender, ExtractionOutput.ExtractedIntelligence intelligence) {
        SharedPreferences pref = context.getSharedPreferences("extracted_intelligence", Context.MODE_PRIVATE);
        pref.edit().putString(sender, new Gson().toJson(intelligence)).apply();
    }

    public static List<String> getAllExtractedIntelligenceKeys(Context context) {
        SharedPreferences pref = context.getSharedPreferences("extracted_intelligence", Context.MODE_PRIVATE);
        return new ArrayList<>(pref.getAll().keySet());
    }
    
    public static ExtractionOutput.ExtractedIntelligence getExtractedIntelligence(Context context, String sender) {
        SharedPreferences pref = context.getSharedPreferences("extracted_intelligence", Context.MODE_PRIVATE);
        String json = pref.getString(sender, null);
        if (json == null) return null;
        return new Gson().fromJson(json, ExtractionOutput.ExtractedIntelligence.class);
    }
}