
package com.example.borrowbuddy;

import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.Base64;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.example.borrowbuddy.marketplace.MarketplaceRepository;
import com.example.borrowbuddy.model.MarketplaceItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.HashMap;
import java.util.Set;

public class ItemDetailsActivity extends AppCompatActivity {

 // COLORS

 private static final int PINK = Color.rgb(231, 55, 133);
 private static final int DARK_PINK = Color.rgb(194, 39, 113);
 private static final int LIGHT_PINK = Color.rgb(255, 226, 241);
 private static final int BACKGROUND = Color.rgb(255, 242, 248);
 private static final int TEXT = Color.rgb(35, 24, 43);
 private static final int MUTED = Color.rgb(125, 105, 126);
 private static final int WHITE = Color.WHITE;
 private static final int GREEN = Color.rgb(49, 151, 101);
 private static final int GREY = Color.rgb(205, 196, 205);

 private MarketplaceItem item;

 private LinearLayout mainLayout;
 private GridLayout calendarGrid;

 private TextView monthTitle;
 private TextView startLabel;
 private TextView endLabel;
 private TextView durationLabel;
 private TextView totalLabel;
 private TextView dailyPriceLabel;
 private TextView bookedInfo;

 private Button confirmButton;

 private Calendar displayedMonth;

 private long startDate = 0;
 private long endDate = 0;

 private final Set<Long> bookedDates = new HashSet<>();

 private final SimpleDateFormat dateFormat =
         new SimpleDateFormat("yyyy-MM-dd", Locale.US);

 private final SimpleDateFormat displayFormat =
         new SimpleDateFormat("dd MMM yyyy", Locale.US);

 private final String[] weekdays = {
         "Sun", "Mon", "Tue", "Wed",
         "Thu", "Fri", "Sat"
 };

 // ACTIVITY START

