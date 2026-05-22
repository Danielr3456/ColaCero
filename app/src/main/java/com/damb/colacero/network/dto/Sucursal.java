package com.damb.colacero.network.dto;

/**
 * DTO que mapea la respuesta del endpoint GET /sucursales.
 *
 * Respuesta de la API:
 * {
 *   "id": 1,
 *   "nombre": "Sucursal Centro",
 *   "ubicacion": "San Salvador",
 *   "latitud": 13.701,
 *   "longitud": -89.203
 * }
 */
public class Sucursal {

    private int    id;
    private String nombre;
    private String ubicacion;
    private double latitud;
    private double longitud;

    // ─── Getters ──────────────────────────────────────────────────────────────
    public int    getId()       { return id; }
    public String getNombre()   { return nombre; }
    public String getUbicacion(){ return ubicacion; }
    public double getLatitud()  { return latitud; }
    public double getLongitud() { return longitud; }
}
