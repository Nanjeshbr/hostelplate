package com.hostelplate.app.repo;

import androidx.lifecycle.LiveData;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.SetOptions;
import com.google.firebase.firestore.WriteBatch;
import com.hostelplate.app.model.Claim;
import com.hostelplate.app.model.Listing;
import com.hostelplate.app.model.User;
import com.hostelplate.app.util.Callback;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class ClaimRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public LiveData<List<Claim>> forMess(String messId) {
        return new QueryLiveData<>(db.collection("claims").whereEqualTo("messId", messId), Claim.class);
    }

    public LiveData<List<Claim>> forNgo(String ngoId) {
        return new QueryLiveData<>(db.collection("claims").whereEqualTo("ngoId", ngoId), Claim.class);
    }

    public void request(Listing l, User ngo, Callback<Void> cb) {
        Claim c = new Claim();
        c.listingId = l.id; c.listingTitle = l.title; c.messId = l.messId; c.hostelName = l.hostelName;
        c.ngoId = ngo.uid; c.ngoName = ngo.name; c.plates = l.plates;
        c.latitude = l.latitude; c.longitude = l.longitude;
        c.status = "pending"; c.requestedAt = System.currentTimeMillis();
        db.collection("claims").add(c)
                .addOnSuccessListener(r -> cb.onSuccess(null))
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    /** Mess accepts: claim becomes accepted with a 4-digit Pickup PIN, listing becomes claimed. */
    public void accept(Claim c, Callback<Void> cb) {
        String pin = String.format("%04d", new Random().nextInt(10000));
        WriteBatch b = db.batch();
        b.update(db.collection("claims").document(c.id), "status", "accepted", "pickupPin", pin);
        b.update(db.collection("listings").document(c.listingId), "status", "claimed");
        commit(b, cb);
    }

    public void reject(Claim c) { db.collection("claims").document(c.id).update("status", "rejected"); }

    /** Mess verifies the PIN shown by the NGO: claim + listing completed, impact counters updated. */
    public void complete(Claim c, String enteredPin, Callback<Void> cb) {
        if (c.pickupPin == null || !c.pickupPin.equals(enteredPin)) { cb.onError("Wrong Pickup PIN"); return; }
        WriteBatch b = db.batch();
        b.update(db.collection("claims").document(c.id), "status", "completed");
        b.update(db.collection("listings").document(c.listingId), "status", "completed");
        Map<String, Object> global = new HashMap<>();
        global.put("platesRescued", FieldValue.increment(c.plates));
        global.put("donations", FieldValue.increment(1));
        DocumentReference g = db.collection("stats").document("global");
        b.set(g, global, SetOptions.merge());
        Map<String, Object> hostel = new HashMap<>();
        hostel.put("name", c.hostelName);
        hostel.put("plates", FieldValue.increment(c.plates));
        b.set(db.collection("hostelStats").document(c.hostelName), hostel, SetOptions.merge());
        commit(b, cb);
    }

    public void rate(Claim c, int rating) { db.collection("claims").document(c.id).update("rating", rating); }

    private void commit(WriteBatch b, Callback<Void> cb) {
        b.commit().addOnSuccessListener(v -> cb.onSuccess(null)).addOnFailureListener(e -> cb.onError(e.getMessage()));
    }
}
