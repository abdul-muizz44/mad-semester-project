package com.example.borrowbuddy.model;

import java.util.List;

public class MarketplaceItem {

    public String id = "";
    public String ownerId = "";
    public String ownerName = "";

    public String name = "";
    public String description = "";
    public String category = "Other";
    public String area = "";

    public String imageBase64 = "";

    public double pricePerDay = 0;

    public boolean available = true;

    public double latitude = 0;
    public double longitude = 0;

    public boolean hasLocation = false;

    public long createdAt = 0;

    // UI-only field. It is not saved to Firestore.
    public String distanceLabel = "";

    public MarketplaceItem() { }

    public static MarketplaceItem fromDocument(
            com.google.firebase.firestore.DocumentSnapshot d
    ) {

        MarketplaceItem item = new MarketplaceItem();

        item.id = d.getId();

        item.ownerId = string(d, "ownerId");
        item.ownerName = string(d, "ownerName");

        item.name = string(d, "name");
        item.description = string(d, "description");

        item.category = string(d, "category");
        item.area = string(d, "area");

        item.imageBase64 = string(d, "imageBase64");

        item.pricePerDay = number(d, "pricePerDay");

        item.available =
                Boolean.TRUE.equals(d.getBoolean("available"));

        item.latitude = number(d, "latitude");
        item.longitude = number(d, "longitude");

        item.hasLocation =
                Boolean.TRUE.equals(d.getBoolean("hasLocation"));

        item.createdAt =
                d.getLong("createdAt") == null
                        ? 0
                        : d.getLong("createdAt");

        return item;
    }

    private static String string(
            com.google.firebase.firestore.DocumentSnapshot d,
            String key
    ) {

        String value = d.getString(key);

        return value == null ? "" : value;
    }

    private static double number(
            com.google.firebase.firestore.DocumentSnapshot d,
            String key
    ) {

        Number number =
                d.get(key) instanceof Number
                        ? (Number) d.get(key)
                        : null;

        return number == null
                ? 0
                : number.doubleValue();
    }

    public java.util.Map<String, Object> toMap() {

        java.util.Map<String, Object> map =
                new java.util.HashMap<>();

        map.put("ownerId", ownerId);
        map.put("ownerName", ownerName);

        map.put("name", name);
        map.put("description", description);

        map.put("category", category);
        map.put("area", area);

        map.put("imageBase64", imageBase64);

        map.put("pricePerDay", pricePerDay);

        map.put("available", available);

        map.put("latitude", latitude);
        map.put("longitude", longitude);

        map.put("hasLocation", hasLocation);

        map.put("createdAt", createdAt);

        return map;
    }
}