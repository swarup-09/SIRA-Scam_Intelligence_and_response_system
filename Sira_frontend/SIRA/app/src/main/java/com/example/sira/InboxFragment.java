package com.example.sira;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class InboxFragment extends Fragment {

    private RecyclerView rvInbox;
    private SmsAdapter adapter;
    private FloatingActionButton fab_compose;

    EditText etSearch;
    List<SmsModel> fullList = new ArrayList<>();

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    displayMessages();
                } else {
                    Toast.makeText(getContext(), "Permission required", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_inbox, container, false);

        rvInbox = view.findViewById(R.id.rv_inbox);
        fab_compose = view.findViewById(R.id.fab_compose);
        etSearch = view.findViewById(R.id.et_search);

        rvInbox.setLayoutManager(new LinearLayoutManager(getContext()));

        fab_compose.setOnClickListener(v -> {
            Intent intent = new Intent(getContext(), NewChat.class);
            startActivity(intent);
        });

        return view;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.READ_SMS)
                == PackageManager.PERMISSION_GRANTED) {
            displayMessages();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.READ_SMS);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        displayMessages();
    }

    private void displayMessages() {

        Log.d("SIRA_DEBUG", "displayMessages() called");

        fullList = fetchInboxMessages();

        Log.d("SIRA_DEBUG", "Total messages: " + fullList.size());

        // ✅ ONLY DISPLAY (NO ENGINE CALL HERE)
        adapter = new SmsAdapter(fullList, sms -> {
            Intent intent = new Intent(getContext(), MessageDetailActivity.class);
            intent.putExtra("SENDER_NAME", sms.getAddress());
            intent.putExtra("MESSAGE_BODY", sms.getBody());
            startActivity(intent);
        });

        rvInbox.setAdapter(adapter);
    }

    private List<SmsModel> fetchInboxMessages() {

        List<SmsModel> smsList = new ArrayList<>();
        LinkedHashMap<String, SmsModel> map = new LinkedHashMap<>();

        // Query ALL sms (inbox + sent) so every conversation thread is visible.
        // content://sms/inbox excludes sent messages and may be restricted when
        // the app is not the default SMS app on Android 6+.
        Uri uri = Uri.parse("content://sms/");

        Cursor cursor = requireContext().getContentResolver().query(
                uri, null, null, null, "date DESC"
        );

        if (cursor != null) {

            int indexAddress = cursor.getColumnIndex("address");
            int indexBody    = cursor.getColumnIndex("body");

            while (cursor.moveToNext()) {

                String address = cursor.getString(indexAddress);
                String body    = cursor.getString(indexBody);

                if (address == null || body == null) continue;

                Log.d("SIRA_DEBUG", "MSG from: " + address + " | " + body);

                // Keep only the most-recent message per address (list is already date DESC)
                if (!map.containsKey(address)) {
                    map.put(address, new SmsModel(address, body));
                }
            }

            cursor.close();
        }

        smsList.addAll(map.values());
        return smsList;
    }
}