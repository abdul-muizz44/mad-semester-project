package com.example.borrowbuddy.model;

/** One item category shown as a card on the Home screen. */
public class Category {

    private final String name;
    private final String emoji;
    private final int tintColor;

    public Category(String name, String emoji, int tintColor) {
        this.name = name;
        this.emoji = emoji;
        this.tintColor = tintColor;
    }

    public String getName() { return name; }
    public String getEmoji() { return emoji; }
    public int getTintColor() { return tintColor; }
}