 @Override
 protected void onCreate(Bundle savedInstanceState) {
  super.onCreate(savedInstanceState);

  getWindow().setStatusBarColor(BACKGROUND);
  getWindow().setNavigationBarColor(WHITE);

  getWindow().getDecorView().setSystemUiVisibility(
          View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR |
                  View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
  );

  displayedMonth = Calendar.getInstance();
  displayedMonth.set(Calendar.DAY_OF_MONTH, 1);

  String itemId = getIntent().getStringExtra("itemId");

  if (itemId == null || itemId.isEmpty()) {
   Toast.makeText(this, "Item not found",
           Toast.LENGTH_SHORT).show();
   finish();
   return;
  }

  MarketplaceRepository.db()
          .collection("items")
          .document(itemId)
          .get()
          .addOnSuccessListener(document -> {

           if (!document.exists()) {
            Toast.makeText(this,
                    "This item no longer exists",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
           }

           item = MarketplaceItem.fromDocument(document);

           buildScreen();

           loadBookedDates();
          })
          .addOnFailureListener(error -> {
           Toast.makeText(this,
                   error.getMessage(),
                   Toast.LENGTH_LONG).show();
           finish();
          });
 }

 // MAIN SCREEN

 private void buildScreen() {

  LinearLayout page = new LinearLayout(this);
  page.setOrientation(LinearLayout.VERTICAL);
  page.setBackgroundColor(BACKGROUND);

  // SCROLLABLE CONTENT

  ScrollView scroll = new ScrollView(this);
  scroll.setFillViewport(false);

  mainLayout = new LinearLayout(this);
  mainLayout.setOrientation(LinearLayout.VERTICAL);

  mainLayout.setPadding(
          dp(17), dp(12), dp(17), dp(22)
  );

  scroll.addView(mainLayout);

  page.addView(scroll,
          new LinearLayout.LayoutParams(
                  -1, 0, 1
          ));

  setContentView(page);

  // HEADER

  LinearLayout toolbar = new LinearLayout(this);
  toolbar.setGravity(Gravity.CENTER_VERTICAL);

  ImageView back = new ImageView(this);
  back.setImageResource(R.drawable.ic_arrow_back);
  back.setScaleType(ImageView.ScaleType.CENTER);
  back.setPadding(dp(10), dp(10), dp(10), dp(10));
  back.setBackground(round(WHITE, 50));
  back.setContentDescription("Go back");

  toolbar.addView(back,
          new LinearLayout.LayoutParams(
                  dp(43), dp(43)
          ));

  back.setOnClickListener(v -> finish());

  TextView heading = text(
          "Item Availability", 20, true, TEXT
  );

  heading.setGravity(Gravity.CENTER);

  LinearLayout.LayoutParams headingParams =
          new LinearLayout.LayoutParams(0, -2, 1);

  toolbar.addView(heading, headingParams);

  TextView brand = text("BORROW BUDDY", 11, true, DARK_PINK);
  brand.setGravity(Gravity.CENTER);
  toolbar.addView(brand,
          new LinearLayout.LayoutParams(
                  dp(112), dp(43)
          ));

  mainLayout.addView(toolbar);

  addSpace(mainLayout, 15);

  // PRODUCT INFORMATION CARD

  LinearLayout productCard = card();

  productCard.setOrientation(LinearLayout.HORIZONTAL);
  productCard.setGravity(Gravity.CENTER_VERTICAL);

  ImageView image = new ImageView(this);
  image.setScaleType(ImageView.ScaleType.CENTER_CROP);
  image.setBackground(round(LIGHT_PINK, 17));
  image.setClipToOutline(true);

  productCard.addView(image,
          new LinearLayout.LayoutParams(
                  dp(112), dp(112)
          ));

  if (item.imageBase64 != null &&
          !item.imageBase64.isEmpty()) {

   try {
    byte[] bytes = Base64.decode(
            item.imageBase64,
            Base64.DEFAULT
    );

    image.setImageBitmap(
            BitmapFactory.decodeByteArray(
                    bytes, 0, bytes.length
            )
    );

   } catch (Exception e) {
    image.setImageResource(
            android.R.drawable.ic_menu_gallery
    );
   }

  } else {
   image.setImageResource(
           android.R.drawable.ic_menu_gallery
   );
  }

  LinearLayout productInfo = new LinearLayout(this);
  productInfo.setOrientation(LinearLayout.VERTICAL);
  productInfo.setPadding(dp(13), 0, 0, 0);

  productCard.addView(productInfo,
          new LinearLayout.LayoutParams(
                  0, -2, 1
          ));

  productInfo.addView(text(
          item.name, 19, true, TEXT
  ));

  addSpace(productInfo, 5);

  productInfo.addView(text(
          item.category, 14, false, MUTED
  ));

  addSpace(productInfo, 11);

  TextView price = text(
          "Rs. " + (long) item.pricePerDay + " / day",
          17, true, DARK_PINK
  );

  price.setBackground(round(LIGHT_PINK, 25));
  price.setPadding(
          dp(11), dp(8), dp(11), dp(8)
  );

  productInfo.addView(price);

  mainLayout.addView(productCard);

  addSpace(mainLayout, 17);

  // CALENDAR CARD

  LinearLayout calendarCard = card();

  addTitle(calendarCard, "Select Rental Dates");

  // MONTH NAVIGATION

  LinearLayout monthRow = new LinearLayout(this);
  monthRow.setGravity(Gravity.CENTER_VERTICAL);

  TextView previous = text("‹", 29, true, DARK_PINK);
  previous.setGravity(Gravity.CENTER);
  previous.setBackground(round(LIGHT_PINK, 13));

  monthRow.addView(previous,
          new LinearLayout.LayoutParams(
                  dp(43), dp(43)
          ));

  previous.setOnClickListener(v -> {
   displayedMonth.add(Calendar.MONTH, -1);
   updateCalendar();
  });

  monthTitle = text(
          "", 17, true, TEXT
  );

  monthTitle.setGravity(Gravity.CENTER);

  LinearLayout.LayoutParams monthParams =
          new LinearLayout.LayoutParams(
                  0, -2, 1
          );

  monthRow.addView(monthTitle, monthParams);

  TextView next = text("›", 29, true, DARK_PINK);
  next.setGravity(Gravity.CENTER);
  next.setBackground(round(LIGHT_PINK, 13));

  monthRow.addView(next,
          new LinearLayout.LayoutParams(
                  dp(43), dp(43)
          ));

  next.setOnClickListener(v -> {
   displayedMonth.add(Calendar.MONTH, 1);
   updateCalendar();
  });

  calendarCard.addView(monthRow);

  addSpace(calendarCard, 15);

  // WEEKDAY HEADINGS

  GridLayout weekdayGrid = new GridLayout(this);
  weekdayGrid.setColumnCount(7);

  for (String day : weekdays) {

   TextView dayView = text(
           day, 12, true, MUTED
   );

   dayView.setGravity(Gravity.CENTER);

   GridLayout.LayoutParams params =
           new GridLayout.LayoutParams();

   params.width = 0;
   params.height = dp(35);
   params.columnSpec =
           GridLayout.spec(GridLayout.UNDEFINED, 1f);

   weekdayGrid.addView(dayView, params);
  }

  calendarCard.addView(weekdayGrid);

  // CALENDAR DATE GRID

  calendarGrid = new GridLayout(this);
  calendarGrid.setColumnCount(7);

  calendarCard.addView(calendarGrid);

  addSpace(calendarCard, 13);

  // CALENDAR LEGEND

  LinearLayout legend = new LinearLayout(this);
  legend.setGravity(Gravity.CENTER);
  legend.setOrientation(LinearLayout.HORIZONTAL);

  addLegend(legend, GREEN, "Available");
  addLegend(legend, GREY, "Booked");
  addLegend(legend, PINK, "Selected");

  calendarCard.addView(legend);

  mainLayout.addView(calendarCard);

  addSpace(mainLayout, 15);

  // DATE SELECTION CARD

  LinearLayout selectionCard = card();

  addTitle(selectionCard, "Your Rental Period");

  LinearLayout datesRow = new LinearLayout(this);
  datesRow.setOrientation(LinearLayout.HORIZONTAL);

  LinearLayout startColumn = new LinearLayout(this);
  startColumn.setOrientation(LinearLayout.VERTICAL);

  startColumn.addView(text(
          "START DATE", 11, true, MUTED
  ));

  startLabel = text(
          "Not selected", 15, true, TEXT
  );

  addSpace(startColumn, 7);
  startColumn.addView(startLabel);

  LinearLayout endColumn = new LinearLayout(this);
  endColumn.setOrientation(LinearLayout.VERTICAL);

  endColumn.addView(text(
          "END DATE", 11, true, MUTED
  ));

  endLabel = text(
          "Not selected", 15, true, TEXT
  );

  addSpace(endColumn, 7);
  endColumn.addView(endLabel);

  datesRow.addView(startColumn,
          new LinearLayout.LayoutParams(
                  0, -2, 1
          ));

  datesRow.addView(endColumn,
          new LinearLayout.LayoutParams(
                  0, -2, 1
          ));

  selectionCard.addView(datesRow);

  addSpace(selectionCard, 15);

  durationLabel = text(
          "Select dates on the calendar",
          13, false, MUTED
  );

  selectionCard.addView(durationLabel);

  mainLayout.addView(selectionCard);

  addSpace(mainLayout, 15);

  // PRICE SUMMARY CARD

  LinearLayout summary = new LinearLayout(this);

  summary.setOrientation(LinearLayout.VERTICAL);
  summary.setPadding(
          dp(17), dp(17), dp(17), dp(17)
  );

  summary.setBackground(round(LIGHT_PINK, 19));

  // DAILY PRICE

  dailyPriceLabel = text(
          "Daily Price: Rs. " +
                  (long) item.pricePerDay,
          14, true, TEXT
  );

  summary.addView(dailyPriceLabel);

  addSpace(summary, 11);

  // RENTAL DURATION

  TextView durationTitle = text(
          "Rental Duration",
          12, false, MUTED
  );

  summary.addView(durationTitle);

  addSpace(summary, 3);

  TextView daysPrice = text(
          "0 Days", 17, true, TEXT
  );

  durationLabel = daysPrice;

  summary.addView(daysPrice);

  addSpace(summary, 12);

  View divider = new View(this);
  divider.setBackgroundColor(
          Color.rgb(238, 175, 207)
  );

  summary.addView(divider,
          new LinearLayout.LayoutParams(
                  -1, dp(1)
          ));

  addSpace(summary, 12);

  // TOTAL

  summary.addView(text(
          "TOTAL RENTAL AMOUNT",
          12, true, MUTED
  ));

  totalLabel = text(
          "Rs. 0", 27, true, DARK_PINK
  );

  addSpace(summary, 5);
  summary.addView(totalLabel);

  mainLayout.addView(summary);

  addSpace(mainLayout, 16);

  // BOOKED DATE INFORMATION

  bookedInfo = text(
          "Loading availability...",
          12, false, MUTED
  );

  bookedInfo.setGravity(Gravity.CENTER);

  mainLayout.addView(bookedInfo);

  addSpace(mainLayout, 12);

  // CONFIRM BOOKING

  confirmButton = pinkButton(
          "Confirm Booking   →"
  );

  mainLayout.addView(confirmButton,
          new LinearLayout.LayoutParams(
                  -1, dp(55)
          ));

  confirmButton.setOnClickListener(v ->
          new androidx.appcompat.app.AlertDialog.Builder(this)
                  .setTitle("Borrow Buddy")
                  .setMessage("To be worked on")
                  .setPositiveButton("OK", (dialog, which) -> dialog.dismiss())
                  .show()
  );

  addSpace(mainLayout, 18);

  // FOOTER

  TextView footer = text(
          "Borrow Buddy  •  Rent Smart. Live Better.",
          12, false, MUTED
  );

  footer.setGravity(Gravity.CENTER);
  mainLayout.addView(footer);

  // BOTTOM NAVIGATION BAR

  LinearLayout bottomNav = new LinearLayout(this);
  bottomNav.setBackgroundColor(WHITE);
  bottomNav.setElevation(dp(8));
  bottomNav.setGravity(Gravity.CENTER);
  bottomNav.setPadding(0, dp(8), 0, dp(8));

  String[] navNames = {"Home", "Search", "My Listings", "Profile"};
  int[] navIcons = {
          R.drawable.ic_home,
          R.drawable.ic_search,
          R.drawable.ic_rentals,
          R.drawable.ic_profile
  };

  for (int i = 0; i < navNames.length; i++) {

   final int position = i;
   LinearLayout navItem = new LinearLayout(this);
   navItem.setOrientation(LinearLayout.VERTICAL);
   navItem.setGravity(Gravity.CENTER);

   ImageView navIcon = new ImageView(this);
   navIcon.setImageResource(navIcons[i]);
   navIcon.setScaleType(ImageView.ScaleType.FIT_CENTER);
   navIcon.setColorFilter(i == 0 ? PINK : MUTED);
   navItem.addView(navIcon, new LinearLayout.LayoutParams(dp(23), dp(23)));

   TextView navLabel = text(
           navNames[i], 10, i == 0, i == 0 ? PINK : MUTED
   );
   navItem.addView(navLabel);

   bottomNav.addView(navItem,
           new LinearLayout.LayoutParams(0, dp(48), 1));

   navItem.setOnClickListener(v -> {
    if (position == 0) {
     finish();
    } else {
     Toast.makeText(this,
             "Use the main navigation to open this section",
             Toast.LENGTH_SHORT).show();
    }
   });
  }

  page.addView(bottomNav,
          new LinearLayout.LayoutParams(
                  -1, dp(65)
          ));

  updateCalendar();
  updatePrice();
 }

 // LOAD BOOKED DATES FROM FIRESTORE

 private void loadBookedDates() {

  MarketplaceRepository.db()
          .collection("bookings")
          .whereEqualTo("itemId", item.id)
          .get()
          .addOnSuccessListener(snapshot -> {

           bookedDates.clear();

           for (DocumentSnapshot document : snapshot) {

            String status = document.getString("status");

            if ("cancelled".equalsIgnoreCase(status) ||
                    "rejected".equalsIgnoreCase(status)) {
             continue;
            }

            String start = document.getString("startDate");
            String end = document.getString("endDate");

            try {

             Calendar first = Calendar.getInstance();
             first.setTime(dateFormat.parse(start));

             Calendar last = Calendar.getInstance();
             last.setTime(dateFormat.parse(end));

             first.set(Calendar.HOUR_OF_DAY, 0);
             first.set(Calendar.MINUTE, 0);
             first.set(Calendar.SECOND, 0);
             first.set(Calendar.MILLISECOND, 0);

             last.set(Calendar.HOUR_OF_DAY, 0);
             last.set(Calendar.MINUTE, 0);
             last.set(Calendar.SECOND, 0);
             last.set(Calendar.MILLISECOND, 0);

             while (!first.after(last)) {

              bookedDates.add(dayKey(
                      first.getTimeInMillis()
              ));

              first.add(Calendar.DAY_OF_MONTH, 1);
             }

            } catch (Exception ignored) {
            }
           }

           bookedInfo.setText(
                   bookedDates.size() +
                           " booked dates are unavailable"
           );

           updateCalendar();

          })
          .addOnFailureListener(error -> {

           bookedInfo.setText(
                   "Unable to load booked dates"
           );

           Toast.makeText(
                   this,
                   error.getMessage(),
                   Toast.LENGTH_LONG
           ).show();
          });
 }

 // DRAW CALENDAR

 private void updateCalendar() {

  if (calendarGrid == null || monthTitle == null) {
   return;
  }

  monthTitle.setText(
          new SimpleDateFormat(
                  "MMMM yyyy", Locale.US
          ).format(displayedMonth.getTime())
  );

  calendarGrid.removeAllViews();

  Calendar month = (Calendar) displayedMonth.clone();

  month.set(Calendar.DAY_OF_MONTH, 1);

  int firstDay = month.get(Calendar.DAY_OF_WEEK) - 1;

  int daysInMonth =
          month.getActualMaximum(Calendar.DAY_OF_MONTH);

  int today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);

  Calendar current = Calendar.getInstance();

  for (int i = 0; i < firstDay; i++) {
   addEmptyDate();
  }

  for (int day = 1; day <= daysInMonth; day++) {

   Calendar date = (Calendar) month.clone();
   date.set(Calendar.DAY_OF_MONTH, day);

   long timestamp = dayKey(date.getTimeInMillis());

   boolean isBooked = bookedDates.contains(timestamp);

   boolean isStart = startDate > 0 &&
           timestamp == dayKey(startDate);

   boolean isEnd = endDate > 0 &&
           timestamp == dayKey(endDate);

   boolean isSelected =
           isStart || isEnd ||
                   (startDate > 0 && endDate > 0 &&
                           timestamp > startDate &&
                           timestamp < endDate);

   boolean isPast = timestamp <
           dayKey(System.currentTimeMillis());

   TextView cell = text(
           String.valueOf(day),
           14,
           isSelected,
           TEXT
   );

   cell.setGravity(Gravity.CENTER);
   cell.setIncludeFontPadding(false);

   GridLayout.LayoutParams params =
           new GridLayout.LayoutParams();

   params.width = 0;
   params.height = dp(44);

   params.columnSpec =
           GridLayout.spec(GridLayout.UNDEFINED, 1f);

   params.setMargins(dp(1), dp(2), dp(1), dp(2));

   if (isBooked) {

    cell.setTextColor(GREY);
    cell.setBackground(round(
            Color.rgb(241, 235, 240), 12
    ));

   } else if (isSelected) {

    if (isStart || isEnd) {
     cell.setTextColor(WHITE);
     cell.setBackground(round(PINK, 50));
    } else {
     cell.setTextColor(DARK_PINK);
     cell.setBackground(round(LIGHT_PINK, 10));
    }

   } else if (isPast) {

    cell.setTextColor(GREY);

   } else {

    cell.setTextColor(TEXT);
   }

   calendarGrid.addView(cell, params);

   cell.setOnClickListener(v -> {

    if (isBooked) {
     Toast.makeText(
             this,
             "This date is already booked",
             Toast.LENGTH_SHORT
     ).show();
     return;
    }

    if (isPast) {
     Toast.makeText(
             this,
             "You cannot select a past date",
             Toast.LENGTH_SHORT
     ).show();
     return;
    }

    selectDate(timestamp);
   });
  }

  int totalCells = firstDay + daysInMonth;

  int remaining = (7 - totalCells % 7) % 7;

  for (int i = 0; i < remaining; i++) {
   addEmptyDate();
  }
 }

