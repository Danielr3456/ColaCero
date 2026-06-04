package com.damb.colacero.network.dto;

/**
 * DTO que representa la afluencia de turnos por tipo de tramite.
 */
public class AfluenciaTramite {

    private String tramite;
    private int cantidad;

    public AfluenciaTramite() {}

    public String getTramite() {
        return tramite;
    }

    public void setTramite(String tramite) {
        this.tramite = tramite;
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }
}
