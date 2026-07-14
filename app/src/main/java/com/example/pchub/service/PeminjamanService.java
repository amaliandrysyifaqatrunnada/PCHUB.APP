package com.example.pchub.service;

import com.google.firebase.firestore.FirebaseFirestore;
import com.example.pchub.model.Peminjaman;
import com.example.pchub.exception.PCTidakTersediaException;
import com.example.pchub.exception.DurasiTidakValidException;

import java.util.ArrayList;
import java.util.List;

public class PeminjamanService {
    private FirebaseFirestore db;
    private static PeminjamanService instance;

    private PeminjamanService() {
        db = FirebaseFirestore.getInstance();
    }

    public static synchronized PeminjamanService getInstance() {
        if (instance == null) {
            instance = new PeminjamanService();
        }
        return instance;
    }

    public interface PeminjamanCallback {
        void onSuccess(String message);
        void onFailure(String message);
    }

    public void ajukanPeminjaman(Peminjaman peminjaman, PeminjamanCallback callback) {
        try {
            // Aturan Bisnis 1: Kode PC tidak boleh kosong
            if (peminjaman.getPcId() == null || peminjaman.getPcId().isEmpty()) {
                throw new IllegalArgumentException("Kode PC tidak valid!");
            }

            // Aturan Bisnis 2: Keperluan tidak boleh kosong
            if (peminjaman.getKeperluan() == null || peminjaman.getKeperluan().trim().isEmpty()) {
                throw new IllegalArgumentException("Keperluan peminjaman wajib diisi!");
            }

            // Cek status PC terbaru sebelum memproses
            db.collection("pcs").document(peminjaman.getPcId()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    String currentStatus = documentSnapshot.getString("status");
                    
                    // Aturan Bisnis 3: PC statusnya DIPINJAM/DIPAKAI tidak bisa dipinjam lagi
                    if ("DIPINJAM".equals(currentStatus) || "DIPAKAI".equals(currentStatus)) {
                        callback.onFailure("Maaf, PC ini sedang digunakan orang lain.");
                        return;
                    }

                    // Simpan data peminjaman
                    db.collection("peminjaman").add(peminjaman)
                        .addOnSuccessListener(documentReference -> {
                            peminjaman.setId(documentReference.getId());
                            documentReference.update("id", documentReference.getId());
                            
                            // Update status PC menjadi MENUNGGU (menunggu persetujuan)
                            PCService.getInstance().updatePCStatus(peminjaman.getPcId(), "MENUNGGU");
                            callback.onSuccess("Peminjaman berhasil diajukan, menunggu persetujuan admin.");
                        })
                        .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
                })
                .addOnFailureListener(e -> callback.onFailure("Gagal memverifikasi status PC: " + e.getMessage()));

        } catch (Exception e) {
            callback.onFailure(e.getMessage());
        }
    }

    public void getAllPeminjaman(PCCallback<Peminjaman> callback) {
        db.collection("peminjaman")
            .get()
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    List<Peminjaman> list = new ArrayList<>();
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : task.getResult()) {
                        Peminjaman p = doc.toObject(Peminjaman.class);
                        p.setId(doc.getId());
                        list.add(p);
                    }
                    callback.onSuccess(list);
                } else {
                    callback.onFailure(task.getException().getMessage());
                }
            });
    }

    public void updatePeminjamanStatus(String id, String pcId, String status) {
        // Aturan Bisnis 4: Hanya Admin yang bisa ubah status (Logika di UI Admin)
        db.collection("peminjaman").document(id).update("status", status)
            .addOnSuccessListener(aVoid -> {
                if ("DISETUJUI".equalsIgnoreCase(status)) {
                    PCService.getInstance().updatePCStatus(pcId, "DIPAKAI");
                } else if ("SELESAI".equalsIgnoreCase(status) || "DITOLAK".equalsIgnoreCase(status)) {
                    PCService.getInstance().updatePCStatus(pcId, "TERSEDIA");
                }
            });
    }

    public void getRiwayatPeminjaman(String userId, PCCallback<Peminjaman> callback) {
        db.collection("peminjaman")
            .whereEqualTo("userId", userId)
            .get()
            .addOnCompleteListener(task -> {
                if (task.isSuccessful()) {
                    List<Peminjaman> list = new ArrayList<>();
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : task.getResult()) {
                        Peminjaman p = doc.toObject(Peminjaman.class);
                        p.setId(doc.getId());
                        list.add(p);
                    }
                    callback.onSuccess(list);
                } else {
                    callback.onFailure(task.getException().getMessage());
                }
            });
    }

    public interface PCCallback<T> {
        void onSuccess(List<T> data);
        void onFailure(String message);
    }

    public interface PeminjamanListener {
        void onDataChange(List<Peminjaman> data);
        void onError(String message);
    }

    public void listenAllPeminjaman(PeminjamanListener listener) {
        db.collection("peminjaman")
            .addSnapshotListener((value, error) -> {
                if (error != null) {
                    listener.onError(error.getMessage());
                    return;
                }
                List<Peminjaman> list = new ArrayList<>();
                if (value != null) {
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : value) {
                        Peminjaman p = doc.toObject(Peminjaman.class);
                        p.setId(doc.getId());
                        list.add(p);
                    }
                }
                listener.onDataChange(list);
            });
    }

    public void listenRiwayatPeminjaman(String userId, PeminjamanListener listener) {
        db.collection("peminjaman")
            .whereEqualTo("userId", userId)
            .addSnapshotListener((value, error) -> {
                if (error != null) {
                    listener.onError(error.getMessage());
                    return;
                }
                List<Peminjaman> list = new ArrayList<>();
                if (value != null) {
                    for (com.google.firebase.firestore.QueryDocumentSnapshot doc : value) {
                        Peminjaman p = doc.toObject(Peminjaman.class);
                        p.setId(doc.getId());
                        list.add(p);
                    }
                }
                listener.onDataChange(list);
            });
    }
}
