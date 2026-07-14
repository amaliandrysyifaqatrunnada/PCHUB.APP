package com.example.pchub.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.pchub.R;
import com.example.pchub.model.PC;
import com.example.pchub.repository.PCRepository;
import com.example.pchub.service.AuthService;
import com.example.pchub.ui.adapter.PCAdapter;
import java.util.List;

public class HomeActivity extends AppCompatActivity implements PCAdapter.OnPCClickListener {

    private RecyclerView rvPCList;
    private TextView tvSapaan, tvTotalTersedia, tvEmpty;
    private EditText etSearch;
    private AuthService authService;
    private PCRepository pcRepository;
    private PCAdapter adapter;
    private List<PC> fullPCList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        authService = AuthService.getInstance();
        pcRepository = PCRepository.getInstance();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        initViews();
        setupRealtimeUpdates();
    }

    private void initViews() {
        tvSapaan = findViewById(R.id.tv_sapaan);
        tvTotalTersedia = findViewById(R.id.tv_total_tersedia);
        tvEmpty = findViewById(R.id.tv_empty);
        etSearch = findViewById(R.id.et_search);
        rvPCList = findViewById(R.id.rv_pc_list);
        rvPCList.setLayoutManager(new LinearLayoutManager(this));

        // Tampilkan nama user jika ada
        if (authService.getCurrentFirebaseUser() != null) {
            String email = authService.getCurrentFirebaseUser().getEmail();
            tvSapaan.setText("Halo, " + (email != null ? email.split("@")[0] : "User") + "!");
        }

        setupSearch();
    }

    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterPC(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterPC(String query) {
        if (fullPCList == null) return;
        
        List<PC> filteredList = new java.util.ArrayList<>();
        String lowerQuery = query.toLowerCase();
        for (PC pc : fullPCList) {
            if (pc.getNama().toLowerCase().contains(lowerQuery) || 
                pc.getLokasi().toLowerCase().contains(lowerQuery)) {
                filteredList.add(pc);
            }
        }
        
        updateRecyclerView(filteredList);
    }

    private void setupRealtimeUpdates() {
        pcRepository.getAllPC(new PCRepository.PCListener() {
            @Override
            public void onDataChange(List<PC> pcList) {
                fullPCList = pcList;
                updateRecyclerView(pcList);
                
                int tersedia = 0;
                for (PC pc : pcList) {
                    if ("TERSEDIA".equals(pc.getStatus())) {
                        tersedia++;
                    }
                }
                tvTotalTersedia.setText(tersedia + " PC Tersedia saat ini");
            }

            @Override
            public void onError(String error) {
                Toast.makeText(HomeActivity.this, "Gagal memuat data: " + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateRecyclerView(List<PC> pcList) {
        if (pcList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvPCList.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvPCList.setVisibility(View.VISIBLE);
            adapter = new PCAdapter(pcList, HomeActivity.this);
            rvPCList.setAdapter(adapter);
        }
    }

    @Override
    public void onPCClick(PC pc) {
        Intent intent = new Intent(this, PCDetailActivity.class);
        intent.putExtra("pc_id", pc.getId());
        intent.putExtra("pc_nama", pc.getNama());
        intent.putExtra("pc_lokasi", pc.getLokasi());
        intent.putExtra("pc_spek", pc.getSpesifikasi());
        intent.putExtra("pc_status", pc.getStatus());
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.home_menu, menu);
        if (authService.getCurrentFirebaseUser() == null) {
            MenuItem logoutItem = menu.findItem(R.id.action_logout);
            if (logoutItem != null) logoutItem.setTitle("Masuk");
        }
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_riwayat) {
            if (authService.getCurrentFirebaseUser() == null) {
                Toast.makeText(this, "Silahkan login untuk melihat riwayat", Toast.LENGTH_SHORT).show();
            } else {
                startActivity(new Intent(this, RiwayatActivity.class));
            }
            return true;
        }
        if (item.getItemId() == R.id.action_logout) {
            authService.logout();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
