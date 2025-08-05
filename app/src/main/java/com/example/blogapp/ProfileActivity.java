package com.example.blogapp;




import android.app.ProgressDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import de.hdodenhof.circleimageview.CircleImageView;

public class ProfileActivity extends AppCompatActivity {

    private CircleImageView profileImage;
    private ImageView cameraIcon;
    private EditText editName, editEmail;
    private TextView profileRole;
    private Button logoutBtn;
    private ProgressBar progressBar;
    private BottomNavigationView bottomNavigation;

    private FirebaseAuth mAuth;
    private DatabaseReference userRef;
    private Uri imageUri;
    private static final int PICK_IMAGE_REQUEST = 1;
    private String userId;
    private String userType = "User"; // default
    private ProgressDialog progressDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Initialize views
        profileImage = findViewById(R.id.profileImage);
        cameraIcon = findViewById(R.id.cameraIcon);
        editName = findViewById(R.id.editName);
        editEmail = findViewById(R.id.editEmail);
        profileRole = findViewById(R.id.profileRole);
        logoutBtn = findViewById(R.id.logoutBtn);
        progressBar = findViewById(R.id.progressBar);
        bottomNavigation = findViewById(R.id.bottomNavigation);

        editName.setEnabled(false);
        editEmail.setEnabled(false);

        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        userId = currentUser != null ? currentUser.getUid() : null;

        if (userId == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        userRef = FirebaseDatabase.getInstance().getReference("Users").child(userId);
        progressDialog = new ProgressDialog(this);

        loadUserProfile();

        logoutBtn.setOnClickListener(v -> {
            mAuth.signOut();
            startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
            finish();
        });

        cameraIcon.setOnClickListener(v -> {
            Intent galleryIntent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(galleryIntent, PICK_IMAGE_REQUEST);
        });

        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, DashboardActivity.class));
                return true;
            } else if (id == R.id.nav_profile) {
                return true;
            } else if (id == R.id.nav_moderate) {
                if (UserSession.isAdmin() || UserSession.isCaptain()) {
                    startActivity(new Intent(this, ModerateActivity.class));
                } else {
                    Toast.makeText(this, "Only Admin and Captain can access moderation", Toast.LENGTH_SHORT).show();
                }
                return true;
            }
            return false;
        });

        bottomNavigation.setSelectedItemId(R.id.nav_profile);
    }

    private void loadUserProfile() {
        progressBar.setVisibility(View.VISIBLE);

        userRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                progressBar.setVisibility(View.GONE);
                if (snapshot.exists()) {
                    String name = snapshot.child("name").getValue(String.class);
                    String email = snapshot.child("email").getValue(String.class);
                    String imageUrl = snapshot.child("imageUrl").getValue(String.class);
                    userType = snapshot.child("userType").getValue(String.class);

                    UserSession.setUserType(userType);  // Store in session

                    editName.setText(name != null ? name : "No Name");
                    editEmail.setText(email != null ? email : "No Email");
                    profileRole.setText("Role: " + (userType != null ? userType : "Unknown"));

                    if (imageUrl != null && !imageUrl.isEmpty()) {
                        Glide.with(ProfileActivity.this)
                                .load(imageUrl)
                                .placeholder(R.drawable.user_placeholder)
                                .into(profileImage);
                    }
                } else {
                    Toast.makeText(ProfileActivity.this, "User data not found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ProfileActivity.this, "Failed to load profile", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            profileImage.setImageURI(imageUri); // Preview only

            uploadImageUriToDatabase(imageUri.toString());
        }
    }

    private void uploadImageUriToDatabase(String uriString) {
        progressDialog.setMessage("Updating Image...");
        progressDialog.show();

        userRef.child("imageUrl").setValue(uriString)
                .addOnCompleteListener(task -> {
                    progressDialog.dismiss();
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "Image updated", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Failed to update image", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
