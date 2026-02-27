package com.vanti.inventarios.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;

/*
 * ActivoFijo.java
 * Clase que representa un activo fijo dentro del inventario de Vanti S.A.S.
 * Cada campo corresponde a una columna de la tabla activos_fijos en MySQL.
 *
 * Proyecto : Control de Inventario de Activos Fijos - Vanti S.A.S
 * Autores  : Steven Galeano - Andres Nino
 * Programa : Analisis y Desarrollo de Software (ADSO)
 * Fecha    : 2024
 */
public class ActivoFijo {

    private int        idActivo;
    private String     codigoPlaca;
    private String     nombre;
    private String     descripcion;
    private String     marca;
    private String     modelo;
    private String     numeroSerie;
    private int        idCategoria;
    private String     nombreCategoria;
    private int        idUbicacion;
    private String     nombreUbicacion;
    private int        idResponsable;
    private String     nombreResponsable;
    private LocalDate  fechaAdquisicion;
    private BigDecimal valorAdquisicion;
    private int        vidaUtilAnos;
    private String     estado;
    private String     observaciones;

    public ActivoFijo() {}

    public ActivoFijo(int idActivo, String codigoPlaca, String nombre, String descripcion,
                      String marca, String modelo, String numeroSerie,
                      int idCategoria, String nombreCategoria,
                      int idUbicacion, String nombreUbicacion,
                      int idResponsable, String nombreResponsable,
                      LocalDate fechaAdquisicion, BigDecimal valorAdquisicion,
                      int vidaUtilAnos, String estado, String observaciones) {
        this.idActivo          = idActivo;
        this.codigoPlaca       = codigoPlaca;
        this.nombre            = nombre;
        this.descripcion       = descripcion;
        this.marca             = marca;
        this.modelo            = modelo;
        this.numeroSerie       = numeroSerie;
        this.idCategoria       = idCategoria;
        this.nombreCategoria   = nombreCategoria;
        this.idUbicacion       = idUbicacion;
        this.nombreUbicacion   = nombreUbicacion;
        this.idResponsable     = idResponsable;
        this.nombreResponsable = nombreResponsable;
        this.fechaAdquisicion  = fechaAdquisicion;
        this.valorAdquisicion  = valorAdquisicion;
        this.vidaUtilAnos      = vidaUtilAnos;
        this.estado            = estado;
        this.observaciones     = observaciones;
    }

    public int getIdActivo()                              { return idActivo; }
    public void setIdActivo(int idActivo)                 { this.idActivo = idActivo; }
    public String getCodigoPlaca()                        { return codigoPlaca; }
    public void setCodigoPlaca(String codigoPlaca)        { this.codigoPlaca = codigoPlaca; }
    public String getNombre()                             { return nombre; }
    public void setNombre(String nombre)                  { this.nombre = nombre; }
    public String getDescripcion()                        { return descripcion; }
    public void setDescripcion(String descripcion)        { this.descripcion = descripcion; }
    public String getMarca()                              { return marca; }
    public void setMarca(String marca)                    { this.marca = marca; }
    public String getModelo()                             { return modelo; }
    public void setModelo(String modelo)                  { this.modelo = modelo; }
    public String getNumeroSerie()                        { return numeroSerie; }
    public void setNumeroSerie(String numeroSerie)        { this.numeroSerie = numeroSerie; }
    public int getIdCategoria()                           { return idCategoria; }
    public void setIdCategoria(int idCategoria)           { this.idCategoria = idCategoria; }
    public String getNombreCategoria()                    { return nombreCategoria; }
    public void setNombreCategoria(String nombreCategoria){ this.nombreCategoria = nombreCategoria; }
    public int getIdUbicacion()                           { return idUbicacion; }
    public void setIdUbicacion(int idUbicacion)           { this.idUbicacion = idUbicacion; }
    public String getNombreUbicacion()                    { return nombreUbicacion; }
    public void setNombreUbicacion(String nombreUbicacion){ this.nombreUbicacion = nombreUbicacion; }
    public int getIdResponsable()                         { return idResponsable; }
    public void setIdResponsable(int idResponsable)       { this.idResponsable = idResponsable; }
    public String getNombreResponsable()                  { return nombreResponsable; }
    public void setNombreResponsable(String n)            { this.nombreResponsable = n; }
    public LocalDate getFechaAdquisicion()                { return fechaAdquisicion; }
    public void setFechaAdquisicion(LocalDate f)          { this.fechaAdquisicion = f; }
    public BigDecimal getValorAdquisicion()               { return valorAdquisicion; }
    public void setValorAdquisicion(BigDecimal v)         { this.valorAdquisicion = v; }
    public int getVidaUtilAnos()                          { return vidaUtilAnos; }
    public void setVidaUtilAnos(int vidaUtilAnos)         { this.vidaUtilAnos = vidaUtilAnos; }
    public String getEstado()                             { return estado; }
    public void setEstado(String estado)                  { this.estado = estado; }
    public String getObservaciones()                      { return observaciones; }
    public void setObservaciones(String observaciones)    { this.observaciones = observaciones; }

    @Override
    public String toString() {
        return "[" + codigoPlaca + "] " + nombre + " | " + marca + " | " + estado;
    }
}
