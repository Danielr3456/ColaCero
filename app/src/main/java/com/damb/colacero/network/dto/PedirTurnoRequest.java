package com.damb.colacero.network.dto;

import com.google.gson.annotations.SerializedName;

public class PedirTurnoRequest {
    @SerializedName("firebase_uid")
    private String uid;

    @SerializedName("id_sucursal")
    private int id_sucursal;

    @SerializedName("id_tramite")
    private int id_tramite;

    public PedirTurnoRequest (String uid, int id_sucursal, int id_tramite) {
        this.uid = uid;
        this.id_sucursal = id_sucursal;
        this.id_tramite = id_tramite;
    }

    public String getUid() {return uid;}
    public int getId_sucursal() {return id_sucursal;}
    public int getId_tramite() {return id_tramite;}
}

