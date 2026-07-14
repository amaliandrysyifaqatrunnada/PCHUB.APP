package com.example.pchub.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.pchub.R;
import com.example.pchub.model.Peminjaman;
import com.example.pchub.service.AuthService;
import com.example.pchub.service.PeminjamanService;
import com.example.pchub.ui.adapter.PeminjamanAdapter;
import java.util.List;

public class RiwayatActivity extends AppCompatActivity {

    private RecyclerView rvRiwayat;
    private PeminjamanService peminjamanService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_riwayat);

        Toolbar toolbar = findViewById(R.id.toolbar_riwayat);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        peminjamanService = PeminjamanService.getInstance();
        rvRiwayat = findViewById(R.id.rv_riwayat);
        rvRiwayat.setLayoutManager(new LinearLayoutManager(this));

        loadRiwayat();
    }

    private void loadRiwayat() {
        String userId = AuthService.getInstance().getCurrentFirebaseUser().getUid();
        peminjamanService.listenRiwayatPeminjaman(userId, new PeminjamanService.PeminjamanListener() {
            @Override
            public void onDataChange(List<Peminjaman> data) {
                rvRiwayat.setAdapter(new PeminjamanAdapter(data));
            }

            @Override
            public void onError(String message) {
                Toast.makeText(RiwayatActivity.this, "Gagal: " + message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.home_menu, menu);
        // Sembunyikan menu riwayat karena kita sudah di halaman riwayat
        MenuItem riwayatItem = menu.findItem(R.id.action_riwayat);
        if (riwayatItem != null) riwayatItem.setVisible(false);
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
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
