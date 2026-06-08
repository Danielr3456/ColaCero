package com.damb.colacero.network.dto;

import com.google.gson.annotations.SerializedName;

/**
 * DTO que mapea la respuesta del endpoint GET /sucursales y GET /sucursales/:id.
 */
public class Sucursal {

    private int    id;
    private String nombre;
    private String ubicacion;
    private double latitud;
    private double longitud;

    @SerializedName("hora_apertura")
    private String horaApertura;

    @SerializedName("hora_cierre")
    private String horaCierre;

    @SerializedName("dias_atencion")
    private String diasAtencion;

    @SerializedName("logo_url")
    private String logoUrl;

    private String telefono;

    @SerializedName("estado_sucursal")
    private String estadoSucursal;

    // ─── Getters ──────────────────────────────────────────────────────────────
    public int    getId()           { return id; }
    public String getNombre()       { return nombre; }
    public String getUbicacion()    { return ubicacion; }
    public double getLatitud()      { return latitud; }
    public double getLongitud()     { return longitud; }
    public String getHoraApertura() { return horaApertura; }
    public String getHoraCierre()   { return horaCierre; }
    public String getDiasAtencion() { return diasAtencion; }
    public String getLogoUrl()      { return logoUrl; }
    public String getTelefono()     { return telefono; }
    public String getEstadoSucursal() { return estadoSucursal; }
}
