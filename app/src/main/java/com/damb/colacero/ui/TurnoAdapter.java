package com.damb.colacero.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.damb.colacero.R;
import com.damb.colacero.network.dto.TurnoResponse;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.TimeZone;

/**
 * TurnoAdapter — muestra la cola de turnos en espera en el dashboard del empleado.
 *
 * Cada item muestra:
 *  - número de turno (badge)
 *  - nombre del trámite
 *  - nombre del cliente
 *  - tiempo en espera (calculado desde hora_inicio)
 */
public class TurnoAdapter extends RecyclerView.Adapter<TurnoAdapter.TurnoViewHolder> {

    public interface OnTurnoClickListener {
        void onTurnoClick(TurnoResponse turno);
    }

    private List<TurnoResponse> turnos = new ArrayList<>();
    private final OnTurnoClickListener listener;

    public TurnoAdapter(OnTurnoClickListener listener) {
        this.listener = listener;
    }

    // Datos

    public void setTurnos(List<TurnoResponse> nuevos) {
        this.turnos = nuevos != null ? nuevos : new ArrayList<>();
        notifyDataSetChanged();
    }

    public List<TurnoResponse> getTurnos() {
        return turnos;
    }

    // RecyclerView

    @NonNull
    @Override
    public TurnoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_turno, parent, false);
        return new TurnoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TurnoViewHolder holder, int position) {
        TurnoResponse turno = turnos.get(position);
        holder.bind(turno, listener);
    }

    @Override
    public int getItemCount() {
        return turnos.size();
    }

    // ViewHolder

    static class TurnoViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvNumeroTurno;
        private final TextView tvTramiteTurno;
        private final TextView tvClienteTurno;
        private final TextView tvEsperaTurno;

        TurnoViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNumeroTurno  = itemView.findViewById(R.id.tvNumeroTurno);
            tvTramiteTurno = itemView.findViewById(R.id.tvTramiteTurno);
            tvClienteTurno = itemView.findViewById(R.id.tvClienteTurno);
            tvEsperaTurno  = itemView.findViewById(R.id.tvEsperaTurno);
        }

        void bind(TurnoResponse turno, OnTurnoClickListener listener) {
            tvNumeroTurno.setText(turno.getNumeroTurno() != null ? turno.getNumeroTurno() : "—");
            tvTramiteTurno.setText(turno.getTramite()  != null ? turno.getTramite()  : "Trámite");
            tvClienteTurno.setText(turno.getCliente()  != null ? turno.getCliente()  : "Cliente");
            tvEsperaTurno.setText("En espera · " + calcularEspera(turno.getHoraInicio()));

            itemView.setOnClickListener(v -> listener.onTurnoClick(turno));
        }

        /**
         * Calcula cuánto tiempo lleva el turno esperando desde hora_inicio.
         * El backend devuelve ISO-8601 UTC, p.ej. "2024-01-15T10:30:00.000Z"
         */
        private String calcularEspera(String horaInicioStr) {
            if (horaInicioStr == null || horaInicioStr.isEmpty()) return "—";
            try {
                // Intentamos varios formatos que puede devolver PostgreSQL / el backend
                String[] formatos = {
                        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                        "yyyy-MM-dd'T'HH:mm:ss'Z'",
                        "yyyy-MM-dd HH:mm:ss"
                };
                Date horaInicio = null;
                for (String fmt : formatos) {
                    try {
                        SimpleDateFormat sdf = new SimpleDateFormat(fmt, Locale.getDefault());
                        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
                        horaInicio = sdf.parse(horaInicioStr);
                        break;
                    } catch (ParseException ignored) { /* intenta siguiente */ }
                }
                if (horaInicio == null) return "—";

                long diferenciaMs  = System.currentTimeMillis() - horaInicio.getTime();
                long minutos       = (diferenciaMs / 1000) / 60;
                if (minutos < 1)  return "< 1 min";
                if (minutos < 60) return minutos + " min";
                long horas = minutos / 60;
                long mins  = minutos % 60;
                return horas + "h " + mins + "min";
            } catch (Exception e) {
                return "—";
            }
        }
    }
}
