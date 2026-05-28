package com.damb.colacero.network.dto;

public class PedirTurnoRequest {
    private String firebase_uid;
    private int id_sucursal;
    private int id_tramite;

    public PedirTurnoRequest (String firebase_uid, int id_sucursal, int id_tramite) {
        this.firebase_uid = firebase_uid;
        this.id_sucursal = id_sucursal;
        this.id_tramite = id_tramite;
    }

    public String getFirebaseUid() {return firebase_uid;}
    public int getId_sucursal() {return id_sucursal;}
    public int getId_tramite() {return id_tramite;}
}

