package com.hostelplate.app.ui;

import android.Manifest;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.hostelplate.app.R;
import com.hostelplate.app.model.User;
import com.hostelplate.app.vm.AuthViewModel;

/** Hosts the role-based bottom navigation: mess, student, ngo or admin. */
public class MainActivity extends AppCompatActivity {
    private BottomNavigationView nav;
    private boolean ready;

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);
        nav = findViewById(R.id.nav);
        if (Build.VERSION.SDK_INT >= 33) {
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), g -> { })
                    .launch(Manifest.permission.POST_NOTIFICATIONS);
        }
        AuthViewModel avm = new ViewModelProvider(this).get(AuthViewModel.class);
        avm.profile.observe(this, u -> { if (u != null && !ready) { ready = true; setupFor(u); } });
        avm.error.observe(this, m -> Toast.makeText(this, m, Toast.LENGTH_LONG).show());
        avm.load();
    }

    private void setupFor(User u) {
        int menu, first;
        switch (u.role) {
            case "mess":    menu = R.menu.menu_mess;    first = R.id.nav_mine;    break;
            case "ngo":     menu = R.menu.menu_ngo;     first = R.id.nav_nearby;  break;
            case "admin":   menu = R.menu.menu_admin;   first = R.id.nav_users;   break;
            default:        menu = R.menu.menu_student; first = R.id.nav_pledge;  break;
        }
        nav.inflateMenu(menu);
        nav.setOnItemSelectedListener(item -> { show(item.getItemId()); return true; });
        nav.setSelectedItemId(first);
    }

    private void show(int id) {
        Fragment f;
        if (id == R.id.nav_nearby) f = ListingsFragment.newInstance(ListingAdapter.NEARBY);
        else if (id == R.id.nav_mine) f = ListingsFragment.newInstance(ListingAdapter.MINE);
        else if (id == R.id.nav_admin_listings) f = ListingsFragment.newInstance(ListingAdapter.ADMIN);
        else if (id == R.id.nav_post) f = new PostFragment();
        else if (id == R.id.nav_claims) f = new ClaimsFragment();
        else if (id == R.id.nav_pledge) f = new PledgeFragment();
        else if (id == R.id.nav_impact) f = new ImpactFragment();
        else if (id == R.id.nav_users) f = new UsersFragment();
        else f = new ProfileFragment();
        getSupportFragmentManager().beginTransaction().replace(R.id.container, f).commit();
    }
}
