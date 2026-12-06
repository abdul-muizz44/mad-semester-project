# BorrowBuddy - Hammad's marketplace modules

Implemented in the existing Java/XML Android project:

## Module 1: Add / List Item
- Add/edit listing form: name, description, category, PKR/day price, area, availability.
- Photo selection and compression; a single image is stored as Base64 inside Firestore (no Firebase Storage dependency).
- Optional current-location capture.
- Owner's listings screen and edit/delete menu.

## Module 2: Search & Filters
- Firestore-backed listing search by name, description and area.
- Category, min/max price, and available-only filters.
- Listing cards show picture, title, category, area and price; tap opens details.

## Module 3: Nearby Items
- Android location permission request.
- Nearby screen supports 5/10/25/50 km and any-distance choices.
- Items without saved coordinates are omitted when a device location is available; item cards show approximate distance.

## Module 4: Availability & Pricing
- Detail screen includes start/end date pickers, booked date ranges and inclusive day count.
- Rental total is calculated from daily price.
- Accepted bookings block dates. Owners accept requests through a transaction that checks and updates the listing's schedule.

## Rental workflow modules

- **Booking Requests:** Item Details submits a pending request and opens its booking details. Owners accept or reject from My Rentals → Rentals → Received requests. Owners mark accepted rentals complete on or after the return date. Older `requested` records appear as Pending.
- **My Rentals / My Items:** Rentals groups upcoming, active, pending and past activity. Tap a booking for its participants, dates, status and price. My Items provides listing management.
- **Chat & Notifications:** Each booking opens a full-screen private conversation. Participants can send text, compressed photos, or PDFs up to 600 KB. The Rentals notification feed shows new requests, decisions, and start and return reminders on the day before and the day of the event. Reminders appear in-app.
- **Ratings & Reviews:** Each participant can submit one written 1–5 star review after completion. Renter reviews appear on the item and owner, while owner reviews appear on the renter.

## Notes
- Requires a Firebase configuration for Android package `com.example.borrowbuddy` in `app/google-services.json`.
- Requires Firebase Email/Password Authentication and Firestore.
- Publish `firestore.rules` in Firebase Console.
- Firestore photo storage is compressed and limited to one image/listing to stay under the Firestore document-size limit. For many/full-resolution photos, use a dedicated image host or a paid Firebase Storage plan if required.
