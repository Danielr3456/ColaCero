package com.damb.colacero.network.dto;

/**
 * Modelo de respuesta para cualquier endpoint de turnos que devuelva un JOIN
 * con usuarios, sucursales y trámites.
 *
 * Ejemplo de respuesta de GET /turnos/sucursal/:id :
 * {
 *   "id": 5,
 *   "numero_turno": "A-03",
 *   "firebase_uid": "abc...",
 *   "id_sucursal": 1,
 *   "id_tramite": 2,
 *   "estado": "esperando",
 *   "hora_inicio": "2024-01-15T10:30:00",
 *   "hora_atencion": null,
 *   "hora_fin": null,
 *   "atendido_por": null,
 *   "id_caja": null,
 *   "cliente": "Juan Pérez",   ← viene del JOIN con usuarios
 *   "sucursal": "Sucursal Norte",
 *   "tramite": "Apertura de cuenta"
 * }
 */
public class TurnoResponse {
    private int    id;
    private String numero_turno;
    private String firebase_uid;
    private int    id_sucursal;
    private int    id_tramite;
    private String estado;
    private String hora_inicio;
    private String hora_atencion;
    private String hora_fin;
    private String atendido_por;
    private Integer id_caja;

    // Campos JOINados
    private String cliente;   // u.nombre AS cliente
    private String sucursal;  // s.nombre AS sucursal
    private String tramite;   // tr.nombre AS tramite

    //Getters
    public int     getId()           { return id; }
    public String  getNumeroTurno()  { return numero_turno; }
    public String  getFirebaseUid()  { return firebase_uid; }
    public int     getIdSucursal()   { return id_sucursal; }
    public int     getIdTramite()    { return id_tramite; }
    public String  getEstado()       { return estado; }
    public String  getHoraInicio()   { return hora_inicio; }
    public String  getHoraAtencion() { return hora_atencion; }
    public String  getHoraFin()      { return hora_fin; }
    public String  getAtendidoPor()  { return atendido_por; }
    public Integer getIdCaja()       { return id_caja; }
    public String  getCliente()      { return cliente; }
    public String  getSucursal()     { return sucursal; }
    public String  getTramite()      { return tramite; }
}
