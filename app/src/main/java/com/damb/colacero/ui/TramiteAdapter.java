package com.damb.colacero.ui;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.graphics.drawable.GradientDrawable;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.damb.colacero.R;
import com.damb.colacero.network.dto.Tramite;

import java.util.List;

public class TramiteAdapter extends RecyclerView.Adapter<TramiteAdapter.TramiteViewHolder> {
    //Colores de acento por posicion (cada 6 se reinicia)
    private static final int[] ACCENT_COLORS = {
            R.color.accent_0,
            R.color.accent_1,
            R.color.accent_2,
            R.color.accent_3,
            R.color.accent_4,
            R.color.accent_5
    };

    private static final int[] ACCENT_BG_COLORS = {
            R.color.accent_bg_0,
            R.color.accent_bg_1,
            R.color.accent_bg_2,
            R.color.accent_bg_3,
            R.color.accent_bg_4,
            R.color.accent_bg_5
    };

    //INTERFAZ CALLBACK > La activity recibe que tramite se puls[o
    public interface OnPedirTurnoListener {
        void onPedirTurno(Tramite tramite);
    }

    private final List<Tramite> tramites;
    private final OnPedirTurnoListener listener;
    private int posicionDeshabilitada = -1;

    public TramiteAdapter(List<Tramite> tramites, OnPedirTurnoListener listener) {
        this.tramites = tramites;
        this.listener = listener;
    }

    public void setItemCargando(int posicion, boolean cargando) {
        posicionDeshabilitada = cargando ? posicion : -1;
        notifyDataSetChanged();
    }

    //INFLATE
    @NonNull
    @Override
    public TramiteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tramite, parent, false);
        return new TramiteViewHolder(itemView);
    }

    //BIND
    public void onBindViewHolder(@NonNull TramiteViewHolder holder, int position) {
        Tramite tramite = tramites.get(position);
        int colorIdx = position % ACCENT_COLORS.length;

        //Nombre
        holder.tvNombre.setText(tramite.getNombre());

        //Meta : como la API actual no devuelve nada solo se muestra el prefijo
        // Cuando terminemos el backend pa que envie los datos, actualizare el Tramite.java y usarlos aca

        holder.tvMeta.setText("Prefijo: " + tramite.getPrefijo());

        // ─── Colores de acento ────────────────────────────────────────────────
        int accentColor = ContextCompat.getColor(holder.itemView.getContext(), ACCENT_COLORS[colorIdx]);
        int accentBgColor = ContextCompat.getColor(holder.itemView.getContext(), ACCENT_BG_COLORS[colorIdx]);

        // Barra lateral
        holder.viewAccentBar.setBackgroundColor(accentColor);

        // Fondo del ícono (modificamos el drawable en runtime)
        GradientDrawable iconBg = (GradientDrawable)
                ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.bg_tramite_icon);
        if (iconBg != null) {
            iconBg = (GradientDrawable) iconBg.mutate();
            iconBg.setColor(accentBgColor);
        }

        //Color del boton "turno"
        holder.btnTurno.setBackgroundTintList(ColorStateList.valueOf(accentColor));

        //Estado del boton
        boolean estaDeshabilitado = posicionDeshabilitada == position;
        holder.btnTurno.setEnabled(!estaDeshabilitado);
        holder.btnTurno.setText(estaDeshabilitado ? "..." : "Turno");

        // ─── Click ────────────────────────────────────────────────────────────
        holder.btnTurno.setOnClickListener(v -> listener.onPedirTurno(tramite));
    }

    @Override
    public int getItemCount() {
        return tramites.size();
    }

    // ─── ViewHolder ───────────────────────────────────────────────────────────
    static class TramiteViewHolder extends RecyclerView.ViewHolder {
        View viewAccentBar;
        TextView tvNombre;
        TextView tvMeta;
        Button btnTurno;

        TramiteViewHolder(@NonNull View itemView) {
            super(itemView);
            viewAccentBar = itemView.findViewById(R.id.viewAccentBar);
            tvNombre = itemView.findViewById(R.id.tvNombreTramite);
            tvMeta = itemView.findViewById(R.id.tvMetaTramite);
            btnTurno = itemView.findViewById(R.id.btnPedirTurno);
        }
    }

}
