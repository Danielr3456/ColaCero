package com.damb.colacero.network.dto;

import com.google.gson.annotations.SerializedName;

/**
 * DTO que representa los KPIs principales de la sucursal.
 */
public class ReporteKpis {

    @SerializedName("total_hoy")
    private int totalHoy;

    @SerializedName("cancelados_hoy")
    private int canceladosHoy;

    @SerializedName("en_espera_ahora")
    private int enEsperaAhora;

    @SerializedName("empleados_activos")
    private int empleadosActivos;

    public ReporteKpis() {}

    public int getTotalHoy() {
        return totalHoy;
    }

    public void setTotalHoy(int totalHoy) {
        this.totalHoy = totalHoy;
    }

    public int getCanceladosHoy() {
        return canceladosHoy;
    }

    public void setCanceladosHoy(int canceladosHoy) {
        this.canceladosHoy = canceladosHoy;
    }

    public int getEnEsperaAhora() {
        return enEsperaAhora;
    }

    public void setEnEsperaAhora(int enEsperaAhora) {
        this.enEsperaAhora = enEsperaAhora;
    }

    public int getEmpleadosActivos() {
        return empleadosActivos;
    }

    public void setEmpleadosActivos(int empleadosActivos) {
        this.empleadosActivos = empleadosActivos;
    }
}
