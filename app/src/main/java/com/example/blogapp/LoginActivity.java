package com.example.blogapp;




import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.*;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.*;
import com.google.firebase.database.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class LoginActivity extends AppCompatActivity {

    private static final int RC_SIGN_IN = 1001;

    TextInputEditText editEmail, editPassword;
    MaterialButton btnLogin, btnGoogleSignIn;
    TextView txtSignUp;

    FirebaseAuth mAuth;
    DatabaseReference usersRef;
    GoogleSignInClient googleSignInClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        editEmail = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoogleSignIn = findViewById(R.id.btnGoogleSignIn);
        txtSignUp = findViewById(R.id.txtSignUp);

        mAuth = FirebaseAuth.getInstance();
        usersRef = FirebaseDatabase.getInstance().getReference("Users");

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, gso);

        btnLogin.setOnClickListener(v -> loginWithEmail());


        btnGoogleSignIn.setOnClickListener(v -> {
            Intent signInIntent = googleSignInClient.getSignInIntent();
            startActivityForResult(signInIntent, RC_SIGN_IN);
        });

        txtSignUp.setOnClickListener(v -> {
            startActivity(new Intent(LoginActivity.this, RegisterActivity.class));
        });
    }

    private void loginWithEmail() {

        String email = editEmail.getText().toString().trim();
        String password = editPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Please enter email and password", Toast.LENGTH_SHORT).show();
            return;
        }

        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    String uid = authResult.getUser().getUid();
                    checkUserTypeAndRedirect(uid);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Login failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);

            try {
                GoogleSignInAccount account = task.getResult(ApiException.class);
                if (account == null) return;

                AuthCredential credential = GoogleAuthProvider.getCredential(account.getIdToken(), null);
                mAuth.signInWithCredential(credential).addOnSuccessListener(authResult -> {
                    String uid = authResult.getUser().getUid();

                    usersRef.child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            if (!snapshot.exists()) {
                                UserModel userModel = new UserModel(
                                        account.getDisplayName(),
                                        account.getEmail(),
                                        "User",
                                        new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date()),
                                        ""
                                );
                                usersRef.child(uid).setValue(userModel);
                            }
                            checkUserTypeAndRedirect(uid);
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Toast.makeText(LoginActivity.this, "Failed to check user type", Toast.LENGTH_SHORT).show();
                        }
                    });

                }).addOnFailureListener(e -> {
                    Toast.makeText(this, "Google Sign-In failed: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });

            } catch (ApiException e) {
                Toast.makeText(this, "Google sign-in error", Toast.LENGTH_SHORT).show();
                e.printStackTrace();
            }
        }
    }

    private void checkUserTypeAndRedirect(String uid) {
        usersRef.child(uid).child("userType").addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                String userType = snapshot.getValue(String.class);

                if (userType == null) {
                    // If user type missing, recreate user profile with default values
                    FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                    if (currentUser != null) {
                        String email = currentUser.getEmail();
                        String name = currentUser.getDisplayName() != null ? currentUser.getDisplayName() : "Unknown";
                        String joinDate = new SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(new Date());

                        UserModel userModel = new UserModel(name, email, "User", joinDate, "");
                        usersRef.child(uid).setValue(userModel)
                                .addOnSuccessListener(unused -> {
                                    UserSession.setUserType("User");
                                    redirectToDashboard("User");
                                })
                                .addOnFailureListener(e -> {
                                    Toast.makeText(LoginActivity.this, "Failed to recreate user profile", Toast.LENGTH_SHORT).show();
                                });
                    } else {
                        Toast.makeText(LoginActivity.this, "User type not found", Toast.LENGTH_SHORT).show();
                    }
                    return;
                }

                // ✅ Set user type globally
                UserSession.setUserType(userType);
                redirectToDashboard(userType);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(LoginActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void redirectToDashboard(String userType) {
        switch (userType) {
            case "Admin":
                startActivity(new Intent(this, AdminActivity.class));
                break;
            case "Captain":
                startActivity(new Intent(this, CaptionActivity.class));
                break;
            case "User":
            default:
                startActivity(new Intent(this, DashboardActivity.class));
                break;
        }
        finish();
    }
}
