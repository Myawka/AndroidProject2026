package com.example.laba9_10;

import android.os.Bundle;
import android.view.View;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.airbnb.lottie.LottieAnimationView;
import com.example.laba9_10.adapter.RecipeAdapter;
import com.example.laba9_10.model.Recipe;
import com.example.laba9_10.viewmodel.RecipeViewModel;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private RecipeViewModel recipeViewModel;
    private RecipeAdapter recipeAdapter;
    private RecyclerView recyclerView;
    private LottieAnimationView lottieLoading;
    private List<Recipe> recipeList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerView = findViewById(R.id.recyclerView);
        lottieLoading = findViewById(R.id.lottie_loading);

        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        recipeAdapter = new RecipeAdapter(this, recipeList);
        recyclerView.setAdapter(recipeAdapter);

        recipeViewModel = new ViewModelProvider(this).get(RecipeViewModel.class);


        lottieLoading.setVisibility(View.VISIBLE);

        // Искусственная задержка 3 секунды
        lottieLoading.postDelayed(() -> {
            recipeViewModel.getAllRecipes().observe(this, recipes -> {
                if (recipes != null && !recipes.isEmpty()) {
                    lottieLoading.setVisibility(View.GONE);
                    recipeAdapter.setRecipes(recipes);
                }
            });
            recipeViewModel.fetchRecipes();
        }, 3000);

        recipeViewModel.fetchRecipes();
    }
}