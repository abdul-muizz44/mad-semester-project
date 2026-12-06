
package com.example.borrowbuddy;

import android.Manifest;
import android.app.Activity;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.location.Address;
import android.location.Geocoder;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.borrowbuddy.marketplace.MarketplaceRepository;
import com.example.borrowbuddy.model.MarketplaceItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddItemActivity extends AppCompatActivity {

    // COLORS

    private static final int PINK = Color.rgb(231, 65, 145);
    private static final int DARK_PINK = Color.rgb(194, 39, 113);
    private static final int LIGHT_PINK = Color.rgb(255, 241, 248);
    private static final int BACKGROUND = Color.rgb(255, 247, 251);
    private static final int BORDER = Color.rgb(240, 228, 234);
    private static final int TEXT = Color.rgb(48, 38, 48);
    private static final int MUTED = Color.rgb(133, 119, 129);
    private static final int WHITE = Color.WHITE;

    // FORM

    private EditText name, desc, price, area;

    private Spinner category;

    private Switch availability;

    private ImageView photo, photoPlaceholder;

    private Button save, locationButton;

    private LinearLayout root;

    private String encoded = "";

    private double lat = 0;
    private double lon = 0;

    private boolean hasLocation = false;
    private boolean isGettingLocation = false;

    private String editingId = "";

    private final ExecutorService geoExecutor =
            Executors.newSingleThreadExecutor();

    private LocationListener locationListener;

    // IMAGE PICKER

    private final ActivityResultLauncher<String> pickImage =
            registerForActivityResult(
                    new ActivityResultContracts.GetContent(),
                    uri -> {
                        if (uri != null) {
                            processImage(uri);
                        }
                    }
            );

    // LOCATION PERMISSION

    private final ActivityResultLauncher<String[]> locationPermission =
            registerForActivityResult(
                    new ActivityResultContracts.RequestMultiplePermissions(),
                    result -> {

                        boolean granted =
                                Boolean.TRUE.equals(
                                        result.get(Manifest.permission.ACCESS_FINE_LOCATION)
                                ) ||
                                        Boolean.TRUE.equals(
                                                result.get(Manifest.permission.ACCESS_COARSE_LOCATION)
                                        );

                        if (granted) {
                            captureLocation();
                        } else {
                            Toast.makeText(
                                    this,
                                    "Location permission is required. You can also enter your address manually.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        editingId = getIntent().getStringExtra("itemId");

        if (editingId == null) {
            editingId = "";
        }

        getWindow().setStatusBarColor(BACKGROUND);
        getWindow().setNavigationBarColor(BACKGROUND);

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR |
                        View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
        );

        buildUi();

        if (!editingId.isEmpty()) {
            loadItem();
        }
    }

    // MAIN SCREEN

    private void buildUi() {

        ScrollView scroll = new ScrollView(this);

        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BACKGROUND);
        scroll.setClipToPadding(false);

        root = new LinearLayout(this);

        root.setOrientation(LinearLayout.VERTICAL);

        root.setPadding(
                dp(18), dp(16), dp(18), dp(28)
        );

        scroll.addView(root);

        setContentView(scroll);

        // HEADER

        TextView title = text(
                editingId.isEmpty()
                        ? "List an Item"
                        : "Edit Item",
                27,
                true,
                TEXT
        );

        LinearLayout.LayoutParams titleParams =
                new LinearLayout.LayoutParams(-1, -2);

        titleParams.bottomMargin = dp(6);

        root.addView(title, titleParams);

        TextView subtitle = text(
                editingId.isEmpty()
                        ? "Share your item and start earning."
                        : "Update your listing details.",
                13,
                false,
                MUTED
        );

        LinearLayout.LayoutParams subtitleParams =
                new LinearLayout.LayoutParams(-1, -2);

        subtitleParams.bottomMargin = dp(19);

        root.addView(subtitle, subtitleParams);

        // PHOTO CARD

        LinearLayout photoCard = outerCard();

        TextView photoTitle = text(
                "Item Photo *", 15, true, TEXT
        );

        photoCard.addView(photoTitle);

        FrameLayout photoBox = new FrameLayout(this);

        GradientDrawable dashed = new GradientDrawable();

        dashed.setColor(LIGHT_PINK);
        dashed.setCornerRadius(dp(12));

        dashed.setStroke(
                Math.max(1, dp(1.5f)),
                BORDER,
                dp(7),
                dp(5)
        );

        photoBox.setBackground(dashed);
        photoBox.setClipToOutline(true);

        LinearLayout.LayoutParams photoBoxParams =
                new LinearLayout.LayoutParams(
                        -1, dp(185)
                );

        photoBoxParams.topMargin = dp(12);

        photoCard.addView(photoBox, photoBoxParams);

        photo = new ImageView(this);

        photo.setScaleType(ImageView.ScaleType.CENTER_CROP);

        photoBox.addView(
                photo,
                new FrameLayout.LayoutParams(-1, -1)
        );

        // CENTERED VECTOR PLACEHOLDER

        photoPlaceholder = new ImageView(this);

        photoPlaceholder.setImageResource(
                R.drawable.ic_add_photo
        );

        photoPlaceholder.setScaleType(
                ImageView.ScaleType.FIT_CENTER
        );

        FrameLayout.LayoutParams iconParams =
                new FrameLayout.LayoutParams(
                        dp(48),
                        dp(48),
                        Gravity.CENTER
                );

        photoBox.addView(photoPlaceholder, iconParams);

        photo.setVisibility(View.GONE);

        Button choosePhoto = secondaryButton(
                "Choose Item Photo"
        );

        LinearLayout.LayoutParams chooseParams =
                new LinearLayout.LayoutParams(-1, dp(48));

        chooseParams.topMargin = dp(12);

        photoCard.addView(choosePhoto, chooseParams);

        choosePhoto.setOnClickListener(
                v -> pickImage.launch("image/*")
        );

        root.addView(photoCard);

        // ITEM INFORMATION CARD

        LinearLayout formCard = outerCard();

        addSectionTitle(
                formCard,
                "Item Information",
                "Provide accurate details about your item."
        );

        name = addInput(
                formCard,
                "Item name",
                "e.g. Gaming Controller",
                1
        );

        desc = addInput(
                formCard,
                "Description",
                "Describe the condition and features of your item",
                4
        );

        addFieldLabel(formCard, "Category *");

        category = new Spinner(this);

        String[] categories = {
                "Select category",
                "Electronics",
                "Cameras",
                "Projectors",
                "Computers",
                "Tools",
                "Sports",
                "Camping",
                "Books",
                "Furniture",
                "Vehicles",
                "Other"
        };

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        categories
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        category.setAdapter(adapter);

        category.setSelection(0);

        category.setPadding(
                dp(10), 0, dp(10), 0
        );

        category.setBackground(inputBackground());

        LinearLayout.LayoutParams spinnerParams =
                new LinearLayout.LayoutParams(-1, dp(52));

        spinnerParams.topMargin = dp(7);
        spinnerParams.bottomMargin = dp(15);

        formCard.addView(category, spinnerParams);

        price = addInput(
                formCard,
                "Daily price (PKR)",
                "Enter rental price",
                1
        );

        root.addView(formCard);

        // LOCATION CARD

        LinearLayout locationCard = outerCard();

        addSectionTitle(
                locationCard,
                "Location",
                "Where can renters collect your item?"
        );

        area = addInput(
                locationCard,
                "Area / address",
                "e.g. Islamabad, F-10",
                1
        );

        locationButton = secondaryButton(
                "⌖  Use My Current Location"
        );

        LinearLayout.LayoutParams locationParams =
                new LinearLayout.LayoutParams(-1, dp(49));

        locationParams.topMargin = dp(12);

        locationCard.addView(locationButton, locationParams);

        locationButton.setOnClickListener(
                v -> requestCurrentLocation()
        );

        root.addView(locationCard);

        // AVAILABILITY CARD

        LinearLayout availabilityCard = outerCard();

        LinearLayout availabilityRow = new LinearLayout(this);

        availabilityRow.setGravity(Gravity.CENTER_VERTICAL);

        availabilityRow.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout availabilityInfo =
                new LinearLayout(this);

        availabilityInfo.setOrientation(
                LinearLayout.VERTICAL
        );

        availabilityInfo.addView(text(
                "Item Availability",
                15,
                true,
                TEXT
        ));

        availabilityInfo.addView(text(
                "Allow renters to request this item.",
                12,
                false,
                MUTED
        ));

        availabilityRow.addView(
                availabilityInfo,
                new LinearLayout.LayoutParams(0, -2, 1)
        );

        availability = new Switch(this);

        availability.setChecked(true);

        availability.setButtonTintList(null);

        availabilityRow.addView(availability);

        availabilityCard.addView(availabilityRow);

        root.addView(availabilityCard);

        // ACTION BUTTONS

        LinearLayout actions = new LinearLayout(this);

        actions.setOrientation(LinearLayout.VERTICAL);

        LinearLayout.LayoutParams actionsParams =
                new LinearLayout.LayoutParams(-1, -2);

        actionsParams.topMargin = dp(5);

        root.addView(actions, actionsParams);

        save = primaryButton(
                editingId.isEmpty()
                        ? "Save Listing"
                        : "Update Listing"
        );

        actions.addView(
                save,
                new LinearLayout.LayoutParams(-1, dp(53))
        );

        save.setOnClickListener(v -> saveItem());

        Button cancel = secondaryButton("Cancel");

        LinearLayout.LayoutParams cancelParams =
                new LinearLayout.LayoutParams(-1, dp(50));

        cancelParams.topMargin = dp(11);

        actions.addView(cancel, cancelParams);

        cancel.setOnClickListener(v -> finish());

        // FOOTER

        TextView footer = text(
                "Borrow Buddy  •  Rent Smart. Use Better.",
                12,
                false,
                MUTED
        );

        footer.setGravity(Gravity.CENTER);

        LinearLayout.LayoutParams footerParams =
                new LinearLayout.LayoutParams(-1, -2);

        footerParams.topMargin = dp(24);

        root.addView(footer, footerParams);
    }

    // OUTER CARD

    private LinearLayout outerCard() {

        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);

        card.setPadding(
                dp(16), dp(17), dp(16), dp(17)
        );

        card.setBackground(cardBackground());

        card.setElevation(dp(2));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);

        params.bottomMargin = dp(15);

        card.setLayoutParams(params);

        return card;
    }

    private GradientDrawable cardBackground() {

        GradientDrawable bg = new GradientDrawable();

        bg.setColor(WHITE);
        bg.setCornerRadius(dp(20));

        bg.setStroke(dp(1), BORDER);

        return bg;
    }

    // INPUT FIELD

    private EditText addInput(
            LinearLayout parent,
            String label,
            String hint,
            int lines
    ) {

        addFieldLabel(parent, label + " *");

        EditText input = new EditText(this);

        input.setHint(hint);

        input.setTextSize(14);

        input.setTextColor(TEXT);

        input.setHintTextColor(MUTED);

        input.setSingleLine(lines == 1);

        input.setMinLines(lines);

        input.setGravity(
                lines == 1
                        ? Gravity.CENTER_VERTICAL
                        : Gravity.TOP
        );

        input.setPadding(
                dp(13), dp(11), dp(13), dp(11)
        );

        input.setBackground(inputBackground());

        input.setInputType(
                label.equals("Daily price (PKR)")
                        ? android.text.InputType.TYPE_CLASS_NUMBER |
                          android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL
                        : android.text.InputType.TYPE_CLASS_TEXT |
                          (lines == 1
                           ? android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                           : android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE)
        );

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);

        params.height = lines == 1 ? dp(52) : dp(112);

        params.topMargin = dp(7);
        params.bottomMargin = dp(15);

        parent.addView(input, params);

        return input;
    }

    private GradientDrawable inputBackground() {

        GradientDrawable bg = new GradientDrawable();

        bg.setColor(WHITE);

        bg.setCornerRadius(dp(12));

        bg.setStroke(dp(1), BORDER);

        return bg;
    }

    private void addFieldLabel(
            LinearLayout parent,
            String value
    ) {

        TextView label = text(
                value, 13, true, MUTED
        );

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);

        params.topMargin = dp(10);

        parent.addView(label, params);
    }

    private void addSectionTitle(
            LinearLayout parent,
            String heading,
            String subtitle
    ) {

        parent.addView(text(
                heading, 18, true, TEXT
        ));

        TextView sub = text(
                subtitle, 12, false, MUTED
        );

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(-1, -2);

        params.topMargin = dp(5);
        params.bottomMargin = dp(12);

        parent.addView(sub, params);
    }

    // BUTTONS

    private Button primaryButton(String value) {

        Button button = new Button(this);

        button.setText(value);

        button.setTextColor(WHITE);

        button.setTextSize(15);

        button.setTypeface(null, Typeface.BOLD);

        button.setAllCaps(false);

        button.setBackground(buttonBackground(PINK));

        button.setElevation(dp(2));

        return button;
    }

    private Button secondaryButton(String value) {

        Button button = new Button(this);

        button.setText(value);

        button.setTextColor(DARK_PINK);

        button.setTextSize(14);

        button.setTypeface(null, Typeface.BOLD);

        button.setAllCaps(false);

        button.setBackground(buttonBackground(LIGHT_PINK));

        return button;
    }

    private GradientDrawable buttonBackground(int color) {

        GradientDrawable bg = new GradientDrawable();

        bg.setColor(color);

        bg.setCornerRadius(dp(12));

        bg.setStroke(dp(1), BORDER);

        return bg;
    }

    // TEXT HELPER

    private TextView text(
            String value,
            int size,
            boolean bold,
            int color
    ) {

        TextView t = new TextView(this);

        t.setText(value);

        t.setTextSize(size);

        t.setTextColor(color);

        if (bold) {
            t.setTypeface(null, Typeface.BOLD);
        }

        return t;
    }

    private int dp(float value) {

        return (int) (
                value *
                        getResources().getDisplayMetrics().density
                        + 0.5f
        );
    }

    // IMAGE PROCESSING

    private void processImage(Uri uri) {

        try {

            InputStream in =
                    getContentResolver().openInputStream(uri);

            Bitmap bitmap = BitmapFactory.decodeStream(in);

            if (in != null) {
                in.close();
            }

            if (bitmap == null) {
                throw new Exception("Invalid image");
            }

            int w = bitmap.getWidth();
            int h = bitmap.getHeight();

            float scale = Math.min(
                    1f,
                    900f / Math.max(w, h)
            );

            Bitmap small = Bitmap.createScaledBitmap(
                    bitmap,
                    Math.max(1, (int) (w * scale)),
                    Math.max(1, (int) (h * scale)),
                    true
            );

            ByteArrayOutputStream out =
                    new ByteArrayOutputStream();

            small.compress(
                    Bitmap.CompressFormat.JPEG,
                    60,
                    out
            );

            byte[] bytes = out.toByteArray();

            if (bytes.length > 500000) {

                out.reset();

                small.compress(
                        Bitmap.CompressFormat.JPEG,
                        40,
                        out
                );

                bytes = out.toByteArray();
            }

            if (bytes.length > 500000) {

                Toast.makeText(
                        this,
                        "Please choose a smaller photo",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            encoded = android.util.Base64.encodeToString(
                    bytes,
                    android.util.Base64.NO_WRAP
            );

            photo.setImageBitmap(small);

            photo.setVisibility(View.VISIBLE);

            photoPlaceholder.setVisibility(View.GONE);

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Could not load image: " + e.getMessage(),
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    // CURRENT LOCATION

    private void requestCurrentLocation() {

        if (isGettingLocation) {
            return;
        }

        boolean fine =
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        boolean coarse =
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        if (!fine && !coarse) {

            locationPermission.launch(
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    }
            );

            return;
        }

        captureLocation();
    }

    private void captureLocation() {

        if (isGettingLocation) {
            return;
        }

        boolean fine =
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_FINE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        boolean coarse =
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED;

        if (!fine && !coarse) {
            return;
        }

        try {

            LocationManager manager =
                    (LocationManager) getSystemService(LOCATION_SERVICE);

            if (!manager.isProviderEnabled(
                    LocationManager.GPS_PROVIDER
            ) && !manager.isProviderEnabled(
                    LocationManager.NETWORK_PROVIDER
            )) {

                Toast.makeText(
                        this,
                        "Please turn on your device location",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            isGettingLocation = true;

            locationButton.setEnabled(false);

            locationButton.setText("Getting your location...");

            String provider =
                    manager.isProviderEnabled(
                            LocationManager.NETWORK_PROVIDER
                    )
                            ? LocationManager.NETWORK_PROVIDER
                            : LocationManager.GPS_PROVIDER;

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {

                manager.getCurrentLocation(
                        provider,
                        null,
                        ContextCompat.getMainExecutor(this),
                        location -> {

                            if (location == null &&
                                    !provider.equals(
                                            LocationManager.NETWORK_PROVIDER
                                    )) {

                                requestNetworkLocation(manager);
                                return;
                            }

                            if (location != null) {
                                handleLocation(location);
                            } else {
                                locationFailed();
                            }
                        }
                );

            } else {

                Location last = manager.getLastKnownLocation(provider);

                if (last != null) {
                    handleLocation(last);
                    return;
                }

                final boolean[] received = {false};

                locationListener = new LocationListener() {

                    @Override
                    public void onLocationChanged(Location location) {

                        if (!received[0]) {

                            received[0] = true;

                            manager.removeUpdates(this);

                            handleLocation(location);
                        }
                    }

                    @Override
                    public void onProviderDisabled(String p) { }

                    @Override
                    public void onProviderEnabled(String p) { }

                    @Override
                    public void onStatusChanged(
                            String p,
                            int status,
                            android.os.Bundle extras
                    ) { }
                };

                manager.requestSingleUpdate(
                        provider,
                        locationListener,
                        Looper.getMainLooper()
                );

            }

        } catch (SecurityException e) {

            locationFailed();

        } catch (Exception e) {

            locationFailed();
        }
    }

    private void requestNetworkLocation(LocationManager manager) {

        try {

            if (ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED &&
                    ContextCompat.checkSelfPermission(
                            this,
                            Manifest.permission.ACCESS_FINE_LOCATION
                    ) != PackageManager.PERMISSION_GRANTED) {

                locationFailed();
                return;
            }

            manager.getCurrentLocation(
                    LocationManager.NETWORK_PROVIDER,
                    null,
                    ContextCompat.getMainExecutor(this),
                    location -> {

                        if (location != null) {
                            handleLocation(location);
                        } else {
                            locationFailed();
                        }
                    }
            );

        } catch (Exception e) {

            locationFailed();
        }
    }

    private void handleLocation(Location location) {

        lat = location.getLatitude();

        lon = location.getLongitude();

        hasLocation = true;

        // CONVERT COORDINATES INTO ADDRESS

        geoExecutor.execute(() -> {

            String addressText = "";

            try {

                Geocoder geocoder =
                        new Geocoder(this, Locale.getDefault());

                if (Geocoder.isPresent()) {

                    List<Address> addresses =
                            geocoder.getFromLocation(
                                    lat,
                                    lon,
                                    1
                            );

                    if (addresses != null &&
                            !addresses.isEmpty()) {

                        Address address = addresses.get(0);

                        addressText =
                                address.getAddressLine(0);

                        if (addressText == null ||
                                addressText.trim().isEmpty()) {

                            String locality =
                                    address.getLocality();

                            String subAdmin =
                                    address.getSubAdminArea();

                            String admin =
                                    address.getAdminArea();

                            StringBuilder result =
                                    new StringBuilder();

                            if (locality != null) {
                                result.append(locality);
                            }

                            if (subAdmin != null &&
                                    !subAdmin.equals(locality)) {

                                if (result.length() > 0) {
                                    result.append(", ");
                                }

                                result.append(subAdmin);
                            }

                            if (admin != null) {

                                if (result.length() > 0) {
                                    result.append(", ");
                                }

                                result.append(admin);
                            }

                            addressText = result.toString();
                        }
                    }
                }

            } catch (Exception ignored) { }

            final String finalAddress = addressText;

            runOnUiThread(() -> {

                isGettingLocation = false;

                locationButton.setEnabled(true);

                locationButton.setText(
                        "⌖  Use My Current Location"
                );

                if (!finalAddress.trim().isEmpty()) {

                    // AUTOMATICALLY FILL ADDRESS FIELD

                    area.setText(finalAddress);

                    area.setSelection(
                            area.getText().length()
                    );

                    Toast.makeText(
                            this,
                            "Address filled successfully",
                            Toast.LENGTH_SHORT
                    ).show();

                } else {

                    area.setText(
                            String.format(
                                    Locale.US,
                                    "%.5f, %.5f",
                                    lat,
                                    lon
                            )
                    );

                    Toast.makeText(
                            this,
                            "Address lookup unavailable. Coordinates filled instead; please enter your area.",
                            Toast.LENGTH_LONG
                    ).show();
                }
            });
        });
    }

    private void locationFailed() {

        runOnUiThread(() -> {

            isGettingLocation = false;

            locationButton.setEnabled(true);

            locationButton.setText(
                    "⌖  Use My Current Location"
            );

            Toast.makeText(
                    this,
                    "Unable to get your location. Please check GPS and permissions.",
                    Toast.LENGTH_LONG
            ).show();
        });
    }

    // LOAD EXISTING LISTING

    private void loadItem() {

        save.setEnabled(false);

        MarketplaceRepository.db()
                .collection("items")
                .document(editingId)
                .get()
                .addOnSuccessListener(d -> {

                    if (!d.exists()) {

                        Toast.makeText(
                                this,
                                "Listing not found",
                                Toast.LENGTH_LONG
                        ).show();

                        finish();
                        return;
                    }

                    MarketplaceItem m =
                            MarketplaceItem.fromDocument(d);

                    name.setText(m.name);

                    desc.setText(m.description);

                    price.setText(
                            String.valueOf((long) m.pricePerDay)
                    );

                    area.setText(m.area);

                    availability.setChecked(m.available);



                    // Use the actual spinner adapter.

                    @SuppressWarnings("unchecked")
                    ArrayAdapter<String> adapter =
                            (ArrayAdapter<String>) category.getAdapter();

                    int position =
                            adapter.getPosition(m.category);

                    if (position >= 0) {
                        category.setSelection(position);
                    }

                    encoded = m.imageBase64;

                    lat = m.latitude;

                    lon = m.longitude;

                    hasLocation = m.hasLocation;

                    if (encoded != null &&
                            !encoded.isEmpty()) {

                        try {

                            byte[] bytes =
                                    android.util.Base64.decode(
                                            encoded,
                                            android.util.Base64.DEFAULT
                                    );

                            Bitmap bitmap =
                                    BitmapFactory.decodeByteArray(
                                            bytes,
                                            0,
                                            bytes.length
                                    );

                            if (bitmap != null) {

                                photo.setImageBitmap(bitmap);

                                photo.setVisibility(View.VISIBLE);

                                photoPlaceholder.setVisibility(
                                        View.GONE
                                );
                            }

                        } catch (Exception ignored) { }
                    }

                    save.setEnabled(true);

                })
                .addOnFailureListener(e -> {

                    save.setEnabled(true);

                    Toast.makeText(
                            this,
                            e.getMessage(),
                            Toast.LENGTH_LONG
                    ).show();
                });
    }

    // VALIDATE EVERY REQUIRED FIELD

    private boolean validateForm() {

        if (encoded == null || encoded.trim().isEmpty()) {

            Toast.makeText(
                    this,
                    "Please choose an item photo",
                    Toast.LENGTH_SHORT
            ).show();

            return false;
        }

        if (name.getText().toString().trim().isEmpty()) {

            name.setError("Item name is required");

            name.requestFocus();

            return false;
        }

        if (desc.getText().toString().trim().isEmpty()) {

            desc.setError("Description is required");

            desc.requestFocus();

            return false;
        }

        if (category.getSelectedItemPosition() == 0) {

            Toast.makeText(
                    this,
                    "Please select a category",
                    Toast.LENGTH_SHORT
            ).show();

            category.performClick();

            return false;
        }

        if (price.getText().toString().trim().isEmpty()) {

            price.setError("Daily price is required");

            price.requestFocus();

            return false;
        }

        try {

            double value = Double.parseDouble(
                    price.getText().toString().trim()
            );

            if (value <= 0 ||
                    Double.isNaN(value) ||
                    Double.isInfinite(value)) {

                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            price.setError("Enter a valid positive price");

            price.requestFocus();

            return false;
        }

        if (area.getText().toString().trim().isEmpty()) {

            area.setError("Area / address is required");

            area.requestFocus();

            return false;
        }

        return true;
    }

    // SAVE LISTING

    private void saveItem() {

        if (!validateForm()) {
            return;
        }

        String uid = FirebaseAuth.getInstance().getUid();

        if (uid == null) {

            Toast.makeText(
                    this,
                    "Please sign in again",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        String n = name.getText().toString().trim();

        String d = desc.getText().toString().trim();

        String p = price.getText().toString().trim();

        double cost = Double.parseDouble(p);

        save.setEnabled(false);

        save.setText("Saving...");

        MarketplaceItem item = new MarketplaceItem();

        item.ownerId = uid;

        item.ownerName =
                new SessionManager(this).getName();

        item.name = n;

        item.description = d;

        item.category =
                category.getSelectedItem().toString();

        item.pricePerDay = cost;

        item.area =
                area.getText().toString().trim();

        item.imageBase64 = encoded;

        item.available = availability.isChecked();

        item.latitude = lat;

        item.longitude = lon;

        item.hasLocation = hasLocation;

        item.createdAt = System.currentTimeMillis();

        if (!editingId.isEmpty()) {

            MarketplaceRepository.db()
                    .collection("items")
                    .document(editingId)
                    .get()
                    .addOnSuccessListener(doc -> {

                        if (!doc.exists() ||
                                !uid.equals(
                                        doc.getString("ownerId")
                                )) {

                            fail(new Exception(
                                    "You can only edit your own listing"
                            ));

                            return;
                        }

                        Long created =
                                doc.getLong("createdAt");

                        item.createdAt =
                                created == null
                                        ? item.createdAt
                                        : created;

                        MarketplaceRepository.db()
                                .collection("items")
                                .document(editingId)
                                .set(item.toMap())
                                .addOnSuccessListener(x ->
                                        finishOk()
                                )
                                .addOnFailureListener(this::fail);

                    })
                    .addOnFailureListener(this::fail);

        } else {

            MarketplaceRepository.db()
                    .collection("items")
                    .add(item.toMap())
                    .addOnSuccessListener(x ->
                            finishOk()
                    )
                    .addOnFailureListener(this::fail);
        }
    }

    private void finishOk() {

        Toast.makeText(
                this,
                "Listing saved successfully",
                Toast.LENGTH_SHORT
        ).show();

        setResult(Activity.RESULT_OK);

        finish();
    }

    private void fail(Exception e) {

        save.setEnabled(true);

        save.setText(
                editingId.isEmpty()
                        ? "Save Listing"
                        : "Update Listing"
        );

        Toast.makeText(
                this,
                "Save failed: " + e.getMessage(),
                Toast.LENGTH_LONG
        ).show();
    }

    @Override
    protected void onDestroy() {

        if (geoExecutor != null) {
            geoExecutor.shutdownNow();
        }

        super.onDestroy();
    }
}
