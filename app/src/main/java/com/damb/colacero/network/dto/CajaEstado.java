package com.damb.colacero.network.dto;

import com.google.gson.annotations.SerializedName;

/**
 * DTO que representa el estado en vivo de una caja y su turno activo.
 */
public class CajaEstado {

    private int id;
    private String nombre;
    private String estado;

    @SerializedName("turno_activo")
    private String turnoActivo;

    public CajaEstado() {}

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getTurnoActivo() {
        return turnoActivo;
    }

    public void setTurnoActivo(String turnoActivo) {
        this.turnoActivo = turnoActivo;
    }
}
