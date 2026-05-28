package com.damb.colacero.network.dto;

/**
 * Body para PATCH /turnos/cancelar/:id
 * {
 *   "firebase_uid": "abc123..."
 * }
 */
public class CancelarTurnoRequest {
    private String firebase_uid;

    public CancelarTurnoRequest(String firebaseUid) {
        this.firebase_uid = firebaseUid;
    }

    public String getFirebaseUid() { return firebase_uid; }
}
