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

public class HistorialAdapter extends RecyclerView.Adapter<HistorialAdapter.ViewHolder> {
    private List<TurnoHistorial> turnos;

    public HistorialAdapter(List<TurnoHistorial> turnos) {
        this.turnos = turnos;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_historial, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TurnoHistorial turno = turnos.get(position);
        holder.tvSucursal.setText(turno.getNombreSucursal());
        holder.tvTramite.setText(turno.getTramite());
        holder.tvFecha.setText(turno.getFecha());
        holder.tvNumeroTurno.setText(turno.getNumeroTurno());
        
        String estado = turno.getEstado();
        holder.tvEstado.setText(estado != null && !estado.isEmpty() ? estado.substring(0, 1).toUpperCase() + estado.substring(1) : "");
        
        // Color badge dependiendo del estado
        if ("cancelado".equalsIgnoreCase(estado) || "finalizado".equalsIgnoreCase(estado)) {
            holder.tvEstado.setBackgroundResource(R.drawable.bg_badge_cerrada);
        } else {
            holder.tvEstado.setBackgroundResource(R.drawable.bg_badge_abierta);
        }
    }

    @Override
    public int getItemCount() {
        return turnos != null ? turnos.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvSucursal, tvTramite, tvFecha, tvNumeroTurno, tvEstado;

        ViewHolder(View itemView) {
            super(itemView);
            tvSucursal = itemView.findViewById(R.id.ih_tvNombreSucursal);
            tvTramite = itemView.findViewById(R.id.ih_tvTramite);
            tvFecha = itemView.findViewById(R.id.ih_tvFecha);
            tvNumeroTurno = itemView.findViewById(R.id.ih_tvNumeroTurno);
            tvEstado = itemView.findViewById(R.id.ih_tvEstado);
        }
    }
}
