package com.damb.colacero.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.damb.colacero.R;

import java.util.List;

/**
 * Adapter para la lista de opciones de gestion del admin dashboard.
 * Cada item tiene: icono con fondo de color, nombre, descripcion y flecha.
 */
public class GestionAdapter extends RecyclerView.Adapter<GestionAdapter.GestionViewHolder> {

    // Modelo de cada opcion del menu de gestion
    public static class GestionItem {
        public final String titulo;
        public final String descripcion;
        public final int    iconoRes;
        public final int    colorFondoRes; // color de fondo del contenedor del icono

        public GestionItem(String titulo, String descripcion, int iconoRes, int colorFondoRes) {
            this.titulo        = titulo;
            this.descripcion   = descripcion;
            this.iconoRes      = iconoRes;
            this.colorFondoRes = colorFondoRes;
        }
    }

    // Callback al hacer clic en un item
    public interface OnGestionItemClickListener {
        void onItemClick(int posicion);
    }

    private final List<GestionItem>          items;
    private final OnGestionItemClickListener listener;

    public GestionAdapter(List<GestionItem> items, OnGestionItemClickListener listener) {
        this.items    = items;
        this.listener = listener;
    }

    // RecyclerView.Adapter overrides

    @NonNull
    @Override
    public GestionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_gestion_layout, parent, false);
        return new GestionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull GestionViewHolder holder, int position) {
        GestionItem item = items.get(position);
        holder.bind(item, position);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    // ViewHolder

    class GestionViewHolder extends RecyclerView.ViewHolder {

        private final FrameLayout fLayoutIconBg;
        private final ImageView   ivIconGestion;
        private final TextView    tvNombreGestion;
        private final TextView    tvDescripcionGestion;

        GestionViewHolder(@NonNull View itemView) {
            super(itemView);
            fLayoutIconBg       = itemView.findViewById(R.id.fLayoutIconBg);
            ivIconGestion       = itemView.findViewById(R.id.ivIconGestion);
            tvNombreGestion     = itemView.findViewById(R.id.tvNombreGestion);
            tvDescripcionGestion= itemView.findViewById(R.id.tvDescripcionGestion);
        }

        void bind(GestionItem item, int position) {
            tvNombreGestion.setText(item.titulo);
            tvDescripcionGestion.setText(item.descripcion);
            ivIconGestion.setImageResource(item.iconoRes);

            // Aplica color de fondo al contenedor del icono
            Context ctx = itemView.getContext();
            fLayoutIconBg.getBackground().setTint(
                    ContextCompat.getColor(ctx, item.colorFondoRes)
            );

            itemView.setOnClickListener(v -> listener.onItemClick(position));
        }
    }
}
