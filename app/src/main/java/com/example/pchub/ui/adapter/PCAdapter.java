package com.example.pchub.ui.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.pchub.R;
import com.example.pchub.model.PC;
import java.util.List;

public class PCAdapter extends RecyclerView.Adapter<PCAdapter.PCViewHolder> {

    private List<PC> pcList;
    private OnPCClickListener listener;

    public interface OnPCClickListener {
        void onPCClick(PC pc);
    }

    public PCAdapter(List<PC> pcList, OnPCClickListener listener) {
        this.pcList = pcList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PCViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pc, parent, false);
        return new PCViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PCViewHolder holder, int position) {
        PC pc = pcList.get(position);
        holder.tvNama.setText(pc.getNama());
        holder.tvLokasi.setText(pc.getLokasi());
        holder.tvStatus.setText(pc.getStatus());

        if ("TERSEDIA".equalsIgnoreCase(pc.getStatus())) {
            holder.tvStatus.setBackgroundColor(Color.parseColor("#4CAF50")); // Hijau
        } else if ("MENUNGGU".equalsIgnoreCase(pc.getStatus())) {
            holder.tvStatus.setBackgroundColor(Color.parseColor("#FFA000")); // Orange
        } else if ("DIPAKAI".equalsIgnoreCase(pc.getStatus()) || "DIPINJAM".equalsIgnoreCase(pc.getStatus())) {
            holder.tvStatus.setBackgroundColor(Color.parseColor("#F44336")); // Merah
        } else {
            holder.tvStatus.setBackgroundColor(Color.GRAY);
        }

        holder.itemView.setOnClickListener(v -> listener.onPCClick(pc));
    }

    @Override
    public int getItemCount() {
        return pcList.size();
    }

    static class PCViewHolder extends RecyclerView.ViewHolder {
        TextView tvNama, tvLokasi, tvStatus;

        public PCViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNama = itemView.findViewById(R.id.tv_nama_pc);
            tvLokasi = itemView.findViewById(R.id.tv_lokasi);
            tvStatus = itemView.findViewById(R.id.tv_status);
        }
    }
}
