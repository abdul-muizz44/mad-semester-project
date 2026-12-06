package com.example.borrowbuddy;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.borrowbuddy.marketplace.BookingRepository;
import com.example.borrowbuddy.marketplace.MarketplaceRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.ListenerRegistration;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class BookingActivity extends AppCompatActivity {
    private View details;
    private TextView feedback;
    private TextView reviewAverage;
    private LinearLayout reviewRows;
    private TextView heading;
    private ListenerRegistration listener;
    private AlertDialog openDialog;
    private String uid;
    private boolean saving;

    public static String itemName(DocumentSnapshot booking) {
        return BookingRepository.value(booking, "itemName", "Rental item");
    }

    public static String summary(DocumentSnapshot booking) {
        return statusLabel(BookingRepository.status(booking)) + " · " + rentalDates(booking);
    }

    public static String rentalDates(DocumentSnapshot booking) {
        return BookingRepository.value(booking, "startDate", "—") + " to "
                + BookingRepository.value(booking, "endDate", "—");
    }

    public static void bindStatus(TextView badge, String status) {
        int background = R.color.chip_bg;
        int foreground = R.color.text_primary;
        switch (status) {
            case "pending":
                background = R.color.rental_pending_bg;
                foreground = R.color.rental_pending_text;
                break;
            case "accepted":
                background = R.color.rental_accepted_bg;
                foreground = R.color.rental_accepted_text;
                break;
            case "rejected":
                background = R.color.rental_rejected_bg;
                foreground = R.color.rental_rejected_text;
                break;
            case "completed":
                background = R.color.rental_completed_bg;
                foreground = R.color.rental_completed_text;
                break;
        }
        badge.setText(statusLabel(status));
        badge.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(badge.getContext(), background)));
        badge.setTextColor(ContextCompat.getColor(badge.getContext(), foreground));
    }

    private static String statusLabel(String status) {
        return status.substring(0, 1).toUpperCase(Locale.US) + status.substring(1);
    }

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) {
            finish();
            return;
        }
        setContentView(R.layout.activity_booking);
        View page = findViewById(R.id.bookingPage);
        int horizontal = page.getPaddingStart();
        int vertical = page.getPaddingTop();
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(page, (view, insets) -> {
            androidx.core.graphics.Insets bars = insets.getInsets(
                    androidx.core.view.WindowInsetsCompat.Type.systemBars());
            view.setPadding(horizontal + bars.left, vertical + bars.top,
                    horizontal + bars.right, vertical + bars.bottom);
            return insets;
        });
        findViewById(R.id.bookingBack).setOnClickListener(view -> finish());
        heading = findViewById(R.id.bookingHeading);
        details = findViewById(R.id.bookingDetails);
        feedback = findViewById(R.id.bookingFeedback);
        reviewAverage = findViewById(R.id.reviewAverage);
        reviewRows = findViewById(R.id.bookingReviews);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (uid == null) return;
        String item = getIntent().getStringExtra("reviewItemId");
        String user = getIntent().getStringExtra("reviewUserId");
        String booking = getIntent().getStringExtra("bookingId");
        details.setVisibility(View.GONE);
        reviewAverage.setVisibility(View.GONE);
        reviewRows.removeAllViews();
        showFeedback("Loading…");
        if (item != null || user != null) {
            heading.setText("Ratings & Reviews");
            loadReviews(item != null ? "itemId" : "subjectId", item != null ? item : user);
        } else if (booking != null) {
            listener = BookingRepository.booking(booking).addSnapshotListener((doc, error) -> {
                if (error != null || doc == null || !doc.exists()) {
                    details.setVisibility(View.GONE);
                    showFeedback("Booking details are unavailable.");
                } else {
                    renderBooking(doc);
                }
            });
        } else {
            showFeedback("Booking details are unavailable.");
        }
    }

    @Override
    protected void onStop() {
        if (listener != null) listener.remove();
        if (openDialog != null) openDialog.dismiss();
        super.onStop();
    }

    private void renderBooking(DocumentSnapshot booking) {
        boolean owner = uid.equals(booking.getString("ownerId"));
        String status = BookingRepository.status(booking);
        feedback.setVisibility(View.GONE);
        details.setVisibility(View.VISIBLE);
        bindText(R.id.bookingItemName, itemName(booking));
        bindText(R.id.bookingSummary, rentalDates(booking));
        bindStatus(findViewById(R.id.bookingStatus), status);
        Number total = (Number) booking.get("totalPrice");
        TextView price = findViewById(R.id.bookingPrice);
        price.setVisibility(total == null ? View.GONE : View.VISIBLE);
        if (total != null) {
            price.setText(String.format(Locale.US, "%s day(s) · PKR %,.2f",
                    booking.getLong("days"), total.doubleValue()));
        }
        bindText(R.id.bookingParticipants,
                "Owner · " + name(booking, true) + "\nRenter · " + name(booking, false));
        boolean accepted = "accepted".equals(status);
        findViewById(R.id.bookingConfirmation).setVisibility(accepted ? View.VISIBLE : View.GONE);
        boolean canDecide = owner && "pending".equals(status);
        statusButton(R.id.bookingAccept, booking, canDecide, "accepted");
        statusButton(R.id.bookingReject, booking, canDecide, "rejected");
        String end = BookingRepository.value(booking, "endDate", "");
        boolean canComplete = owner && accepted && BookingRepository.today().compareTo(end) >= 0;
        statusButton(R.id.bookingComplete, booking, canComplete, "completed");

        findViewById(R.id.bookingChat).setOnClickListener(view -> startActivity(
                new Intent(this, BookingChatActivity.class).putExtra("bookingId", booking.getId())));
        Button writeReview = findViewById(R.id.bookingWriteReview);
        writeReview.setVisibility("completed".equals(status) ? View.VISIBLE : View.GONE);
        writeReview.setText(owner ? "Review renter" : "Review owner & item");
        writeReview.setOnClickListener(view -> review(booking, owner));

        String other = booking.getString(owner ? "renterId" : "ownerId");
        Button userReviews = findViewById(R.id.bookingUserReviews);
        userReviews.setText("View " + name(booking, !owner) + "’s reviews");
        userReviews.setOnClickListener(view -> startActivity(
                new Intent(this, BookingActivity.class).putExtra("reviewUserId", other)));
    }

    private void statusButton(int id, DocumentSnapshot booking, boolean visible, String next) {
        Button action = findViewById(id);
        action.setVisibility(visible ? View.VISIBLE : View.GONE);
        action.setOnClickListener(view -> {
            String label = action.getText().toString();
            if (saving) return;
            openDialog = new AlertDialog.Builder(this).setTitle(label + "?")
                    .setMessage(itemName(booking) + "\n" + summary(booking))
                    .setNegativeButton("Cancel", null)
                    .setPositiveButton(label, (dialog, which) -> {
                        saving = true;
                        BookingRepository.changeStatus(booking.getReference(), uid, next)
                                .addOnCompleteListener(task -> {
                                    saving = false;
                                    if (task.isSuccessful()) toast("Booking " + next);
                                    else toast(task.getException().getLocalizedMessage());
                                });
                    }).show();
        });
    }

    private void review(DocumentSnapshot booking, boolean owner) {
        String role = owner ? "owner" : "renter";
        DocumentReference ref = MarketplaceRepository.db().collection("reviews")
                .document(booking.getId() + "_" + role);
        View form = getLayoutInflater().inflate(R.layout.dialog_booking_review, null);
        RatingBar stars = form.findViewById(R.id.reviewStars);
        EditText comment = form.findViewById(R.id.reviewComment);
        openDialog = new AlertDialog.Builder(this).setTitle("Rate " + name(booking, !owner))
                .setView(form).setNegativeButton("Cancel", null).setPositiveButton("Submit", null).show();
        AlertDialog dialog = openDialog;
        Button submit = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
        submit.setEnabled(false);
        ref.get().addOnCompleteListener(task -> {
            if (!dialog.isShowing()) return;
            if (!task.isSuccessful()) {
                toast("Could not load your review.");
            } else if (task.getResult().exists()) {
                DocumentSnapshot existing = task.getResult();
                Long rating = existing.getLong("stars");
                stars.setRating(rating == null ? 0 : rating);
                stars.setIsIndicator(true);
                comment.setText(existing.getString("text"));
                comment.setEnabled(false);
                submit.setVisibility(View.GONE);
            } else {
                submit.setEnabled(true);
            }
        });
        submit.setOnClickListener(view -> {
            String written = comment.getText().toString().trim();
            if (stars.getRating() < 1 || written.isEmpty()) {
                toast("Choose a star rating and write a review.");
                return;
            }
            Map<String, Object> data = new HashMap<>();
            data.put("bookingId", booking.getId());
            data.put("authorId", uid);
            data.put("authorName", name(booking, owner));
            data.put("subjectId", booking.getString(owner ? "renterId" : "ownerId"));
            data.put("itemId", owner ? null : booking.getString("itemId"));
            data.put("stars", (long) stars.getRating());
            data.put("text", written);
            data.put("createdAt", FieldValue.serverTimestamp());
            submit.setEnabled(false);
            ref.set(data).addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    dialog.dismiss();
                    toast("Review submitted.");
                } else {
                    submit.setEnabled(true);
                    toast("Review could not be saved. Reopen it to check if it was submitted.");
                }
            });
        });
    }

    private void loadReviews(String field, String id) {
        listener = MarketplaceRepository.db().collection("reviews").whereEqualTo(field, id)
                .addSnapshotListener((snapshot, error) -> {
                    reviewRows.removeAllViews();
                    reviewAverage.setVisibility(View.GONE);
                    if (error != null || snapshot == null) {
                        showFeedback("Reviews could not be loaded.");
                        return;
                    }
                    if (snapshot.isEmpty()) {
                        showFeedback("No reviews yet.");
                        return;
                    }
                    long total = 0;
                    for (DocumentSnapshot doc : snapshot) total += doc.getLong("stars");
                    feedback.setVisibility(View.GONE);
                    reviewAverage.setVisibility(View.VISIBLE);
                    reviewAverage.setText(String.format(Locale.US, "%.1f / 5 · %d reviews",
                            (double) total / snapshot.size(), snapshot.size()));
                    java.util.List<DocumentSnapshot> reviews = new java.util.ArrayList<>(snapshot.getDocuments());
                    reviews.sort(java.util.Comparator.comparing(
                            (DocumentSnapshot doc) -> doc.getTimestamp("createdAt"),
                            java.util.Comparator.nullsFirst(java.util.Comparator.naturalOrder())).reversed());
                    for (DocumentSnapshot doc : reviews) {
                        View row = getLayoutInflater().inflate(R.layout.item_booking_review, reviewRows, false);
                        TextView rating = row.findViewById(R.id.reviewEntryRating);
                        TextView comment = row.findViewById(R.id.reviewEntryComment);
                        rating.setText(doc.getLong("stars") + " / 5 · " + doc.getString("authorName"));
                        comment.setText(doc.getString("text"));
                        reviewRows.addView(row);
                    }
                });
    }

    private String name(DocumentSnapshot booking, boolean owner) {
        return BookingRepository.value(booking, owner ? "ownerName" : "renterName",
                owner ? "Item owner" : "Renter");
    }

    private void bindText(int id, String value) {
        TextView text = findViewById(id);
        text.setText(value);
    }

    private void showFeedback(String message) {
        feedback.setText(message);
        feedback.setVisibility(View.VISIBLE);
    }

    private void toast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
