package com.hostelplate.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.materialswitch.MaterialSwitch;
import com.hostelplate.app.R;
import com.hostelplate.app.model.User;
import com.hostelplate.app.util.Callback;
import com.hostelplate.app.vm.AuthViewModel;
import com.hostelplate.app.vm.PledgeViewModel;

/** Student: Skip-a-Meal pledge so the mess cooks closer to real demand. */
public class PledgeFragment extends Fragment {
    private User me;
    private PledgeViewModel vm;
    private final String[] meals = {"breakfast", "lunch", "dinner"};
    private final int[] switchIds = {R.id.swBreakfast, R.id.swLunch, R.id.swDinner};
    private final int[] countIds = {R.id.cBreakfast, R.id.cLunch, R.id.cDinner};
    private View root;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        return i.inflate(R.layout.fragment_pledge, c, false);
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        root = v;
        vm = new ViewModelProvider(this).get(PledgeViewModel.class);
        new ViewModelProvider(requireActivity()).get(AuthViewModel.class).profile
                .observe(getViewLifecycleOwner(), u -> { if (u != null && me == null) { me = u; setup(); } });
    }

    private void setup() {
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            MaterialSwitch sw = root.findViewById(switchIds[i]);
            vm.repo.isPledged(me, meals[i], new Callback<Boolean>() {
                @Override public void onSuccess(Boolean b) { sw.setChecked(b); }
                @Override public void onError(String m) { }
            });
            sw.setOnClickListener(x -> vm.repo.set(me, meals[idx], sw.isChecked(), new Callback<Void>() {
                @Override public void onSuccess(Void r) { refreshCounts(); }
                @Override public void onError(String m) { Toast.makeText(requireContext(), m, Toast.LENGTH_SHORT).show(); }
            }));
        }
        refreshCounts();
    }

    private void refreshCounts() {
        for (int i = 0; i < 3; i++) {
            final TextView tv = root.findViewById(countIds[i]);
            vm.repo.countToday(me.hostelName, meals[i], new Callback<Long>() {
                @Override public void onSuccess(Long n) { tv.setText(n + " students in " + me.hostelName + " are skipping"); }
                @Override public void onError(String m) { }
            });
        }
        vm.repo.totalFor(me.uid, new Callback<Long>() {
            @Override public void onSuccess(Long n) {
                ((TextView) root.findViewById(R.id.tvTotal)).setText("Meals you have pledged so far: " + n);
            }
            @Override public void onError(String m) { }
        });
    }
}
