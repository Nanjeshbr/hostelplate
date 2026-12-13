package com.hostelplate.app.model;

/** Firestore: users/{uid}. role = mess | student | ngo | admin */
public class User {
    public String uid, name, email, phone, role, hostelName, fcmToken;
    public boolean verified;
    public User() { }
}
