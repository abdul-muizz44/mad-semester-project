package com.example.borrowbuddy.marketplace;

import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.util.Base64;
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

public class MarketplaceItemAdapter extends RecyclerView.Adapter<MarketplaceItemAdapter.Holder> {
    public interface Click { void onClick(MarketplaceItem item); }
    private final List<MarketplaceItem> data = new ArrayList<>();
    private final Click click;
    public MarketplaceItemAdapter(Click click) { this.click = click; }
    public void setItems(List<MarketplaceItem> items) {
        data.clear();
        if (items != null) data.addAll(items);
        notifyDataSetChanged();
    }
    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius);
        return d;
    }
    @NonNull @Override public Holder onCreateViewHolder(@NonNull ViewGroup parent, int type) {
        int dp = (int)(parent.getResources().getDisplayMetrics().density + 0.5f);
        LinearLayout card = new LinearLayout(parent.getContext());
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(android.view.Gravity.CENTER_VERTICAL);
        card.setPadding(12*dp, 12*dp, 12*dp, 12*dp);
        card.setBackground(rounded(Color.WHITE, 20*dp));
        RecyclerView.LayoutParams cp = new RecyclerView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cp.bottomMargin = 11*dp;
        card.setLayoutParams(cp);
        card.setElevation(2*dp);

        ImageView image = new ImageView(parent.getContext());
        image.setLayoutParams(new LinearLayout.LayoutParams(88*dp, 88*dp));
        image.setScaleType(ImageView.ScaleType.CENTER_CROP);
        image.setBackground(rounded(0xFFF8E7F0, 15*dp));
        image.setClipToOutline(true);

        LinearLayout texts = new LinearLayout(parent.getContext());
        texts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        tp.leftMargin = 13*dp;
        texts.setLayoutParams(tp);

        TextView name = new TextView(parent.getContext());
        name.setTextSize(15); name.setTextColor(0xFF281B27);
        name.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        TextView meta = new TextView(parent.getContext());
        meta.setTextSize(12); meta.setTextColor(0xFF806C7A);
        LinearLayout.LayoutParams mp = new LinearLayout.LayoutParams(-1, -2);
        mp.topMargin = 5*dp;
        meta.setLayoutParams(mp);
        TextView price = new TextView(parent.getContext());
        price.setTextSize(14); price.setTextColor(0xFFC92F79);
        price.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(-1, -2);
        pp.topMargin = 7*dp;
        price.setLayoutParams(pp);
        texts.addView(name); texts.addView(meta); texts.addView(price);
        card.addView(image); card.addView(texts);
        return new Holder(card, image, name, meta, price);
    }
    @Override public void onBindViewHolder(@NonNull Holder h, int position) {
        MarketplaceItem item = data.get(position);
        h.name.setText(item.name);
        h.meta.setText(item.category + "  •  " + (item.area.isEmpty() ? "Location not set" : item.area)
                + "  •  " + (item.available ? "Available" : "Unavailable"));
        h.price.setText("PKR " + (long)item.pricePerDay + " / day");
        if (item.imageBase64 != null && !item.imageBase64.isEmpty()) {
            try {
                byte[] bytes = Base64.decode(item.imageBase64, Base64.DEFAULT);
                h.image.setImageBitmap(BitmapFactory.decodeByteArray(bytes, 0, bytes.length));
            } catch (Exception ignored) { h.image.setImageResource(android.R.drawable.ic_menu_gallery); }
        } else h.image.setImageResource(android.R.drawable.ic_menu_gallery);
        h.itemView.setOnClickListener(v -> click.onClick(item));
    }
    @Override public int getItemCount() { return data.size(); }
    static class Holder extends RecyclerView.ViewHolder {
        ImageView image; TextView name, meta, price;
        Holder(View view, ImageView image, TextView name, TextView meta, TextView price) {
            super(view); this.image=image; this.name=name; this.meta=meta; this.price=price;
        }
    }
}
