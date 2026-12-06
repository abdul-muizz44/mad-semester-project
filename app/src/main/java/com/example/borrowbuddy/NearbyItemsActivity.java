package com.example.borrowbuddy;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.borrowbuddy.marketplace.MarketplaceRepository;
import com.example.borrowbuddy.model.MarketplaceItem;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public class NearbyItemsActivity extends AppCompatActivity {

    private static final int LOCATION_PERMISSION_REQUEST = 70;

    private static final int PINK = 0xFFE84D98;
    private static final int DARK_PINK = 0xFFC92F79;
    private static final int BACKGROUND = 0xFFFFF0F7;
    private static final int SURFACE = 0xFFFFFFFF;
    private static final int TEXT = 0xFF281B27;
    private static final int MUTED = 0xFF806C7A;
    private static final int BORDER = 0xFFF0E4EA;

    private final int[] distanceOptions = {5, 10, 25, 50, 0};

    private final String[] distanceLabels = {
            "5 km", "10 km", "25 km", "50 km", "Any"
    };

    private final List<MarketplaceItem> allItems = new ArrayList<>();

    private NearbyItemsAdapter adapter;
    private LocationManager locationManager;
    private Location currentLocation;
    private LocationListener locationListener;

    private LinearLayout distanceChips;
    private TextView locationStatus;
    private TextView resultCount;
    private TextView emptyTitle;
    private TextView emptyMessage;
    private Button locationButton;

    private int selectedDistanceIndex = 0;
    private boolean loadingItems = true;

    private int dp(float value) {
        return (int) (value *
                getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(BACKGROUND);
        getWindow().setNavigationBarColor(BACKGROUND);

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR |
                        View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );

        locationManager =
                (LocationManager) getSystemService(LOCATION_SERVICE);

        buildScreen();
        loadItems();
        requestLocation();
    }

    private void buildScreen() {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BACKGROUND);
        root.setPadding(dp(20), dp(14), dp(20), dp(8));

        setContentView(root);

        TextView brand = text(
                "BORROW BUDDY", 13, DARK_PINK, true
        );

        root.addView(brand);

        TextView title = text(
                "Nearby Items", 29, TEXT, true
        );

        LinearLayout.LayoutParams titleParams =
                new LinearLayout.LayoutParams(-1, -2);

        titleParams.topMargin = dp(7);

        root.addView(title, titleParams);

        TextView subtitle = text(
                "Discover useful items available around you",
                14, MUTED, false
        );

        LinearLayout.LayoutParams subtitleParams =
                new LinearLayout.LayoutParams(-1, -2);

        subtitleParams.topMargin = dp(3);

        root.addView(subtitle, subtitleParams);

        TextView distanceHeading = text(
                "Search distance", 15, TEXT, true
        );

        LinearLayout.LayoutParams headingParams =
                new LinearLayout.LayoutParams(-1, -2);

        headingParams.topMargin = dp(22);

        root.addView(distanceHeading, headingParams);

        HorizontalScrollView chipScroll =
                new HorizontalScrollView(this);

        chipScroll.setHorizontalScrollBarEnabled(false);

        LinearLayout.LayoutParams chipScrollParams =
                new LinearLayout.LayoutParams(-1, -2);

        chipScrollParams.topMargin = dp(10);

        root.addView(chipScroll, chipScrollParams);

        distanceChips = new LinearLayout(this);
        distanceChips.setOrientation(LinearLayout.HORIZONTAL);

        chipScroll.addView(distanceChips);

        buildDistanceChips();

        locationButton = new Button(this);

        locationButton.setText("⌖   Find Nearby");
        locationButton.setTextSize(15);
        locationButton.setAllCaps(false);
        locationButton.setTypeface(
                null, android.graphics.Typeface.BOLD
        );
        locationButton.setTextColor(SURFACE);
        locationButton.setBackground(
                background(PINK, 14, 0)
        );
        locationButton.setElevation(dp(2));
        locationButton.setPadding(
                dp(14), dp(5), dp(14), dp(5)
        );

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(-1, dp(54));

        buttonParams.topMargin = dp(17);

        root.addView(locationButton, buttonParams);

        locationButton.setOnClickListener(
                v -> requestLocation()
        );

        LinearLayout locationCard = new LinearLayout(this);

        locationCard.setOrientation(LinearLayout.HORIZONTAL);
        locationCard.setGravity(Gravity.CENTER_VERTICAL);
        locationCard.setPadding(
                dp(13), dp(11), dp(13), dp(11)
        );

        locationCard.setBackground(
                background(SURFACE, 14, BORDER)
        );

        LinearLayout.LayoutParams locationCardParams =
                new LinearLayout.LayoutParams(-1, -2);

        locationCardParams.topMargin = dp(11);

        root.addView(locationCard, locationCardParams);

        TextView locationIcon = text(
                "⌖", 22, DARK_PINK, true
        );

        locationCard.addView(locationIcon);

        locationStatus = text(
                "Getting your location...",
                13, MUTED, false
        );

        LinearLayout.LayoutParams statusParams =
                new LinearLayout.LayoutParams(0, -2, 1);

        statusParams.leftMargin = dp(9);

        locationCard.addView(locationStatus, statusParams);

        TextView resultsHeading = text(
                "Available nearby", 19, TEXT, true
        );

        LinearLayout.LayoutParams resultsHeadingParams =
                new LinearLayout.LayoutParams(-1, -2);

        resultsHeadingParams.topMargin = dp(22);

        root.addView(resultsHeading, resultsHeadingParams);

        resultCount = text(
                "Finding items for you...", 12, MUTED, false
        );

        LinearLayout.LayoutParams countParams =
                new LinearLayout.LayoutParams(-1, -2);

        countParams.topMargin = dp(3);

        root.addView(resultCount, countParams);

        FrameLayout resultsArea = new FrameLayout(this);

        LinearLayout.LayoutParams resultsParams =
                new LinearLayout.LayoutParams(-1, 0, 1);

        resultsParams.topMargin = dp(12);

        root.addView(resultsArea, resultsParams);

        RecyclerView recyclerView = new RecyclerView(this);

        recyclerView.setLayoutManager(
                new LinearLayoutManager(this)
        );

        recyclerView.setClipToPadding(false);

        recyclerView.setPadding(
                0, dp(2), 0, dp(12)
        );

        adapter = new NearbyItemsAdapter(item -> {

            startActivity(
                    new android.content.Intent(
                            NearbyItemsActivity.this,
                            ItemDetailsActivity.class
                    ).putExtra("itemId", item.id)
            );

        });

        recyclerView.setAdapter(adapter);

        resultsArea.addView(
                recyclerView,
                new FrameLayout.LayoutParams(-1, -1)
        );

        LinearLayout emptyState = new LinearLayout(this);

        emptyState.setOrientation(LinearLayout.VERTICAL);
        emptyState.setGravity(Gravity.CENTER);
        emptyState.setPadding(
                dp(24), dp(20), dp(24), dp(20)
        );
        emptyState.setVisibility(View.GONE);

        emptyTitle = text(
                "No nearby items yet", 18, TEXT, true
        );

        emptyTitle.setGravity(Gravity.CENTER);

        emptyState.addView(emptyTitle);

        emptyMessage = text(
                "Try a wider distance or check again later.",
                13, MUTED, false
        );

        emptyMessage.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams emptyMessageParams =
                new LinearLayout.LayoutParams(-1, -2);

        emptyMessageParams.topMargin = dp(7);

        emptyState.addView(
                emptyMessage, emptyMessageParams
        );

        resultsArea.addView(
                emptyState,
                new FrameLayout.LayoutParams(-1, -1)
        );

        emptyTitle.setTag(emptyState);
    }

    private void buildDistanceChips() {

        distanceChips.removeAllViews();

        for (int i = 0; i < distanceLabels.length; i++) {

            final int index = i;

            TextView chip = text(
                    distanceLabels[i],
                    13,
                    i == selectedDistanceIndex ? SURFACE : MUTED,
                    true
            );

            chip.setGravity(Gravity.CENTER);

            chip.setPadding(
                    dp(17), 0, dp(17), 0
            );

            chip.setMinHeight(dp(42));

            chip.setBackground(
                    background(
                            i == selectedDistanceIndex ? PINK : SURFACE,
                            22,
                            i == selectedDistanceIndex ? PINK : BORDER
                    )
            );

            LinearLayout.LayoutParams params =
                    new LinearLayout.LayoutParams(-2, dp(42));

            params.rightMargin = dp(8);

            distanceChips.addView(chip, params);

            chip.setOnClickListener(v -> {

                selectedDistanceIndex = index;

                buildDistanceChips();

                filterItems();
            });
        }
    }

    private TextView text(
            String value,
            int size,
            int color,
            boolean bold
    ) {

        TextView view = new TextView(this);

        view.setText(value);
        view.setTextSize(size);
        view.setTextColor(color);

        if (bold) {
            view.setTypeface(
                    null, android.graphics.Typeface.BOLD
            );
        }

        return view;
    }

    private android.graphics.drawable.GradientDrawable background(
            int color,
            int radius,
            int strokeColor
    ) {

        android.graphics.drawable.GradientDrawable drawable =
                new android.graphics.drawable.GradientDrawable();

        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));

        if (strokeColor != 0) {
            drawable.setStroke(dp(1), strokeColor);
        }

        return drawable;
    }

    private void loadItems() {

        loadingItems = true;

        updateEmptyState();

        MarketplaceRepository.fetchAll(
                new MarketplaceRepository.Callback<List<MarketplaceItem>>() {

                    @Override
                    public void success(List<MarketplaceItem> items) {

                        if (isFinishing() || isDestroyed()) return;

                        allItems.clear();

                        if (items != null) {
                            allItems.addAll(items);
                        }

                        loadingItems = false;

                        filterItems();
                    }

                    @Override
                    public void failure(Exception error) {

                        if (isFinishing() || isDestroyed()) return;

                        loadingItems = false;

                        resultCount.setText(
                                "We couldn't load listings."
                        );

                        showEmpty(
                                "Unable to load items",
                                "Please check your internet connection and try again."
                        );
                    }
                });
    }

    private void requestLocation() {

        boolean fineGranted =
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        boolean coarseGranted =
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        if (!fineGranted && !coarseGranted) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    LOCATION_PERMISSION_REQUEST
            );

            locationStatus.setText(
                    "Allow location access to calculate nearby items."
            );

            return;
        }

        if (!isLocationEnabled()) {

            locationStatus.setText(
                    "Turn on GPS or location services to find nearby items."
            );

            Toast.makeText(
                    this,
                    "Please enable your device location.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        locationButton.setText("Finding Your Location...");
        locationButton.setEnabled(false);

        locationStatus.setText(
                "Getting your current location..."
        );

        try {

            // Do not use an old cached location here. A stale fix can place
            // a user in another city (for example Islamabad instead of Jhelum).
            // Wait for a fresh location update before showing nearby listings.
            currentLocation = null;
            filterItems();

            Criteria criteria = new Criteria();
            criteria.setAccuracy(Criteria.ACCURACY_FINE);

            String provider = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
                    ? LocationManager.GPS_PROVIDER
                    : LocationManager.NETWORK_PROVIDER;

            locationListener = new LocationListener() {

                @Override
                public void onLocationChanged(
                        @NonNull Location location
                ) {

                    currentLocation = location;

                    stopLocationUpdates();

                    onLocationReady(location);
                }

                @Override
                public void onStatusChanged(
                        String provider,
                        int status,
                        Bundle extras
                ) { }

                @Override
                public void onProviderEnabled(
                        @NonNull String provider
                ) { }

                @Override
                public void onProviderDisabled(
                        @NonNull String provider
                ) { }
            };

            locationManager.requestLocationUpdates(
                    provider,
                    1000L,
                    0f,
                    locationListener,
                    Looper.getMainLooper()
            );

        } catch (SecurityException error) {

            locationButton.setEnabled(true);

            locationButton.setText(
                    "⌖   Find Nearby"
            );

            locationStatus.setText(
                    "Location permission was denied."
            );

        } catch (Exception error) {

            locationButton.setEnabled(true);

            locationButton.setText(
                    "⌖   Find Nearby"
            );

            locationStatus.setText(
                    "Couldn't get location. Please try again."
            );
        }
    }

    private Location getBestLastKnownLocation() {

        Location best = null;

        try {

            for (String provider :
                    locationManager.getProviders(true)) {

                Location candidate =
                        locationManager.getLastKnownLocation(provider);

                if (candidate != null &&
                        (best == null ||
                                candidate.getTime() > best.getTime())) {

                    best = candidate;
                }
            }

        } catch (SecurityException ignored) { }

        return best;
    }

    private boolean isLocationEnabled() {

        try {

            return locationManager.isProviderEnabled(
                    LocationManager.GPS_PROVIDER
            ) || locationManager.isProviderEnabled(
                    LocationManager.NETWORK_PROVIDER
            );

        } catch (Exception ignored) {

            return false;
        }
    }

    private void onLocationReady(Location location) {

        locationButton.setEnabled(true);

        locationButton.setText(
                "⌖   Find Nearby"
        );

        locationStatus.setText(String.format(
                Locale.getDefault(),
                "Location updated • %.5f, %.5f",
                location.getLatitude(), location.getLongitude()
        ));

        filterItems();
    }

    private void stopLocationUpdates() {

        if (locationManager != null &&
                locationListener != null) {

            try {

                locationManager.removeUpdates(
                        locationListener
                );

            } catch (SecurityException ignored) { }
        }

        locationListener = null;
    }

    private void filterItems() {

        if (adapter == null) return;

        List<MarketplaceItem> filtered =
                new ArrayList<>();

        float maxDistance =
                distanceOptions[selectedDistanceIndex];

        for (MarketplaceItem original : allItems) {

            if (!original.available ||
                    !original.hasLocation) {
                continue;
            }

            MarketplaceItem item =
                    copyItem(original);

            // Nearby results must never fall back to all-city/all-country items.
            // Until a fresh GPS/network fix is received, show an empty state.
            if (currentLocation == null) {
                continue;
            }

            float[] distance = new float[1];

            Location.distanceBetween(
                    currentLocation.getLatitude(),
                    currentLocation.getLongitude(),
                    item.latitude,
                    item.longitude,
                    distance
            );

            float km = distance[0] / 1000f;

            if (maxDistance == 0 || km <= maxDistance) {

                item.distanceLabel = String.format(
                        Locale.getDefault(),
                        "%.1f km away",
                        km
                );

                filtered.add(item);
            }
        }

        if (currentLocation != null) {

            Collections.sort(
                    filtered,
                    Comparator.comparingDouble(
                            this::distanceInKm
                    )
            );
        }

        adapter.setItems(filtered);

        if (loadingItems) {

            resultCount.setText(
                    "Loading available listings..."
            );

            return;
        }

        resultCount.setText(
                filtered.size() +
                        (filtered.size() == 1
                                ? " item found"
                                : " items found")
        );

        if (currentLocation == null) {
            resultCount.setText("Waiting for your current location");
            showEmpty(
                    "Location needed",
                    "Allow location access, then tap Find Nearby to search for items around you."
            );
            return;
        }

        if (filtered.isEmpty()) {
            showEmpty(
                    "No item nearby",
                    "No available items were found within " +
                            (maxDistance == 0 ? "your selected area" : ((int) maxDistance + " km")) +
                            ". Try a wider distance later."
            );
        } else {
            hideEmpty();
        }
    }

    private double distanceInKm(MarketplaceItem item) {

        if (currentLocation == null) {
            return Double.MAX_VALUE;
        }

        float[] result = new float[1];

        Location.distanceBetween(
                currentLocation.getLatitude(),
                currentLocation.getLongitude(),
                item.latitude,
                item.longitude,
                result
        );

        return result[0] / 1000.0;
    }

    private MarketplaceItem copyItem(
            MarketplaceItem source
    ) {

        MarketplaceItem item =
                new MarketplaceItem();

        item.id = source.id;
        item.ownerId = source.ownerId;
        item.ownerName = source.ownerName;
        item.name = source.name;
        item.description = source.description;
        item.category = source.category;
        item.area = source.area;
        item.imageBase64 = source.imageBase64;
        item.pricePerDay = source.pricePerDay;
        item.available = source.available;
        item.latitude = source.latitude;
        item.longitude = source.longitude;
        item.hasLocation = source.hasLocation;
        item.createdAt = source.createdAt;
        item.distanceLabel = source.distanceLabel;

        return item;
    }

    private void showEmpty(
            String title,
            String message
    ) {

        if (emptyTitle == null) return;

        emptyTitle.setText(title);
        emptyMessage.setText(message);

        emptyTitle.setVisibility(View.VISIBLE);
        emptyMessage.setVisibility(View.VISIBLE);

        View emptyState =
                (View) emptyTitle.getTag();

        if (emptyState != null) {
            emptyState.setVisibility(View.VISIBLE);
        }
    }

    private void hideEmpty() {

        if (emptyTitle == null) return;

        View emptyState =
                (View) emptyTitle.getTag();

        if (emptyState != null) {
            emptyState.setVisibility(View.GONE);
        }
    }

    private void updateEmptyState() {

        if (loadingItems) {

            showEmpty(
                    "Loading nearby items",
                    "Please wait while we find available listings."
            );
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults
    ) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode == LOCATION_PERMISSION_REQUEST) {

            boolean granted = false;

            for (int result : grantResults) {

                if (result == PackageManager.PERMISSION_GRANTED) {

                    granted = true;

                    break;
                }
            }

            if (granted) {

                requestLocation();

            } else {

                currentLocation = null;
                locationStatus.setText(
                        "Location permission is required for nearby results."
                );

                locationButton.setEnabled(true);
                locationButton.setText("⌖   Find Nearby");
                filterItems();
            }
        }
    }

    @Override
    protected void onDestroy() {

        stopLocationUpdates();

        super.onDestroy();
    }
}