package com.example.pchub.ui;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.pchub.R;
import com.example.pchub.model.Peminjaman;
import com.example.pchub.service.AuthService;
import com.example.pchub.service.PCService;
import com.example.pchub.service.PeminjamanService;
import com.google.android.material.textfield.TextInputEditText;
import java.util.Date;

public class PinjamActivity extends AppCompatActivity {

    private String pcId, pcNama;
    private TextView tvDetail;
    private TextInputEditText etKeperluan;
    private Button btnPinjam;
    private PeminjamanService peminjamanService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pinjam);

        pcId = getIntent().getStringExtra("pc_id");
        pcNama = getIntent().getStringExtra("pc_nama");

        peminjamanService = PeminjamanService.getInstance();

        tvDetail = findViewById(R.id.tv_detail_pc);
        etKeperluan = findViewById(R.id.et_keperluan);
        btnPinjam = findViewById(R.id.btn_konfirmasi_pinjam);

        tvDetail.setText("Meminjam: " + pcNama);

        btnPinjam.setOnClickListener(v -> ajukanPinjam());
    }

    private void ajukanPinjam() {
        String keperluan = etKeperluan.getText().toString().trim();
        if (keperluan.isEmpty()) {
            Toast.makeText(this, "Keperluan harus diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        String userId = AuthService.getInstance().getCurrentFirebaseUser().getUid();
        String userEmail = AuthService.getInstance().getCurrentFirebaseUser().getEmail();

        Peminjaman pinjam = new Peminjaman();
        pinjam.setPcId(pcId);
        pinjam.setNamaPC(pcNama);
        pinjam.setUserId(userId);
        pinjam.setNamaUser(userEmail); // Sementara gunakan email sebagai nama
        pinjam.setKeperluan(keperluan);
        pinjam.setTanggalPinjam(new Date());
        pinjam.setStatus("MENUNGGU");

        peminjamanService.ajukanPeminjaman(pinjam, new PeminjamanService.PeminjamanCallback() {
            @Override
            public void onSuccess(String message) {
                Toast.makeText(PinjamActivity.this, message, Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onFailure(String message) {
                Toast.makeText(PinjamActivity.this, "Gagal: " + message, Toast.LENGTH_SHORT).show();
            }
        });
    }
}
