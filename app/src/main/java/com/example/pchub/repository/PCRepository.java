package com.example.pchub.repository;

import com.google.firebase.firestore.FirebaseFirestore;
import com.example.pchub.model.PC;
import java.util.ArrayList;
import java.util.List;

public class PCRepository {
    private static PCRepository instance;
    private FirebaseFirestore db;
    private final String COLLECTION = "pcs";

    private PCRepository() {
        db = FirebaseFirestore.getInstance();
    }

    public static synchronized PCRepository getInstance() {
        if (instance == null) {
            instance = new PCRepository();
        }
        return instance;
    }

    public interface PCListener {
        void onDataChange(List<PC> pcList);
        void onError(String error);
    }

    public void getAllPC(PCListener listener) {
        db.collection(COLLECTION).addSnapshotListener((value, error) -> {
            if (error != null) {
                listener.onError(error.getMessage());
                return;
            }
            List<PC> list = new ArrayList<>();
            if (value != null) {
                for (com.google.firebase.firestore.QueryDocumentSnapshot doc : value) {
                    PC pc = doc.toObject(PC.class);
                    pc.setId(doc.getId());
                    list.add(pc);
                }
            }
            listener.onDataChange(list);
        });
    }

    public void savePC(PC pc) {
        if (pc.getId() == null) {
            db.collection(COLLECTION).add(pc)
                .addOnSuccessListener(documentReference -> {
                    String id = documentReference.getId();
                    documentReference.update("id", id);
                });
        } else {
            db.collection(COLLECTION).document(pc.getId()).set(pc);
        }
    }
}
