package com.example.sira;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ChatAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_INCOMING = 0;
    private static final int TYPE_OUTGOING = 1;
    private static final SimpleDateFormat TIME_FMT =
            new SimpleDateFormat("h:mm a", Locale.getDefault());

    private List<ChatMessage> chatList;

    public ChatAdapter(List<ChatMessage> chatList) {
        this.chatList = chatList;
    }

    @Override
    public int getItemViewType(int position) {
        return chatList.get(position).isOutgoing() ? TYPE_OUTGOING : TYPE_INCOMING;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (viewType == TYPE_OUTGOING) {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat_outgoing, parent, false);
            return new OutgoingViewHolder(view);
        } else {
            View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_chat_incoming, parent, false);
            return new IncomingViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        ChatMessage message = chatList.get(position);
        long ts = message.getTimestamp();
        // Show real time for new messages; blank for old messages with no stored timestamp
        String timeStr = ts > 0 ? TIME_FMT.format(new Date(ts)) : "";

        if (holder instanceof OutgoingViewHolder) {
            OutgoingViewHolder vh = (OutgoingViewHolder) holder;
            vh.txtMsg.setText(message.getText());
            vh.txtTime.setText(timeStr + " ✓");
        } else {
            IncomingViewHolder vh = (IncomingViewHolder) holder;
            vh.txtMsg.setText(message.getText());
            vh.txtTime.setText(timeStr);
        }
    }

    @Override
    public int getItemCount() { return chatList.size(); }

    // ViewHolder for User Messages
    static class OutgoingViewHolder extends RecyclerView.ViewHolder {
        TextView txtMsg, txtTime;
        OutgoingViewHolder(View itemView) {
            super(itemView);
            txtMsg  = itemView.findViewById(R.id.txt_msg_outgoing);
            txtTime = itemView.findViewById(R.id.txt_time_outgoing);
        }
    }

    // ViewHolder for Contact Messages
    static class IncomingViewHolder extends RecyclerView.ViewHolder {
        TextView txtMsg, txtTime;
        IncomingViewHolder(View itemView) {
            super(itemView);
            txtMsg  = itemView.findViewById(R.id.txt_msg_incoming);
            txtTime = itemView.findViewById(R.id.txt_time_incoming);
        }
    }
}