# HostelPlate - Hostel Mess Surplus Food Sharing App (SDG 2: Zero Hunger)

MAD Lab Mini Project - Dayananda Sagar College of Engineering, CSE, Sem 5 Sec B.
Android app in **Java + XML**, **MVVM**, **Firebase** (Auth, Firestore, Storage, FCM), **Google Maps SDK** and **Fused Location Provider**.

| Role | What they do |
|---|---|
| Student | **Skip-a-Meal** pledge for breakfast / lunch / dinner |
| Mess manager | See **predicted plate count**, post surplus (photo, plates, veg/non-veg, **safe-until**, GPS), accept claims, verify **4-digit Pickup PIN** |
| NGO / Volunteer | Nearby food in list + Google Map (sorted by distance / time left), claim, navigate, see PIN, rate |
| Admin | Verify NGO / mess accounts, remove unsafe listings, review reports |
| Everyone | Impact dashboard: plates rescued, donations, 7-day trend, hostel leaderboard |

## Setup (about 15 minutes)

1. **Open** this folder in Android Studio (Hedgehog or newer, JDK 17). Let Gradle sync.
2. **Firebase**: create a project -> *Add Android app* with package `com.dsce.hostelplate` -> download
   `google-services.json` and put it in `app/`.
   Enable: **Authentication -> Email/Password**, **Cloud Firestore**, **Storage**, **Cloud Messaging**.
3. **Google Maps key**: enable *Maps SDK for Android* in Google Cloud, then add to `local.properties`:
   `MAPS_API_KEY=your_key_here`
4. **Security rules** (Firebase CLI): `firebase deploy --only firestore:rules,storage`
5. **Push notifications + auto-expiry** (Cloud Functions, needs the Blaze plan):
   `cd functions && npm install && cd .. && firebase deploy --only functions`
   (Without functions the app still works; listings expire on the device but no push is sent.)
6. **Create the admin**: register normally, open Firestore -> `users/<uid>` and set `role = "admin"`, `verified = true`.
7. Run on a phone / emulator with Google Play services.

## Demo flow for the viva
1. Register 4 accounts: student + mess (same hostel name), NGO, and make one admin (step 6).
2. Admin: **Verify** tab -> verify the mess and the NGO.
3. Student: turn on *skip lunch* -> Mess dashboard shows the lower predicted plate count.
4. Mess: **Post surplus** -> NGO gets a push, sees it in the list and on the map.
5. NGO: open listing -> **Claim** -> Mess: **Accept** -> NGO sees the **Pickup PIN** in *My claims*.
6. Mess: **Verify Pickup PIN** -> status becomes *Completed* -> Impact dashboard updates.

## Project structure (MVVM)
```
app/src/main/java/com/dsce/hostelplate/
  model/       User, Listing, Claim, Pledge, Feedback, Report, Prediction, ImpactStats
  data/        AuthRepository, ListingRepository, ClaimRepository, PledgeRepository, AdminRepository
  viewmodel/   AuthViewModel, ListingViewModel, ClaimViewModel, PledgeViewModel, AdminViewModel
  ui/          BaseActivity, Navigator (role-based), auth/ mess/ student/ ngo/ admin/ common/
  service/     HostelPlateMessagingService (FCM)
  util/        Constants, Resource, GeoUtils (geohash + haversine), LocationHelper, TimeUtil, Session
functions/     Cloud Functions (FCM push + expiry)
firestore.rules, storage.rules
```

## Firestore collections
`users`, `listings`, `claims`, `pledges`, `feedback` (as in the report) and `reports` (listings reported by NGOs).
The Pickup PIN is stored on the **claim** (readable only by that NGO and that mess), not on the public listing.
Claims also carry `listingTitle`, `ngoName`, `pickupPoint`, `latitude/longitude`, `plates` so My Claims needs no extra reads.
Hostel names are stored upper-case so a student's and a mess's hostel always match.

## Notes
- Nearby search queries one 4-character geohash cell (about 39 km x 20 km) and then filters to a 10 km radius on the device.
  Listings very close to a cell border on the far side may not appear (neighbour cells are not queried).
- Food-safety guidance is advisory; quality remains the responsibility of the mess and the receiving NGO.
