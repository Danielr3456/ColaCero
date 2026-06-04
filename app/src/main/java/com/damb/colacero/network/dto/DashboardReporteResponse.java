package com.damb.colacero.network.dto;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * Contenedor principal de la respuesta del endpoint de reportes.
 */
public class DashboardReporteResponse {

    private ReporteKpis kpis;

    @SerializedName("afluencia_tramites")
    private List<AfluenciaTramite> afluenciaTramites;

    @SerializedName("rendimiento_empleados")
    private List<RendimientoEmpleado> rendimientoEmpleados;

    @SerializedName("cajas_estado")
    private List<CajaEstado> cajasEstado;

    public DashboardReporteResponse() {}

    public ReporteKpis getKpis() {
        return kpis;
    }

    public void setKpis(ReporteKpis kpis) {
        this.kpis = kpis;
    }

    public List<AfluenciaTramite> getAfluenciaTramites() {
        return afluenciaTramites;
    }

    public void setAfluenciaTramites(List<AfluenciaTramite> afluenciaTramites) {
        this.afluenciaTramites = afluenciaTramites;
    }

    public List<RendimientoEmpleado> getRendimientoEmpleados() {
        return rendimientoEmpleados;
    }

    public void setRendimientoEmpleados(List<RendimientoEmpleado> rendimientoEmpleados) {
        this.rendimientoEmpleados = rendimientoEmpleados;
    }

    public List<CajaEstado> getCajasEstado() {
        return cajasEstado;
    }

    public void setCajasEstado(List<CajaEstado> cajasEstado) {
        this.cajasEstado = cajasEstado;
    }
}
