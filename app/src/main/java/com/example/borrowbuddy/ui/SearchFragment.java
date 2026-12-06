
package com.example.borrowbuddy.ui;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.borrowbuddy.ItemDetailsActivity;
import com.example.borrowbuddy.marketplace.MarketplaceItemAdapter;
import com.example.borrowbuddy.marketplace.MarketplaceRepository;
import com.example.borrowbuddy.model.MarketplaceItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SearchFragment extends Fragment {

    private MarketplaceItemAdapter adapter;

    private List<MarketplaceItem> all = new ArrayList<>();

    private EditText query, min, max;

    private Spinner cat;

    private CheckBox available;

    private Button searchButton;

    private int dp(float value) {
        return (int) (value *
                getResources().getDisplayMetrics().density + 0.5f);
    }

    // Rounded background with subtle rose border
    private GradientDrawable shape(int color, int radius) {

        GradientDrawable drawable = new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        drawable.setStroke(dp(1), 0xFFF0E4EA);

        return drawable;
    }

    private TextView label(String text, int size) {

        TextView t = new TextView(requireContext());

        t.setText(text);
        t.setTextSize(size);
        t.setTextColor(0xFF281B27);
        t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);

        return t;
    }

    private EditText field(String hint, int inputType) {

        EditText e = new EditText(requireContext());

        e.setSingleLine(true);
        e.setTextSize(14);
        e.setHint(hint);
        e.setInputType(inputType);

        e.setPadding(dp(15), dp(10), dp(15), dp(10));

        e.setBackground(shape(Color.WHITE, 12));

        e.setTextColor(0xFF281B27);
        e.setHintTextColor(0xFF9A8793);

        return e;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {

        LinearLayout root = new LinearLayout(requireContext());

        root.setOrientation(LinearLayout.VERTICAL);

        root.setPadding(dp(19), dp(18), dp(19), dp(8));

        root.setBackgroundColor(0xFFFFF0F7);

        // HEADER

        TextView eyebrow = new TextView(requireContext());

        eyebrow.setText("BORROW BUDDY");
        eyebrow.setTextColor(0xFFC92F79);
        eyebrow.setTextSize(12);
        eyebrow.setTypeface(null, Typeface.BOLD);

        root.addView(eyebrow);

        TextView title = label("Find something to rent", 24);

        LinearLayout.LayoutParams tlp =
                new LinearLayout.LayoutParams(-1, -2);

        tlp.topMargin = dp(5);

        root.addView(title, tlp);

        TextView subtitle = new TextView(requireContext());

        subtitle.setText("Search useful items around you");
        subtitle.setTextColor(0xFF806C7A);
        subtitle.setTextSize(13);

        LinearLayout.LayoutParams slp =
                new LinearLayout.LayoutParams(-1, -2);

        slp.topMargin = dp(4);

        root.addView(subtitle, slp);


        // SEARCH BAR WITH SEARCH BUTTON

        LinearLayout searchContainer = new LinearLayout(requireContext());

        searchContainer.setOrientation(LinearLayout.HORIZONTAL);
        searchContainer.setGravity(android.view.Gravity.CENTER_VERTICAL);
        searchContainer.setPadding(dp(12), dp(4), dp(6), dp(4));

        searchContainer.setBackground(shape(Color.WHITE, 16));

        LinearLayout.LayoutParams searchContainerParams =
                new LinearLayout.LayoutParams(-1, dp(54));

        searchContainerParams.topMargin = dp(17);

        root.addView(searchContainer, searchContainerParams);


        // Search icon

        TextView searchIcon = new TextView(requireContext());

        searchIcon.setText("⌕");
        searchIcon.setTextSize(25);
        searchIcon.setTextColor(0xFF9A8793);

        searchContainer.addView(
                searchIcon,
                new LinearLayout.LayoutParams(dp(28), -2)
        );


        // Search input

        query = new EditText(requireContext());

        query.setSingleLine(true);
        query.setTextSize(14);

        query.setHint("Search items...");
        query.setHintTextColor(0xFF9A8793);

        query.setTextColor(0xFF281B27);

        query.setBackgroundColor(Color.TRANSPARENT);

        query.setPadding(dp(5), dp(5), dp(5), dp(5));

        query.setInputType(
                android.text.InputType.TYPE_CLASS_TEXT |
                        android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        );

        query.setImeOptions(EditorInfo.IME_ACTION_SEARCH);

        LinearLayout.LayoutParams queryParams =
                new LinearLayout.LayoutParams(0, -1, 1);

        searchContainer.addView(query, queryParams);


        // Pink Search button

        searchButton = new Button(requireContext());

        searchButton.setText("Search");
        searchButton.setTextSize(12);
        searchButton.setAllCaps(false);
        searchButton.setTextColor(Color.WHITE);
        searchButton.setTypeface(null, Typeface.BOLD);

        searchButton.setPadding(dp(12), 0, dp(12), 0);

        searchButton.setMinHeight(0);
        searchButton.setMinimumHeight(0);
        searchButton.setMinWidth(0);
        searchButton.setMinimumWidth(0);

        searchButton.setBackground(shape(0xFFE74191, 12));

        searchContainer.addView(
                searchButton,
                new LinearLayout.LayoutParams(-2, dp(42))
        );


        // Search button action

        searchButton.setOnClickListener(v -> performSearch());

        // Keyboard Search action

        query.setOnEditorActionListener((v, actionId, event) -> {

            boolean searchAction =
                    actionId == EditorInfo.IME_ACTION_SEARCH;

            boolean enterAction =
                    event != null &&
                            event.getKeyCode() == KeyEvent.KEYCODE_ENTER &&
                            event.getAction() == KeyEvent.ACTION_DOWN;

            if (searchAction || enterAction) {

                performSearch();

                return true;
            }

            return false;
        });


        // CATEGORY TITLE

        TextView filterTitle = label("Categories & filters", 15);

        LinearLayout.LayoutParams flp =
                new LinearLayout.LayoutParams(-1, -2);

        flp.topMargin = dp(17);

        root.addView(filterTitle, flp);


        // CATEGORY SPINNER

        cat = new Spinner(requireContext());

        String[] cats = {
                "All categories",
                "Electronics",
                "Cameras",
                "Computers",
                "Tools",
                "Sports",
                "Camping",
                "Books",
                "Furniture",
                "Vehicles",
                "Other"
        };

        ArrayAdapter<String> ca = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_dropdown_item,
                cats
        );

        cat.setAdapter(ca);
        cat.setBackground(shape(Color.WHITE, 12));

        LinearLayout.LayoutParams clp =
                new LinearLayout.LayoutParams(-1, dp(48));

        clp.topMargin = dp(9);

        root.addView(cat, clp);


        // MINIMUM AND MAXIMUM PRICE

        LinearLayout prices = new LinearLayout(requireContext());

        prices.setOrientation(LinearLayout.HORIZONTAL);

        min = field(
                "Min PKR",
                android.text.InputType.TYPE_CLASS_NUMBER
        );

        max = field(
                "Max PKR",
                android.text.InputType.TYPE_CLASS_NUMBER
        );

        LinearLayout.LayoutParams ep =
                new LinearLayout.LayoutParams(0, dp(48), 1);

        ep.topMargin = dp(9);
        ep.rightMargin = dp(6);

        prices.addView(min, ep);

        LinearLayout.LayoutParams ep2 =
                new LinearLayout.LayoutParams(0, dp(48), 1);

        ep2.topMargin = dp(9);
        ep2.leftMargin = dp(6);

        prices.addView(max, ep2);

        root.addView(prices);


        // AVAILABLE ITEMS CHECKBOX

        available = new CheckBox(requireContext());

        available.setText("Show available items only");

        available.setTextColor(0xFF806C7A);

        available.setButtonTintList(
                android.content.res.ColorStateList.valueOf(0xFFE84D98)
        );

        root.addView(available);


        // RESULTS TITLE

        TextView results = label("Available items", 17);

        LinearLayout.LayoutParams rlp =
                new LinearLayout.LayoutParams(-1, -2);

        rlp.topMargin = dp(9);

        root.addView(results, rlp);


        // RECYCLER VIEW

        RecyclerView rv = new RecyclerView(requireContext());

        rv.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        adapter = new MarketplaceItemAdapter(this::open);

        rv.setAdapter(adapter);

        LinearLayout.LayoutParams rvp =
                new LinearLayout.LayoutParams(-1, 0, 1);

        rvp.topMargin = dp(10);

        root.addView(rv, rvp);


        // LIVE FILTERING FOR CATEGORY AND PRICE

        TextWatcher watcher = new TextWatcher() {

            @Override
            public void beforeTextChanged(
                    CharSequence s, int start, int count, int after
            ) {}

            @Override
            public void onTextChanged(
                    CharSequence s, int start, int before, int count
            ) {
                filter();
            }

            @Override
            public void afterTextChanged(Editable e) {}
        };

        // Keep live filtering behavior

        query.addTextChangedListener(watcher);

        min.addTextChangedListener(watcher);

        max.addTextChangedListener(watcher);


        cat.setOnItemSelectedListener(
                new AdapterView.OnItemSelectedListener() {

                    @Override
                    public void onItemSelected(
                            AdapterView<?> parent,
                            View view,
                            int position,
                            long id
                    ) {
                        filter();
                    }

                    @Override
                    public void onNothingSelected(
                            AdapterView<?> parent
                    ) {}
                }
        );


        available.setOnCheckedChangeListener(
                (buttonView, isChecked) -> filter()
        );

        return root;
    }


    // SEARCH BUTTON FUNCTION

    private void performSearch() {

        if (!isAdded()) return;

        // Apply search filters

        filter();

        // Close keyboard

        InputMethodManager imm =
                (InputMethodManager) requireContext()
                        .getSystemService(Context.INPUT_METHOD_SERVICE);

        if (imm != null && query != null) {

            imm.hideSoftInputFromWindow(
                    query.getWindowToken(),
                    0
            );
        }

        // Remove cursor focus

        if (query != null) {
            query.clearFocus();
        }
    }


    @Override
    public void onResume() {

        super.onResume();

        MarketplaceRepository.fetchAll(items -> {

            if (isAdded()) {

                all = items;

                filter();
            }
        });
    }


    // FILTER ITEMS

    private void filter() {

        if (adapter == null) return;

        String q = query == null
                ? ""
                : query.getText().toString()
                .trim()
                .toLowerCase(Locale.ROOT);

        String category = cat == null ||
                cat.getSelectedItem() == null
                ? "All categories"
                : cat.getSelectedItem().toString();

        double low = parse(min);

        double high = parse(max);

        List<MarketplaceItem> result = new ArrayList<>();

        for (MarketplaceItem i : all) {

            String name = i.name == null
                    ? ""
                    : i.name.toLowerCase(Locale.ROOT);

            String description = i.description == null
                    ? ""
                    : i.description.toLowerCase(Locale.ROOT);

            String area = i.area == null
                    ? ""
                    : i.area.toLowerCase(Locale.ROOT);

            String itemCategory = i.category == null
                    ? ""
                    : i.category;

            // Search by name, description or area

            if (!q.isEmpty()
                    && !name.contains(q)
                    && !description.contains(q)
                    && !area.contains(q)) {

                continue;
            }

            // Category filter

            if (!category.equals("All categories")
                    && !itemCategory.equalsIgnoreCase(category)) {

                continue;
            }

            // Price filter

            if (i.pricePerDay < low ||
                    (high > 0 && i.pricePerDay > high)) {

                continue;
            }

            // Availability filter

            if (available != null
                    && available.isChecked()
                    && !i.available) {

                continue;
            }

            result.add(i);
        }

        adapter.setItems(result);
    }


    private double parse(EditText e) {

        try {

            return Double.parseDouble(
                    e.getText().toString().trim()
            );

        } catch (Exception ex) {

            return 0;
        }
    }


    // OPEN ITEM DETAILS

    private void open(MarketplaceItem item) {

        startActivity(
                new Intent(
                        requireContext(),
                        ItemDetailsActivity.class
                ).putExtra("itemId", item.id)
        );
    }
}
