package com.example.borrowbuddy.model;

/** One rental item shown on Home / Search screens. */
public class RentalItem {

    private final int id;
    private final String name;
    private final String category;
    private final int pricePerDay;   // in Rs.
    private final String ownerName;
    private final String area;       // e.g. "Gulberg"
    private final float rating;
    private final String emoji;      // simple visual placeholder until real photos are added
    private final int tintColor;     // background colour (resource id) for the emoji tile

    public RentalItem(int id, String name, String category, int pricePerDay,
                      String ownerName, String area, float rating,
                      String emoji, int tintColor) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.pricePerDay = pricePerDay;
        this.ownerName = ownerName;
        this.area = area;
        this.rating = rating;
        this.emoji = emoji;
        this.tintColor = tintColor;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public int getPricePerDay() { return pricePerDay; }
    public String getOwnerName() { return ownerName; }
    public String getArea() { return area; }
    public float getRating() { return rating; }
    public String getEmoji() { return emoji; }
    public int getTintColor() { return tintColor; }
}
