package com.vanti.inventarios.util;

import java.awt.Color;
import java.awt.Font;

/*
 * VantiColores.java
 * Clase de utilidad que centraliza los colores y fuentes usados en la interfaz.
 * La paleta esta basada en los colores corporativos de Vanti S.A.S: azul y gris claro.
 *
 * Proyecto : Control de Inventario de Activos Fijos - Vanti S.A.S
 * Autores  : Steven Galeano - Andres Nino
 * Fecha    : 2024
 */
public final class VantiColores {

    // Paleta principal Vanti - azul corporativo
    public static final Color AZUL_PRIMARIO  = new Color(0,  82, 155);
    public static final Color AZUL_OSCURO    = new Color(0,  51, 102);
    public static final Color AZUL_CLARO     = new Color(0, 120, 200);
    public static final Color GRIS_CLARO     = new Color(240, 243, 247);
    public static final Color GRIS_MEDIO     = new Color(189, 200, 214);
    public static final Color GRIS_OSCURO    = new Color(100, 120, 140);
    public static final Color BLANCO         = Color.WHITE;
    public static final Color TEXTO_OSCURO   = new Color(30,  40,  55);
    public static final Color TEXTO_GRIS     = new Color(80, 100, 120);

    // Fuentes
    public static final Font FUENTE_TITULO   = new Font("Segoe UI", Font.BOLD,  20);
    public static final Font FUENTE_LABEL    = new Font("Segoe UI", Font.BOLD,  13);
    public static final Font FUENTE_CAMPO    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FUENTE_TABLA    = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font FUENTE_BOTON    = new Font("Segoe UI", Font.BOLD,  12);
    public static final Font FUENTE_HEADER   = new Font("Segoe UI", Font.BOLD,  12);
    public static final Font FUENTE_PEQUEÑA  = new Font("Segoe UI", Font.PLAIN, 11);

    // No se puede instanciar
    private VantiColores() {}

    // Retorna el color de fondo segun el estado del activo para la tabla
    public static Color colorEstado(String estado) {
        if (estado == null) return BLANCO;
        switch (estado) {
            case "Activo":           return new Color(232, 250, 232);
            case "En Mantenimiento": return new Color(255, 250, 220);
            case "Dado de Baja":     return new Color(255, 232, 232);
            case "En Traslado":      return new Color(232, 242, 255);
            default:                 return BLANCO;
        }
    }
}
