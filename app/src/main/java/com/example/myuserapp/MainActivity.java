package com.example.myuserapp;

import android.app.Activity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.LruCache;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.ImageRequest;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // UI элементы
    private Button buttonNext, buttonPrev;
    private ImageView avatarImage;
    private TextView nameText, emailText;
    private ProgressBar progressBar;

    // Данные
    private List<User> userList;
    private RequestQueue queue;
    private LruCache<String, Bitmap> memoryCache;

    // API URL
    private final String apiUrl = "https://randomuser.me/api/";

    // Внутренний класс для хранения пользователя
    private static class User {
        String id;          // уникальный ID для кэша
        String fullName;
        String email;
        String pictureUrl;

        User(String id, String fullName, String email, String pictureUrl) {
            this.id = id;
            this.fullName = fullName;
            this.email = email;
            this.pictureUrl = pictureUrl;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Инициализация UI
        buttonNext = findViewById(R.id.buttonNext);
        buttonPrev = findViewById(R.id.buttonPrev);
        avatarImage = findViewById(R.id.avatarImage);
        nameText = findViewById(R.id.nameText);
        emailText = findViewById(R.id.emailText);
        progressBar = findViewById(R.id.progressBar);

        // Инициализация данных
        userList = new ArrayList<>();
        queue = Volley.newRequestQueue(this);
        initMemoryCache();

        // Обработчики кнопок
        buttonNext.setOnClickListener(v -> getNextUser());
        buttonPrev.setOnClickListener(v -> getPrevUser());
    }

    @Override
    protected void onStart() {
        super.onStart();
        getNextUser();  // Загружаем первого пользователя при старте
    }

    /**
     * Инициализация кэша в памяти (LruCache)
     * Храним 1/8 от доступной памяти
     */
    private void initMemoryCache() {
        final int maxMemory = (int) (Runtime.getRuntime().maxMemory() / 1024);
        final int cacheSize = maxMemory / 8;

        memoryCache = new LruCache<String, Bitmap>(cacheSize) {
            @Override
            protected int sizeOf(String key, Bitmap bitmap) {
                return bitmap.getByteCount() / 1024;
            }
        };
    }

    /**
     * Загрузка следующего пользователя (NEXT)
     */
    private void getNextUser() {
        progressBar.setVisibility(ProgressBar.VISIBLE);

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET,
                apiUrl,
                null,
                response -> {
                    try {
                        // Парсим JSON ответ
                        String pictureUrl = response.getJSONArray("results")
                                .getJSONObject(0)
                                .getJSONObject("picture")
                                .getString("large");

                        String firstName = response.getJSONArray("results")
                                .getJSONObject(0)
                                .getJSONObject("name")
                                .getString("first");

                        String lastName = response.getJSONArray("results")
                                .getJSONObject(0)
                                .getJSONObject("name")
                                .getString("last");

                        String email = response.getJSONArray("results")
                                .getJSONObject(0)
                                .getString("email");

                        // Генерируем уникальный ID (используем email + время)
                        String userId = email + System.currentTimeMillis();
                        String fullName = firstName + " " + lastName;

                        // Создаем объект пользователя
                        User user = new User(userId, fullName, email, pictureUrl);
                        userList.add(user);

                        // Отображаем текстовые данные
                        nameText.setText(fullName);
                        emailText.setText(email);

                        // Загружаем и отображаем аватар
                        displayAvatar(pictureUrl, userId);

                        progressBar.setVisibility(ProgressBar.GONE);

                    } catch (JSONException e) {
                        e.printStackTrace();
                        Toast.makeText(this, "Ошибка парсинга данных", Toast.LENGTH_SHORT).show();
                        progressBar.setVisibility(ProgressBar.GONE);
                    }
                },
                error -> {
                    Toast.makeText(this, "Ошибка сети: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    progressBar.setVisibility(ProgressBar.GONE);
                }
        );

        queue.add(request);
    }

    /**
     * Загрузка предыдущего пользователя (PREV) - из кэша
     */
    private void getPrevUser() {
        if (userList.size() > 1) {
            // Удаляем текущего и показываем предыдущего
            userList.remove(userList.size() - 1);
            User prevUser = userList.get(userList.size() - 1);

            // Отображаем текстовые данные
            nameText.setText(prevUser.fullName);
            emailText.setText(prevUser.email);

            // Пытаемся достать аватар из кэша
            Bitmap cachedAvatar = getBitmapFromMemCache(prevUser.id);
            if (cachedAvatar != null) {
                avatarImage.setImageBitmap(cachedAvatar);
            } else {
                // Если в кэше нет — загружаем заново
                displayAvatar(prevUser.pictureUrl, prevUser.id);
            }
        } else {
            Toast.makeText(this, "Это первый пользователь, нет предыдущего", Toast.LENGTH_SHORT).show();
        }
    }

    /**
     * Загрузка аватара через ImageRequest Volley
     */
    private void displayAvatar(String url, String userId) {
        ImageRequest imageRequest = new ImageRequest(
                url,
                bitmap -> {
                    // Сжимаем изображение
                    Bitmap compressed = compressImage(bitmap);
                    avatarImage.setImageBitmap(compressed);
                    // Сохраняем в кэш
                    addBitmapToMemoryCache(userId, compressed);
                },
                0,   // ширина (0 = оригинал)
                0,   // высота (0 = оригинал)
                ImageView.ScaleType.CENTER_CROP,
                Bitmap.Config.RGB_565,  // Экономит память
                error -> {
                    Toast.makeText(this, "Ошибка загрузки изображения", Toast.LENGTH_SHORT).show();
                    avatarImage.setImageResource(android.R.drawable.ic_menu_gallery);
                }
        );

        queue.add(imageRequest);
    }

    /**
     * Сжатие изображения в зависимости от размера
     */
    private Bitmap compressImage(Bitmap origBitmap) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        int byteCountInMB = origBitmap.getByteCount() / (1024 * 1024);

        // Выбираем качество в зависимости от размера
        int quality;
        if (byteCountInMB < 2) {
            quality = 85;
        } else if (byteCountInMB < 3) {
            quality = 70;
        } else if (byteCountInMB < 4) {
            quality = 50;
        } else {
            quality = 30;
        }

        origBitmap.compress(Bitmap.CompressFormat.JPEG, quality, out);
        return BitmapFactory.decodeStream(new ByteArrayInputStream(out.toByteArray()));
    }

    /**
     * Сохранение Bitmap в кэш
     */
    private void addBitmapToMemoryCache(String key, Bitmap bitmap) {
        if (getBitmapFromMemCache(key) == null) {
            memoryCache.put(key, bitmap);
        }
    }

    /**
     * Получение Bitmap из кэша
     */
    private Bitmap getBitmapFromMemCache(String key) {
        return memoryCache.get(key);
    }
}