 // EMPTY CALENDAR CELLS

 private void addEmptyDate() {

  View empty = new View(this);

  GridLayout.LayoutParams params =
          new GridLayout.LayoutParams();

  params.width = 0;
  params.height = dp(44);

  params.columnSpec =
          GridLayout.spec(GridLayout.UNDEFINED, 1f);

  calendarGrid.addView(empty, params);
 }

 // SELECT START AND END DATES

 private void selectDate(long selectedDate) {

  selectedDate = dayKey(selectedDate);

  // First selection becomes START DATE.

  if (startDate == 0 || endDate != 0) {

   startDate = selectedDate;
   endDate = 0;

  } else {

   // If selected date is before start date,
   // use it as the new start date.

   if (selectedDate < startDate) {

    startDate = selectedDate;
    endDate = 0;

   } else {

    // Check the entire selected range.

    if (hasBookedDate(startDate, selectedDate)) {

     Toast.makeText(
             this,
             "Your selected range contains booked dates",
             Toast.LENGTH_LONG
     ).show();

     return;
    }

    endDate = selectedDate;
   }
  }

  updatePrice();
  updateCalendar();
 }

 // CHECK IF A RANGE CONTAINS BOOKED DATES

 private boolean hasBookedDate(long start, long end) {

  Calendar date = Calendar.getInstance();
  date.setTimeInMillis(start);

  while (date.getTimeInMillis() <= end) {

   if (bookedDates.contains(
           dayKey(date.getTimeInMillis())
   )) {
    return true;
   }

   date.add(Calendar.DAY_OF_MONTH, 1);
  }

  return false;
 }

