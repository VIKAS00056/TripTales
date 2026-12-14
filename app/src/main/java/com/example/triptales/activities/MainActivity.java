package com.example.triptales.activities;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.example.triptales.R;
import com.example.triptales.databinding.ActivityMainBinding;
import com.example.triptales.fragments.AddTripFragment;
import com.example.triptales.fragments.ExploreFragment;
import com.example.triptales.fragments.HomeFragment;
import com.example.triptales.fragments.ProfileFragment;
import com.example.triptales.fragments.SavedFragment;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private Fragment activeFragment;

    private final Fragment homeFragment = HomeFragment.newInstance();
    private final Fragment exploreFragment = ExploreFragment.newInstance();
    private final Fragment addTripFragment = AddTripFragment.newInstance();
    private final Fragment savedFragment = SavedFragment.newInstance();
    private final Fragment profileFragment = ProfileFragment.newInstance();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.mainRoot, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

        setupNavigation(savedInstanceState);
    }

    private void setupNavigation(Bundle savedInstanceState) {
        FragmentManager fragmentManager = getSupportFragmentManager();

        if (savedInstanceState == null) {
            fragmentManager.beginTransaction()
                    .add(R.id.fragment_container, profileFragment, "5").hide(profileFragment)
                    .add(R.id.fragment_container, savedFragment, "4").hide(savedFragment)
                    .add(R.id.fragment_container, addTripFragment, "3").hide(addTripFragment)
                    .add(R.id.fragment_container, exploreFragment, "2").hide(exploreFragment)
                    .add(R.id.fragment_container, homeFragment, "1")
                    .commit();
            activeFragment = homeFragment;
        }

        binding.bottomNavigation.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();
            Fragment targetFragment = null;

            if (itemId == R.id.nav_home) {
                targetFragment = homeFragment;
            } else if (itemId == R.id.nav_explore) {
                targetFragment = exploreFragment;
            } else if (itemId == R.id.nav_add_trip) {
                targetFragment = addTripFragment;
            } else if (itemId == R.id.nav_saved) {
                targetFragment = savedFragment;
            } else if (itemId == R.id.nav_profile) {
                targetFragment = profileFragment;
            }

            if (targetFragment != null && targetFragment != activeFragment) {
                fragmentManager.beginTransaction()
                        .hide(activeFragment)
                        .show(targetFragment)
                        .commit();
                activeFragment = targetFragment;

                if (targetFragment instanceof SavedFragment) {
                    ((SavedFragment) targetFragment).loadSavedTrips();
                }

                return true;
            }
            return false;
        });
    }
}
