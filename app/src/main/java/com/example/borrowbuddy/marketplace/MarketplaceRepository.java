package com.example.borrowbuddy.marketplace;

import com.example.borrowbuddy.model.MarketplaceItem;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import java.util.ArrayList;
import java.util.List;

/** Firestore access shared by marketplace screens. */
public final class MarketplaceRepository {
    private MarketplaceRepository() { }
    public static FirebaseFirestore db() { return FirebaseFirestore.getInstance(); }
    public static Query allItems() { return db().collection("items").orderBy("createdAt", Query.Direction.DESCENDING); }
    public static void fetchAll(Callback<List<MarketplaceItem>> callback) {
        allItems().get().addOnSuccessListener(s -> {
            List<MarketplaceItem> out = new ArrayList<>();
            for (com.google.firebase.firestore.DocumentSnapshot d : s.getDocuments()) out.add(MarketplaceItem.fromDocument(d));
            callback.success(out);
        }).addOnFailureListener(callback::failure);
    }
    public static void fetchOwned(String ownerId, Callback<List<MarketplaceItem>> callback) {
        db().collection("items").whereEqualTo("ownerId", ownerId).get().addOnSuccessListener(s -> {
            List<MarketplaceItem> out = new ArrayList<>();
            for (com.google.firebase.firestore.DocumentSnapshot d : s.getDocuments()) out.add(MarketplaceItem.fromDocument(d));
            callback.success(out);
        }).addOnFailureListener(callback::failure);
    }
    public interface Callback<T> { void success(T value); default void failure(Exception e) { } }
}
