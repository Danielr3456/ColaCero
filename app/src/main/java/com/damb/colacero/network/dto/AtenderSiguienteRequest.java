package com.damb.colacero.network.dto;

/**
 * Body para PATCH /turnos/atender-siguiente
 * {
 *   "id_sucursal": 1,
 *   "firebase_uid": "abc123..."
 * }
 */
public class AtenderSiguienteRequest {
    private int    id_sucursal;
    private String firebase_uid;

    public AtenderSiguienteRequest(int idSucursal, String firebaseUid) {
        this.id_sucursal  = idSucursal;
        this.firebase_uid = firebaseUid;
    }

    public int    getIdSucursal()  { return id_sucursal; }
    public String getFirebaseUid() { return firebase_uid; }
}
