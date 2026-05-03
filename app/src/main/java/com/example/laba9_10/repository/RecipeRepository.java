package com.example.laba9_10.repository;

import android.app.Application;
import android.util.Log;
import androidx.lifecycle.LiveData;
import com.example.laba9_10.ApiConstants;
import com.example.laba9_10.db.RecipeDao;
import com.example.laba9_10.db.RecipeDatabase;
import com.example.laba9_10.model.Recipe;
import com.example.laba9_10.model.RecipeResponse;
import com.example.laba9_10.network.RecipeApiService;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RecipeRepository {

    private static final String TAG = "REPOSITORY";

    private RecipeDao recipeDao;
    private LiveData<List<Recipe>> allRecipes;
    private RecipeApiService apiService;

    public RecipeRepository(Application application) {
        Log.d(TAG, "Repository constructor called");

        RecipeDatabase db = RecipeDatabase.getInstance(application);
        recipeDao = db.recipeDao();
        allRecipes = recipeDao.getAllRecipes();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(ApiConstants.BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        apiService = retrofit.create(RecipeApiService.class);

        Log.d(TAG, "Retrofit initialized");
    }

    public LiveData<List<Recipe>> getAllRecipes() {
        return allRecipes;
    }

    public void fetchAndSaveRecipes() {
        Log.d(TAG, "fetchAndSaveRecipes called");
        Log.d(TAG, "API Key: " + ApiConstants.API_KEY);

        Call<RecipeResponse> call = apiService.getRandomRecipes(10, ApiConstants.API_KEY);
        Log.d(TAG, "Call created");

        call.enqueue(new Callback<RecipeResponse>() {
            @Override
            public void onResponse(Call<RecipeResponse> call, Response<RecipeResponse> response) {
                Log.d(TAG, "onResponse - HTTP code: " + response.code());
                Log.d(TAG, "isSuccessful: " + response.isSuccessful());

                if (response.isSuccessful() && response.body() != null) {
                    List<Recipe> recipes = response.body().getRecipes();
                    Log.d(TAG, "Received recipes count: " + recipes.size());

                    new Thread(() -> {
                        recipeDao.deleteAll();
                        recipeDao.insertAll(recipes);
                        Log.d(TAG, "Recipes saved to database");
                    }).start();
                } else {
                    Log.e(TAG, "Response not successful: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<RecipeResponse> call, Throwable t) {
                Log.e(TAG, "onFailure - Network error: " + t.getMessage());
                t.printStackTrace();
            }
        });
    }
}