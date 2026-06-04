package com.damb.colacero.ui;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.damb.colacero.R;
import com.damb.colacero.network.dto.Empleado;

import java.util.ArrayList;
import java.util.List;

/**
 * Adapter para la lista de empleados en GestionEmpleadosActivity.
 * Cada item expone tres acciones: cambiar estado, editar y eliminar.
 */
public class EmpleadoAdapter extends RecyclerView.Adapter<EmpleadoAdapter.EmpleadoViewHolder> {

    public interface OnEmpleadoActionListener {
        void onToggleEstado(Empleado empleado);
        void onEditar(Empleado empleado);
        void onEliminar(Empleado empleado);
    }

    private final List<Empleado> empleados = new ArrayList<>();
    private final OnEmpleadoActionListener listener;

    public EmpleadoAdapter(OnEmpleadoActionListener listener) {
        this.listener = listener;
    }

    public void setEmpleados(List<Empleado> nuevaLista) {
        empleados.clear();
        if (nuevaLista != null) {
            empleados.addAll(nuevaLista);
        }
        notifyDataSetChanged();
    }

    public List<Empleado> getEmpleados() {
        return empleados;
    }

    @NonNull
    @Override
    public EmpleadoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_empleado, parent, false);
        return new EmpleadoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull EmpleadoViewHolder holder, int position) {
        Empleado empleado = empleados.get(position);
        holder.bind(empleado);
    }

    @Override
    public int getItemCount() {
        return empleados.size();
    }

    class EmpleadoViewHolder extends RecyclerView.ViewHolder {

        private final TextView tvNombreEmpleado;
        private final TextView tvEmailEmpleado;
        private final TextView tvCajaAsignada;
        private final TextView tvBadgeEstado;
        private final ImageButton btnToggleEstado;
        private final ImageButton btnEditar;
        private final ImageButton btnEliminar;

        EmpleadoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombreEmpleado = itemView.findViewById(R.id.tvNombreEmpleado);
            tvEmailEmpleado = itemView.findViewById(R.id.tvEmailEmpleado);
            tvCajaAsignada = itemView.findViewById(R.id.tvCajaAsignada);
            tvBadgeEstado = itemView.findViewById(R.id.tvBadgeEstadoEmpleado);
            btnToggleEstado = itemView.findViewById(R.id.btnToggleEstadoEmpleado);
            btnEditar = itemView.findViewById(R.id.btnEditarEmpleado);
            btnEliminar = itemView.findViewById(R.id.btnEliminarEmpleado);
        }

        void bind(Empleado empleado) {
            tvNombreEmpleado.setText(empleado.getNombre());
            tvEmailEmpleado.setText(empleado.getEmail());

            if (empleado.getCajaNombre() != null && !empleado.getCajaNombre().isEmpty()) {
                tvCajaAsignada.setText("Caja: " + empleado.getCajaNombre());
                tvCajaAsignada.setVisibility(View.VISIBLE);
            } else {
                tvCajaAsignada.setText("Caja: Sin asignar");
            }

            boolean activo = "ACTIVO".equalsIgnoreCase(empleado.getEstado());

            if (activo) {
                tvBadgeEstado.setText("Activo");
                tvBadgeEstado.setBackgroundResource(R.drawable.bg_badge_activa);
                tvBadgeEstado.setTextColor(Color.parseColor("#16A34A"));
                btnToggleEstado.setBackgroundResource(R.drawable.bg_btn_desactivar);
                btnToggleEstado.setImageResource(R.drawable.x);
            } else {
                tvBadgeEstado.setText("Inactivo");
                tvBadgeEstado.setBackgroundResource(R.drawable.bg_badge_inactiva);
                tvBadgeEstado.setTextColor(Color.parseColor("#9CA3AF"));
                btnToggleEstado.setBackgroundResource(R.drawable.bg_btn_activar);
                btnToggleEstado.setImageResource(android.R.drawable.ic_input_add);
            }

            tvNombreEmpleado.setAlpha(activo ? 1.0f : 0.5f);
            tvEmailEmpleado.setAlpha(activo ? 1.0f : 0.5f);
            tvCajaAsignada.setAlpha(activo ? 1.0f : 0.5f);

            btnToggleEstado.setOnClickListener(v -> listener.onToggleEstado(empleado));
            btnEditar.setOnClickListener(v -> listener.onEditar(empleado));
            btnEliminar.setOnClickListener(v -> listener.onEliminar(empleado));
        }
    }
}
