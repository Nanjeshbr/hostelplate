package com.hostelplate.app.model;

import com.google.firebase.firestore.Exclude;

/** Firestore: claims/{id}. status = pending | accepted | rejected | completed */
public class Claim implements HasId {
    @Exclude public String id;
    public String listingId, listingTitle, ngoId, ngoName, messId, hostelName, status, pickupPin;
    public int plates, rating;
    public double latitude, longitude;
    public long requestedAt;
    public Claim() { }

    @Override public void setId(String id) { this.id = id; }
}
