package com.hostelplate.app.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;
import com.hostelplate.app.R;

/** Shows the pickup point on Google Maps and hands over to turn-by-turn navigation. */
public class MapActivity extends AppCompatActivity implements OnMapReadyCallback {
    private LatLng target;
    private String title;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_map);
        target = new LatLng(getIntent().getDoubleExtra("lat", 0), getIntent().getDoubleExtra("lon", 0));
        title = getIntent().getStringExtra("title");
        ((SupportMapFragment) getSupportFragmentManager().findFragmentById(R.id.map)).getMapAsync(this);
        findViewById(R.id.btnNavigate).setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_VIEW, Uri.parse("google.navigation:q=" + target.latitude + "," + target.longitude));
            i.setPackage("com.google.android.apps.maps");
            if (i.resolveActivity(getPackageManager()) != null) startActivity(i);
            else startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.google.com/maps/dir/?api=1&destination=" + target.latitude + "," + target.longitude)));
        });
    }

    @Override public void onMapReady(@NonNull GoogleMap map) {
        map.addMarker(new MarkerOptions().position(target).title(title));
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(target, 16f));
    }
}
