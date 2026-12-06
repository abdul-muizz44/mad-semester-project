
package com.example.borrowbuddy.ui;

import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.borrowbuddy.AddItemActivity;
import com.example.borrowbuddy.ItemDetailsActivity;
import com.example.borrowbuddy.marketplace.MarketplaceItemAdapter;
import com.example.borrowbuddy.marketplace.MarketplaceRepository;
import com.example.borrowbuddy.model.MarketplaceItem;
import com.google.firebase.auth.FirebaseAuth;

import java.util.List;

public class MyRentalsFragment extends Fragment {

    private MarketplaceItemAdapter adapter;

    private RecyclerView recyclerView;

    private FrameLayout tabContainer;
    private View selectedIndicator;

    private TextView myItemsTab;
    private TextView rentalsTab;
    private RentalDashboard dashboard;

    private TextView pageTitle;
    private TextView pageSubtitle;

    private boolean showingRentals = false;

    private int dp(float value) {
        return (int) (value *
                getResources().getDisplayMetrics().density + 0.5f);
    }

    // Rounded backgrounds
    private GradientDrawable rounded(int color, int radius) {

        GradientDrawable drawable = new GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        drawable.setStroke(dp(1), 0xFFF0E4EA);

        return drawable;
    }

    // Text helper
    private TextView makeText(
            String text,
            int size,
            int color,
            boolean bold
    ) {

        TextView view = new TextView(requireContext());

        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);
        view.setGravity(Gravity.CENTER_VERTICAL);

        if (bold) {
            view.setTypeface(null, Typeface.BOLD);
        }

        return view;
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {

        // MAIN ROOT
        LinearLayout root = new LinearLayout(requireContext());

        root.setOrientation(LinearLayout.VERTICAL);

        root.setPadding(
                dp(20),
                dp(19),
                dp(20),
                dp(8)
        );

        root.setBackgroundColor(0xFFFFF0F7);


        // BRAND NAME
        TextView eyebrow = makeText(
                "BORROW BUDDY",
                12,
                0xFFC92F79,
                true
        );

        root.addView(eyebrow);


        // HEADER
        LinearLayout heading = new LinearLayout(requireContext());

        heading.setGravity(Gravity.CENTER_VERTICAL);
        heading.setOrientation(LinearLayout.HORIZONTAL);

        TextView title = makeText(
                "My Listings",
                24,
                0xFF281B27,
                true
        );

        pageTitle = title;
        heading.addView(
                title,
                new LinearLayout.LayoutParams(0, -2, 1)
        );


        // ADD ITEM BUTTON
        Button addButton = new Button(requireContext());

        addButton.setText("+ Add Item");
        addButton.setTextSize(12);
        addButton.setAllCaps(false);
        addButton.setTextColor(0xFFFFFFFF);
        addButton.setTypeface(null, Typeface.BOLD);

        addButton.setBackground(rounded(0xFFE84D98, 12));

        addButton.setPadding(
                dp(12),
                dp(4),
                dp(12),
                dp(4)
        );

        heading.addView(addButton);

        root.addView(heading);

        addButton.setOnClickListener(v -> {

            startActivity(
                    new Intent(
                            requireContext(),
                            AddItemActivity.class
                    )
            );

        });


        // SUBTITLE
        TextView subtitle = makeText(
                "Manage the items you have shared with others",
                13,
                0xFF806C7A,
                false
        );

        LinearLayout.LayoutParams subtitleParams =
                new LinearLayout.LayoutParams(-1, -2);

        subtitleParams.topMargin = dp(4);

        pageSubtitle = subtitle;
        root.addView(subtitle, subtitleParams);


        // TABS CONTAINER
        tabContainer = new FrameLayout(requireContext());

        tabContainer.setBackground(
                rounded(0xFFF9DCEB, 30)
        );

        LinearLayout.LayoutParams tabParams =
                new LinearLayout.LayoutParams(-1, dp(52));

        tabParams.topMargin = dp(16);

        root.addView(tabContainer, tabParams);


        // WHITE SLIDING INDICATOR
        selectedIndicator = new View(requireContext());

        selectedIndicator.setBackground(
                rounded(0xFFFFFFFF, 30)
        );

        FrameLayout.LayoutParams indicatorParams =
                new FrameLayout.LayoutParams(
                        0,
                        dp(44),
                        Gravity.START | Gravity.CENTER_VERTICAL
                );

        indicatorParams.leftMargin = dp(4);

        tabContainer.addView(
                selectedIndicator,
                indicatorParams
        );


        // MY ITEMS TAB
        myItemsTab = new TextView(requireContext());

        myItemsTab.setText("My Items");
        myItemsTab.setTextSize(13);
        myItemsTab.setGravity(Gravity.CENTER);
        myItemsTab.setTypeface(null, Typeface.BOLD);
        myItemsTab.setTextColor(0xFFC92F79);

        FrameLayout.LayoutParams myItemsParams =
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        Gravity.START
                );

