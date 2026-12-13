package com.hostelplate.app.util;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;

import androidx.core.content.ContextCompat;

import com.google.android.gms.location.LocationServices;

public class LocationHelper {
    public interface Listener { void onLocation(Location location); }

    public static boolean hasPermission(Context c) {
        return ContextCompat.checkSelfPermission(c, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED;
    }

    @SuppressWarnings("MissingPermission")
    public static void fetch(Context c, Listener l) {
        if (!hasPermission(c)) return;
        LocationServices.getFusedLocationProviderClient(c).getLastLocation()
                .addOnSuccessListener(loc -> { if (loc != null) l.onLocation(loc); });
    }
}
