package com.damb.colacero.network.dto;

/**
 * Body del endpoint POST /usuarios.
 * Se llama justo despues de un login exitoso con Firebase.
 *
 * {
 *   "firebase_uid": "firebase_uid_usuario",
 *   "email":        "usuario@email.com",
 *   "nombre":       "Carlos Martinez",
 *   "rol":          "cliente",
 *   "id_sucursal":  null
 * }
 */
import com.google.gson.annotations.SerializedName;

public class UsuarioRequest {

    @SerializedName("firebase_uid")
    private final String  firebase_uid;
    private final String  email;
    private final String  nombre;
    private final String  rol;
    private final Integer id_sucursal;

    /**
     * Constructor para login (solo sincroniza uid, email y nombre).
     * No envia rol ni id_sucursal para evitar sobrescribir datos del admin.
     */
    public UsuarioRequest(String firebaseUid, String email, String nombre) {
        this.firebase_uid = firebaseUid;
        this.email        = email;
        this.nombre       = nombre;
        this.rol          = null;
        this.id_sucursal  = null;
    }

    /** Constructor completo (para empleados con sucursal). */
    public UsuarioRequest(String firebaseUid, String email, String nombre,
                          String rol, Integer idSucursal) {
        this.firebase_uid = firebaseUid;
        this.email        = email;
        this.nombre       = nombre;
        this.rol          = rol;
        this.id_sucursal  = idSucursal;
    }

    // Getters para Gson
    public String  getFirebaseUid() { return firebase_uid; }
    public String  getEmail()       { return email; }
    public String  getNombre()      { return nombre; }
    public String  getRol()         { return rol; }
    public Integer getIdSucursal()  { return id_sucursal; }
}
