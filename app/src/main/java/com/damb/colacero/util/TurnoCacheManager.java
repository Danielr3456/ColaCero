package com.damb.colacero.util;

import android.content.Context;
import android.content.SharedPreferences;

import com.damb.colacero.network.dto.TurnoResponse;

/**
 * Capa de seguridad / Utilidad para manejar el almacenamiento local del turno activo.
 * Usa SharedPreferences y evita código quemado (hardcoded strings) usando constantes.
 */
public class TurnoCacheManager {

    private static final String PREF_NAME = "ColaCeroPrefs";
    
    // Constantes de seguridad para las llaves
    private static final String KEY_TURNO_ID = "turno_id";
    private static final String KEY_NUMERO_TURNO = "numero_turno";
    private static final String KEY_ESTADO = "estado";
    private static final String KEY_HORA_INICIO = "hora_inicio";
    
    // Opcionales para mejor UI offline
    private static final String KEY_TRAMITE_NOMBRE = "tramite_nombre";

    private final SharedPreferences prefs;

    public TurnoCacheManager(Context context) {
        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    /**
     * Guarda el turno activo en el caché local.
     */
    public void guardarTurnoActivo(TurnoResponse turno, String nombreTramite) {
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(KEY_TURNO_ID, turno.getId());
        editor.putString(KEY_NUMERO_TURNO, turno.getNumeroTurno());
        editor.putString(KEY_ESTADO, turno.getEstado());
        editor.putString(KEY_HORA_INICIO, turno.getHoraInicio());
        if (nombreTramite != null) {
            editor.putString(KEY_TRAMITE_NOMBRE, nombreTramite);
        }
        editor.apply();
    }

    /**
     * Limpia el turno del caché (ej. cuando se finaliza).
     */
    public void limpiarTurnoActivo() {
        prefs.edit()
            .remove(KEY_TURNO_ID)
            .remove(KEY_NUMERO_TURNO)
            .remove(KEY_ESTADO)
            .remove(KEY_HORA_INICIO)
            .remove(KEY_TRAMITE_NOMBRE)
            .apply();
    }

    /**
     * Retorna si hay un turno activo en caché.
     */
    public boolean hayTurnoActivo() {
        return prefs.contains(KEY_TURNO_ID);
    }

    // Getters para la UI
    
    public String getNumeroTurno() {
        return prefs.getString(KEY_NUMERO_TURNO, "--");
    }

    public String getEstado() {
        return prefs.getString(KEY_ESTADO, "esperando");
    }

    public String getTramiteNombre() {
        return prefs.getString(KEY_TRAMITE_NOMBRE, "Trámite pendiente");
    }
}
