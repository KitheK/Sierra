package com.example.sierra;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.sierra.ui.community.CommunityFragment;
import com.example.sierra.ui.create.CreateRouteFragment;
import com.example.sierra.ui.home.HomeFragment;
import com.example.sierra.ui.profile.ProfileFragment;
import com.example.sierra.ui.record.RecordActivityFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import android.view.MenuItem;

public class MainActivity extends AppCompatActivity {

    private Fragment homeFragment;
    private Fragment routesFragment;
    private Fragment recordFragment;
    private Fragment communityFragment;
    private Fragment profileFragment;
    private final FragmentManager fm = getSupportFragmentManager();
    private Fragment active;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView navView = findViewById(R.id.bottom_navigation);
        navView.setOnItemSelectedListener(this::onNavigationItemSelected);

        if (savedInstanceState == null) {
            homeFragment = new HomeFragment();
            routesFragment = new CreateRouteFragment();
            recordFragment = new RecordActivityFragment();
            communityFragment = new CommunityFragment();
            profileFragment = new ProfileFragment();

            active = homeFragment;

            fm.beginTransaction().add(R.id.nav_host_fragment, profileFragment, "profile").hide(profileFragment).commit();
            fm.beginTransaction().add(R.id.nav_host_fragment, communityFragment, "community").hide(communityFragment).commit();
            fm.beginTransaction().add(R.id.nav_host_fragment, recordFragment, "record").hide(recordFragment).commit();
            fm.beginTransaction().add(R.id.nav_host_fragment, routesFragment, "routes").hide(routesFragment).commit();
            fm.beginTransaction().add(R.id.nav_host_fragment, homeFragment, "home").commit();
        } else {
            homeFragment = fm.findFragmentByTag("home");
            routesFragment = fm.findFragmentByTag("routes");
            recordFragment = fm.findFragmentByTag("record");
            communityFragment = fm.findFragmentByTag("community");
            profileFragment = fm.findFragmentByTag("profile");

            // Determine active fragment after restoration
            active = homeFragment; // Default
            if (routesFragment != null && !routesFragment.isHidden()) active = routesFragment;
            if (recordFragment != null && !recordFragment.isHidden()) active = recordFragment;
            if (communityFragment != null && !communityFragment.isHidden()) active = communityFragment;
            if (profileFragment != null && !profileFragment.isHidden()) active = profileFragment;
        }
    }

    private boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        Fragment target = null;

        if (id == R.id.navigation_home) target = homeFragment;
        else if (id == R.id.navigation_routes) target = routesFragment;
        else if (id == R.id.navigation_record) target = recordFragment;
        else if (id == R.id.navigation_community) target = communityFragment;
        else if (id == R.id.navigation_profile) target = profileFragment;

        if (target != null && target != active) {
            fm.beginTransaction().hide(active).show(target).commit();
            active = target;
            return true;
        }
        return id == R.id.navigation_home || id == R.id.navigation_routes ||
               id == R.id.navigation_record || id == R.id.navigation_community ||
               id == R.id.navigation_profile;
    }
}
