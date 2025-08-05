package com.example.blogapp;




import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class BlogListActivity extends AppCompatActivity {

    private TextView tvTitle, tvContent, tvAuthor, tvDate;
    private ImageView ivImage;
    private Button btnEdit, btnDelete;
    private Blog selectedBlog;

    private DatabaseReference blogRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blog_list);

        tvTitle = findViewById(R.id.tvTitle);
        tvContent = findViewById(R.id.tvContent);
        tvAuthor = findViewById(R.id.tvAuthor);
        tvDate = findViewById(R.id.tvDate);
        ivImage = findViewById(R.id.ivImage);
        btnEdit = findViewById(R.id.btnEdit);
        btnDelete = findViewById(R.id.btnDelete);

        selectedBlog = (Blog) getIntent().getSerializableExtra("selectedBlog");

        blogRef = FirebaseDatabase.getInstance().getReference("blogs");

        if (selectedBlog != null) {
            tvTitle.setText(selectedBlog.getTitle());
            tvContent.setText(selectedBlog.getContent());
            tvAuthor.setText("By: " + selectedBlog.getAuthor());
            tvDate.setText(selectedBlog.getDate());

            Glide.with(this)
                    .load(selectedBlog.getImageUrl())
                    .placeholder(R.drawable.placeholder)
                    .into(ivImage);
        }

        // Use role from UserSession
        String userRole = UserSession.getUserType();

        if ("Admin".equalsIgnoreCase(userRole) || "Captain".equalsIgnoreCase(userRole)) {
            btnEdit.setVisibility(View.VISIBLE);
            btnDelete.setVisibility(View.VISIBLE);
        } else {
            btnEdit.setVisibility(View.GONE);
            btnDelete.setVisibility(View.GONE);
        }

        btnEdit.setOnClickListener(v -> {
            // Optional: Start EditBlogActivity
            Toast.makeText(this, "Edit blog feature coming soon", Toast.LENGTH_SHORT).show();
//            Intent intent = new Intent(this, EditBlogActivity.class);
//            intent.putExtra("selectedBlog", selectedBlog);
//            startActivity(intent);
        });

        btnDelete.setOnClickListener(v -> showDeleteConfirmation());
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Blog")
                .setMessage("Are you sure you want to delete this blog?")
                .setPositiveButton("Yes", (dialog, which) -> deleteBlog())
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void deleteBlog() {
        if (selectedBlog.getId() != null) {
            blogRef.child(selectedBlog.getId()).removeValue()
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Blog deleted", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .addOnFailureListener(e ->
                            Toast.makeText(this, "Failed to delete: " + e.getMessage(), Toast.LENGTH_SHORT).show()
                    );
        } else {
            Toast.makeText(this, "Blog ID is missing. Cannot delete.", Toast.LENGTH_SHORT).show();
        }
    }
}
