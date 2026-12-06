package com.example.borrowbuddy.ui;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.example.borrowbuddy.BookingActivity;
import com.example.borrowbuddy.R;
import com.example.borrowbuddy.marketplace.BookingRepository;
import com.example.borrowbuddy.marketplace.MarketplaceRepository;
import com.google.android.material.tabs.TabLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class RentalDashboard extends LinearLayout {
    private final LinearLayout rows;
    private final TabLayout filter;
    private final List<DocumentSnapshot> owned = new ArrayList<>();
    private final List<DocumentSnapshot> rented = new ArrayList<>();
    private final List<ListenerRegistration> listeners = new ArrayList<>();
    private boolean ownerLoaded;
    private boolean renterLoaded;
    private boolean failed;

    public RentalDashboard(Context context) {
        super(context);
        LayoutInflater.from(context).inflate(R.layout.view_rental_dashboard, this, true);
        filter = findViewById(R.id.rentalFilter);
        rows = findViewById(R.id.rentalRows);
        ScrollView scroll = findViewById(R.id.rentalScroll);
        filter.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                render();
                scroll.scrollTo(0, 0);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }

            @Override
            public void onTabReselected(TabLayout.Tab tab) { }
        });
    }

    public void start() {
        String uid = FirebaseAuth.getInstance().getUid();
        if (!listeners.isEmpty() || uid == null) return;
        owned.clear();
        rented.clear();
        ownerLoaded = false;
        renterLoaded = false;
        failed = false;
        render();
        listen("ownerId", uid, owned);
        listen("renterId", uid, rented);
    }

    public void stop() {
        for (ListenerRegistration listener : listeners) listener.remove();
        listeners.clear();
    }

    private void listen(String field, String uid, List<DocumentSnapshot> target) {
        listeners.add(MarketplaceRepository.db().collection("bookings")
                .whereEqualTo(field, uid).addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        failed = true;
                    } else if (snapshot != null) {
                        target.clear();
                        target.addAll(snapshot.getDocuments());
                        target.sort((a, b) -> Long.compare(created(b), created(a)));
                        if (target == owned) ownerLoaded = true;
                        else renterLoaded = true;
                    }
                    render();
                }));
    }

    private long created(DocumentSnapshot booking) {
        Long time = booking.getLong("createdAt");
        return time == null ? 0 : time;
    }

    private void render() {
        rows.removeAllViews();
        if (filter.getSelectedTabPosition() == 2) {
            notifications();
        } else if (filter.getSelectedTabPosition() == 1) {
            section("Pending requests", owned, "Pending");
            section("Upcoming", owned, "Upcoming");
            section("Active", owned, "Active");
            section("History", owned, "History");
        } else {
            section("Upcoming", rented, "Upcoming");
            section("Active", rented, "Active");
            section("Pending requests", rented, "Pending");
            section("History", rented, "History");
        }
        if (rows.getChildCount() == 0) {
            showMessage(failed ? "Could not load rental activity." :
                    ownerLoaded && renterLoaded ? emptyMessage() : "Loading rental activity…");
        } else if (failed) {
            showMessage("Some rental activity could not be loaded.");
        }
    }

    private void section(String title, List<DocumentSnapshot> bookings, String group) {
        boolean heading = false;
        for (DocumentSnapshot booking : bookings) {
            if (!group.equals(groupFor(booking))) continue;
            if (!heading) {
                addRow(R.layout.item_rental_heading, title);
                heading = true;
            }
            addBookingCard(BookingActivity.itemName(booking), BookingActivity.rentalDates(booking), booking, true);
        }
    }

    private String groupFor(DocumentSnapshot booking) {
        String status = BookingRepository.status(booking);
        if (status.equals("pending")) return "Pending";
        if (!status.equals("accepted")) return "History";
        String today = BookingRepository.today();
        if (BookingRepository.value(booking, "startDate", "").compareTo(today) > 0) return "Upcoming";
        if (BookingRepository.value(booking, "endDate", "").compareTo(today) >= 0) return "Active";
        return "History";
    }

    private void notifications() {
        for (DocumentSnapshot booking : owned) reminders(booking);
        for (DocumentSnapshot booking : rented) reminders(booking);
        if (rows.getChildCount() > 0) {
            TextView heading = (TextView) LayoutInflater.from(getContext())
                    .inflate(R.layout.item_rental_heading, rows, false);
            heading.setText("Rental reminders");
            rows.addView(heading, 0);
        }
        int beforeUpdates = rows.getChildCount();
        for (DocumentSnapshot booking : owned) {
            addNotification("Booking request received", booking);
        }
        for (DocumentSnapshot booking : rented) {
            String status = BookingRepository.status(booking);
            if ("accepted".equals(status) || "completed".equals(status)) {
                addNotification("Booking confirmed", booking);
            } else if ("rejected".equals(status)) {
                addNotification("Booking rejected", booking);
            }
        }
        if (rows.getChildCount() > beforeUpdates) {
            TextView heading = (TextView) LayoutInflater.from(getContext())
                    .inflate(R.layout.item_rental_heading, rows, false);
            heading.setText("Booking updates");
            rows.addView(heading, beforeUpdates);
        }
    }

    private void reminders(DocumentSnapshot booking) {
        if (!"accepted".equals(BookingRepository.status(booking))) return;
        String today = BookingRepository.today();
        Calendar next = Calendar.getInstance();
        next.add(Calendar.DAY_OF_MONTH, 1);
        String tomorrow = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(next.getTime());
        reminder(booking, "startDate", "Rental starts", today, tomorrow);
        reminder(booking, "endDate", "Return due", today, tomorrow);
    }

    private void reminder(DocumentSnapshot booking, String key, String title, String today, String tomorrow) {
        String date = booking.getString(key);
        if (today.equals(date) || tomorrow.equals(date)) {
            addNotification(title + (today.equals(date) ? " today" : " tomorrow"), booking);
        }
    }

    private String emptyMessage() {
        switch (filter.getSelectedTabPosition()) {
            case 1: return "No booking requests received yet.";
            case 2: return "No notifications yet.";
            default: return "No rentals yet. Book an item to get started.";
        }
    }

    private void showMessage(String message) {
        addRow(R.layout.item_booking_text, message);
    }

    private void addNotification(String title, DocumentSnapshot booking) {
        addBookingCard(title, BookingActivity.itemName(booking), booking, false);
    }

    private void addBookingCard(String title, String detail, DocumentSnapshot booking, boolean showStatus) {
        View card = LayoutInflater.from(getContext()).inflate(R.layout.item_rental_entry, rows, false);
        TextView titleView = card.findViewById(R.id.rentalEntryTitle);
        TextView detailView = card.findViewById(R.id.rentalEntryDetail);
        TextView status = card.findViewById(R.id.rentalEntryStatus);
        titleView.setText(title);
        detailView.setText(detail);
        status.setVisibility(showStatus ? View.VISIBLE : View.GONE);
        if (showStatus) BookingActivity.bindStatus(status, BookingRepository.status(booking));
        card.setOnClickListener(view -> getContext().startActivity(
                new Intent(getContext(), BookingActivity.class).putExtra("bookingId", booking.getId())));
        rows.addView(card);
    }

    private TextView addRow(int layout, String label) {
        TextView row = (TextView) LayoutInflater.from(getContext()).inflate(layout, rows, false);
        row.setText(label);
        rows.addView(row);
        return row;
    }
}
