package com.example.blogapp;




import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;

public class AdminActivity extends AppCompatActivity {

    private Button btnAddBlog, btnViewBlogs, btnLogout;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        setTitle("Admin Dashboard");

        btnAddBlog = findViewById(R.id.btnAddBlog);
        btnViewBlogs = findViewById(R.id.btnViewBlogs);
        btnLogout = findViewById(R.id.btnLogout);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        btnAddBlog.setOnClickListener(view ->
                startActivity(new Intent(AdminActivity.this, AddBlogActivity.class))
        );

        btnViewBlogs.setOnClickListener(view ->
                startActivity(new Intent(AdminActivity.this, BlogListActivity.class))
        );

        btnLogout.setOnClickListener(view -> {
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(AdminActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });



        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(AdminActivity.this, DashboardActivity.class));
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(AdminActivity.this, ProfileActivity.class));
                return true;
            } else if (id == R.id.nav_moderate) {
                startActivity(new Intent(AdminActivity.this, ModerateActivity.class));
                return true;
            }
            return false;
        });
    }
}
