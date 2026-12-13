package com.hostelplate.app.repo;

import androidx.lifecycle.LiveData;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.hostelplate.app.model.HasId;

import java.util.ArrayList;
import java.util.List;

/** Lifecycle-aware real-time Firestore query (snapshot listener is attached only while observed). */
public class QueryLiveData<T> extends LiveData<List<T>> {
    private final Query query;
    private final Class<T> type;
    private ListenerRegistration registration;

    public QueryLiveData(Query query, Class<T> type) { this.query = query; this.type = type; }

    @Override protected void onActive() {
        registration = query.addSnapshotListener((snap, e) -> {
            if (snap == null) return;
            List<T> out = new ArrayList<>();
            for (DocumentSnapshot d : snap.getDocuments()) {
                T o = d.toObject(type);
                if (o == null) continue;
                if (o instanceof HasId) ((HasId) o).setId(d.getId());
                out.add(o);
            }
            setValue(out);
        });
    }

    @Override protected void onInactive() {
        if (registration != null) { registration.remove(); registration = null; }
    }
}
