package com.example.laba9_10.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.laba9_10.R;
import com.example.laba9_10.model.Recipe;
import com.squareup.picasso.Picasso;
import java.util.List;

public class RecipeAdapter extends RecyclerView.Adapter<RecipeViewHolder> {

    private Context context;
    private List<Recipe> recipes;
    private int lastPosition = -1;  // для отслеживания новых позиций

    public RecipeAdapter(Context context, List<Recipe> recipes) {
        this.context = context;
        this.recipes = recipes;
    }

    public void setRecipes(List<Recipe> newRecipes) {
        this.recipes = newRecipes;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecipeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_recipe, parent, false);
        return new RecipeViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecipeViewHolder holder, int position) {
        Recipe recipe = recipes.get(position);

        holder.titleText.setText(recipe.getTitle());
        holder.timeText.setText(recipe.getReadyInMinutes() + " min");
        holder.servingsText.setText(recipe.getServings() + " servings");

        Picasso.get()
                .load(recipe.getImageUrl())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .error(android.R.drawable.ic_menu_gallery)
                .into(holder.imageView);

        if (position > lastPosition) {
            Animation fadeIn = AnimationUtils.loadAnimation(context, R.anim.fade_in);
            holder.itemView.startAnimation(fadeIn);
            lastPosition = position;
        }

        holder.itemView.setOnClickListener(v -> {
            Animation zoom = AnimationUtils.loadAnimation(context, R.anim.zoom_in);
            v.startAnimation(zoom);

            android.widget.Toast.makeText(context, recipe.getTitle(), android.widget.Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return recipes == null ? 0 : recipes.size();
    }
}