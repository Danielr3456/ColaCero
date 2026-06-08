package com.damb.colacero.network.dto;

/**
 * Respuesta del endpoint POST /usuarios.
 *
 * {
 *   "id":           3,
 *   "firebase_uid": "firebase_uid_usuario",
 *   "email":        "usuario@email.com",
 *   "nombre":       "Carlos Martinez",
 *   "rol":          "cliente",
 *   "id_sucursal":  null
 * }
 */
public class UsuarioResponse {

    private int     id;
    private String  firebase_uid;
    private String  email;
    private String  nombre;
    private String  rol;
    private Integer id_sucursal;

    private String  foto_url;
    private int     limite_notificacion;

    public int     getId()          { return id; }
    public String  getFirebaseUid() { return firebase_uid; }
    public String  getEmail()       { return email; }
    public String  getNombre()      { return nombre; }
    public String  getRol()         { return rol; }
    public Integer getIdSucursal()  { return id_sucursal; }
    public String  getFotoUrl()     { return foto_url; }
    public int     getLimiteNotificacion() { return limite_notificacion; }
}