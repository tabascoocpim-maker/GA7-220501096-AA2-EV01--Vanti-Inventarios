package com.vanti.inventarios.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/*
 * ConexionBD.java
 * Clase que administra la conexion a la base de datos MySQL usando JDBC.
 * Implementamos Singleton para que solo exista una conexion activa al tiempo.
 *
 * Proyecto : Control de Inventario de Activos Fijos - Vanti S.A.S
 * Autores  : Steven Galeano - Andres Nino
 * Programa : Analisis y Desarrollo de Software (ADSO)
 * Fecha    : 2024
 */
public class ConexionBD {

    // Datos de conexion - ajustar segun el entorno local
    private static final String DRIVER   = "com.mysql.cj.jdbc.Driver";
    private static final String URL      = "jdbc:mysql://localhost:3306/vanti_inventarios"
                                         + "?useSSL=false&serverTimezone=America/Bogota";
    private static final String USUARIO  = "root";
    private static final String PASSWORD = "1234";

    private static ConexionBD instancia;
    private Connection conexion;

    private ConexionBD() {
        try {
            Class.forName(DRIVER);
            this.conexion = DriverManager.getConnection(URL, USUARIO, PASSWORD);
            System.out.println("Conexion exitosa con la BD vanti_inventarios");
        } catch (ClassNotFoundException e) {
            System.err.println("Driver MySQL no encontrado: " + e.getMessage());
        } catch (SQLException e) {
            System.err.println("Fallo la conexion: " + e.getMessage());
        }
    }

    public static synchronized ConexionBD obtenerInstancia() {
        if (instancia == null) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    public Connection obtenerConexion() {
        try {
            if (conexion == null || conexion.isClosed()) {
                instancia = new ConexionBD();
            }
        } catch (SQLException e) {
            System.err.println("Error revisando la conexion: " + e.getMessage());
        }
        return conexion;
    }

    public void cerrarConexion() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException e) {
            System.err.println("Error cerrando conexion: " + e.getMessage());
        }
    }
}
