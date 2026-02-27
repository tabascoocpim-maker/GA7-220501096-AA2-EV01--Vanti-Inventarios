package com.vanti.inventarios.modelo;

/*
 * Categoria.java
 * Representa la categoria a la que pertenece un activo fijo.
 *
 * Proyecto : Control de Inventario de Activos Fijos - Vanti S.A.S
 * Autores  : Steven Galeano - Andres Nino
 * Fecha    : 2024
 */
public class Categoria {

    private int    idCategoria;
    private String nombre;
    private String descripcion;

    public Categoria() {}

    public Categoria(int idCategoria, String nombre, String descripcion) {
        this.idCategoria = idCategoria;
        this.nombre      = nombre;
        this.descripcion = descripcion;
    }

    public int    getIdCategoria()             { return idCategoria; }
    public void   setIdCategoria(int id)       { this.idCategoria = id; }
    public String getNombre()                  { return nombre; }
    public void   setNombre(String nombre)     { this.nombre = nombre; }
    public String getDescripcion()             { return descripcion; }
    public void   setDescripcion(String d)     { this.descripcion = d; }

    // El JComboBox usa este metodo para mostrar el texto
    @Override
    public String toString() {
        return nombre;
    }
}
