package com.example.laba9_10.network;

import com.example.laba9_10.model.RecipeResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Query;

public interface RecipeApiService {
    @GET("recipes/random")
    Call<RecipeResponse> getRandomRecipes(
            @Query("number") int count,
            @Query("apiKey") String apiKey
    );
}