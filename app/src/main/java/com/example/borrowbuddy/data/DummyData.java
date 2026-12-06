package com.example.borrowbuddy.data;

import com.example.borrowbuddy.R;
import com.example.borrowbuddy.model.Category;
import com.example.borrowbuddy.model.RentalItem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Sample data so the Home and Search screens can be designed and
 * demonstrated before the database / Firebase module is connected.
 * Prices match the BorrowBuddy proposal mockup.
 */
public class DummyData {

    public static final List<Category> CATEGORIES = Arrays.asList(
            new Category("Electronics", "🔌", R.color.tile_blue),
            new Category("Cameras", "📷", R.color.tile_pink),
            new Category("Projectors", "📽️", R.color.tile_blue),
            new Category("Computers", "💻", R.color.tile_lavender),
            new Category("Books", "📚", R.color.tile_sage),
            new Category("Tools", "🛠️", R.color.tile_peach),
            new Category("Camping", "🏕️", R.color.tile_lavender),
            new Category("Sports", "⚽", R.color.tile_sage),
            new Category("Furniture", "🪑", R.color.tile_peach),
            new Category("Vehicles", "🚲", R.color.tile_blue),
            new Category("Other", "📦", R.color.tile_pink)
    );

    public static final List<RentalItem> ITEMS = Arrays.asList(
            new RentalItem(1, "Canon DSLR Camera", "Cameras", 2000, "Hammad A.", "Gulberg", 4.8f, "📷", R.color.tile_pink),
            new RentalItem(2, "HD Projector", "Projectors", 1500, "Abdul M.", "DHA Phase 5", 4.7f, "📽️", R.color.tile_blue),
            new RentalItem(3, "Drill Machine", "Tools", 800, "Qasim A.", "Model Town", 4.6f, "🪛", R.color.tile_peach),
            new RentalItem(4, "Camping Tent (4 Person)", "Camping", 1200, "Usman R.", "Johar Town", 4.9f, "🏕️", R.color.tile_lavender),
            new RentalItem(5, "Programming Books Set", "Books", 100, "Ayesha K.", "Cantt", 4.5f, "📚", R.color.tile_sage),
            new RentalItem(6, "GoPro Action Camera", "Cameras", 1800, "Bilal S.", "Bahria Town", 4.7f, "📹", R.color.tile_pink),
            new RentalItem(7, "Portable Projector Screen", "Projectors", 600, "Fatima N.", "Gulberg", 4.4f, "🖥️", R.color.tile_blue),
            new RentalItem(8, "Complete Tool Kit", "Tools", 1000, "Ali H.", "Valencia Town", 4.6f, "🧰", R.color.tile_peach),
            new RentalItem(9, "Novels Bundle (10 Books)", "Books", 150, "Mahnoor T.", "DHA Phase 3", 4.8f, "📖", R.color.tile_sage),
            new RentalItem(10, "Camping Gear Set", "Camping", 2500, "Hamza L.", "Johar Town", 4.9f, "🎒", R.color.tile_lavender)
    );

    public static List<RentalItem> itemsByCategory(String category) {
        if (category.equals("All")) {
            return ITEMS;
        }
        List<RentalItem> result = new ArrayList<>();
        for (RentalItem item : ITEMS) {
            if (item.getCategory().equals(category)) {
                result.add(item);
            }
        }
        return result;
    }
}