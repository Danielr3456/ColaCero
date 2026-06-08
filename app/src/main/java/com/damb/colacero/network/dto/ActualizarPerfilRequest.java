package com.damb.colacero.network.dto;

public class ActualizarPerfilRequest {
    private String nombre;
    private String foto_url;
    private int limite_notificacion;

    public ActualizarPerfilRequest(String nombre, String foto_url, int limite_notificacion) {
        this.nombre = nombre;
        this.foto_url = foto_url;
        this.limite_notificacion = limite_notificacion;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getFotoUrl() { return foto_url; }
    public void setFotoUrl(String foto_url) { this.foto_url = foto_url; }

    public int getLimiteNotificacion() { return limite_notificacion; }
    public void setLimiteNotificacion(int limite_notificacion) { this.limite_notificacion = limite_notificacion; }
}
