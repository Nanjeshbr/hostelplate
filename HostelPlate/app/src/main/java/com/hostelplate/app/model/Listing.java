package com.hostelplate.app.model;

import com.google.firebase.firestore.Exclude;

/** Firestore: listings/{id}. status = available | claimed | completed | expired */
public class Listing implements HasId {
    @Exclude public String id;
    public String messId, messName, hostelName, title, mealType, foodType, imageUrl, pickupNote, status;
    public int plates;
    public long safeUntil, createdAt;
    public double latitude, longitude;
    public boolean reported;
    public Listing() { }

    @Override public void setId(String id) { this.id = id; }
    @Exclude public boolean isExpired() { return System.currentTimeMillis() > safeUntil; }
}
