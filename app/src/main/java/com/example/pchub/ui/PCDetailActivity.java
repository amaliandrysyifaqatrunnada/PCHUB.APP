package com.example.pchub.ui;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import com.example.pchub.R;
import com.example.pchub.service.AuthService;

public class PCDetailActivity extends AppCompatActivity {

    private String pcId, pcNama, pcLokasi, pcSpek, pcStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pc_detail);

        // Ambil data dari Intent
        pcId = getIntent().getStringExtra("pc_id");
        pcNama = getIntent().getStringExtra("pc_nama");
        pcLokasi = getIntent().getStringExtra("pc_lokasi");
        pcSpek = getIntent().getStringExtra("pc_spek");
        pcStatus = getIntent().getStringExtra("pc_status");

        Toolbar toolbar = findViewById(R.id.toolbar_detail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        initViews();
    }

    private void initViews() {
        TextView tvNama = findViewById(R.id.tv_detail_nama);
        TextView tvStatus = findViewById(R.id.tv_detail_status);
        TextView tvLokasi = findViewById(R.id.tv_detail_lokasi);
        TextView tvSpek = findViewById(R.id.tv_detail_spesifikasi);
        Button btnPinjam = findViewById(R.id.btn_detail_pinjam);

        tvNama.setText(pcNama);
        tvLokasi.setText(pcLokasi);
        tvSpek.setText(pcSpek);
        
        // Ambil data terbaru dari Firestore agar status sinkron
        com.google.firebase.firestore.FirebaseFirestore.getInstance()
            .collection("pcs").document(pcId)
            .addSnapshotListener((value, error) -> {
                if (value != null && value.exists()) {
                    String status = value.getString("status");
                    tvStatus.setText(status);
                    
                    if ("TERSEDIA".equalsIgnoreCase(status)) {
                        tvStatus.setBackgroundColor(Color.parseColor("#4CAF50")); // Hijau
                        btnPinjam.setVisibility(View.VISIBLE);
                    } else if ("MENUNGGU".equalsIgnoreCase(status)) {
                        tvStatus.setBackgroundColor(Color.parseColor("#FFA000")); // Orange (Tidak hitam putih)
                        btnPinjam.setVisibility(View.GONE);
                    } else {
                        tvStatus.setBackgroundColor(Color.GRAY); // Abu-abu untuk DIPAKAI/DIPINJAM
                        btnPinjam.setVisibility(View.GONE);
                    }
                }
            });

        btnPinjam.setOnClickListener(v -> {
            if (AuthService.getInstance().getCurrentFirebaseUser() == null) {
                Toast.makeText(this, "Silahkan login terlebih dahulu untuk meminjam", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, LoginActivity.class);
                startActivity(intent);
                return;
            }
            Intent intent = new Intent(this, PinjamActivity.class);
            intent.putExtra("pc_id", pcId);
            intent.putExtra("pc_nama", pcNama);
            startActivity(intent);
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.home_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        if (item.getItemId() == R.id.action_logout) {
            AuthService.getInstance().logout();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        }
        if (item.getItemId() == R.id.action_riwayat) {
            startActivity(new Intent(this, RiwayatActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
