package com.example.borrowbuddy;

import android.graphics.BitmapFactory;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.borrowbuddy.model.MarketplaceItem;

import java.util.ArrayList;
import java.util.List;

public class NearbyItemsAdapter
        extends RecyclerView.Adapter<NearbyItemsAdapter.Holder> {

    public interface Click {
        void onClick(MarketplaceItem item);
    }

    private final List<MarketplaceItem> items = new ArrayList<>();
    private final Click click;

    public NearbyItemsAdapter(Click click) {
        this.click = click;
    }

    public void setItems(List<MarketplaceItem> newItems) {
        items.clear();

        if (newItems != null) {
            items.addAll(newItems);
        }

        notifyDataSetChanged();
    }

    private GradientDrawable rounded(
            int color,
            int radiusDp,
            int borderColor,
            int density
    ) {
        GradientDrawable drawable = new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(radiusDp * density);
        drawable.setStroke(density, borderColor);

        return drawable;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {

        int dp = (int) (
                parent.getResources()
                        .getDisplayMetrics().density + 0.5f
        );

        LinearLayout card = new LinearLayout(parent.getContext());

        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(Gravity.CENTER_VERTICAL);

        card.setPadding(
                13 * dp,
                13 * dp,
                13 * dp,
                13 * dp
        );

        card.setBackground(
                rounded(0xFFFFFFFF, 22, 0xFFF0E4EA, dp)
        );

        card.setElevation(2 * dp);

        RecyclerView.LayoutParams cardParams =
                new RecyclerView.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = 12 * dp;

        card.setLayoutParams(cardParams);

        ImageView image = new ImageView(parent.getContext());

        image.setLayoutParams(
                new LinearLayout.LayoutParams(
                        94 * dp,
                        94 * dp
                )
        );

        image.setScaleType(ImageView.ScaleType.CENTER_CROP);

        image.setBackground(
                rounded(0xFFF8E7F0, 16, 0xFFF0E4EA, dp)
        );

        image.setClipToOutline(true);

        LinearLayout textColumn =
                new LinearLayout(parent.getContext());

        textColumn.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams textParams =
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                );

        textParams.leftMargin = 13 * dp;

        textColumn.setLayoutParams(textParams);

        TextView name = makeText(
                parent, 16, 0xFF281B27, true
        );

        name.setMaxLines(2);

        TextView details = makeText(
                parent, 12, 0xFF806C7A, false
        );

        details.setLineSpacing(2 * dp, 1f);

        LinearLayout.LayoutParams detailsParams =
                new LinearLayout.LayoutParams(-1, -2);

        detailsParams.topMargin = 5 * dp;

        details.setLayoutParams(detailsParams);

        TextView price = makeText(
                parent, 15, 0xFFC92F79, true
        );

        LinearLayout.LayoutParams priceParams =
                new LinearLayout.LayoutParams(-1, -2);

        priceParams.topMargin = 8 * dp;

        price.setLayoutParams(priceParams);

        textColumn.addView(name);
        textColumn.addView(details);
        textColumn.addView(price);

        card.addView(image);
        card.addView(textColumn);

        return new Holder(
                card,
                image,
                name,
                details,
                price
        );
    }

    private TextView makeText(
            ViewGroup parent,
            int size,
            int color,
            boolean bold
    ) {

        TextView text = new TextView(parent.getContext());

        text.setTextSize(size);
        text.setTextColor(color);

        if (bold) {
            text.setTypeface(
                    Typeface.DEFAULT,
                    Typeface.BOLD
            );
        }

        return text;
    }

    @Override
    public void onBindViewHolder(
            @NonNull Holder holder,
            int position
    ) {

        MarketplaceItem item = items.get(position);

        holder.name.setText(item.name);

        String category =
                item.category == null || item.category.isEmpty()
                        ? "Other"
                        : item.category;

        String area =
                item.area == null || item.area.isEmpty()
                        ? "Location not set"
                        : item.area;

        StringBuilder metadata =
                new StringBuilder(category)
                        .append("  •  ")
                        .append(area);

        if (item.distanceLabel != null &&
                !item.distanceLabel.isEmpty()) {

            metadata.append("  •  ")
                    .append(item.distanceLabel);
        }

        metadata.append("  •  ")
                .append(item.available
                        ? "Available"
                        : "Unavailable");

        holder.details.setText(metadata.toString());

        holder.price.setText(
                "PKR " + (long) item.pricePerDay + " / day"
        );

        if (item.imageBase64 != null &&
                !item.imageBase64.isEmpty()) {

            try {

                byte[] imageBytes = Base64.decode(
                        item.imageBase64,
                        Base64.DEFAULT
                );

                holder.image.setImageBitmap(
                        BitmapFactory.decodeByteArray(
                                imageBytes,
                                0,
                                imageBytes.length
                        )
                );

            } catch (Exception ignored) {

                holder.image.setImageResource(
                        android.R.drawable.ic_menu_gallery
                );
            }

        } else {

            holder.image.setImageResource(
                    android.R.drawable.ic_menu_gallery
            );
        }

        holder.itemView.setOnClickListener(v -> {

            if (click != null) {
                click.onClick(item);
            }

        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class Holder extends RecyclerView.ViewHolder {

        final ImageView image;
        final TextView name;
        final TextView details;
        final TextView price;

        Holder(
                View itemView,
                ImageView image,
                TextView name,
                TextView details,
                TextView price
        ) {

            super(itemView);

            this.image = image;
            this.name = name;
            this.details = details;
            this.price = price;
        }
    }
}