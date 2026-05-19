package com.example.sira;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ContactAdapter extends RecyclerView.Adapter<ContactAdapter.ViewHolder> {

    public interface OnContactClick {
        void onClick(ContactModel contact);
    }

    List<ContactModel> list;
    OnContactClick listener;

    public ContactAdapter(List<ContactModel> list, OnContactClick listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ContactModel contact = list.get(position);

        holder.name.setText(contact.getName());
        holder.number.setText(contact.getNumber());

        holder.name.setTextColor(android.graphics.Color.WHITE);
        holder.number.setTextColor(android.graphics.Color.LTGRAY);

        holder.itemView.setOnClickListener(v -> listener.onClick(contact));
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, number;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(android.R.id.text1);
            number = itemView.findViewById(android.R.id.text2);
        }
    }
}