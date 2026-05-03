package com.example.laba9_10.adapter;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.laba9_10.R;

public class RecipeViewHolder extends RecyclerView.ViewHolder {

    ImageView imageView;
    TextView titleText;
    TextView timeText;
    TextView servingsText;

    public RecipeViewHolder(View itemView) {
        super(itemView);
        imageView = itemView.findViewById(R.id.recipe_image);
        titleText = itemView.findViewById(R.id.recipe_title);
        timeText = itemView.findViewById(R.id.recipe_time);
        servingsText = itemView.findViewById(R.id.recipe_servings);
    }
}