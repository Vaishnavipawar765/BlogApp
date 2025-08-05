package com.example.blogapp;






import android.content.Intent;
import android.os.Bundle;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private BlogAdapter blogAdapter;
    private List<Blog> blogList = new ArrayList<>();
    private SearchView searchView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private TextView blogCountText;

    private DatabaseReference blogRef;
    private String userRole = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        recyclerView = findViewById(R.id.recyclerViewBlogs);
        searchView = findViewById(R.id.searchView);
        swipeRefreshLayout = findViewById(R.id.swipeRefreshLayout);
        blogCountText = findViewById(R.id.blogCountText);
        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigationView);

        // ✅ Use UserSession instead of Intent extras
        userRole = UserSession.getUserType();

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        blogAdapter = new BlogAdapter(blogList, this, new BlogAdapter.OnBlogActionListener() {
            @Override
            public void onItemClick(Blog blog) {
                Intent intent = new Intent(DashboardActivity.this, BlogListActivity.class);
                intent.putExtra("selectedBlog", blog);
                intent.putExtra("userRole", userRole);  // optional
                startActivity(intent);
            }

            @Override
            public void onEditClick(Blog blog) {
                if ("Admin".equalsIgnoreCase(userRole)) {
                    // Open edit activity or show dialog (you can implement this)
                }
            }

            @Override
            public void onDeleteClick(Blog blog) {
                if ("Admin".equalsIgnoreCase(userRole)) {
                    if (blog.getId() != null) {
                        blogRef.child(blog.getId()).removeValue();
                    } else {
                        Toast.makeText(DashboardActivity.this, "Blog ID is null", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        recyclerView.setAdapter(blogAdapter);

        blogRef = FirebaseDatabase.getInstance().getReference("blogs");

        loadBlogs();

        swipeRefreshLayout.setOnRefreshListener(this::loadBlogs);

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

        bottomNav.setSelectedItemId(R.id.nav_home);  // Highlight home icon
        bottomNav.setOnItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                return true;  // Already here

            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(DashboardActivity.this, ProfileActivity.class));
                return true;

            } else if (itemId == R.id.nav_moderate) {
                if ("Admin".equalsIgnoreCase(userRole) || "Captain".equalsIgnoreCase(userRole)) {
                    startActivity(new Intent(DashboardActivity.this, ModerateActivity.class));
                } else {
                    Toast.makeText(DashboardActivity.this, "Access Denied", Toast.LENGTH_SHORT).show();
                }
                return true;
            }

            return false;
        });
    }

    private void loadBlogs() {
        swipeRefreshLayout.setRefreshing(true);
        blogRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                swipeRefreshLayout.setRefreshing(false);
                blogList.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Blog blog = child.getValue(Blog.class);
                    if (blog != null) {
                        blog.setId(child.getKey());  // ✅ This is VERY IMPORTANT
                        blogList.add(blog);
                    }
                }
                blogAdapter.updateOriginalList(blogList);
                blogAdapter.notifyDataSetChanged();
                blogCountText.setText("Total Blogs: " + blogList.size());
            }

            @Override
            public void onCancelled(DatabaseError error) {
                swipeRefreshLayout.setRefreshing(false);
                Toast.makeText(DashboardActivity.this, "Failed to load blogs", Toast.LENGTH_SHORT).show();
            }
        });
    }

}
