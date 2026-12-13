package com.hostelplate.app.repo;

import com.google.firebase.firestore.AggregateSource;
import com.google.firebase.firestore.FirebaseFirestore;
import com.hostelplate.app.model.Pledge;
import com.hostelplate.app.model.User;
import com.hostelplate.app.util.Callback;
import com.hostelplate.app.util.Util;

public class PledgeRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    private String id(String uid, String meal) { return uid + "_" + Util.today() + "_" + meal; }

    public void set(User u, String meal, boolean pledged, Callback<Void> cb) {
        if (pledged) {
            Pledge p = new Pledge();
            p.studentId = u.uid; p.hostelName = u.hostelName; p.date = Util.today(); p.meal = meal;
            db.collection("pledges").document(id(u.uid, meal)).set(p)
                    .addOnSuccessListener(v -> cb.onSuccess(null)).addOnFailureListener(e -> cb.onError(e.getMessage()));
        } else {
            db.collection("pledges").document(id(u.uid, meal)).delete()
                    .addOnSuccessListener(v -> cb.onSuccess(null)).addOnFailureListener(e -> cb.onError(e.getMessage()));
        }
    }

    public void isPledged(User u, String meal, Callback<Boolean> cb) {
        db.collection("pledges").document(id(u.uid, meal)).get()
                .addOnSuccessListener(s -> cb.onSuccess(s.exists()))
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    /** How many students of a hostel pledged to skip a meal today (used as the predicted plate reduction). */
    public void countToday(String hostel, String meal, Callback<Long> cb) {
        db.collection("pledges").whereEqualTo("hostelName", hostel)
                .whereEqualTo("date", Util.today()).whereEqualTo("meal", meal)
                .count().get(AggregateSource.SERVER)
                .addOnSuccessListener(s -> cb.onSuccess(s.getCount()))
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    public void totalFor(String studentId, Callback<Long> cb) {
        db.collection("pledges").whereEqualTo("studentId", studentId)
                .count().get(AggregateSource.SERVER)
                .addOnSuccessListener(s -> cb.onSuccess(s.getCount()))
                .addOnFailureListener(e -> cb.onError(e.getMessage()));
    }
}
