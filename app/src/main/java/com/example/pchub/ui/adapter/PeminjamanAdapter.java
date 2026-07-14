package com.example.pchub.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.pchub.R;
import com.example.pchub.model.Peminjaman;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class PeminjamanAdapter extends RecyclerView.Adapter<PeminjamanAdapter.ViewHolder> {

    private List<Peminjaman> list;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault());

    public PeminjamanAdapter(List<Peminjaman> list) {
        this.list = list;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_peminjaman, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Peminjaman p = list.get(position);
        holder.tvNamaPC.setText(p.getNamaPC());
        holder.tvStatus.setText(p.getStatus());
        holder.tvKeperluan.setText("Keperluan: " + p.getKeperluan());
        
        // Warna Status
        if ("TERSEDIA".equalsIgnoreCase(p.getStatus())) {
            holder.tvStatus.setBackgroundColor(android.graphics.Color.parseColor("#4CAF50"));
        } else if ("MENUNGGU".equalsIgnoreCase(p.getStatus())) {
            holder.tvStatus.setBackgroundColor(android.graphics.Color.parseColor("#FFA000"));
        } else if ("DISETUJUI".equalsIgnoreCase(p.getStatus())) {
            holder.tvStatus.setBackgroundColor(android.graphics.Color.parseColor("#1976D2"));
        } else if ("SELESAI".equalsIgnoreCase(p.getStatus())) {
            holder.tvStatus.setBackgroundColor(android.graphics.Color.parseColor("#388E3C"));
        } else if ("DITOLAK".equalsIgnoreCase(p.getStatus())) {
            holder.tvStatus.setBackgroundColor(android.graphics.Color.parseColor("#D32F2F"));
        }

        if (p.getTanggalPinjam() != null) {
            holder.tvTanggal.setText("Waktu Pinjam: " + dateFormat.format(p.getTanggalPinjam()));
        } else {
            holder.tvTanggal.setText("Waktu tidak tersedia");
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNamaPC, tvStatus, tvTanggal, tvKeperluan;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNamaPC = itemView.findViewById(R.id.tv_nama_pc_pinjam);
            tvStatus = itemView.findViewById(R.id.tv_status_pinjam);
            tvTanggal = itemView.findViewById(R.id.tv_tanggal_pinjam);
            tvKeperluan = itemView.findViewById(R.id.tv_keperluan_pinjam);
        }
    }
}
