package com.damb.colacero.network.dto;

import com.google.gson.annotations.SerializedName;

/**
 * DTO que representa las estadisticas de rendimiento de un empleado hoy.
 */
public class RendimientoEmpleado {

    private String nombre;

    @SerializedName("firebase_uid")
    private String firebaseUid;

    @SerializedName("caja_nombre")
    private String cajaNombre;

    @SerializedName("turnos_atendidos")
    private int turnosAtendidos;

    @SerializedName("promedio_atencion_min")
    private double promedioAtencionMin;

    public RendimientoEmpleado() {}

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getFirebaseUid() {
        return firebaseUid;
    }

    public void setFirebaseUid(String firebaseUid) {
        this.firebaseUid = firebaseUid;
    }

    public String getCajaNombre() {
        return cajaNombre;
    }

    public void setCajaNombre(String cajaNombre) {
        this.cajaNombre = cajaNombre;
    }

    public int getTurnosAtendidos() {
        return turnosAtendidos;
    }

    public void setTurnosAtendidos(int turnosAtendidos) {
        this.turnosAtendidos = turnosAtendidos;
    }

    public double getPromedioAtencionMin() {
        return promedioAtencionMin;
    }

    public void setPromedioAtencionMin(double promedioAtencionMin) {
        this.promedioAtencionMin = promedioAtencionMin;
    }
}
