package com.example.lab6;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import com.google.android.material.materialswitch.MaterialSwitch;

public class MainActivity extends AppCompatActivity {

    private MaterialSwitch themeSwitch;
    private SharedPreferences sharedPreferences;
    private static final String PREF_NAME = "theme_prefs";
    private static final String KEY_IS_DARK = "is_dark_mode";

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE);
        boolean isDarkMode = sharedPreferences.getBoolean(KEY_IS_DARK, false);

        applyTheme(isDarkMode);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        themeSwitch = findViewById(R.id.themeSwitch);
        if (themeSwitch != null) {
            themeSwitch.setChecked(isDarkMode);

            themeSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> {

                SharedPreferences.Editor editor = sharedPreferences.edit();
                editor.putBoolean(KEY_IS_DARK, isChecked);
                editor.apply();

                applyTheme(isChecked);
                recreate();
            });
        }
    }

    private void applyTheme(boolean isDark) {
        if (isDark) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }
    }
}