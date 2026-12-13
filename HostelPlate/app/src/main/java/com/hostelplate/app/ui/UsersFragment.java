package com.hostelplate.app.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.hostelplate.app.R;
import com.hostelplate.app.repo.AdminRepository;

/** Admin: verify NGO and mess accounts. */
public class UsersFragment extends Fragment {
    private final AdminRepository repo = new AdminRepository();

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        return i.inflate(R.layout.fragment_list, c, false);
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        ((TextView) v.findViewById(R.id.header)).setText("Verify NGO and mess accounts");
        TextView empty = v.findViewById(R.id.empty);
        empty.setText("No accounts waiting for verification");
        RecyclerView rv = v.findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        UserAdapter adapter = new UserAdapter(repo::approve);
        rv.setAdapter(adapter);
        repo.pendingAccounts().observe(getViewLifecycleOwner(), list -> {
            adapter.setItems(list);
            empty.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
        });
    }
}
