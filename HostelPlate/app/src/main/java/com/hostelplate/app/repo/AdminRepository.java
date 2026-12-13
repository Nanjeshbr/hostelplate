package com.hostelplate.app.repo;

import androidx.lifecycle.LiveData;

import com.google.firebase.firestore.FirebaseFirestore;
import com.hostelplate.app.model.User;

import java.util.List;

public class AdminRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public LiveData<List<User>> pendingAccounts() {
        return new QueryLiveData<>(db.collection("users").whereEqualTo("verified", false), User.class);
    }

    public void approve(User u) { db.collection("users").document(u.uid).update("verified", true); }
}