        myItemsParams.width = 0;

        tabContainer.addView(myItemsTab, myItemsParams);


        // RENTALS TAB
        rentalsTab = new TextView(requireContext());

        rentalsTab.setText("Rentals");
        rentalsTab.setTextSize(13);
        rentalsTab.setGravity(Gravity.CENTER);
        rentalsTab.setTextColor(0xFF806C7A);

        FrameLayout.LayoutParams rentalsParams =
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        Gravity.END
                );

        rentalsParams.width = 0;

        tabContainer.addView(rentalsTab, rentalsParams);


        // SET TAB WIDTHS AFTER MEASUREMENT
        tabContainer.post(() -> {

            int halfWidth = tabContainer.getWidth() / 2;

            FrameLayout.LayoutParams leftParams =
                    (FrameLayout.LayoutParams)
                            myItemsTab.getLayoutParams();

            leftParams.width = halfWidth;

            myItemsTab.setLayoutParams(leftParams);


            FrameLayout.LayoutParams rightParams =
                    (FrameLayout.LayoutParams)
                            rentalsTab.getLayoutParams();

            rightParams.width = halfWidth;

            rightParams.gravity = Gravity.END;

            rentalsTab.setLayoutParams(rightParams);


            FrameLayout.LayoutParams indicatorLp =
                    (FrameLayout.LayoutParams)
                            selectedIndicator.getLayoutParams();

            indicatorLp.width = halfWidth - dp(8);

            selectedIndicator.setLayoutParams(indicatorLp);

        });


        // CONTENT AREA
        FrameLayout content = new FrameLayout(requireContext());

        LinearLayout.LayoutParams contentParams =
                new LinearLayout.LayoutParams(-1, 0, 1);

        contentParams.topMargin = dp(14);

        root.addView(content, contentParams);


        // RECYCLER VIEW
        recyclerView = new RecyclerView(requireContext());

        recyclerView.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        adapter = new MarketplaceItemAdapter(this::details);

        recyclerView.setAdapter(adapter);

        recyclerView.setClipToPadding(false);

        recyclerView.setPadding(0, dp(2), 0, dp(10));

        content.addView(
                recyclerView,
                new FrameLayout.LayoutParams(-1, -1)
        );


        // RENTALS DASHBOARD
        dashboard = new RentalDashboard(requireContext());
        dashboard.setVisibility(View.GONE);
        content.addView(dashboard, new FrameLayout.LayoutParams(-1, -1));

        // TAB CLICK LISTENERS
        myItemsTab.setOnClickListener(v -> showMyItems());

        rentalsTab.setOnClickListener(v -> showRentals());


        return root;
    }


    // SHOW MY ITEMS
    private void showMyItems() {

        if (showingRentals == false) return;

        showingRentals = false;
        pageTitle.setText("My Listings");
        pageSubtitle.setText("Manage the items you have shared with others");

        // Smooth white indicator movement
        float targetX = dp(4);

        selectedIndicator.animate()
                .translationX(targetX)
                .setDuration(300)
                .start();

        myItemsTab.setTextColor(0xFFC92F79);
        myItemsTab.setTypeface(null, Typeface.BOLD);

        rentalsTab.setTextColor(0xFF806C7A);
        rentalsTab.setTypeface(null, Typeface.NORMAL);

        dashboard.setVisibility(View.GONE);
        dashboard.stop();

        recyclerView.setVisibility(View.VISIBLE);

        load();
    }


    // SHOW RENTALS
    private void showRentals() {

        if (showingRentals) return;

        showingRentals = true;
        pageTitle.setText("My Rentals");
        pageSubtitle.setText("Track bookings, requests and returns");

        // Slide white indicator to Rentals
        float targetX = tabContainer.getWidth() / 2f;

        selectedIndicator.animate()
                .translationX(targetX)
                .setDuration(300)
                .start();

        rentalsTab.setTextColor(0xFFC92F79);
        rentalsTab.setTypeface(null, Typeface.BOLD);

        myItemsTab.setTextColor(0xFF806C7A);
        myItemsTab.setTypeface(null, Typeface.NORMAL);

        // Hide listings
        recyclerView.setVisibility(View.GONE);

        dashboard.setVisibility(View.VISIBLE);
        dashboard.start();
    }


    // LOAD EXISTING FIRESTORE LISTINGS
    @Override
    public void onResume() {

        super.onResume();

        if (showingRentals) {
            dashboard.start();
        } else {
            load();
        }
    }


    @Override
    public void onStop() {
        super.onStop();
        dashboard.stop();
    }

    @Override
    public void onDestroyView() {
        dashboard.stop();
        showingRentals = false;
        adapter = null;
        super.onDestroyView();
    }

    private void load() {

        if (!isAdded() || adapter == null) return;

        String uid = FirebaseAuth.getInstance().getUid();

        if (uid == null) {

            Toast.makeText(
                    requireContext(),
                    "Sign in to manage your listings",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        MarketplaceRepository.fetchOwned(uid, items -> {

            if (!isAdded() || adapter == null || showingRentals) return;

            adapter.setItems(items);

        });
    }


    // ITEM DETAILS / EDIT / DELETE
    private void details(MarketplaceItem item) {

        String uid = FirebaseAuth.getInstance().getUid();

        if (uid != null && uid.equals(item.ownerId)) {

            new android.app.AlertDialog.Builder(requireContext())

                    .setTitle(item.name)

                    .setItems(
                            new String[]{
                                    "View details",
                                    "Edit",
                                    "Delete"
                            },

                            (dialog, which) -> {

                                if (which == 0) {

                                    startActivity(
                                            new Intent(
                                                    requireContext(),
                                                    ItemDetailsActivity.class
                                            ).putExtra("itemId", item.id)
                                    );

                                } else if (which == 1) {

                                    startActivity(
                                            new Intent(
                                                    requireContext(),
                                                    AddItemActivity.class
                                            ).putExtra("itemId", item.id)
                                    );

                                } else {

                                    new android.app.AlertDialog.Builder(
                                            requireContext()
                                    )

                                            .setMessage(
                                                    "Delete this listing permanently?"
                                            )

                                            .setPositiveButton(
                                                    "Delete",
                                                    (d, w) ->

                                                            MarketplaceRepository.db()
                                                                    .collection("items")
                                                                    .document(item.id)
                                                                    .delete()
                                                                    .addOnSuccessListener(v -> load())
                                                                    .addOnFailureListener(e ->
                                                                            Toast.makeText(
                                                                                    requireContext(),
                                                                                    e.getMessage(),
                                                                                    Toast.LENGTH_LONG
                                                                            ).show()
                                                                    )
                                            )

                                            .setNegativeButton("Cancel", null)

                                            .show();
                                }
                            }
                    )

                    .show();

        } else {

            startActivity(
                    new Intent(
                            requireContext(),
                            ItemDetailsActivity.class
                    ).putExtra("itemId", item.id)
            );
        }
    }
}
