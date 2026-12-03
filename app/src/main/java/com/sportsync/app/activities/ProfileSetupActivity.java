package com.sportsync.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.sportsync.app.R;
import com.sportsync.app.models.User;

public class ProfileSetupActivity extends AppCompatActivity {

    private TextInputEditText etFullName, etCity, etSport, etSkill;
    private Button btnSaveProfile;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile_setup);

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        etFullName = findViewById(R.id.etFullName);
        etCity = findViewById(R.id.etCity);
        etSport = findViewById(R.id.etSport);
        etSkill = findViewById(R.id.etSkill);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);

        btnSaveProfile.setOnClickListener(v -> saveProfileToDatabase());
    }

    private void saveProfileToDatabase() {
        String fullName = etFullName.getText().toString().trim();
        String city = etCity.getText().toString().trim();
        String sport = etSport.getText().toString().trim();
        String skill = etSkill.getText().toString().trim();

        if (fullName.isEmpty() || city.isEmpty() || sport.isEmpty() || skill.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String userId = currentUser.getUid();
            String email = currentUser.getEmail();

            // Create our User object
            User userProfile = new User(userId, email, fullName, city, sport, skill);

            // Save to Firestore under the "users" collection
            db.collection("users").document(userId).set(userProfile)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(ProfileSetupActivity.this, "Profile Saved!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(ProfileSetupActivity.this, MainActivity.class));
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(ProfileSetupActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        }
    }
}