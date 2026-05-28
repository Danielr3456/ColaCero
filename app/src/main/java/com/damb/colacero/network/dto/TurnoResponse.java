package com.damb.colacero.network.dto;

public class TurnoResponse {
    private int id;
    private String numero_turno;
    private String firebase_uid;
    private int id_sucursal;
    private int id_tramite;
    private String estado;
    private String hora_inicio;
    private String sucursal;
    private String tramite;

    public int getId() {return id;}
    public String getNumeroTurno() {return numero_turno;}
    public String getFirebaseUid() { return firebase_uid; }
    public int    getIdSucursal()  { return id_sucursal; }
    public int    getIdTramite()   { return id_tramite; }
    public String getEstado()      { return estado; }
    public String getHoraInicio()  { return hora_inicio; }
    public String getSucursal()    { return sucursal; }
    public String getTramite()     { return tramite; }
}
