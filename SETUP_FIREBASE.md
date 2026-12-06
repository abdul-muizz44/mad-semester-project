# BorrowBuddy Firebase Setup

## Required before running

The included `app/google-services.json` is a placeholder because the Firebase config was not included in the ZIP uploaded to ChatGPT. Replace it with the real file downloaded from your Firebase project:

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
- `bookings/{bookingId}`: itemId, ownerId, renterId, startDate, endDate, days, totalPrice, status, createdAt

## Important limitations

- Bookings are rental requests, not payment transactions or owner-approved reservations.
- Date conflicts are checked by the client before writing. This is suitable for a coursework demo, but a production marketplace needs a server-side transaction/Cloud Function to prevent simultaneous booking races.
- Nearby items require item owners to save their location and users to grant location permission. The app uses last-known device location; location accuracy/availability depends on Android settings.
- Firestore rules in this repository are a starting point for the coursework. They permit authenticated reads of listings and booking date records. Review them before public deployment.

## Firestore Rules deployment

Copy the contents of `firestore.rules` into Firebase Console -> Firestore Database -> Rules, then click Publish. Rules require authentication for listing reads and writes; owners can edit/delete only their own items. Booking date records are readable by signed-in users so the client can detect occupied date ranges.
