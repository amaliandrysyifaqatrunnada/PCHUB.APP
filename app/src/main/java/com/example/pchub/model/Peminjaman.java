package com.example.pchub.model;

import java.util.Date;

public class Peminjaman {
    private String id;
    private String userId;
    private String pcId;
    private String namaUser;
    private String namaPC;
    private Date tanggalPinjam;
    private Date tanggalKembali;
    private String status; // "MENUNGGU", "DISETUJUI", "SELESAI", "DITOLAK"
    private String keperluan;

    public Peminjaman() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getPcId() { return pcId; }
    public void setPcId(String pcId) { this.pcId = pcId; }

    public String getNamaUser() { return namaUser; }
    public void setNamaUser(String namaUser) { this.namaUser = namaUser; }

    public String getNamaPC() { return namaPC; }
    public void setNamaPC(String namaPC) { this.namaPC = namaPC; }

    public Date getTanggalPinjam() { return tanggalPinjam; }
    public void setTanggalPinjam(Date tanggalPinjam) { this.tanggalPinjam = tanggalPinjam; }

    public Date getTanggalKembali() { return tanggalKembali; }
    public void setTanggalKembali(Date tanggalKembali) { this.tanggalKembali = tanggalKembali; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getKeperluan() { return keperluan; }
    public void setKeperluan(String keperluan) { this.keperluan = keperluan; }
}
