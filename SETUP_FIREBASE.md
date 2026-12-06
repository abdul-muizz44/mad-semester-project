# BorrowBuddy Firebase Setup

## Required before running

Use the `app/google-services.json` configuration for the Firebase project you want to test against. If you need to switch projects:

1. Firebase Console -> BorrowBuddy -> Project settings -> Your apps -> Android app `com.example.borrowbuddy`.
2. Download `google-services.json`.
3. Replace `BorrowBuddy/app/google-services.json` (do not place it in `src/`).
4. Android Studio -> File -> Sync Project with Gradle Files.

Firebase Authentication: Email/Password must be enabled.
Firestore: create the default database. Deploy the rules in `firestore.rules` through Firestore -> Rules.

## Images and free plan

This build does not use Firebase Storage. The app compresses the selected photo to JPEG and stores one photo as Base64 in the listing document. This avoids requiring a Storage bucket/Blaze plan, but images are intentionally compressed and capped so the Firestore 1 MiB document limit is not exceeded. Keep listings to one photo for this implementation.

## Firestore collections

- `users/{uid}`: name, email, phone, createdAt
- `items/{itemId}`: ownerId, ownerName, name, description, category, area, pricePerDay, imageBase64, available, latitude, longitude, hasLocation, createdAt
- `bookings/{bookingId}`: item and participant details, rental dates, price, status and decision timestamps.
- `bookings/{bookingId}/messages`: sender, text, timestamp and optional attachment. Images and PDFs use a Firestore Blob capped at 600 KB. Previously shared location pins remain readable by the booking participants. Access is limited to booking participants.
- `rentalSchedules/{itemId}`: date ranges for accepted bookings.
- `reviews/{reviewId}`: one review per booking per participant.

## Important limitations

- Nearby items require item owners to save their location and users to grant location permission. The app uses last-known device location; location accuracy/availability depends on Android settings.

## Firestore Rules deployment

Copy the contents of `firestore.rules` into Firebase Console -> Firestore Database -> Rules, then click Publish. Rules require authentication for listing reads and writes; owners can edit/delete only their own items. Signed-in users can read occupied dates from rental schedules. Only participants can read their booking and messages.
