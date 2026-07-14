package com.example.pchub.service;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.example.pchub.model.PC;

import java.util.ArrayList;
import java.util.List;

public class PCService {
    private FirebaseFirestore db;
    private static PCService instance;

    private PCService() {
        db = FirebaseFirestore.getInstance();
    }

    public static synchronized PCService getInstance() {
        if (instance == null) {
            instance = new PCService();
        }
        return instance;
    }

    public interface PCCallback {
        void onSuccess(List<PC> pcs);
        void onFailure(String message);
    }

    public void getAllPCs(PCCallback callback) {
        db.collection("pcs").get()
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    List<PC> pcs = new ArrayList<>();
                    for (QueryDocumentSnapshot document : task.getResult()) {
                        PC pc = document.toObject(PC.class);
                        pc.setId(document.getId());
                        pcs.add(pc);
                    }
                    callback.onSuccess(pcs);
                } else {
                    callback.onFailure(task.getException().getMessage());
                }
            });
    }

    public void updatePCStatus(String pcId, String status) {
        if (pcId == null || pcId.isEmpty()) return;
        db.collection("pcs").document(pcId).update("status", status);
    }
}
