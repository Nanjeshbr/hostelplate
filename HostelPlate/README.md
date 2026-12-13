# HostelPlate  -  Hostel Mess Surplus Food Sharing App (SDG 2: Zero Hunger)

Android app (Java + XML, MVVM) that lets hostel messes share surplus food with verified NGOs and lets
students pledge to skip meals so the mess cooks less.

| Role | What they do |
|------|--------------|
| Mess manager | Post surplus (photo, plates, meal, veg/non-veg, safe-until time, GPS), accept / reject claims, verify the Pickup PIN, see today's skip pledges |
| Student | Skip-a-Meal pledge for breakfast / lunch / dinner, impact screen |
| NGO / volunteer | Nearby food (sorted by distance), claim, Pickup PIN, Google Maps navigation, rate donation |
| Admin | Verify NGO and mess accounts, remove reported / unsafe listings, impact report |

## Tech
Java, XML, Material 3, MVVM (ViewModel + LiveData), Firebase Authentication, Cloud Firestore, Firebase Storage,
Firebase Cloud Messaging, Google Maps SDK, Fused Location Provider, Glide.

## Package layout
```
com.hostelplate.app
 ├─ model/   User, Listing, Claim, Pledge
 ├─ repo/    AuthRepository, ListingRepository, ClaimRepository, PledgeRepository, StatsRepository, AdminRepository
 ├─ vm/      AuthViewModel, ListingViewModel, ClaimViewModel, PledgeViewModel
 ├─ ui/      Splash / Login / Register / Main / Map activities + fragments + adapters
 └─ util/    Callback, Util, LocationHelper, HpMessagingService
```

## Setup (about 15 minutes)
1. **Firebase project**: console.firebase.google.com > Add project.
   * Add an **Android app** with package `com.hostelplate.app`, download `google-services.json`, put it in `app/`.
   * Enable **Authentication > Email/Password**, **Firestore Database**, **Storage**, **Cloud Messaging**.
2. **Rules**: paste `firestore.rules` into Firestore > Rules > Publish.
   For Storage rules allow signed-in users: `allow read, write: if request.auth != null;`
3. **Google Maps key**: Google Cloud Console > enable *Maps SDK for Android* > create an API key, then set
   `MAPS_API_KEY=...` in `gradle.properties`.
4. Open this folder in **Android Studio** (Hedgehog or newer), let Gradle sync, run on a phone or emulator
   with Google Play services.
5. **Optional push notifications + auto-expiry** (needs the Blaze plan): `cd functions && npm install`
   then `firebase deploy --only functions`. Without it the app still works; listings are hidden / marked
   expired by the app itself once their safe-until time passes.

## Creating the admin account
Sign-up only offers Mess, Student and NGO. To create an admin: register a normal account, then in
Firebase Console > Firestore > `users/<uid>` change `role` to `admin` and `verified` to `true`.
Use that account to approve mess and NGO registrations (they cannot post / claim until verified).

## Demo walk-through
1. Register a **Mess**, a **Student** (same hostel name) and an **NGO**; approve Mess and NGO from the admin account.
2. Student: turn on *skip dinner*. Mess home shows the pledge count.
3. Mess: *Post* > photo, plates, safe-until time > Publish.
4. NGO: *Nearby* > Claim.  Mess: *Claims* > Accept.
5. NGO: *Claims* shows the **Pickup PIN** and Navigate. Mess: *Verify Pickup PIN* > enter it > Completed.
6. *Impact* tab now shows plates rescued and the hostel leaderboard.

## Notes
* Firestore may ask for a composite index the first time a query needs one; the error in Logcat contains a link that creates it.
* Food-safety guidance is shown to the donor, but checking food quality stays with the mess and the receiving NGO.
