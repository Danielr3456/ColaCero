package com.damb.colacero.ui;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.damb.colacero.R;
import com.damb.colacero.network.dto.Caja;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter para la lista de cajas en GestionCajasActivity.
 * Cada item expone tres acciones: cambiar estado, editar y eliminar.
 */
public class CajaAdapter extends RecyclerView.Adapter<CajaAdapter.CajaViewHolder> {

    //Callback de acciones

    public interface OnCajaActionListener {
        void onToggleEstado(Caja caja);
        void onEditar(Caja caja);
        void onEliminar(Caja caja);
    }

    private final List<Caja>            cajas    = new ArrayList<>();
    private final OnCajaActionListener  listener;

    public CajaAdapter(OnCajaActionListener listener) {
        this.listener = listener;
    }

    //Data binding

    public void setCajas(List<Caja> nuevaLista) {
        cajas.clear();
        if (nuevaLista != null) {
            cajas.addAll(nuevaLista);
        }
        notifyDataSetChanged();
    }

    public List<Caja> getCajas() {
        return cajas;
    }

    // RecyclerView.Adapter overrides

    @NonNull
    @Override
    public CajaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_caja, parent, false);
        return new CajaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CajaViewHolder holder, int position) {
        Caja caja = cajas.get(position);
        holder.bind(caja);
    }

    @Override
    public int getItemCount() {
        return cajas.size();
    }

    // ViewHolder

    class CajaViewHolder extends RecyclerView.ViewHolder {

        private final TextView    tvNombreCaja;
        private final TextView    tvIdCaja;
        private final TextView    tvBadgeEstado;
        private final ImageButton btnToggleEstado;
        private final ImageButton btnEditar;
        private final ImageButton btnEliminar;

        CajaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombreCaja    = itemView.findViewById(R.id.tvNombreCaja);
            tvIdCaja        = itemView.findViewById(R.id.tvIdCaja);
            tvBadgeEstado   = itemView.findViewById(R.id.tvBadgeEstado);
            btnToggleEstado = itemView.findViewById(R.id.btnToggleEstado);
            btnEditar       = itemView.findViewById(R.id.btnEditar);
            btnEliminar     = itemView.findViewById(R.id.btnEliminar);
        }

        void bind(Caja caja) {
            tvNombreCaja.setText(caja.getNombre());
            tvIdCaja.setText("ID: " + caja.getId());

            boolean activa = "ACTIVA".equalsIgnoreCase(caja.getEstado());

            // Badge de estado y botón toggle
            if (activa) {
                tvBadgeEstado.setText("Activa");
                tvBadgeEstado.setBackgroundResource(R.drawable.bg_badge_activa);
                tvBadgeEstado.setTextColor(Color.parseColor("#16A34A"));
                btnToggleEstado.setBackgroundResource(R.drawable.bg_btn_desactivar);
                btnToggleEstado.setImageResource(R.drawable.x);
            } else {
                tvBadgeEstado.setText("Inactiva");
                tvBadgeEstado.setBackgroundResource(R.drawable.bg_badge_inactiva);
                tvBadgeEstado.setTextColor(Color.parseColor("#9CA3AF"));
                btnToggleEstado.setBackgroundResource(R.drawable.bg_btn_activar);
                btnToggleEstado.setImageResource(android.R.drawable.ic_input_add);
            }

            // Texto del nombre en gris cuando esta inactiva
            tvNombreCaja.setAlpha(activa ? 1.0f : 0.5f);
            tvIdCaja.setAlpha(activa ? 1.0f : 0.5f);

            // Listeners
            btnToggleEstado.setOnClickListener(v -> listener.onToggleEstado(caja));
            btnEditar.setOnClickListener(v -> listener.onEditar(caja));
            btnEliminar.setOnClickListener(v -> listener.onEliminar(caja));
        }
    }
}
