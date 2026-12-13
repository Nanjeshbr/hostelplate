package com.hostelplate.app.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.hostelplate.app.R;
import com.hostelplate.app.model.User;

import java.util.ArrayList;
import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.VH> {
    public interface Listener { void onApprove(User u); }

    private final Listener listener;
    private final List<User> items = new ArrayList<>();

    public UserAdapter(Listener l) { listener = l; }

    public void setItems(List<User> list) {
        items.clear();
        for (User u : list) if (!"student".equals(u.role) && !"admin".equals(u.role)) items.add(u);
        notifyDataSetChanged();
    }

    @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
        return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_user, p, false));
    }

    @Override public void onBindViewHolder(@NonNull VH h, int i) {
        User u = items.get(i);
        h.name.setText(u.name + "  (" + u.role.toUpperCase() + ")");
        h.details.setText(u.hostelName + "  |  " + u.email + "  |  " + u.phone);
        h.approve.setOnClickListener(v -> listener.onApprove(u));
    }

    @Override public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        TextView name, details; MaterialButton approve;
        VH(View v) {
            super(v);
            name = v.findViewById(R.id.name); details = v.findViewById(R.id.details); approve = v.findViewById(R.id.btnApprove);
        }
    }
}
