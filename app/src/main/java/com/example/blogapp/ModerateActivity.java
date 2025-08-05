package com.example.blogapp;



import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class ModerateActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private BlogAdapter blogAdapter;
    private List<Blog> blogList = new ArrayList<>();
    private SearchView searchView;
    private TextView blogCountText, accessDeniedText;

    private FirebaseAuth mAuth;
    private DatabaseReference databaseRef;
    private String currentUserId;

    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_moderate);

        recyclerView = findViewById(R.id.recyclerViewModerate);
        searchView = findViewById(R.id.searchViewModerate);
        blogCountText = findViewById(R.id.blogCountModerate);
        accessDeniedText = findViewById(R.id.accessDeniedText);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        mAuth = FirebaseAuth.getInstance();
        databaseRef = FirebaseDatabase.getInstance().getReference();

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        blogAdapter = new BlogAdapter(blogList, this, new BlogAdapter.OnBlogActionListener() {
            @Override
            public void onItemClick(Blog blog) {
                Toast.makeText(ModerateActivity.this, "Tap to view full blog", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onEditClick(Blog blog) {
                // No edit here
            }

            @Override
            public void onDeleteClick(Blog blog) {
                // No delete here
            }
        });

        recyclerView.setAdapter(blogAdapter);

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            currentUserId = currentUser.getUid();
            checkUserRoleAndLoadData(currentUserId);
        } else {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
        }

        setupBottomNavigation();
    }

    private void checkUserRoleAndLoadData(String uid) {
        databaseRef.child("Users").child(uid).child("userType")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            String role = snapshot.getValue(String.class);
                            if ("Admin".equalsIgnoreCase(role) || "Captain".equalsIgnoreCase(role)) {
                                loadBlogs();
                                enableUI(true);
                            } else {
                                enableUI(false);
                                accessDeniedText.setVisibility(View.VISIBLE);
                                accessDeniedText.setText("❌ Access Denied: This section is only for Admins and Captains.");
                                Toast.makeText(ModerateActivity.this, "Access denied for users", Toast.LENGTH_SHORT).show();
                            }
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        Toast.makeText(ModerateActivity.this, "Failed to verify user role", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void enableUI(boolean allowed) {
        recyclerView.setVisibility(allowed ? View.VISIBLE : View.GONE);
        searchView.setVisibility(allowed ? View.VISIBLE : View.GONE);
        blogCountText.setVisibility(allowed ? View.VISIBLE : View.GONE);
    }

    private void loadBlogs() {
        databaseRef.child("blogs").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                blogList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Blog blog = child.getValue(Blog.class);
                    if (blog != null) {
                        blogList.add(blog);
                    }
                }
                blogAdapter.updateOriginalList(blogList);
                blogAdapter.notifyDataSetChanged();
                blogCountText.setText("Moderate Blogs: " + blogList.size());
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(ModerateActivity.this, "Failed to load blogs", Toast.LENGTH_SHORT).show();
            }
        });

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                blogAdapter.getFilter().filter(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                blogAdapter.getFilter().filter(newText);
                return false;
            }
        });
    }

    private void setupBottomNavigation() {
        bottomNavigationView.setSelectedItemId(R.id.nav_moderate);

        bottomNavigationView.setOnItemSelectedListener(new BottomNavigationView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();
                if (itemId == R.id.nav_home) {
                    startActivity(new Intent(ModerateActivity.this, DashboardActivity.class));
                    return true;
                } else if (itemId == R.id.nav_profile) {
                    startActivity(new Intent(ModerateActivity.this, ProfileActivity.class));
                    return true;
                } else if (itemId == R.id.nav_moderate) {
                    // Already here
                    return true;
                }
                return false;
            }
        });
    }
}
