package com.damb.colacero.network.dto;

import com.google.gson.annotations.SerializedName;

/**
 * Body del endpoint PUT /api/sucursales/:id.
 * El admin puede actualizar el horario, días y logo de su sucursal.
 */
public class EditarSucursalRequest {

    @SerializedName("hora_apertura")
    private final String horaApertura;

    @SerializedName("hora_cierre")
    private final String horaCierre;

    @SerializedName("dias_atencion")
    private final String diasAtencion;

    @SerializedName("logo_url")
    private final String logoUrl;

    @SerializedName("telefono")
    private final String telefono;

    @SerializedName("estado_sucursal")
    private final String estadoSucursal;

    public EditarSucursalRequest(String horaApertura, String horaCierre,
                                 String diasAtencion, String logoUrl, String telefono, String estadoSucursal) {
        this.horaApertura = horaApertura;
        this.horaCierre   = horaCierre;
        this.diasAtencion = diasAtencion;
        this.logoUrl      = logoUrl;
        this.telefono     = telefono;
        this.estadoSucursal = estadoSucursal;
    }
}
