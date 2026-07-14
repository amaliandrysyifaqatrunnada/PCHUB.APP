package com.example.pchub.model;

public class PC {
    private String id;
    private String nama;
    private String spesifikasi;
    private String lokasi;
    private String status; // "TERSEDIA", "DIPINJAM", "MAINTENANCE"
    private String imageUrl;

    public PC() {}

    public PC(String id, String nama, String spesifikasi, String lokasi, String status) {
        this.id = id;
        this.nama = nama;
        this.spesifikasi = spesifikasi;
        this.lokasi = lokasi;
        this.status = status;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getSpesifikasi() { return spesifikasi; }
    public void setSpesifikasi(String spesifikasi) { this.spesifikasi = spesifikasi; }

    public String getLokasi() { return lokasi; }
    public void setLokasi(String lokasi) { this.lokasi = lokasi; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
}
