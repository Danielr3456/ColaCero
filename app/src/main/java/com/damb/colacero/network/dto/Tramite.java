package com.damb.colacero.network.dto;

public class Tramite {
    private int id;
    private String nombre;
    private String prefijo;

    public int getId() {return id;}
    public String getNombre() {return nombre;}
    public String getPrefijo() {return prefijo;}

    //El spinner llama a toString() para mostrar el texto
    @Override
    public String toString() {
        return nombre;
    }
}