 // UPDATE PRICE AUTOMATICALLY

 private void updatePrice() {

  if (startLabel == null) {
   return;
  }

  startLabel.setText(
          startDate == 0
                  ? "Not selected"
                  : displayFormat.format(new Date(startDate))
  );

  endLabel.setText(
          endDate == 0
                  ? "Not selected"
                  : displayFormat.format(new Date(endDate))
  );

  if (startDate > 0 && endDate >= startDate) {

   long days =
           (endDate - startDate) /
                   (24L * 60 * 60 * 1000) + 1;

   long amount =
           days * (long) item.pricePerDay;

   durationLabel.setText(
           days + (days == 1 ? " Day" : " Days")
   );

   totalLabel.setText(
           "Rs. " + amount
   );

  } else {

   durationLabel.setText(
           "Select your rental dates"
   );

   totalLabel.setText("Rs. 0");
  }
 }

 // CONFIRM BOOKING

 private void makeBooking() {

  if (startDate == 0 || endDate == 0) {

   Toast.makeText(
           this,
           "Please select start and end dates",
           Toast.LENGTH_SHORT
   ).show();

   return;
  }

  if (endDate < startDate) {
   return;
  }

  if (!item.available) {

   Toast.makeText(
           this,
           "This item is currently unavailable",
           Toast.LENGTH_SHORT
   ).show();

   return;
  }

  String uid = FirebaseAuth.getInstance().getUid();

  if (uid == null) {

   Toast.makeText(
           this,
           "Please sign in first",
           Toast.LENGTH_SHORT
   ).show();

   return;
  }

  if (uid.equals(item.ownerId)) {

   Toast.makeText(
           this,
           "You cannot rent your own item",
           Toast.LENGTH_SHORT
   ).show();

   return;
  }

  if (hasBookedDate(startDate, endDate)) {

   Toast.makeText(
           this,
           "Selected dates are not available",
           Toast.LENGTH_LONG
   ).show();

   return;
  }

  confirmButton.setEnabled(false);
  confirmButton.setText("Checking availability...");

  // Recheck Firebase before creating a booking.

  MarketplaceRepository.db()
          .collection("bookings")
          .whereEqualTo("itemId", item.id)
          .get()
          .addOnSuccessListener(snapshot -> {

           for (DocumentSnapshot document : snapshot) {

            String status = document.getString("status");

            if ("cancelled".equalsIgnoreCase(status) ||
                    "rejected".equalsIgnoreCase(status)) {
             continue;
            }

            try {

             long bookedStart = dayKey(
                     dateFormat.parse(
                             document.getString("startDate")
                     ).getTime()
             );

             long bookedEnd = dayKey(
                     dateFormat.parse(
                             document.getString("endDate")
                     ).getTime()
             );

             if (startDate <= bookedEnd &&
                     endDate >= bookedStart) {

              confirmButton.setEnabled(true);
              confirmButton.setText("Confirm Booking →");

              Toast.makeText(
                      this,
                      "These dates have already been booked",
                      Toast.LENGTH_LONG
              ).show();

              loadBookedDates();
              return;
             }

            } catch (Exception ignored) {
            }
           }

           saveBooking(uid);

          })
          .addOnFailureListener(error -> {

           confirmButton.setEnabled(true);
           confirmButton.setText("Confirm Booking →");

           Toast.makeText(
                   this,
                   "Unable to check availability: " +
                           error.getMessage(),
                   Toast.LENGTH_LONG
           ).show();
          });
 }

