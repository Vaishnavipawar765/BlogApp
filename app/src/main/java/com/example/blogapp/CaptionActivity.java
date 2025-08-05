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
import com.google.firebase.database.*;

import java.util.ArrayList;
import java.util.List;

public class CaptionActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private BlogAdapter blogAdapter;
    private List<Blog> captionBlogs = new ArrayList<>();
    private DatabaseReference blogRef;
    private String currentUserId;
    private TextView blogCountText, addBlogBtn;
    private SearchView searchView;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_caption);

        recyclerView = findViewById(R.id.recyclerViewCaption);
        blogCountText = findViewById(R.id.blogCountText);
        addBlogBtn = findViewById(R.id.btnAddBlog);
        searchView = findViewById(R.id.searchViewCaption);
        bottomNavigationView = findViewById(R.id.bottomNavigationView);

        // Set selected item
        bottomNavigationView.setSelectedItemId(R.id.nav_moderate);

        // Handle nav item clicks
        bottomNavigationView.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == R.id.nav_home) {
                startActivity(new Intent(CaptionActivity.this, DashboardActivity.class));
                finish();
                return true;

            } else if (itemId == R.id.nav_profile) {
                startActivity(new Intent(CaptionActivity.this, ProfileActivity.class));
                finish();
                return true;

            } else if (itemId == R.id.nav_moderate) {
                // Already in CaptionActivity
                return true;
            }

            return false;
        });


        currentUserId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        blogRef = FirebaseDatabase.getInstance().getReference("blogs");

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        blogAdapter = new BlogAdapter(captionBlogs, this, new BlogAdapter.OnBlogActionListener() {

            public void onEdit(Blog blog) {
                Intent intent = new Intent(CaptionActivity.this, EditBlogActivity.class);
                intent.putExtra("blog", blog);
                startActivity(intent);
            }


            public void onDelete(Blog blog) {
                blogRef.child(blog.getId()).removeValue().addOnSuccessListener(unused -> {
                    Toast.makeText(CaptionActivity.this, "Blog deleted", Toast.LENGTH_SHORT).show();
                    loadCaptionBlogs();
                });
            }

            @Override
            public void onItemClick(Blog blog) {
                Intent intent = new Intent(CaptionActivity.this, BlogListActivity.class);
                intent.putExtra("selectedBlog", blog);
                startActivity(intent);
            }
        });
        recyclerView.setAdapter(blogAdapter);

        addBlogBtn.setOnClickListener(v -> startActivity(new Intent(CaptionActivity.this, AddBlogActivity.class)));

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override public boolean onQueryTextSubmit(String query) {
                blogAdapter.getFilter().filter(query);
                return true;
            }

            @Override public boolean onQueryTextChange(String newText) {
                blogAdapter.getFilter().filter(newText);
                return true;
            }
        });

        loadCaptionBlogs();
    }

    private void loadCaptionBlogs() {
        blogRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                captionBlogs.clear();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Blog blog = child.getValue(Blog.class);
                    if (blog != null && currentUserId.equals(blog.getUserId())) {
                        blog.setId(child.getKey());
                        captionBlogs.add(blog);
                    }
                }
                blogAdapter.updateOriginalList(captionBlogs);
                blogAdapter.notifyDataSetChanged();
                blogCountText.setText("You have posted " + captionBlogs.size() + " blogs");
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(CaptionActivity.this, "Failed to load blogs", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
