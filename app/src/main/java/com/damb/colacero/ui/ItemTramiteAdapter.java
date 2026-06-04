package com.damb.colacero.ui;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.damb.colacero.R;
import com.damb.colacero.network.dto.Tramite;
import androidx.annotation.NonNull;
import java.util.ArrayList;
import java.util.List;

public class ItemTramiteAdapter extends RecyclerView.Adapter<ItemTramiteAdapter.TramiteGestionViewHolder> {

    //Callback de acciones
    public interface OnTramiteActionListener {
        void onToggleEstado(Tramite tramite);
        void onEditar(Tramite tramite);
        void onEliminar(Tramite tramite);
    }

    private final List<Tramite> tramites    = new ArrayList<>();
    private final OnTramiteActionListener  listener;

    public ItemTramiteAdapter(OnTramiteActionListener listener) {
        this.listener = listener;
    }

    //Data biding
    public void setTramites(List<Tramite> nuevaLista) {
        tramites.clear();
        if (nuevaLista != null) {
            tramites.addAll(nuevaLista);
        }
        notifyDataSetChanged();
    }

    public List<Tramite> getTramites() {
        return tramites;
    }

    //Recyclerview.Adapter overrides
    @NonNull
    @Override
    public TramiteGestionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_gestion_tramite, parent, false);
        return new TramiteGestionViewHolder(view);
    }

    public void onBindViewHolder(@NonNull TramiteGestionViewHolder holder, int position) {
        Tramite tramite = tramites.get(position);
        holder.bind(tramite);
    }

    @Override
    public int getItemCount() {
        return tramites.size();
    }

    class TramiteGestionViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvNombreTramite;
        private final TextView tvIdTramite;
        private final TextView tvBadgeEstado;
        private final ImageButton btnToggleEstado;
        private final ImageButton btnEditar;
        private final ImageButton btnEliminar;

        TramiteGestionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombreTramite = itemView.findViewById(R.id.tvNombreTramite);
            tvIdTramite     = itemView.findViewById(R.id.tvIdTramite);
            tvBadgeEstado   = itemView.findViewById(R.id.tvBadgeEstado);
            btnToggleEstado = itemView.findViewById(R.id.btnToggleEstado);
            btnEditar       = itemView.findViewById(R.id.btnEditar);
            btnEliminar     = itemView.findViewById(R.id.btnEliminar);
        }

        void bind(Tramite tramite) {
            // Nombre del trámite
            tvNombreTramite.setText(tramite.getNombre());

            // ID + prefijo como subtítulo
            // Tramite no tiene campo 'estado' en la API actual, así que mostramos
            // el prefijo como info secundaria igual que TramiteAdapter.
            tvIdTramite.setText("Prefijo: " + tramite.getPrefijo() + "  •  ID: " + tramite.getId());

            // Badge de estado
            // La API actual no devuelve un campo 'estado' para trámites.
            // Se muestra "Activo" por defecto hasta que el backend lo soporte.
            tvBadgeEstado.setText("Activo");
            tvBadgeEstado.setBackgroundResource(R.drawable.bg_badge_activa);

            // Botones de acción
            btnToggleEstado.setOnClickListener(v -> listener.onToggleEstado(tramite));
            btnEditar.setOnClickListener(v -> listener.onEditar(tramite));
            btnEliminar.setOnClickListener(v -> listener.onEliminar(tramite));
        }

    }
}