 // SAVE BOOKING IN FIREBASE

 private void saveBooking(String uid) {

  long days =
          (endDate - startDate) /
                  (24L * 60 * 60 * 1000) + 1;

  long amount =
          days * (long) item.pricePerDay;

  Map<String, Object> booking =
          new HashMap<>();

  booking.put("itemId", item.id);
  booking.put("ownerId", item.ownerId);
  booking.put("renterId", uid);

  booking.put("startDate",
          dateFormat.format(new Date(startDate)));

  booking.put("endDate",
          dateFormat.format(new Date(endDate)));

  booking.put("days", days);
  booking.put("totalPrice", amount);

  booking.put("status", "requested");

  booking.put("createdAt",
          System.currentTimeMillis());

  MarketplaceRepository.db()
          .collection("bookings")
          .add(booking)
          .addOnSuccessListener(document -> {

           Toast.makeText(
                   this,
                   "Rental request submitted! Total: Rs. " +
                           amount,
                   Toast.LENGTH_LONG
           ).show();

           finish();
          })
          .addOnFailureListener(error -> {

           confirmButton.setEnabled(true);
           confirmButton.setText("Confirm Booking →");

           Toast.makeText(
                   this,
                   error.getMessage(),
                   Toast.LENGTH_LONG
           ).show();
          });
 }

