package com.hostelplate.app.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.hostelplate.app.R;
import com.hostelplate.app.model.Claim;
import com.hostelplate.app.model.User;
import com.hostelplate.app.util.Callback;
import com.hostelplate.app.vm.AuthViewModel;
import com.hostelplate.app.vm.ClaimViewModel;

public class ClaimsFragment extends Fragment implements ClaimAdapter.Listener {
    private User me;
    private ClaimAdapter adapter;
    private ClaimViewModel vm;
    private TextView empty;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        return i.inflate(R.layout.fragment_list, c, false);
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        ((TextView) v.findViewById(R.id.header)).setText("Claims");
        empty = v.findViewById(R.id.empty);
        RecyclerView rv = v.findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        vm = new ViewModelProvider(this).get(ClaimViewModel.class);
        new ViewModelProvider(requireActivity()).get(AuthViewModel.class).profile
                .observe(getViewLifecycleOwner(), u -> {
                    if (u == null || me != null) return;
                    me = u;
                    boolean mess = "mess".equals(u.role);
                    adapter = new ClaimAdapter(mess ? ClaimAdapter.MESS : ClaimAdapter.NGO, this);
                    rv.setAdapter(adapter);
                    (mess ? vm.forMess(u.uid) : vm.forNgo(u.uid)).observe(getViewLifecycleOwner(), list -> {
                        adapter.setItems(list);
                        empty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
                    });
                });
    }

    @Override public void onAccept(Claim c) {
        vm.repo.accept(c, new Callback<Void>() {
            @Override public void onSuccess(Void r) { toast("Accepted. The NGO can now see the Pickup PIN."); }
            @Override public void onError(String m) { toast(m); }
        });
    }

    @Override public void onReject(Claim c) { vm.repo.reject(c); }

    @Override public void onVerify(Claim c) {
        EditText pin = new EditText(requireContext());
        pin.setInputType(InputType.TYPE_CLASS_NUMBER);
        pin.setHint("4-digit PIN shown by the NGO");
        new AlertDialog.Builder(requireContext()).setTitle("Verify Pickup PIN").setView(pin)
                .setPositiveButton("Confirm handover", (d, w) ->
                        vm.repo.complete(c, pin.getText().toString().trim(), new Callback<Void>() {
                            @Override public void onSuccess(Void r) { toast("Donation completed. " + c.plates + " plates rescued!"); }
                            @Override public void onError(String m) { toast(m); }
                        }))
                .setNegativeButton("Cancel", null).show();
    }

    @Override public void onNavigate(Claim c) {
        Intent i = new Intent(requireContext(), MapActivity.class);
        i.putExtra("lat", c.latitude).putExtra("lon", c.longitude).putExtra("title", c.listingTitle + " - " + c.hostelName);
        startActivity(i);
    }

    @Override public void onRate(Claim c) {
        String[] opts = {"1", "2", "3", "4", "5"};
        new AlertDialog.Builder(requireContext()).setTitle("Rate this donation (1-5)")
                .setItems(opts, (d, which) -> vm.repo.rate(c, which + 1)).show();
    }

    private void toast(String m) { Toast.makeText(requireContext(), m, Toast.LENGTH_SHORT).show(); }
}
