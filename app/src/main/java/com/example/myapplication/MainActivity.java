package com.example.myapplication;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private EditText editText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editText = findViewById(R.id.editText);
        Button button = findViewById(R.id.button);

        Log.d(TAG, "onCreate called"); [cite: 323]

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                goToTheSecondActivity();
            }
        });
    }

    public void goToTheSecondActivity() {
        String text = editText.getText().toString(); [cite: 342]
        Intent intent = new Intent(MainActivity.this, SecondActivity.class); [cite: 335]
        intent.putExtra("user_input", text); [cite: 342]
        startActivity(intent); [cite: 342]
    }

    @Override
    protected void onStart() { super.onStart(); Log.d(TAG, "onStart called"); }
    @Override
    protected void onResume() { super.onResume(); Log.d(TAG, "onResume called"); }
    @Override
    protected void onPause() { super.onPause(); Log.d(TAG, "onPause called"); }
    @Override
    protected void onStop() { super.onStop(); Log.d(TAG, "onStop called"); }
    @Override
    protected void onDestroy() { super.onDestroy(); Log.d(TAG, "onDestroy called"); }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("saved_text", editText.getText().toString()); [cite: 352]
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        String savedText = savedInstanceState.getString("saved_text"); [cite: 355]
        editText.setText(savedText); [cite: 355]
    }
}