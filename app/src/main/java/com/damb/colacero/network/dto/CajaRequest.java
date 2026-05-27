package com.damb.colacero.network.dto;

import com.google.gson.annotations.SerializedName;

/**
 * DTO para crear o actualizar una caja.
 *
 * Body enviado al API:
 * {
 *   "numero_caja": 5,
 *   "id_sucursal": 2,
 *   "estado": "ACTIVA"
 * }
 */
public class CajaRequest {

    @SerializedName("numero_caja")
    private final int    numeroCaja;

    @SerializedName("id_sucursal")
    private final int    idSucursal;

    private final String estado;

    public CajaRequest(int numeroCaja, int idSucursal, String estado) {
        this.numeroCaja = numeroCaja;
        this.idSucursal = idSucursal;
        this.estado     = estado;
    }
}
