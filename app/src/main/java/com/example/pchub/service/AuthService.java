package com.example.pchub.service;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.example.pchub.model.User;

public class AuthService {
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private static AuthService instance;

    private AuthService() {
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    public static synchronized AuthService getInstance() {
        if (instance == null) {
            instance = new AuthService();
        }
        return instance;
    }

    public interface AuthCallback {
        void onSuccess(User user);
        void onFailure(String message);
    }

    public void login(String email, String password, AuthCallback callback) {
        mAuth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    FirebaseUser firebaseUser = mAuth.getCurrentUser();
                    if (firebaseUser != null) {
                        getUserData(firebaseUser.getUid(), callback);
                    }
                } else {
                    callback.onFailure(task.getException() != null ? task.getException().getMessage() : "Login Gagal");
                }
            });
    }

    public void register(String nama, String email, String nim, String password, AuthCallback callback) {
        mAuth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    FirebaseUser firebaseUser = mAuth.getCurrentUser();
                    if (firebaseUser != null) {
                        User newUser = new User(firebaseUser.getUid(), nama, email, nim, "USER");
                        db.collection("users").document(firebaseUser.getUid())
                            .set(newUser)
                            .addOnSuccessListener(aVoid -> callback.onSuccess(newUser))
                            .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
                    }
                } else {
                    callback.onFailure(task.getException() != null ? task.getException().getMessage() : "Registrasi Gagal");
                }
            });
    }

    private void getUserData(String uid, AuthCallback callback) {
        db.collection("users").document(uid).get()
            .addOnSuccessListener(documentSnapshot -> {
                User user = documentSnapshot.toObject(User.class);
                if (user != null) {
                    callback.onSuccess(user);
                } else {
                    callback.onFailure("Data user tidak ditemukan");
                }
            })
            .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void logout() {
        mAuth.signOut();
    }

    public FirebaseUser getCurrentFirebaseUser() {
        return mAuth.getCurrentUser();
    }
}
