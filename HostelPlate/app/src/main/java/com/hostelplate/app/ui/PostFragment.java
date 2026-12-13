package com.hostelplate.app.ui;

import android.Manifest;
import android.app.TimePickerDialog;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.hostelplate.app.R;
import com.hostelplate.app.model.Listing;
import com.hostelplate.app.model.User;
import com.hostelplate.app.util.Callback;
import com.hostelplate.app.util.LocationHelper;
import com.hostelplate.app.vm.AuthViewModel;
import com.hostelplate.app.vm.ListingViewModel;

import java.text.DateFormat;
import java.util.Calendar;
import java.util.Date;

/** Mess manager: post surplus food (photo, plates, meal, veg/non-veg, safe-until time, GPS pickup point). */
public class PostFragment extends Fragment {
    private User me;
    private Uri imageUri;
    private long safeUntil;
    private double lat, lon;
    private boolean hasLocation;
    private Spinner spMeal;
    private RadioGroup rgFood;
    private EditText etTitle, etPlates, etNote;
    private ImageView preview;
    private TextView tvTime, tvLoc;

    private final ActivityResultLauncher<String> pickImage =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) { imageUri = uri; preview.setImageURI(uri); }
            });
    private final ActivityResultLauncher<String> perm =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), g -> locate());

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        return i.inflate(R.layout.fragment_post, c, false);
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        spMeal = v.findViewById(R.id.spMeal);
        rgFood = v.findViewById(R.id.rgFood);
        etTitle = v.findViewById(R.id.etTitle);
        etPlates = v.findViewById(R.id.etPlates);
        etNote = v.findViewById(R.id.etNote);
        preview = v.findViewById(R.id.preview);
        tvTime = v.findViewById(R.id.tvTime);
        tvLoc = v.findViewById(R.id.tvLoc);
        spMeal.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Breakfast", "Lunch", "Dinner"}));

        v.findViewById(R.id.btnPhoto).setOnClickListener(x -> pickImage.launch("image/*"));
        v.findViewById(R.id.btnTime).setOnClickListener(x -> pickTime());
        v.findViewById(R.id.btnPublish).setOnClickListener(x -> publish());

        new ViewModelProvider(requireActivity()).get(AuthViewModel.class).profile
                .observe(getViewLifecycleOwner(), u -> { if (u != null) me = u; });

        if (LocationHelper.hasPermission(requireContext())) locate();
        else perm.launch(Manifest.permission.ACCESS_FINE_LOCATION);
    }

    private void locate() {
        LocationHelper.fetch(requireContext(), loc -> {
            lat = loc.getLatitude(); lon = loc.getLongitude(); hasLocation = true;
            tvLoc.setText(String.format("Pickup location set (%.4f, %.4f)", lat, lon));
        });
    }

    private void pickTime() {
        Calendar now = Calendar.getInstance();
        new TimePickerDialog(requireContext(), (view, h, m) -> {
            Calendar c = Calendar.getInstance();
            c.set(Calendar.HOUR_OF_DAY, h); c.set(Calendar.MINUTE, m); c.set(Calendar.SECOND, 0);
            if (c.before(now)) c.add(Calendar.DAY_OF_MONTH, 1);
            safeUntil = c.getTimeInMillis();
            tvTime.setText("Safe until: " + DateFormat.getTimeInstance(DateFormat.SHORT).format(new Date(safeUntil)));
        }, now.get(Calendar.HOUR_OF_DAY) + 2, now.get(Calendar.MINUTE), false).show();
    }

    private void publish() {
        if (me == null || !"mess".equals(me.role)) return;
        if (!me.verified) { toast("Your mess account is waiting for admin verification"); return; }
        String title = etTitle.getText().toString().trim();
        int plates;
        try { plates = Integer.parseInt(etPlates.getText().toString().trim()); } catch (Exception e) { plates = 0; }
        if (title.isEmpty() || plates <= 0) { toast("Enter food name and number of plates"); return; }
        if (safeUntil <= System.currentTimeMillis()) { toast("Choose a safe-until time in the future"); return; }
        if (!hasLocation) { toast("Waiting for GPS location..."); return; }

        Listing l = new Listing();
        l.messId = me.uid; l.messName = me.name; l.hostelName = me.hostelName;
        l.title = title; l.plates = plates; l.mealType = spMeal.getSelectedItem().toString();
        l.foodType = rgFood.getCheckedRadioButtonId() == R.id.rbNonVeg ? "Non-veg" : "Veg";
        l.safeUntil = safeUntil; l.latitude = lat; l.longitude = lon;
        l.pickupNote = etNote.getText().toString().trim();

        new ViewModelProvider(this).get(ListingViewModel.class).repo.post(l, imageUri, new Callback<Void>() {
            @Override public void onSuccess(Void r) {
                toast("Published. Nearby NGOs are being notified.");
                etTitle.setText(""); etPlates.setText(""); etNote.setText("");
                imageUri = null; preview.setImageDrawable(null); safeUntil = 0; tvTime.setText("Safe until: not set");
            }
            @Override public void onError(String m) { toast(m); }
        });
    }

    private void toast(String m) { Toast.makeText(requireContext(), m, Toast.LENGTH_SHORT).show(); }
}
