package com.example.sira;


import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class NewChat extends AppCompatActivity {

    EditText etSearch;
    Button btnNext;
    RecyclerView rvContacts;

    List<ContactModel> contactList = new ArrayList<>();

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    loadContacts();
                } else {
                    Toast.makeText(this, "Permission required", Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_chat);

        etSearch = findViewById(R.id.et_search);
        btnNext = findViewById(R.id.btn_next);
        rvContacts = findViewById(R.id.rv_contacts);

        rvContacts.setLayoutManager(new LinearLayoutManager(this));

        // Permission check
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                == PackageManager.PERMISSION_GRANTED) {
            loadContacts();
        } else {
            requestPermissionLauncher.launch(Manifest.permission.READ_CONTACTS);
        }

        // Show Next button when typing
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                btnNext.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
            }

            @Override public void afterTextChanged(Editable s) {}
        });

        // Next button click
        btnNext.setOnClickListener(v -> {
            String number = etSearch.getText().toString().trim();

            Intent intent = new Intent(NewChat.this, MessageDetailActivity.class);
            intent.putExtra("SENDER_NAME", number);
            startActivity(intent);
        });
    }

    private void loadContacts() {
        contactList = getContacts();

        ContactAdapter adapter = new ContactAdapter(contactList, contact -> {
            Intent intent = new Intent(NewChat.this, MessageDetailActivity.class);
            intent.putExtra("SENDER_NAME", contact.getNumber());
            startActivity(intent);
        });

        rvContacts.setAdapter(adapter);
    }

    private List<ContactModel> getContacts() {
        List<ContactModel> list = new ArrayList<>();

        Cursor cursor = getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                null, null, null, null
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                String name = cursor.getString(
                        cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME));

                String number = cursor.getString(
                        cursor.getColumnIndexOrThrow(ContactsContract.CommonDataKinds.Phone.NUMBER));

                list.add(new ContactModel(name, number));
            }
            cursor.close();
        }

        return list;
    }
}