package com.example.sira;

import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.Manifest;
import android.content.pm.PackageManager;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MessageDetailActivity extends AppCompatActivity {

    private RecyclerView rvChat;
    private ChatAdapter adapter;
    private List<ChatMessage> chatList = new ArrayList<>();

    private FloatingActionButton btn_send;
    private EditText et_message;

    private String senderAddress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_message_detail);

        rvChat = findViewById(R.id.rv_chat_history);
        et_message = findViewById(R.id.et_message);
        btn_send = findViewById(R.id.btn_send);

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.SEND_SMS},
                    101);
        }

        LinearLayoutManager layoutManager = new LinearLayoutManager(this);
        layoutManager.setStackFromEnd(true);
        rvChat.setLayoutManager(layoutManager);

        senderAddress = getIntent().getStringExtra("SENDER_NAME");

        TextView txtContactName = findViewById(R.id.txt_contact_name);
        if (senderAddress != null) {
            txtContactName.setText(senderAddress);
        }

        adapter = new ChatAdapter(chatList);
        rvChat.setAdapter(adapter);

        // Load full chat
        loadConversationHistory(senderAddress);

        // Back button
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        // Send button
        btn_send.setOnClickListener(v -> {

            String message = et_message.getText().toString().trim();

            if (message.isEmpty()) {
                Toast.makeText(MessageDetailActivity.this, "Enter Message", Toast.LENGTH_SHORT).show();
                return;
            }

            String number = senderAddress;

            try {
                SmsManager smsManager = SmsManager.getDefault();

                smsManager.sendTextMessage(number, null, message, null, null);

                // Save to Agent Conversation History
                SpamTracker.saveAgentConversation(MessageDetailActivity.this, number, message, true);

                // Show instantly
                chatList.add(new ChatMessage(message, true));
                adapter.notifyItemInserted(chatList.size() - 1);
                rvChat.scrollToPosition(chatList.size() - 1);

                et_message.setText("");

                Toast.makeText(MessageDetailActivity.this, "Message Sent", Toast.LENGTH_SHORT).show();

            } catch (Exception e) {
                e.printStackTrace();

                Toast.makeText(MessageDetailActivity.this,
                        "Error: " + e.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });


    }
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == 101) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                Toast.makeText(this, "SMS Permission Granted", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "SMS Permission Denied", Toast.LENGTH_SHORT).show();
            }
        }
    }
    // 🔥 LOAD FULL CHAT (Sent + Received)
    private void loadConversationHistory(String address) {

        chatList.clear();

        List<ChatMessage> agentChat = SpamTracker.getAgentConversation(this, address);
        if (agentChat != null) {
            chatList.addAll(agentChat);
        }

        adapter.notifyDataSetChanged();

        // Auto scroll
        if (!chatList.isEmpty()) {
            rvChat.scrollToPosition(chatList.size() - 1);
        }
    }
}