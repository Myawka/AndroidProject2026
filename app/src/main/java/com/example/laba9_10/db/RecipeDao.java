package com.example.laba9_10.db;   // ← ВАЖНО: package должен быть таким!

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.example.laba9_10.model.Recipe;
import java.util.List;

@Dao
public interface RecipeDao {   // ← interface, а НЕ class!

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Recipe> recipes);

    @Query("SELECT * FROM recipes")
    LiveData<List<Recipe>> getAllRecipes();

    @Query("DELETE FROM recipes")
    void deleteAll();
}