package com.vanti.inventarios.modelo;

/*
 * Responsable.java
 * Persona encargada de custodiar uno o varios activos fijos.
 *
 * Proyecto : Control de Inventario de Activos Fijos - Vanti S.A.S
 * Autores  : Steven Galeano - Andres Nino
 * Fecha    : 2024
 */
public class Responsable {

    private int    idResponsable;
    private String nombre;
    private String apellido;
    private String cargo;
    private String correo;
    private String telefono;

    public Responsable() {}

    public Responsable(int idResponsable, String nombre, String apellido,
                       String cargo, String correo, String telefono) {
        this.idResponsable = idResponsable;
        this.nombre        = nombre;
        this.apellido      = apellido;
        this.cargo         = cargo;
        this.correo        = correo;
        this.telefono      = telefono;
    }

    public int    getIdResponsable()              { return idResponsable; }
    public void   setIdResponsable(int id)        { this.idResponsable = id; }
    public String getNombre()                     { return nombre; }
    public void   setNombre(String nombre)        { this.nombre = nombre; }
    public String getApellido()                   { return apellido; }
    public void   setApellido(String apellido)    { this.apellido = apellido; }
    public String getCargo()                      { return cargo; }
    public void   setCargo(String cargo)          { this.cargo = cargo; }
    public String getCorreo()                     { return correo; }
    public void   setCorreo(String correo)        { this.correo = correo; }
    public String getTelefono()                   { return telefono; }
    public void   setTelefono(String telefono)    { this.telefono = telefono; }

    @Override
    public String toString() {
        return nombre + " " + apellido + " - " + cargo;
    }
}
