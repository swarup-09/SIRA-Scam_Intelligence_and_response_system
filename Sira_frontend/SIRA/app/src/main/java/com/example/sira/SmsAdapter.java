package com.example.sira;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class SmsAdapter extends RecyclerView.Adapter<SmsAdapter.SmsViewHolder> {
    private List<SmsModel> smsList;
    private OnItemClickListener listener; // Changed to our custom interface
    private List<SmsModel> list;

    public void updateList(List<SmsModel> newList) {
        this.list = newList;
        notifyDataSetChanged();
    }

    // Interface for the click event
    public interface OnItemClickListener {
        void onItemClick(SmsModel sms);
    }

    // Updated constructor to accept the listener
    public SmsAdapter(List<SmsModel> smsList, OnItemClickListener listener) {
        this.smsList = smsList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SmsViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_message, parent, false);
        return new SmsViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SmsViewHolder holder, int position) {
        SmsModel sms = smsList.get(position);
        holder.txtSender.setText(sms.getAddress());
        holder.txtBody.setText(sms.getBody());

        // This now triggers the listener passed from the Fragment
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(sms);
            }
        });
    }

    @Override
    public int getItemCount() { return smsList.size(); }

    static class SmsViewHolder extends RecyclerView.ViewHolder {
        TextView txtSender, txtBody;
        SmsViewHolder(View itemView) {
            super(itemView);
            txtSender = itemView.findViewById(R.id.txt_sender);
            txtBody = itemView.findViewById(R.id.txt_message_preview);
        }
    }
}