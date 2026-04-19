package com.example.myapplication;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private EditText editTextTitle;
    private Button btnGoToSecond;
    private Button btnOpenWebsite;
    private TextView textViewResult;

    private static final String TAG = "Lifecycle_Main";
    public static final String EXTRA_TITLE = "com.example.myapplication.EXTRA_TITLE";
    private static final String KEY_SAVED_TEXT = "saved_title";

    private final ActivityResultLauncher<Intent> secondActivityLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    if (result.getResultCode() == RESULT_OK) {
                        Intent data = result.getData();
                        if (data != null) {
                            String reply = data.getStringExtra(SecondActivity.EXTRA_REPLY);
                            textViewResult.setText("Получен ответ: " + reply);
                            Toast.makeText(MainActivity.this, "Данные получены!", Toast.LENGTH_SHORT).show();
                        }
                    } else if (result.getResultCode() == RESULT_CANCELED) {
                        textViewResult.setText("Действие отменено");
                        Toast.makeText(MainActivity.this, "Отменено", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Log.d(TAG, "onCreate called");

        editTextTitle = findViewById(R.id.editTextTitle);
        btnGoToSecond = findViewById(R.id.btnGoToSecond);
        btnOpenWebsite = findViewById(R.id.btnOpenWebsite);
        textViewResult = findViewById(R.id.textViewResult);

        editTextTitle.setFocusable(true);
        editTextTitle.setFocusableInTouchMode(true);
        editTextTitle.requestFocus();

        btnGoToSecond.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String title = editTextTitle.getText().toString().trim();

                if (title.isEmpty()) {
                    Toast.makeText(MainActivity.this, "Введите заголовок", Toast.LENGTH_SHORT).show();
                    return;
                }

                Intent intent = new Intent(MainActivity.this, SecondActivity.class);
                intent.putExtra(EXTRA_TITLE, title);

                secondActivityLauncher.launch(intent);
            }
        });

        btnOpenWebsite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String searchQuery = editTextTitle.getText().toString().trim();

                if (!searchQuery.isEmpty()) {
                    Intent intent = new Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://www.google.com/search?q=" + Uri.encode(searchQuery)));
                    startActivity(intent);
                } else {
                    Intent intent = new Intent(Intent.ACTION_VIEW,
                            Uri.parse("https://developer.android.com"));
                    startActivity(intent);
                }
            }
        });

        if (savedInstanceState != null) {
            String savedText = savedInstanceState.getString(KEY_SAVED_TEXT);
            if (savedText != null) {
                editTextTitle.setText(savedText);
                Log.d(TAG, "onCreate - Restoring state: " + savedText);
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
        String textToSave = editTextTitle.getText().toString();
        outState.putString(KEY_SAVED_TEXT, textToSave);
        Log.d(TAG, "onSaveInstanceState called. Saving: " + textToSave);
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        if (savedInstanceState != null) {
            String restoredText = savedInstanceState.getString(KEY_SAVED_TEXT);
            if (restoredText != null) {
                editTextTitle.setText(restoredText);
                Log.d(TAG, "onRestoreInstanceState called. Restoring: " + restoredText);
            }
        }
    }
}