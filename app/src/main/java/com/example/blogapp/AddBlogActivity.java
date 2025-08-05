package com.example.blogapp;


// AddBlogActivity.java (Updated)



import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;

public class AddBlogActivity extends AppCompatActivity {

    TextInputEditText etTitle, etContent, etImageUrl;
    MaterialButton btnPost;
    ImageView imagePreview;
    ProgressBar progressBar;

    FirebaseAuth auth;
    DatabaseReference blogRef, usersRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_blog);

        etTitle = findViewById(R.id.etTitle);
        etContent = findViewById(R.id.etContent);
        etImageUrl = findViewById(R.id.etImageUrl);
        btnPost = findViewById(R.id.btnPost);
        imagePreview = findViewById(R.id.imagePreview);
        progressBar = findViewById(R.id.progressBar);

        auth = FirebaseAuth.getInstance();
        blogRef = FirebaseDatabase.getInstance().getReference("blogs");
        usersRef = FirebaseDatabase.getInstance().getReference("Users");

        // Preview image
        etImageUrl.setOnFocusChangeListener((v, hasFocus) -> {
            if (!hasFocus) {
                String url = etImageUrl.getText().toString().trim();
                if (!url.isEmpty()) {
                    Glide.with(this)
                            .load(url)
                            .placeholder(R.drawable.placeholder)
                            .error(R.drawable.placeholder)
                            .into(imagePreview);
                }
            }
        });

        btnPost.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim();
            String content = etContent.getText().toString().trim();
            String imageUrl = etImageUrl.getText().toString().trim();

            if (title.isEmpty() || content.isEmpty() || imageUrl.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!Patterns.WEB_URL.matcher(imageUrl).matches()) {
                Toast.makeText(this, "Invalid image URL", Toast.LENGTH_SHORT).show();
                return;
            }

            fetchRoleAndUpload(title, content, imageUrl);
        });
    }

    private void fetchRoleAndUpload(String title, String content, String imageUrl) {
        String uid = auth.getUid();
        if (uid == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);

        usersRef.child(uid).child("userType").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String role = snapshot.getValue(String.class);
                if (role == null) role = "User"; // fallback
                uploadBlog(title, content, imageUrl, role);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(AddBlogActivity.this, "Failed to get user role", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void uploadBlog(String title, String content, String imageUrl, String role) {
        String blogId = blogRef.push().getKey();
        if (blogId == null) {
            Toast.makeText(this, "Failed to create blog ID", Toast.LENGTH_SHORT).show();
            progressBar.setVisibility(View.GONE);
            return;
        }

        String author = auth.getCurrentUser() != null ? auth.getCurrentUser().getEmail() : "Anonymous";
        String date = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(new Date());

        HashMap<String, Object> blog = new HashMap<>();
        blog.put("id", blogId);
        blog.put("title", title);
        blog.put("content", content);
        blog.put("imageUrl", imageUrl);
        blog.put("author", author);
        blog.put("date", date);
        blog.put("userId", auth.getUid());
        blog.put("role", role);

        blogRef.child(blogId).setValue(blog)
                .addOnSuccessListener(unused -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Blog Posted Successfully", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
