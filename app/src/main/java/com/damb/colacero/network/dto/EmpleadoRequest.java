package com.damb.colacero.network.dto;

import com.google.gson.annotations.SerializedName;

public class EmpleadoRequest {
    private String nombre;
    private String email;

    @SerializedName("id_caja")
    private Integer idCaja;

    @SerializedName("id_sucursal")
    private Integer idSucursal;

    private String estado;

    public EmpleadoRequest(String nombre, String email, Integer idCaja, Integer idSucursal, String estado) {
        this.nombre = nombre;
        this.email = email;
        this.idCaja = idCaja;
        this.idSucursal = idSucursal;
        this.estado = estado;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public Integer getIdCaja() { return idCaja; }
    public void setIdCaja(Integer idCaja) { this.idCaja = idCaja; }

    public Integer getIdSucursal() { return idSucursal; }
    public void setIdSucursal(Integer idSucursal) { this.idSucursal = idSucursal; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
