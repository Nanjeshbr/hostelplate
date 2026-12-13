package com.hostelplate.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.hostelplate.app.R;
import com.hostelplate.app.repo.StatsRepository;
import com.hostelplate.app.util.Callback;

import java.util.List;

public class ImpactFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        return i.inflate(R.layout.fragment_impact, c, false);
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        StatsRepository repo = new StatsRepository();
        TextView plates = v.findViewById(R.id.tvPlates), don = v.findViewById(R.id.tvDonations), board = v.findViewById(R.id.tvBoard);
        repo.global(new Callback<long[]>() {
            @Override public void onSuccess(long[] r) { plates.setText(String.valueOf(r[0])); don.setText(r[1] + " completed donations"); }
            @Override public void onError(String m) { }
        });
        repo.leaderboard(new Callback<List<String>>() {
            @Override public void onSuccess(List<String> lines) {
                board.setText(lines.isEmpty() ? "No donations completed yet" : android.text.TextUtils.join("\n", lines));
            }
            @Override public void onError(String m) { }
        });
    }
}
