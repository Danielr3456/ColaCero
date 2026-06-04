package com.damb.colacero.network.dto;

import com.google.gson.annotations.SerializedName;

/**
 * DTO que mapea la respuesta del endpoint GET /cajas/sucursal/:id.
 *
 * Campos que devuelve la API:
 * {
 *   "id": 1,
 *   "nombre": "Caja General",
 *   "id_sucursal": 2,
 *   "estado": "ACTIVA"
 * }
 */
public class Caja {

    private int    id;

    private String nombre;

    @SerializedName("id_sucursal")
    private int    idSucursal;

    private String estado;

    // Constructor vacio para Gson
    public Caja() {}

    // Constructor para crear nueva caja
    public Caja(String nombre, int idSucursal, String estado) {
        this.nombre     = nombre;
        this.idSucursal = idSucursal;
        this.estado     = estado;
    }

    // Getters
    public int    getId()         { return id; }
    public String getNombre()     { return nombre; }
    public int    getIdSucursal() { return idSucursal; }
    public String getEstado()     { return estado; }

    // Setters
    public void setId(int id)              { this.id = id; }
    public void setNombre(String nombre)   { this.nombre = nombre; }
    public void setEstado(String estado)   { this.estado = estado; }

    // El Spinner usa toString() para mostrar el texto del item en la lista.
    @Override
    public String toString() { return nombre != null ? nombre : ""; }
}
