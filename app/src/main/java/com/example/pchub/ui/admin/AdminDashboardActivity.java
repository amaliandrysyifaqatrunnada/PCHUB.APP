package com.example.pchub.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.example.pchub.R;
import com.example.pchub.service.AuthService;
import com.example.pchub.ui.LoginActivity;

import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import com.example.pchub.model.PC;
import com.example.pchub.model.Peminjaman;
import com.example.pchub.repository.PCRepository;
import com.example.pchub.service.PCService;
import com.example.pchub.service.PeminjamanService;

import android.widget.TextView;
import java.util.List;

public class AdminDashboardActivity extends AppCompatActivity {

    private TextView tvTotalPC, tvActiveRent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_dashboard);

        tvTotalPC = findViewById(R.id.tv_admin_total_pc);
        tvActiveRent = findViewById(R.id.tv_admin_active_rent);

        loadStats();

        findViewById(R.id.btn_manage_pc).setOnClickListener(v -> showTambahPCDialog());

        findViewById(R.id.btn_manage_peminjaman).setOnClickListener(v -> {
            startActivity(new Intent(this, AdminPeminjamanActivity.class));
        });

        findViewById(R.id.btn_logout_admin).setOnClickListener(v -> {
            AuthService.getInstance().logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    private void loadStats() {
        PCService.getInstance().getAllPCs(new PCService.PCCallback() {
            @Override
            public void onSuccess(List<PC> pcs) {
                tvTotalPC.setText(String.valueOf(pcs.size()));
            }

            @Override
            public void onFailure(String message) {}
        });

        PeminjamanService.getInstance().listenAllPeminjaman(new PeminjamanService.PeminjamanListener() {
            @Override
            public void onDataChange(List<Peminjaman> data) {
                int active = 0;
                for (Peminjaman p : data) {
                    if ("MENUNGGU".equalsIgnoreCase(p.getStatus()) || "DISETUJUI".equalsIgnoreCase(p.getStatus())) {
                        active++;
                    }
                }
                tvActiveRent.setText(String.valueOf(active));
            }

            @Override
            public void onError(String message) {}
        });
    }

    private void showTambahPCDialog() {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_tambah_pc, null);
        EditText etNama = view.findViewById(R.id.et_admin_nama_pc);
        EditText etLokasi = view.findViewById(R.id.et_admin_lokasi);
        EditText etSpek = view.findViewById(R.id.et_admin_spesifikasi);

        new AlertDialog.Builder(this)
                .setTitle("Tambah PC")
                .setView(view)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String nama = etNama.getText().toString().trim();
                    String lokasi = etLokasi.getText().toString().trim();
                    String spek = etSpek.getText().toString().trim();

                    if (nama.isEmpty() || lokasi.isEmpty() || spek.isEmpty()) {
                        Toast.makeText(this, "Semua data harus diisi", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    PC pc = new PC(null, nama, spek, lokasi, "TERSEDIA");
                    PCRepository.getInstance().savePC(pc);
                    Toast.makeText(this, "PC Berhasil ditambahkan", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}
