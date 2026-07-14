package com.example.pchub;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.pchub.service.AuthService;
import com.example.pchub.ui.HomeActivity;
import com.example.pchub.ui.LoginActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Cek apakah user sudah login
        if (AuthService.getInstance().getCurrentFirebaseUser() == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        } else {
            // Cek role user
            String uid = AuthService.getInstance().getCurrentFirebaseUser().getUid();
            com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    com.example.pchub.model.User user = documentSnapshot.toObject(com.example.pchub.model.User.class);
                    if (user != null && user.isAdmin()) {
                        startActivity(new Intent(this, com.example.pchub.ui.admin.AdminDashboardActivity.class));
                    } else {
                        startActivity(new Intent(this, HomeActivity.class));
                    }
                    finish();
                })
                .addOnFailureListener(e -> {
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                });
        }
    }
}
