package com.example.sira;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

public class SmsStatusReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {

        String action = intent.getAction();

        if ("SMS_SENT".equals(action)) {

            switch (getResultCode()) {

                case android.app.Activity.RESULT_OK:
                    Toast.makeText(context, "✅ SMS Sent Successfully", Toast.LENGTH_SHORT).show();
                    break;

                default:
                    Toast.makeText(context, "❌ SMS Failed to Send", Toast.LENGTH_SHORT).show();
                    break;
            }
        }

        if ("SMS_DELIVERED".equals(action)) {

            switch (getResultCode()) {

                case android.app.Activity.RESULT_OK:
                    Toast.makeText(context, "📬 SMS Delivered", Toast.LENGTH_SHORT).show();
                    break;

                default:
                    Toast.makeText(context, "❌ SMS Not Delivered", Toast.LENGTH_SHORT).show();
                    break;
            }
        }
    }
}