package com.hostelplate.app.ui;

import android.location.Location;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.hostelplate.app.R;
import com.hostelplate.app.model.Listing;
import com.hostelplate.app.util.Util;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ListingAdapter extends RecyclerView.Adapter<ListingAdapter.VH> {
    public static final int NEARBY = 0, MINE = 1, ADMIN = 2;

    public interface Listener {
        void onPrimary(Listing l);
        void onSecondary(Listing l);
        void onOpen(Listing l);
    }

    private final int mode;
    private final Listener listener;
    private List<Listing> raw = new ArrayList<>();
    private final List<Listing> shown = new ArrayList<>();
    private Location here;

    public ListingAdapter(int mode, Listener l) { this.mode = mode; this.listener = l; }

    public void setItems(List<Listing> items) { raw = items; refresh(); }
    public void setLocation(Location l) { here = l; refresh(); }

    private void refresh() {
        shown.clear();
        for (Listing l : raw) {
            if (mode == NEARBY && l.isExpired()) continue;
            shown.add(l);
        }
        if (mode == NEARBY && here != null) Collections.sort(shown, (a, b) -> Float.compare(km(a), km(b)));
        else Collections.sort(shown, (a, b) -> Long.compare(a.safeUntil, b.safeUntil));
        notifyDataSetChanged();
    }

    private float km(Listing l) {
        float[] r = new float[1];
        Location.distanceBetween(here.getLatitude(), here.getLongitude(), l.latitude, l.longitude, r);
        return r[0] / 1000f;
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_listing, p, false));
    }

    @Override public void onBindViewHolder(@NonNull VH h, int i) {
        Listing l = shown.get(i);
        h.title.setText(l.title);
        h.sub.setText(l.messName + "  |  " + l.mealType + "  |  " + l.foodType);
        String info = l.plates + " plates  |  " + Util.timeLeft(l.safeUntil);
        if (here != null) info += String.format("  |  %.1f km", km(l));
        h.info.setText(info);
        String status = ("available".equals(l.status) && l.isExpired()) ? "EXPIRED" : l.status.toUpperCase();
        if (l.reported) status += "  (REPORTED)";
        h.status.setText(status);
        if (l.imageUrl != null) Glide.with(h.img).load(l.imageUrl).centerCrop().into(h.img);
        else h.img.setImageResource(R.drawable.ic_launcher);

        h.a.setVisibility(mode == NEARBY ? View.VISIBLE : View.GONE);
        h.a.setText("Claim");
        h.b.setVisibility(View.VISIBLE);
        h.b.setText(mode == NEARBY ? "Report" : "Remove");
        h.a.setOnClickListener(v -> listener.onPrimary(l));
        h.b.setOnClickListener(v -> listener.onSecondary(l));
        h.itemView.setOnClickListener(v -> listener.onOpen(l));
    }

    @Override public int getItemCount() { return shown.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView img; TextView title, sub, info, status; MaterialButton a, b;
        VH(View v) {
            super(v);
            img = v.findViewById(R.id.img); title = v.findViewById(R.id.title); sub = v.findViewById(R.id.sub);
            info = v.findViewById(R.id.info); status = v.findViewById(R.id.status);
            a = v.findViewById(R.id.btnA); b = v.findViewById(R.id.btnB);
        }
    }
}
