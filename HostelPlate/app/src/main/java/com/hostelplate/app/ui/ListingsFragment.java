package com.hostelplate.app.ui;

import android.Manifest;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.hostelplate.app.R;
import com.hostelplate.app.model.Listing;
import com.hostelplate.app.model.User;
import com.hostelplate.app.util.Callback;
import com.hostelplate.app.util.LocationHelper;
import com.hostelplate.app.vm.AuthViewModel;
import com.hostelplate.app.vm.ClaimViewModel;
import com.hostelplate.app.vm.ListingViewModel;
import com.hostelplate.app.vm.PledgeViewModel;

import java.util.List;

/** One fragment, three modes: NEARBY (NGO), MINE (mess manager), ADMIN (moderation). */
public class ListingsFragment extends Fragment implements ListingAdapter.Listener {
    private static final String ARG = "mode";

    public static ListingsFragment newInstance(int mode) {
        ListingsFragment f = new ListingsFragment();
        Bundle b = new Bundle(); b.putInt(ARG, mode); f.setArguments(b);
        return f;
    }

    private int mode;
    private User me;
    private ListingAdapter adapter;
    private TextView header, empty;
    private ListingViewModel vm;
    private final String[] pledgeParts = {"-", "-", "-"};

    private final ActivityResultLauncher<String> perm =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), g -> loadLocation());

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater i, @Nullable ViewGroup c, @Nullable Bundle s) {
        return i.inflate(R.layout.fragment_list, c, false);
    }

    @Override public void onViewCreated(@NonNull View v, @Nullable Bundle s) {
        mode = requireArguments().getInt(ARG);
        header = v.findViewById(R.id.header);
        empty = v.findViewById(R.id.empty);
        RecyclerView rv = v.findViewById(R.id.recycler);
        rv.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new ListingAdapter(mode, this);
        rv.setAdapter(adapter);
        vm = new ViewModelProvider(this).get(ListingViewModel.class);
        new ViewModelProvider(requireActivity()).get(AuthViewModel.class).profile
                .observe(getViewLifecycleOwner(), u -> { if (u != null && me == null) { me = u; start(); } });
    }

    private void start() {
        LiveData<List<Listing>> src;
        if (mode == ListingAdapter.NEARBY) {
            header.setText("Food near you");
            src = vm.available();
            if (LocationHelper.hasPermission(requireContext())) loadLocation();
            else perm.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        } else if (mode == ListingAdapter.MINE) {
            header.setText("My listings");
            src = vm.mine(me.uid);
            loadPledgeSummary();
        } else {
            header.setText("All active listings (moderation)");
            src = vm.forAdmin();
        }
        src.observe(getViewLifecycleOwner(), list -> {
            adapter.setItems(list);
            empty.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
            if (mode == ListingAdapter.MINE) {
                for (Listing l : list) if ("available".equals(l.status) && l.isExpired()) vm.repo.markExpired(l.id);
            }
        });
    }

    private void loadLocation() {
        if (mode == ListingAdapter.NEARBY) LocationHelper.fetch(requireContext(), adapter::setLocation);
    }

    /** Skip-a-Meal pledges for today = how many fewer plates the mess needs to cook. */
    private void loadPledgeSummary() {
        PledgeViewModel pvm = new ViewModelProvider(this).get(PledgeViewModel.class);
        String[] meals = {"breakfast", "lunch", "dinner"};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            pvm.repo.countToday(me.hostelName, meals[i], new Callback<Long>() {
                @Override public void onSuccess(Long n) {
                    pledgeParts[idx] = String.valueOf(n);
                    header.setText("My listings\nStudents skipping today - Breakfast: " + pledgeParts[0]
                            + "  Lunch: " + pledgeParts[1] + "  Dinner: " + pledgeParts[2]);
                }
                @Override public void onError(String m) { }
            });
        }
    }

    @Override public void onPrimary(Listing l) {   // NGO: claim
        if (!me.verified) { toast("Your NGO account is waiting for admin verification"); return; }
        new ViewModelProvider(this).get(ClaimViewModel.class).repo.request(l, me, new Callback<Void>() {
            @Override public void onSuccess(Void r) { toast("Claim sent to " + l.messName); }
            @Override public void onError(String m) { toast(m); }
        });
    }

    @Override public void onSecondary(Listing l) {
        if (mode == ListingAdapter.NEARBY) {
            vm.repo.report(l.id); toast("Listing reported to admin");
        } else {
            new AlertDialog.Builder(requireContext()).setTitle("Remove listing?")
                    .setMessage(l.title)
                    .setPositiveButton("Remove", (d, w) -> vm.repo.remove(l.id))
                    .setNegativeButton("Cancel", null).show();
        }
    }

    @Override public void onOpen(Listing l) {
        Intent i = new Intent(requireContext(), MapActivity.class);
        i.putExtra("lat", l.latitude).putExtra("lon", l.longitude).putExtra("title", l.title + " - " + l.messName);
        startActivity(i);
    }

    private void toast(String m) { Toast.makeText(requireContext(), m, Toast.LENGTH_SHORT).show(); }
}
