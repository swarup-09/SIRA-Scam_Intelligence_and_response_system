package com.example.sira;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.provider.Telephony;
import android.telephony.SmsMessage;
import android.util.Log;

public class SmsReceiver extends BroadcastReceiver {

    private static long lastProcessedTime = 0;
    private static String lastProcessedBody = "";

    @Override
    public void onReceive(Context context, Intent intent) {

        if (intent != null &&
                (Telephony.Sms.Intents.SMS_RECEIVED_ACTION.equals(intent.getAction()) ||
                 Telephony.Sms.Intents.SMS_DELIVER_ACTION.equals(intent.getAction()))) {

            SmsMessage[] messages = Telephony.Sms.Intents.getMessagesFromIntent(intent);

            for (SmsMessage sms : messages) {

                String sender = sms.getOriginatingAddress();
                String message = sms.getMessageBody();

                // Deduplicate (prevent double processing from both SMS_RECEIVED and SMS_DELIVER)
                long currentTime = System.currentTimeMillis();
                if (message != null && message.equals(lastProcessedBody) && (currentTime - lastProcessedTime < 2000)) {
                    Log.d("SIRA_SMS", "Ignoring duplicate trigger from " + intent.getAction());
                    continue;
                }
                lastProcessedTime = currentTime;
                lastProcessedBody = message != null ? message : "";

                Log.d("SIRA_TEST", "Receiver triggered via " + intent.getAction());

                Log.d("SIRA_SMS", "From: " + sender + " Msg: " + message);

                // ✅ ONLY NEW SMS GOES TO ENGINE
                SiraEngine.process(context, sender, message);
            }
        }
    }
}