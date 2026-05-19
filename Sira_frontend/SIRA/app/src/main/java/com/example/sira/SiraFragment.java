package com.example.sira;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.fragment.app.Fragment;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import android.content.Context;
import android.content.SharedPreferences;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class SiraFragment extends Fragment {

    private FloatingActionButton fab_compose;
    private RecyclerView rvScamFeed;
    private SmsAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_sira, container, false);
        fab_compose = view.findViewById(R.id.fab_compose);
        rvScamFeed = view.findViewById(R.id.rv_scam_feed);
        
        rvScamFeed.setLayoutManager(new LinearLayoutManager(getContext()));
        
        fab_compose.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), ManualCheckActivity.class);
            startActivity(intent);
        });
        
        loadScamMessages();
        
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadScamMessages();
    }

    private void loadScamMessages() {
        if (getContext() == null) return;
        
        SharedPreferences pref = getContext().getSharedPreferences("spam_tracker", Context.MODE_PRIVATE);
        String json = pref.getString("scam_messages", "[]");
        Gson gson = new Gson();
        Type type = new TypeToken<ArrayList<SmsModel>>() {}.getType();
        List<SmsModel> scamMessages = gson.fromJson(json, type);

        if (scamMessages == null) {
            scamMessages = new ArrayList<>();
        }

        adapter = new SmsAdapter(scamMessages, sms -> {
            Intent intent = new Intent(getContext(), MessageDetailActivity.class);
            intent.putExtra("SENDER_NAME", sms.getAddress());
            intent.putExtra("MESSAGE_BODY", sms.getBody());
            startActivity(intent);
        });
        rvScamFeed.setAdapter(adapter);
    }
}