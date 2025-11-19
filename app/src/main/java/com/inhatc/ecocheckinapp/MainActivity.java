package com.inhatc.ecocheckinapp;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private final Fragment homeFragment = new HomeFragment();
    private final Fragment feedFragment = new FeedFragment();
    private final Fragment myPageFragment = new MyPageFragment();
    private final Fragment mapFilterFragment = new MapWithFilterFragment(); // ✅ New fragment added
    private Fragment activeFragment = homeFragment;
    private FragmentManager fragmentManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        UploadUtil.init(this);

        fragmentManager = getSupportFragmentManager();

        // ✅ Add all fragments to the main_frame
        fragmentManager.beginTransaction().add(R.id.main_frame, myPageFragment, "3").hide(myPageFragment).commit();
        fragmentManager.beginTransaction().add(R.id.main_frame, feedFragment, "2").hide(feedFragment).commit();
        fragmentManager.beginTransaction().add(R.id.main_frame, mapFilterFragment, "4").hide(mapFilterFragment).commit(); // ✅ Newly added
        fragmentManager.beginTransaction().add(R.id.main_frame, homeFragment, "1").commit();

        BottomNavigationView navView = findViewById(R.id.nav_view);
        navView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.navigation_home) {
                switchFragment(homeFragment);
                return true;
            } else if (id == R.id.navigation_feed) {
                switchFragment(feedFragment);
                return true;
            } else if (id == R.id.navigation_mypage) {
                switchFragment(myPageFragment);
                return true;
            } else if (id == R.id.navigation_map_filter) { // ✅ Map tab handling
                switchFragment(mapFilterFragment);
                return true;
            }
            return false;
        });
    }

    private void switchFragment(Fragment targetFragment) {
        fragmentManager.beginTransaction().hide(activeFragment).show(targetFragment).commit();
        activeFragment = targetFragment;
    }
}

