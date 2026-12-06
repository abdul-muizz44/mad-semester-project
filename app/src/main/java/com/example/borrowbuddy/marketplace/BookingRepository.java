package com.example.borrowbuddy.marketplace;

import com.google.android.gms.tasks.Task;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestoreException;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public final class BookingRepository {
    private BookingRepository() { }

    public static DocumentReference booking(String id) {
        return MarketplaceRepository.db().collection("bookings").document(id);
    }

    public static DocumentReference schedule(String itemId) {
        return MarketplaceRepository.db().collection("rentalSchedules").document(itemId);
    }

    public static String today() {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(new Date());
    }

    public static String value(DocumentSnapshot doc, String key, String fallback) {
        String value = doc.getString(key);
        return value == null || value.trim().isEmpty() ? fallback : value;
    }

    public static String status(DocumentSnapshot doc) {
        String status = value(doc, "status", "pending");
        return "requested".equals(status) ? "pending" : status;
    }

    public static Map<String, String> ranges(DocumentSnapshot doc) {
        Map<String, String> ranges = new HashMap<>();
        Map<String, Object> data = doc.getData();
        if (data != null) {
            data.forEach((key, value) -> {
                if (!key.equals("_lastBookingId") && value instanceof String && ((String) value).matches("\\d{4}-\\d{2}-\\d{2}/\\d{4}-\\d{2}-\\d{2}")) {
                    ranges.put(key, (String) value);
                }
            });
        }
        return ranges;
    }

    public static boolean overlaps(Map<String, String> ranges, String start, String end) {
        for (String range : ranges.values()) {
            String[] dates = range.split("/");
            if (start.compareTo(dates[1]) <= 0 && end.compareTo(dates[0]) >= 0) {
                return true;
            }
        }
        return false;
    }

    public static Task<Void> changeStatus(DocumentReference ref, String uid, String next) {
        return MarketplaceRepository.db().runTransaction(transaction -> {
            DocumentSnapshot doc = transaction.get(ref);
            String current = status(doc);
            if (!doc.exists() || !uid.equals(doc.getString("ownerId"))) {
                throw invalid("Only the item owner can update this request.");
            }
            boolean decision = "pending".equals(current)
                    && ("accepted".equals(next) || "rejected".equals(next));
            boolean completion = "accepted".equals(current) && "completed".equals(next);
            if (!decision && !completion) {
                throw invalid("This booking has already changed. Refresh and try again.");
            }
            String start = doc.getString("startDate");
            String end = doc.getString("endDate");
            String today = today();
            if ("accepted".equals(next)) {
                if (start == null || end == null || end.compareTo(today) < 0) {
                    throw invalid("These rental dates have passed.");
                }
                DocumentReference schedule = schedule(doc.getString("itemId"));
                Map<String, String> ranges = ranges(transaction.get(schedule));
                if (overlaps(ranges, start, end)) {
                    throw invalid("Another booking already covers these dates.");
                }
                ranges.put(ref.getId(), start + "/" + end);
                ranges.put("_lastBookingId", ref.getId());
                transaction.set(schedule, ranges);
            }
            if (completion && (end == null || today.compareTo(end) < 0)) {
                throw invalid("You can complete the booking on or after its return date.");
            }
            transaction.update(ref, "status", next, next + "At", FieldValue.serverTimestamp());
            return null;
        });
    }

    private static FirebaseFirestoreException invalid(String message) {
        return new FirebaseFirestoreException(message, FirebaseFirestoreException.Code.FAILED_PRECONDITION);
    }
}
