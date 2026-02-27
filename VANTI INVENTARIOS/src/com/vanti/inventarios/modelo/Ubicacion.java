package com.vanti.inventarios.modelo;

/*
 * Ubicacion.java
 * Representa el lugar fisico donde esta instalado o asignado un activo.
 *
 * Proyecto : Control de Inventario de Activos Fijos - Vanti S.A.S
 * Autores  : Steven Galeano - Andres Nino
 * Fecha    : 2024
 */
public class Ubicacion {

    private int    idUbicacion;
    private String sede;
    private String area;
    private String ciudad;

    public Ubicacion() {}

    public Ubicacion(int idUbicacion, String sede, String area, String ciudad) {
        this.idUbicacion = idUbicacion;
        this.sede        = sede;
        this.area        = area;
        this.ciudad      = ciudad;
    }

    public int    getIdUbicacion()           { return idUbicacion; }
    public void   setIdUbicacion(int id)     { this.idUbicacion = id; }
    public String getSede()                  { return sede; }
    public void   setSede(String sede)       { this.sede = sede; }
    public String getArea()                  { return area; }
    public void   setArea(String area)       { this.area = area; }
    public String getCiudad()                { return ciudad; }
    public void   setCiudad(String ciudad)   { this.ciudad = ciudad; }

    @Override
    public String toString() {
        return sede + " - " + area + " (" + ciudad + ")";
    }
}