 // CALENDAR LEGEND

 private void addLegend(
         LinearLayout parent,
         int color,
         String label
 ) {

  LinearLayout itemLegend = new LinearLayout(this);

  itemLegend.setGravity(Gravity.CENTER_VERTICAL);
  itemLegend.setPadding(dp(5), 0, dp(5), 0);

  View dot = new View(this);
  dot.setBackground(round(color, 50));

  itemLegend.addView(dot,
          new LinearLayout.LayoutParams(
                  dp(11), dp(11)
          ));

  TextView name = text(
          label, 11, false, MUTED
  );

  LinearLayout.LayoutParams nameParams =
          new LinearLayout.LayoutParams(-2, -2);

  nameParams.leftMargin = dp(5);

  itemLegend.addView(name, nameParams);

  parent.addView(itemLegend);
 }

 // CARD

 private LinearLayout card() {

  LinearLayout layout = new LinearLayout(this);

  layout.setOrientation(LinearLayout.VERTICAL);

  layout.setPadding(
          dp(15), dp(16), dp(15), dp(16)
  );

  layout.setBackground(round(WHITE, 20));
  layout.setElevation(dp(2));

  return layout;
 }

 private void addTitle(
         LinearLayout parent,
         String value
 ) {

  TextView title = text(
          value, 18, true, TEXT
  );

  LinearLayout.LayoutParams params =
          new LinearLayout.LayoutParams(-1, -2);

  params.bottomMargin = dp(14);

  parent.addView(title, params);
 }

