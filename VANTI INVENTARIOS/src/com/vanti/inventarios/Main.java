package com.vanti.inventarios;

import com.vanti.inventarios.vista.VentanaPrincipal;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/*
 * Main.java
 * Punto de entrada principal del sistema de inventario de activos fijos.
 *
 * Antes de ejecutar:
 *   1. Correr el script sql/vanti_inventarios.sql en MySQL
 *   2. Agregar mysql-connector-j a la carpeta lib/ y al classpath
 *   3. Ajustar usuario y password en ConexionBD.java si es necesario
 *   4. Compilar y ejecutar esta clase
 *
 * Proyecto : Control de Inventario de Activos Fijos - Vanti S.A.S
 * Autores  : Steven Galeano - Andres Nino
 * Programa : Analisis y Desarrollo de Software (ADSO)
 * Fecha    : 2024
 */
public class Main {

    public static void main(String[] args) {
        // Usar el look and feel del sistema operativo para que se vea mas natural
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            // Si falla, se usa el LAF por defecto de Java, no es critico
            System.out.println("Look and feel del sistema no disponible, usando el predeterminado.");
        }

        // Lanzar la interfaz en el hilo de eventos de Swing (EDT)
        SwingUtilities.invokeLater(VentanaPrincipal::new);
    }
}
