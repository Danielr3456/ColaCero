package com.damb.colacero.network.dto;

/**
 * Body del endpoint POST /usuarios.
 * Se llama justo después de un login exitoso con Firebase.
 *
 * {
 *   "uid":         "firebase_uid_usuario",
 *   "email":       "usuario@email.com",
 *   "nombre":      "Carlos Martinez",
 *   "rol":         "cliente",
 *   "id_sucursal": null
 * }
 */
public class UsuarioRequest {

    private final String  uid;
    private final String  email;
    private final String  nombre;
    private final String  rol;
    private final Integer id_sucursal; // null para clientes

    /**
     * Constructor para login (solo sincroniza uid, email y nombre).
     * No envia rol ni id_sucursal para evitar sobrescribir datos del admin.
     */
    public UsuarioRequest(String uid, String email, String nombre) {
        this.uid         = uid;
        this.email       = email;
        this.nombre      = nombre;
        this.rol         = null;
        this.id_sucursal = null;
    }

    /** Constructor completo (para empleados con sucursal). */
    public UsuarioRequest(String uid, String email, String nombre,
                          String rol, Integer idSucursal) {
        this.uid         = uid;
        this.email       = email;
        this.nombre      = nombre;
        this.rol         = rol;
        this.id_sucursal = idSucursal;
    }

    // Getters para Gson
    public String  getUid()         { return uid; }
    public String  getEmail()       { return email; }
    public String  getNombre()      { return nombre; }
    public String  getRol()         { return rol; }
    public Integer getIdSucursal()  { return id_sucursal; }
}
