package com.example.blogapp;


import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationBarView;

public abstract class BaseActivity extends AppCompatActivity {

    protected BottomNavigationView bottomNavigationView;

    protected void setupBottomNavigation(int selectedItemId) {
        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        bottomNavigationView.setSelectedItemId(selectedItemId);

        bottomNavigationView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull android.view.MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.nav_home && selectedItemId != R.id.nav_home) {
                    startActivity(new Intent(BaseActivity.this, DashboardActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_profile && selectedItemId != R.id.nav_profile) {
                    startActivity(new Intent(BaseActivity.this, ProfileActivity.class));
                    finish();
                    return true;
                } else if (id == R.id.nav_moderate && selectedItemId != R.id.nav_moderate) {
                    startActivity(new Intent(BaseActivity.this, ModerateActivity.class));
                    finish();
                    return true;
                }
                return false;
            }
        });
    }
}
