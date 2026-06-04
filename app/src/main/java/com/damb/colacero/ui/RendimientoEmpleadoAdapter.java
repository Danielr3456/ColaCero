package com.damb.colacero.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.damb.colacero.R;
import com.damb.colacero.network.dto.RendimientoEmpleado;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Adaptador para mostrar la lista de rendimiento de empleados en el dashboard de reportes.
 */
public class RendimientoEmpleadoAdapter extends RecyclerView.Adapter<RendimientoEmpleadoAdapter.ViewHolder> {

    private final List<RendimientoEmpleado> items = new ArrayList<>();

    /**
     * Actualiza la lista de datos del adaptador.
     */
    public void setData(List<RendimientoEmpleado> newItems) {
        this.items.clear();
        if (newItems != null) {
            this.items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reporte_empleado, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /**
     * ViewHolder para las filas del rendimiento de empleados.
     */
    static class ViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvNombre;
        private final TextView tvCaja;
        private final TextView tvTurnos;
        private final TextView tvTiempo;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreEmpleadoReporte);
            tvCaja   = itemView.findViewById(R.id.tvCajaEmpleadoReporte);
            tvTurnos = itemView.findViewById(R.id.tvTurnosAtendidosReporte);
            tvTiempo = itemView.findViewById(R.id.tvTiempoPromedioReporte);
        }

        public void bind(RendimientoEmpleado item) {
            tvNombre.setText(item.getNombre());
            tvCaja.setText("Caja: " + (item.getCajaNombre() != null ? item.getCajaNombre() : "--"));
            tvTurnos.setText(String.valueOf(item.getTurnosAtendidos()));
            tvTiempo.setText(String.format(Locale.getDefault(), "%.1f min", item.getPromedioAtencionMin()));
        }
    }
}
