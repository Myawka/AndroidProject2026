package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SecondActivity extends AppCompatActivity {

    private TextView textViewTitle;
    private EditText editTextDetails;
    private Button btnSaveAndReturn;

    private static final String TAG = "Lifecycle_Second";
    private static final String KEY_SAVED_DETAILS = "saved_details";

    public static final String EXTRA_REPLY = "com.example.myapplication.REPLY";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_second);

        Log.d(TAG, "onCreate called");

        textViewTitle = findViewById(R.id.textViewTitle);
        editTextDetails = findViewById(R.id.editTextDetails);
        btnSaveAndReturn = findViewById(R.id.btnSaveAndReturn);

        editTextDetails.setFocusable(true);
        editTextDetails.setFocusableInTouchMode(true);
        editTextDetails.requestFocus();


        String receivedTitle = getIntent().getStringExtra(MainActivity.EXTRA_TITLE);
        if (receivedTitle != null && !receivedTitle.isEmpty()) {
            textViewTitle.setText(receivedTitle);
            Log.d(TAG, "onCreate - Received title: " + receivedTitle);
        } else {
            textViewTitle.setText("Заголовок не передан");
            Log.d(TAG, "onCreate - No title received");
        }

        btnSaveAndReturn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String details = editTextDetails.getText().toString().trim();

                if (details.isEmpty()) {
                    Toast.makeText(SecondActivity.this, "Введите детали", Toast.LENGTH_SHORT).show();
                    return;
                }

                Intent replyIntent = new Intent();
                replyIntent.putExtra(EXTRA_REPLY, details);

                setResult(RESULT_OK, replyIntent);
                Toast.makeText(SecondActivity.this, "Сохранено!", Toast.LENGTH_SHORT).show();

                finish();
            }
        });

        // Восстановление состояния
        if (savedInstanceState != null) {
            String savedDetails = savedInstanceState.getString(KEY_SAVED_DETAILS);
            if (savedDetails != null) {
                editTextDetails.setText(savedDetails);
                Log.d(TAG, "onCreate - Restoring details: " + savedDetails);
            }
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart called");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume called");
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause called");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop called");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy called");
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        String detailsToSave = editTextDetails.getText().toString();
        outState.putString(KEY_SAVED_DETAILS, detailsToSave);
        Log.d(TAG, "onSaveInstanceState called. Saving details: " + detailsToSave);
    }
}