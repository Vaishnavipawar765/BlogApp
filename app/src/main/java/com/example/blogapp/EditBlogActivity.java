package com.example.blogapp;



import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class EditBlogActivity extends AppCompatActivity {

    EditText editTitle, editContent, editImageUrl;
    Button btnUpdate, btnDelete;

    DatabaseReference blogsRef;
    Blog blog;

    String blogKey = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_blog);

        editTitle = findViewById(R.id.editTitle);
        editContent = findViewById(R.id.editContent);
        editImageUrl = findViewById(R.id.editImageUrl);
        btnUpdate = findViewById(R.id.btnUpdateBlog);
        btnDelete = findViewById(R.id.btnDeleteBlog);

        blogsRef = FirebaseDatabase.getInstance().getReference("blogs");

        blog = (Blog) getIntent().getSerializableExtra("selectedBlog");

        if (blog != null) {
            editTitle.setText(blog.getTitle());
            editContent.setText(blog.getContent());
            editImageUrl.setText(blog.getImageUrl());
            fetchBlogKey(blog.getTitle(), blog.getDate()); // Find key from DB
        }

        btnUpdate.setOnClickListener(v -> updateBlog());
        btnDelete.setOnClickListener(v -> showDeleteConfirmation());
    }

    private void fetchBlogKey(String title, String date) {
        blogsRef.orderByChild("title").equalTo(title).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot snapshot) {
                for (DataSnapshot child : snapshot.getChildren()) {
                    Blog current = child.getValue(Blog.class);
                    if (current != null && current.getDate().equals(date)) {
                        blogKey = child.getKey();
                        break;
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                Toast.makeText(EditBlogActivity.this, "Error fetching blog key", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateBlog() {
        if (blogKey == null) {
            Toast.makeText(this, "Blog not found", Toast.LENGTH_SHORT).show();
            return;
        }

        String newTitle = editTitle.getText().toString().trim();
        String newContent = editContent.getText().toString().trim();
        String newImageUrl = editImageUrl.getText().toString().trim();

        if (newTitle.isEmpty() || newContent.isEmpty()) {
            Toast.makeText(this, "Title and Content cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        ProgressDialog dialog = new ProgressDialog(this);
        dialog.setMessage("Updating blog...");
        dialog.setCancelable(false);
        dialog.show();

        Blog updatedBlog = new Blog(newTitle, newContent, blog.getAuthor(), blog.getDate(), newImageUrl, blog.getUserId());


        blogsRef.child(blogKey).setValue(updatedBlog)
                .addOnSuccessListener(unused -> {
                    dialog.dismiss();
                    Toast.makeText(this, "Blog updated", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, DashboardActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> {
                    dialog.dismiss();
                    Toast.makeText(this, "Failed to update", Toast.LENGTH_SHORT).show();
                });
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Blog")
                .setMessage("Are you sure you want to delete this blog?")
                .setPositiveButton("Yes", (dialog, which) -> deleteBlog())
                .setNegativeButton("No", null)
                .show();
    }

    private void deleteBlog() {
        if (blogKey == null) {
            Toast.makeText(this, "Blog not found", Toast.LENGTH_SHORT).show();
            return;
        }

        ProgressDialog dialog = new ProgressDialog(this);
        dialog.setMessage("Deleting blog...");
        dialog.setCancelable(false);
        dialog.show();

        blogsRef.child(blogKey).removeValue()
                .addOnSuccessListener(unused -> {
                    dialog.dismiss();
                    Toast.makeText(this, "Blog deleted", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, DashboardActivity.class));
                    finish();
                })
                .addOnFailureListener(e -> {
                    dialog.dismiss();
                    Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
                });
    }
}
