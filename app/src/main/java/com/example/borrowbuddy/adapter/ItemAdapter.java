package com.example.borrowbuddy.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.example.borrowbuddy.R;
import com.example.borrowbuddy.model.RentalItem;
import com.google.android.material.card.MaterialCardView;

import java.util.List;
import java.util.function.Consumer;

/** Vertical list of rental item cards (used on Home and Search). */
public class ItemAdapter extends RecyclerView.Adapter<ItemAdapter.ItemViewHolder> {

    private List<RentalItem> items;
    private final Consumer<RentalItem> onClick;

    public ItemAdapter(List<RentalItem> items, Consumer<RentalItem> onClick) {
        this.items = items;
        this.onClick = onClick;
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        final MaterialCardView tile;
        final TextView tvEmoji;
        final TextView tvName;
        final TextView tvMeta;
        final TextView tvPrice;
        final TextView tvRating;

        ItemViewHolder(@NonNull View view) {
            super(view);
            tile = view.findViewById(R.id.itemTile);
            tvEmoji = view.findViewById(R.id.tvItemEmoji);
            tvName = view.findViewById(R.id.tvItemName);
            tvMeta = view.findViewById(R.id.tvItemMeta);
            tvPrice = view.findViewById(R.id.tvItemPrice);
            tvRating = view.findViewById(R.id.tvItemRating);
        }
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_rental, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        RentalItem item = items.get(position);
        holder.tvEmoji.setText(item.getEmoji());
        holder.tvName.setText(item.getName());
        holder.tvMeta.setText(item.getCategory() + " • " + item.getArea() + " • by " + item.getOwnerName());
        holder.tvPrice.setText("Rs. " + item.getPricePerDay() + "/day");
        holder.tvRating.setText("★ " + item.getRating());
        holder.tile.setCardBackgroundColor(
                ContextCompat.getColor(holder.itemView.getContext(), item.getTintColor()));
        holder.itemView.setOnClickListener(v -> onClick.accept(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /** Used by Search + category filter to refresh the list. */
    public void updateItems(List<RentalItem> newItems) {
        items = newItems;
        notifyDataSetChanged();
    }
}