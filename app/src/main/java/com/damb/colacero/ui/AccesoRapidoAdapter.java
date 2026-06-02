package com.damb.colacero.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.damb.colacero.R;
import com.damb.colacero.network.dto.TurnoHistorial;

import java.util.List;

public class AccesoRapidoAdapter extends RecyclerView.Adapter<AccesoRapidoAdapter.ViewHolder> {
    private List<TurnoHistorial> items;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(TurnoHistorial turno);
    }

    public AccesoRapidoAdapter(List<TurnoHistorial> items, OnItemClickListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_acceso_rapido, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TurnoHistorial turno = items.get(position);
        holder.tvTramite.setText(turno.getTramite());
        holder.tvSucursal.setText(turno.getNombreSucursal());

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onItemClick(turno);
        });
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTramite, tvSucursal;

        ViewHolder(View itemView) {
            super(itemView);
            tvTramite = itemView.findViewById(R.id.ar_tvTramite);
            tvSucursal = itemView.findViewById(R.id.ar_tvSucursal);
        }
    }
}
