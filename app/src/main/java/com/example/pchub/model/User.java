package com.example.pchub.model;

public class User {
    private String id;
    private String nama;
    private String email;
    private String nim;
    private String role; // "USER", "ADMIN"

    public User() {}

    public User(String id, String nama, String email, String nim, String role) {
        this.id = id;
        this.nama = nama;
        this.email = email;
        this.nim = nim;
        this.role = role;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNim() { return nim; }
    public void setNim(String nim) { this.nim = nim; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }
}
