package com.damb.colacero.network.dto;

import com.google.gson.annotations.SerializedName;

/**
 * DTO para crear o actualizar una caja.
 *
 * Body enviado al API:
 * {
 *   "nombre": "Caja General",
 *   "id_sucursal": 2,
 *   "estado": "ACTIVA"
 * }
 */
public class CajaRequest {

    private final String nombre;

    @SerializedName("id_sucursal")
    private final int    idSucursal;

    private final String estado;

    public CajaRequest(String nombre, int idSucursal, String estado) {
        this.nombre     = nombre;
        this.idSucursal = idSucursal;
        this.estado     = estado;
    }
}
