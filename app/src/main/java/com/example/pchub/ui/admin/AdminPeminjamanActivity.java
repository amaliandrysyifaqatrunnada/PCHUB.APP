package com.example.pchub.ui.admin;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.pchub.R;
import com.example.pchub.model.Peminjaman;
import com.example.pchub.service.PCService;
import com.example.pchub.service.PeminjamanService;
import com.example.pchub.ui.adapter.AdminPeminjamanAdapter;
import java.util.List;
import java.util.stream.Collectors;

public class AdminPeminjamanActivity extends AppCompatActivity {

    private RecyclerView rv;
    private PeminjamanService service;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_peminjaman);

        Toolbar toolbar = findViewById(R.id.toolbar_admin_pinjam);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        service = PeminjamanService.getInstance();
        rv = findViewById(R.id.rv_admin_peminjaman);
        rv.setLayoutManager(new LinearLayoutManager(this));

        loadPendingRequests();
    }

    private void loadPendingRequests() {
        service.listenAllPeminjaman(new PeminjamanService.PeminjamanListener() {
            @Override
            public void onDataChange(List<Peminjaman> data) {
                // Tampilkan data yang statusnya MENUNGGU atau DISETUJUI
                List<Peminjaman> filteredList = new java.util.ArrayList<>();
                for (Peminjaman p : data) {
                    if ("MENUNGGU".equalsIgnoreCase(p.getStatus()) || "DISETUJUI".equalsIgnoreCase(p.getStatus())) {
                        filteredList.add(p);
                    }
                }

                rv.setAdapter(new AdminPeminjamanAdapter(filteredList, new AdminPeminjamanAdapter.OnActionClickListener() {
                    @Override
                    public void onApprove(Peminjaman p) {
                        updateStatus(p, "DISETUJUI");
                    }

                    @Override
                    public void onReject(Peminjaman p) {
                        updateStatus(p, "DITOLAK");
                        PCService.getInstance().updatePCStatus(p.getPcId(), "TERSEDIA");
                    }

                    @Override
                    public void onFinish(Peminjaman p) {
                        updateStatus(p, "SELESAI");
                    }
                }));

                if (filteredList.isEmpty()) {
                    Toast.makeText(AdminPeminjamanActivity.this, "Tidak ada peminjaman aktif", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String message) {
                Toast.makeText(AdminPeminjamanActivity.this, message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateStatus(Peminjaman p, String status) {
        service.updatePeminjamanStatus(p.getId(), p.getPcId(), status);
        Toast.makeText(this, "Berhasil diupdate ke " + status, Toast.LENGTH_SHORT).show();
        // Tidak perlu loadPendingRequests() lagi karena sudah pakai listener
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
