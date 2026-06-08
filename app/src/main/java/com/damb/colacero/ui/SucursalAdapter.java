package com.damb.colacero.ui;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.google.android.material.card.MaterialCardView;
import com.damb.colacero.R;
import com.damb.colacero.network.dto.Sucursal;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adapter para el RecyclerView de sucursales en MainActivity.
 * Reutiliza item_tramite.xml (la tarjeta con barra de acento lateral).
 *
 * Nota: el botón "Turno" de item_tramite.xml se oculta aquí porque
 * en esta pantalla el click es en toda la tarjeta.
 */
public class SucursalAdapter extends RecyclerView.Adapter<SucursalAdapter.SucursalViewHolder> {

    // ─── Colores de acento rotativo ───────────────────────────────────────────
    private static final int[] ACCENT_COLORS = {
            R.color.accent_0, R.color.accent_1, R.color.accent_2,
            R.color.accent_3, R.color.accent_4, R.color.accent_5
    };
    private static final int[] ACCENT_BG_COLORS = {
            R.color.accent_bg_0, R.color.accent_bg_1, R.color.accent_bg_2,
            R.color.accent_bg_3, R.color.accent_bg_4, R.color.accent_bg_5
    };
    private static final String[] INICIALES_COLORES = {"🏦", "🏛️", "⚖️", "🏢", "🏪", "🏬"};

    // ─── Callback de click ────────────────────────────────────────────────────
    public interface OnSucursalClickListener {
        void onSucursalClick(Sucursal sucursal);
    }

    private final List<Sucursal>          sucursales = new ArrayList<>();
    private final List<Sucursal> sucursalesOriginales = new ArrayList<>();
    private final OnSucursalClickListener listener;

    public SucursalAdapter(OnSucursalClickListener listener) {
        this.listener = listener;
    }

    /** Actualiza la lista completa y notifica al RecyclerView. */
    public void setSucursales(List<Sucursal> nuevaLista) {

        sucursales.clear();
        sucursalesOriginales.clear();

        if (nuevaLista != null) {
            sucursales.addAll(nuevaLista);
            sucursalesOriginales.addAll(nuevaLista);
        }

        notifyDataSetChanged();
    }

    // ─── Inflate ──────────────────────────────────────────────────────────────
    @NonNull
    @Override
    public SucursalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Reutiliza el mismo item_tramite.xml — solo ocultamos el botón "Turno"
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_tramite, parent, false);
        return new SucursalViewHolder(view);
    }

    // ─── Bind ─────────────────────────────────────────────────────────────────
    @Override
    public void onBindViewHolder(@NonNull SucursalViewHolder holder, int position) {
        Sucursal sucursal = sucursales.get(position);
        int colorIdx      = position % ACCENT_COLORS.length;

        // Texto principal: nombre de la sucursal
        holder.tvNombre.setText(sucursal.getNombre());

        // Subtexto: ubicación + coordenadas aproximadas
        holder.tvMeta.setText(sucursal.getUbicacion() != null
                ? sucursal.getUbicacion()
                : "Lat: " + sucursal.getLatitud() + ", Lng: " + sucursal.getLongitud());

        // Logo desde Cloudinary si existe, sino mostrar ícono de inicial
        String logoUrl = sucursal.getLogoUrl();
        if (logoUrl != null && !logoUrl.isEmpty() && holder.ivIconoLogo != null) {
            holder.ivIconoLogo.setVisibility(View.VISIBLE);
            holder.tvIcono.setVisibility(View.GONE);
            Glide.with(holder.itemView.getContext())
                    .load(logoUrl)
                    .transform(new CircleCrop())
                    .placeholder(R.drawable.bg_logo_circle)
                    .into(holder.ivIconoLogo);
        } else {
            if (holder.ivIconoLogo != null) {
                holder.ivIconoLogo.setVisibility(View.GONE);
            }
            holder.tvIcono.setVisibility(View.VISIBLE);
            holder.tvIcono.setText(INICIALES_COLORES[position % INICIALES_COLORES.length]);
        }

        // ─── Colores de acento ────────────────────────────────────────────────
        int accentColor   = ContextCompat.getColor(holder.itemView.getContext(), ACCENT_COLORS[colorIdx]);
        int accentBgColor = ContextCompat.getColor(holder.itemView.getContext(), ACCENT_BG_COLORS[colorIdx]);

        holder.viewAccentBar.setBackgroundColor(accentColor);
        holder.tvIcono.setBackgroundTintList(ColorStateList.valueOf(accentBgColor));

        // Ocultar el botón "Turno" — aquí el click es en la tarjeta completa
        holder.btnTurno.setVisibility(View.GONE);

        // ─── Click en toda la tarjeta ──────────────────────────────────────
        holder.itemView.setOnClickListener(v -> listener.onSucursalClick(sucursal));
    }

    @Override
    public int getItemCount() { return sucursales.size(); }

    // ─── ViewHolder ───────────────────────────────────────────────────────────
    static class SucursalViewHolder extends RecyclerView.ViewHolder {
        View     viewAccentBar;
        TextView tvIcono;
        TextView tvNombre;
        TextView tvMeta;
        View     btnTurno; // View genérico para poder ocultarlo
        android.widget.ImageView ivIconoLogo;

        SucursalViewHolder(@NonNull View itemView) {
            super(itemView);
            viewAccentBar = itemView.findViewById(R.id.viewAccentBar);
            tvIcono       = itemView.findViewById(R.id.tvIconoTramite);
            tvNombre      = itemView.findViewById(R.id.tvNombreTramite);
            tvMeta        = itemView.findViewById(R.id.tvMetaTramite);
            btnTurno      = itemView.findViewById(R.id.btnPedirTurno);
            ivIconoLogo   = itemView.findViewById(R.id.ivIconoLogo);
        }
    }

    public void filtrar(String texto) {
        sucursales.clear();
        if (texto == null || texto.trim().isEmpty()) {
            sucursales.addAll(sucursalesOriginales);
        } else {
            texto = texto.toLowerCase(Locale.ROOT).trim();
            for (Sucursal sucursal : sucursalesOriginales) {
                boolean matchNombre = sucursal.getNombre() != null &&
                        sucursal.getNombre().toLowerCase(Locale.ROOT).contains(texto);
                boolean matchUbicacion = sucursal.getUbicacion() != null &&
                        sucursal.getUbicacion().toLowerCase(Locale.ROOT).contains(texto);
                
                if (matchNombre || matchUbicacion) {
                    sucursales.add(sucursal);
                }
            }
        }
        notifyDataSetChanged();
    }
}
