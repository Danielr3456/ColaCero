package com.damb.colacero.network.dto;

public class Tramite {
    private int id;
    private String nombre;
    private String prefijo;
    private String estado;

    public int getId() {return id;}
    public String getNombre() {return nombre;}
    public String getPrefijo() {return prefijo;}
    public String getEstado() {return estado;}
    public void setEstado(String estado) {this.estado = estado;}

    //El spinner llama a toString() para mostrar el texto
    @Override
    public String toString() {
        return nombre;
    }
}
