package com.example.pchub.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.pchub.R;
import com.example.pchub.model.Peminjaman;
import java.util.List;

public class AdminPeminjamanAdapter extends RecyclerView.Adapter<AdminPeminjamanAdapter.ViewHolder> {

    private List<Peminjaman> list;
    private OnActionClickListener listener;

    public interface OnActionClickListener {
        void onApprove(Peminjaman p);
        void onReject(Peminjaman p);
        void onFinish(Peminjaman p);
    }

    public AdminPeminjamanAdapter(List<Peminjaman> list, OnActionClickListener listener) {
        this.list = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_peminjaman, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Peminjaman p = list.get(position);
        holder.tvPC.setText("PC: " + p.getNamaPC());
        holder.tvUser.setText("User: " + p.getNamaUser());
        holder.tvKeperluan.setText("Keperluan: " + p.getKeperluan());

        // Logika tampilan tombol berdasarkan status
        if ("MENUNGGU".equalsIgnoreCase(p.getStatus())) {
            holder.btnApprove.setVisibility(View.VISIBLE);
            holder.btnReject.setVisibility(View.VISIBLE);
            holder.btnFinish.setVisibility(View.GONE);
        } else if ("DISETUJUI".equalsIgnoreCase(p.getStatus())) {
            holder.btnApprove.setVisibility(View.GONE);
            holder.btnReject.setVisibility(View.GONE);
            holder.btnFinish.setVisibility(View.VISIBLE);
        }

        holder.btnApprove.setOnClickListener(v -> listener.onApprove(p));
        holder.btnReject.setOnClickListener(v -> listener.onReject(p));
        holder.btnFinish.setOnClickListener(v -> listener.onFinish(p));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvPC, tvUser, tvKeperluan;
        Button btnApprove, btnReject, btnFinish;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPC = itemView.findViewById(R.id.tv_admin_pc);
            tvUser = itemView.findViewById(R.id.tv_admin_user);
            tvKeperluan = itemView.findViewById(R.id.tv_admin_keperluan);
            btnApprove = itemView.findViewById(R.id.btn_approve);
            btnReject = itemView.findViewById(R.id.btn_reject);
            btnFinish = itemView.findViewById(R.id.btn_finish);
        }
    }
}
