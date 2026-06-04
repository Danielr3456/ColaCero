package com.damb.colacero.network.dto;

import com.google.gson.annotations.SerializedName;

public class Empleado {
    private int id;

    @SerializedName("firebase_uid")
    private String firebaseUid;

    private String email;
    private String nombre;
    private String rol;

    @SerializedName("id_sucursal")
    private Integer idSucursal;

    @SerializedName("id_caja")
    private Integer idCaja;

    @SerializedName("caja_nombre")
    private String cajaNombre;

    private String estado; // ACTIVO, INACTIVO, ELIMINADO

    public Empleado() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFirebaseUid() { return firebaseUid; }
    public void setFirebaseUid(String firebaseUid) { this.firebaseUid = firebaseUid; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getRol() { return rol; }
    public void setRol(String rol) { this.rol = rol; }

    public Integer getIdSucursal() { return idSucursal; }
    public void setIdSucursal(Integer idSucursal) { this.idSucursal = idSucursal; }

    public Integer getIdCaja() { return idCaja; }
    public void setIdCaja(Integer idCaja) { this.idCaja = idCaja; }

    public String getCajaNombre() { return cajaNombre; }
    public void setCajaNombre(String cajaNombre) { this.cajaNombre = cajaNombre; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}
