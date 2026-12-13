package com.hostelplate.app.repo;

import android.net.Uri;

import androidx.lifecycle.LiveData;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import com.hostelplate.app.model.Listing;
import com.hostelplate.app.util.Callback;

import java.util.Arrays;
import java.util.UUID;

public class ListingRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public LiveData<java.util.List<Listing>> available() {
        return new QueryLiveData<>(db.collection("listings").whereEqualTo("status", "available"), Listing.class);
    }

    public LiveData<java.util.List<Listing>> mine(String messId) {
        return new QueryLiveData<>(db.collection("listings").whereEqualTo("messId", messId), Listing.class);
    }

    public LiveData<java.util.List<Listing>> forAdmin() {
        return new QueryLiveData<>(db.collection("listings")
                .whereIn("status", Arrays.asList("available", "claimed")), Listing.class);
    }

    public void post(Listing l, Uri image, Callback<Void> cb) {
        l.status = "available";
        l.createdAt = System.currentTimeMillis();
        if (image == null) { save(l, cb); return; }
        StorageReference ref = FirebaseStorage.getInstance().getReference("listing_images/" + UUID.randomUUID() + ".jpg");
        ref.putFile(image)
                .continueWithTask(t -> { if (!t.isSuccessful()) throw t.getException(); return ref.getDownloadUrl(); })
                .addOnSuccessListener(url -> { l.imageUrl = url.toString(); save(l, cb); })
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    private void save(Listing l, Callback<Void> cb) {
        db.collection("listings").add(l)
                .addOnSuccessListener(r -> cb.onSuccess(null))
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    public void remove(String id) { db.collection("listings").document(id).delete(); }
    public void report(String id) { db.collection("listings").document(id).update("reported", true); }
    public void markExpired(String id) { db.collection("listings").document(id).update("status", "expired"); }
}
