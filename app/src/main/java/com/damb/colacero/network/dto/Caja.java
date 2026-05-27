package com.damb.colacero.network.dto;

import com.google.gson.annotations.SerializedName;

/**
 * DTO que mapea la respuesta del endpoint GET /cajas.
 *
 * Campos que devuelve la API:
 * {
 *   "id": 1,
 *   "numero_caja": 1,
 *   "id_sucursal": 2,
 *   "estado": "ACTIVA"
 * }
 */
public class Caja {

    private int    id;

    @SerializedName("numero_caja")
    private int    numeroCaja;

    @SerializedName("id_sucursal")
    private int    idSucursal;

    private String estado;

    // ─── Getters ──────────────────────────────────────────────────────────────

    public int    getId()         { return id; }
    public int    getNumeroCaja() { return numeroCaja; }
    public int    getIdSucursal() { return idSucursal; }
    public String getEstado()     { return estado; }

    // ─── Setters (usados por el Adapter al editar localmente) ────────────────

    public void setEstado(String estado)         { this.estado = estado; }
    public void setNumeroCaja(int numeroCaja)     { this.numeroCaja = numeroCaja; }
}