 // BUTTON

 private Button pinkButton(String value) {

  Button button = new Button(this);

  button.setText(value);
  button.setTextColor(WHITE);
  button.setTextSize(15);

  button.setTypeface(
          Typeface.DEFAULT,
          Typeface.BOLD
  );

  button.setAllCaps(false);
  button.setBackground(round(PINK, 30));
  button.setElevation(dp(3));

  return button;
 }

 // TEXT VIEW

 private TextView text(
         String value,
         int size,
         boolean bold,
         int color
 ) {

  TextView view = new TextView(this);

  view.setText(value);
  view.setTextSize(size);
  view.setTextColor(color);

  if (bold) {
   view.setTypeface(
           Typeface.DEFAULT,
           Typeface.BOLD
   );
  }

  return view;
 }

 // ROUNDED BACKGROUND

 private GradientDrawable round(
         int color,
         int radius
 ) {

  GradientDrawable drawable =
          new GradientDrawable();

  drawable.setColor(color);
  drawable.setCornerRadius(dp(radius));

  return drawable;
 }

 // SPACE

 private void addSpace(
         LinearLayout parent,
         int height
 ) {

  View space = new View(this);

  parent.addView(space,
          new LinearLayout.LayoutParams(
                  1, dp(height)
          ));
 }

 // NORMALIZE DATE TO MIDNIGHT

 private long dayKey(long timestamp) {

  Calendar calendar = Calendar.getInstance();

  calendar.setTimeInMillis(timestamp);

  calendar.set(Calendar.HOUR_OF_DAY, 0);
  calendar.set(Calendar.MINUTE, 0);
  calendar.set(Calendar.SECOND, 0);
  calendar.set(Calendar.MILLISECOND, 0);

  return calendar.getTimeInMillis();
 }

 // DP CONVERSION

 private int dp(float value) {

  return (int) (
          value *
                  getResources()
                          .getDisplayMetrics()
                          .density + 0.5f
  );
 }
}
