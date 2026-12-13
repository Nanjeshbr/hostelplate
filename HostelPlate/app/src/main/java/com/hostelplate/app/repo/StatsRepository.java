package com.hostelplate.app.repo;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.hostelplate.app.util.Callback;

import java.util.ArrayList;
import java.util.List;

public class StatsRepository {
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    /** Returns {platesRescued, donations}. */
    public void global(Callback<long[]> cb) {
        db.collection("stats").document("global").get().addOnSuccessListener(s -> {
            long plates = s.getLong("platesRescued") == null ? 0 : s.getLong("platesRescued");
            long don = s.getLong("donations") == null ? 0 : s.getLong("donations");
            cb.onSuccess(new long[]{plates, don});
        }).addOnFailureListener(e -> cb.onError(e.getMessage()));
    }

    /** Top 5 hostels by plates rescued, as ready-to-show lines. */
    public void leaderboard(Callback<List<String>> cb) {
        db.collection("hostelStats").orderBy("plates", Query.Direction.DESCENDING).limit(5).get()
                .addOnSuccessListener(q -> {
                    List<String> out = new ArrayList<>();
                    int rank = 1;
                    for (DocumentSnapshot d : q.getDocuments()) {
                        Long p = d.getLong("plates");
                        out.add((rank++) + ". " + d.getString("name") + "  -  " + (p == null ? 0 : p) + " plates");
                    }
                    cb.onSuccess(out);
                }).addOnFailureListener(e -> cb.onError(e.getMessage()));
    }
}
