package com.hostelplate.app.repo;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.messaging.FirebaseMessaging;
import com.hostelplate.app.model.User;
import com.hostelplate.app.util.Callback;

public class AuthRepository {
    private final FirebaseAuth auth = FirebaseAuth.getInstance();
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public boolean isLoggedIn() { return auth.getCurrentUser() != null; }
    public String uid() { return auth.getCurrentUser() == null ? null : auth.getCurrentUser().getUid(); }

    public void login(String email, String pass, Callback<Void> cb) {
        auth.signInWithEmailAndPassword(email, pass)
                .addOnSuccessListener(r -> cb.onSuccess(null))
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    /** Students are verified automatically; mess and NGO accounts wait for admin verification. */
    public void register(String name, String email, String pass, String phone, String role,
                         String hostel, Callback<Void> cb) {
        auth.createUserWithEmailAndPassword(email, pass).addOnSuccessListener(r -> {
            User u = new User();
            u.uid = r.getUser().getUid();
            u.name = name; u.email = email; u.phone = phone; u.role = role; u.hostelName = hostel;
            u.verified = role.equals("student");
            db.collection("users").document(u.uid).set(u)
                    .addOnSuccessListener(v -> cb.onSuccess(null))
                    .addOnFailureListener(e -> cb.onError(e.getMessage()));
        }).addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    public void profile(Callback<User> cb) {
        db.collection("users").document(uid()).get().addOnSuccessListener(s -> {
            User u = s.toObject(User.class);
            if (u == null) cb.onError("Profile not found"); else cb.onSuccess(u);
        }).addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    public void saveToken(User u) {
        FirebaseMessaging fm = FirebaseMessaging.getInstance();
        fm.getToken().addOnSuccessListener(t ->
                db.collection("users").document(u.uid).update("fcmToken", t));
        if ("ngo".equals(u.role)) fm.subscribeToTopic("ngos");
    }

    public void logout() {
        FirebaseMessaging.getInstance().unsubscribeFromTopic("ngos");
        auth.signOut();
    }
}
