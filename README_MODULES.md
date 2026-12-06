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
- Existing date ranges are checked before writing a booking request; overlapping requests are rejected by the client.
- Requests are saved to Firestore `bookings` with status `requested`.

## Notes
- Requires replacing `app/google-services.json` with the real Firebase configuration for project BorrowBuddy / Android package `com.example.borrowbuddy`.
- Requires Firebase Email/Password Authentication and Firestore.
- Publish `firestore.rules` in Firebase Console.
- This is a student/demo implementation. Client-side booking conflict checking is not transactionally enforced; two concurrent requests could overlap. Production should use a Cloud Function or transaction-based reservation lock and booking approval/payment flow.
- Firestore photo storage is compressed and limited to one image/listing to stay under the Firestore document-size limit. For many/full-resolution photos, use a dedicated image host or a paid Firebase Storage plan if required.
- Build could not be verified in this environment because Gradle needed to download Gradle 9.6 and network access was unavailable. Run Sync/Build in Android Studio after installing the real Firebase configuration.
