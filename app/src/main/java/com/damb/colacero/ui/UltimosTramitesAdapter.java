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
import android.widget.ImageView;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;

/**
 * Adaptador para mostrar los ultimos tramites realizados por el cliente
 * utilizando la tarjeta de diseno de sucursales/tramites favoritos.
 */
public class UltimosTramitesAdapter extends RecyclerView.Adapter<UltimosTramitesAdapter.ViewHolder> {

    private final List<TurnoHistorial> turnos;
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(TurnoHistorial turno);
    }

    public UltimosTramitesAdapter(List<TurnoHistorial> turnos, OnItemClickListener listener) {
        this.turnos = turnos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sucursal_favorita, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TurnoHistorial turno = turnos.get(position);

        // Vincular los textos basicos
        holder.tvInstitucion.setText(turno.getNombreSucursal());
        holder.tvNombreSucursal.setText(turno.getTramite() + " - " + turno.getFecha());
        holder.tvTiempoEspera.setText(turno.getNumeroTurno());

        // Configurar estado en el badge
        String estado = turno.getEstado();
        if (estado != null && !estado.isEmpty()) {
            holder.tvEstadoBadge.setText(estado.substring(0, 1).toUpperCase() + estado.substring(1).toLowerCase());
        } else {
            holder.tvEstadoBadge.setText("");
        }

        // Color del badge segun el estado
        if ("cancelado".equalsIgnoreCase(estado) || "finalizado".equalsIgnoreCase(estado)) {
            holder.tvEstadoBadge.setBackgroundResource(R.drawable.bg_badge_cerrada);
        } else {
            holder.tvEstadoBadge.setBackgroundResource(R.drawable.bg_badge_abierta);
        }

        // Configurar las iniciales o el logo en el circulo de la izquierda
        String logoUrl = turno.getLogoUrl();
        if (logoUrl != null && !logoUrl.isEmpty() && holder.ivLogo != null) {
            holder.ivLogo.setVisibility(View.VISIBLE);
            holder.tvIniciales.setVisibility(View.GONE);
            Glide.with(holder.itemView.getContext())
                    .load(logoUrl)
                    .transform(new CircleCrop())
                    .placeholder(R.drawable.bg_logo_circle)
                    .into(holder.ivLogo);
        } else {
            if (holder.ivLogo != null) {
                holder.ivLogo.setVisibility(View.GONE);
            }
            holder.tvIniciales.setVisibility(View.VISIBLE);
            String nombre = turno.getNombreSucursal();
            if (nombre != null && !nombre.trim().isEmpty()) {
                String iniciales = "";
                String[] partes = nombre.trim().split("\\s+");
                if (partes.length > 0 && !partes[0].isEmpty()) {
                    iniciales += partes[0].substring(0, 1).toUpperCase();
                }
                if (partes.length > 1 && !partes[1].isEmpty()) {
                    iniciales += partes[1].substring(0, 1).toUpperCase();
                }
                holder.tvIniciales.setText(iniciales);
            } else {
                holder.tvIniciales.setText("CC");
            }
        }

        // Configurar click
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(turno);
            }
        });
    }

    @Override
    public int getItemCount() {
        return turnos != null ? turnos.size() : 0;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvIniciales;
        TextView tvInstitucion;
        TextView tvNombreSucursal;
        TextView tvEstadoBadge;
        TextView tvTiempoEspera;
        ImageView ivLogo;

        ViewHolder(View itemView) {
            super(itemView);
            tvIniciales = itemView.findViewById(R.id.tvIniciales);
            tvInstitucion = itemView.findViewById(R.id.tvInstitucion);
            tvNombreSucursal = itemView.findViewById(R.id.tvNombreSucursal);
            tvEstadoBadge = itemView.findViewById(R.id.tvEstadoBadge);
            tvTiempoEspera = itemView.findViewById(R.id.tvTiempoEspera);
            ivLogo = itemView.findViewById(R.id.ivLogo);
        }
    }
}
