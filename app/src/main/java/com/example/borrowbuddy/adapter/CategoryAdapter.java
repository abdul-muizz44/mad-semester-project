package com.example.borrowbuddy.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.borrowbuddy.R;
import com.example.borrowbuddy.model.Category;

import java.util.List;
import java.util.function.Consumer;

/** Horizontal list of category cards on the Home screen. */
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    private final List<Category> categories;
    private final Consumer<Category> onClick;

    public CategoryAdapter(List<Category> categories, Consumer<Category> onClick) {
        this.categories = categories;
        this.onClick = onClick;
    }

    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        final CardView card;
        final TextView tvEmoji;
        final TextView tvName;

        CategoryViewHolder(@NonNull View view) {
            super(view);
            card = view.findViewById(R.id.cardCategory);
            tvEmoji = view.findViewById(R.id.tvCategoryEmoji);
            tvName = view.findViewById(R.id.tvCategoryName);
        }
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = categories.get(position);
        holder.tvEmoji.setText(category.getEmoji());
        holder.tvName.setText(category.getName());
        holder.card.setCardBackgroundColor(
                ContextCompat.getColor(holder.itemView.getContext(), category.getTintColor()));
        holder.itemView.setOnClickListener(v -> onClick.accept(category));
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }
}
