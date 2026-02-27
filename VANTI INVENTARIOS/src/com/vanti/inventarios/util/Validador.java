package com.vanti.inventarios.util;

import java.math.BigDecimal;
import java.time.LocalDate;

/*
 * Validador.java
 * Metodos de validacion para los campos del formulario de activos.
 *
 * Proyecto : Control de Inventario de Activos Fijos - Vanti S.A.S
 * Autores  : Steven Galeano - Andres Nino
 * Fecha    : 2024
 */
public final class Validador {

    private Validador() {}

    // Verifica que el texto tenga contenido real (no nulo ni vacio)
    public static boolean textoValido(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }

    // Verifica que un valor monetario sea mayor a cero
    public static boolean valorPositivo(BigDecimal valor) {
        return valor != null && valor.compareTo(BigDecimal.ZERO) > 0;
    }

    // Verifica que la fecha no sea futura
    public static boolean fechaValida(LocalDate fecha) {
        return fecha != null && !fecha.isAfter(LocalDate.now());
    }

    // Convierte texto a BigDecimal; retorna ZERO si hay error
    public static BigDecimal aDecimal(String texto) {
        try {
            return new BigDecimal(texto.replace(",", ".").trim());
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    // Convierte texto a int; retorna 0 si hay error
    public static int aEntero(String texto) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
