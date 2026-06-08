package com.damb.colacero.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.damb.colacero.network.dto.TurnoHistorial;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class HistorialManager {
    private static final String PREF_NAME = "ColaCeroHistorial";
    private static final String KEY_HISTORIAL = "historial_turnos";
    private SharedPreferences prefs;
    private Gson gson;

    public HistorialManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        gson = new Gson();
    }

    public void guardarTurno(TurnoHistorial nuevoTurno) {
        List<TurnoHistorial> historial = obtenerHistorialCompleto();
        
        // Evitar duplicados exactos o actualizar estado si es el mismo numero de turno
        boolean actualizado = false;
        for (int i = 0; i < historial.size(); i++) {
            if (historial.get(i).getNumeroTurno().equals(nuevoTurno.getNumeroTurno())) {
                historial.set(i, nuevoTurno);
                actualizado = true;
                break;
            }
        }
        
        if (!actualizado) {
            historial.add(0, nuevoTurno); // Agregar al principio (más reciente)
        }
        
        // Guardar lista actualizada
        String json = gson.toJson(historial);
        prefs.edit().putString(KEY_HISTORIAL, json).apply();
    }

    public List<TurnoHistorial> obtenerHistorialCompleto() {
        String json = prefs.getString(KEY_HISTORIAL, null);
        if (json == null) {
            return new ArrayList<>();
        }
        Type type = new TypeToken<ArrayList<TurnoHistorial>>() {}.getType();
        return gson.fromJson(json, type);
    }

    public List<TurnoHistorial> obtenerUltimosTresAccesosRapidos() {
        List<TurnoHistorial> completo = obtenerHistorialCompleto();
        List<TurnoHistorial> accesosRapidos = new ArrayList<>();
        List<String> sucursalesVistas = new ArrayList<>(); // Para evitar repetir la misma sucursal/tramite

        for (TurnoHistorial turno : completo) {
            String key = turno.getIdSucursal() + "-" + turno.getTramite();
            if (!sucursalesVistas.contains(key)) {
                accesosRapidos.add(turno);
                sucursalesVistas.add(key);
            }
            if (accesosRapidos.size() == 3) {
                break;
            }
        }
        return accesosRapidos;
    }

    public void guardarHistorialCompleto(List<TurnoHistorial> lista) {
        String json = gson.toJson(lista);
        prefs.edit().putString(KEY_HISTORIAL, json).apply();
    }
}
