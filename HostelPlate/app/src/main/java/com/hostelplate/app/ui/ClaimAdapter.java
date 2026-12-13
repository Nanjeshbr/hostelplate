package com.hostelplate.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.hostelplate.app.R;
import com.hostelplate.app.model.Claim;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ClaimAdapter extends RecyclerView.Adapter<ClaimAdapter.VH> {
    public static final int MESS = 0, NGO = 1;

    public interface Listener {
        void onAccept(Claim c);
        void onReject(Claim c);
        void onVerify(Claim c);
        void onNavigate(Claim c);
        void onRate(Claim c);
    }

    private final int mode;
    private final Listener listener;
    private final List<Claim> items = new ArrayList<>();

    public ClaimAdapter(int mode, Listener l) { this.mode = mode; this.listener = l; }

    public void setItems(List<Claim> list) {
        items.clear(); items.addAll(list);
        Collections.sort(items, (a, b) -> Long.compare(b.requestedAt, a.requestedAt));
        notifyDataSetChanged();
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_claim, p, false));
    }

    @Override public void onBindViewHolder(@NonNull VH h, int i) {
        Claim c = items.get(i);
        h.title.setText(c.listingTitle + "  (" + c.plates + " plates)");
        h.sub.setText(mode == MESS ? "Requested by " + c.ngoName : "From " + c.hostelName);
        h.status.setText("Status: " + c.status.toUpperCase());
        h.a.setVisibility(View.GONE); h.b.setVisibility(View.GONE); h.pin.setVisibility(View.GONE);

        if (mode == MESS) {
            if ("pending".equals(c.status)) {
                show(h.a, "Accept", v -> listener.onAccept(c));
                show(h.b, "Reject", v -> listener.onReject(c));
            } else if ("accepted".equals(c.status)) {
                show(h.a, "Verify Pickup PIN", v -> listener.onVerify(c));
            }
        } else {
            if ("accepted".equals(c.status)) {
                h.pin.setVisibility(View.VISIBLE);
                h.pin.setText("Pickup PIN:  " + c.pickupPin);
                show(h.a, "Navigate", v -> listener.onNavigate(c));
            } else if ("completed".equals(c.status) && c.rating == 0) {
                show(h.a, "Rate donation", v -> listener.onRate(c));
            } else if ("completed".equals(c.status)) {
                h.pin.setVisibility(View.VISIBLE);
                h.pin.setText("Rated " + c.rating + " / 5");
            }
        }
    }

    private void show(MaterialButton b, String text, View.OnClickListener l) {
        b.setVisibility(View.VISIBLE); b.setText(text); b.setOnClickListener(l);
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView title, sub, status, pin; MaterialButton a, b;
        VH(View v) {
            super(v);
            title = v.findViewById(R.id.title); sub = v.findViewById(R.id.sub); status = v.findViewById(R.id.status);
            pin = v.findViewById(R.id.pin); a = v.findViewById(R.id.btnA); b = v.findViewById(R.id.btnB);
        }
    }
}
