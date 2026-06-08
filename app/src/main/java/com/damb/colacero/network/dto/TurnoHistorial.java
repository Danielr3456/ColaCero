package com.damb.colacero.network.dto;

public class TurnoHistorial {
    private int idSucursal;
    private String nombreSucursal;
    private String tramite;
    private String fecha;
    private String numeroTurno;
    private String estado;
    private String logoUrl;

    public TurnoHistorial(int idSucursal, String nombreSucursal, String tramite, String fecha, String numeroTurno, String estado) {
        this.idSucursal = idSucursal;
        this.nombreSucursal = nombreSucursal;
        this.tramite = tramite;
        this.fecha = fecha;
        this.numeroTurno = numeroTurno;
        this.estado = estado;
    }

    public TurnoHistorial(int idSucursal, String nombreSucursal, String tramite, String fecha, String numeroTurno, String estado, String logoUrl) {
        this.idSucursal = idSucursal;
        this.nombreSucursal = nombreSucursal;
        this.tramite = tramite;
        this.fecha = fecha;
        this.numeroTurno = numeroTurno;
        this.estado = estado;
        this.logoUrl = logoUrl;
    }

    public int     getIdSucursal() { return idSucursal; }
    public String getNombreSucursal() { return nombreSucursal; }
    public String getTramite() { return tramite; }
    public String getFecha() { return fecha; }
    public String getNumeroTurno() { return numeroTurno; }
    public String getEstado() { return estado; }
    public String getLogoUrl() { return logoUrl; }
    public void   setLogoUrl(String logoUrl) { this.logoUrl = logoUrl; }
}
