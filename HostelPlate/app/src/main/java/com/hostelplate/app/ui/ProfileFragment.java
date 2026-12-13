package com.hostelplate.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.hostelplate.app.R;
import com.hostelplate.app.vm.AuthViewModel;

public class ProfileFragment extends Fragment {
    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        return i.inflate(R.layout.fragment_profile, c, false);
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        AuthViewModel avm = new ViewModelProvider(requireActivity()).get(AuthViewModel.class);
        TextView info = v.findViewById(R.id.tvInfo);
        avm.profile.observe(getViewLifecycleOwner(), u -> {
            if (u == null) return;
            info.setText(u.name + "\n" + u.email + "\nRole: " + u.role + "\n" + u.hostelName + "\nAccount: "
                    + (u.verified ? "verified" : "waiting for admin verification"));
        });
        v.findViewById(R.id.btnLogout).setOnClickListener(x -> {
            avm.repo.logout();
            avm.profile.setValue(null);
            Intent i = new Intent(requireContext(), LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }
}
