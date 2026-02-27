package com.vanti.inventarios.dao;

import com.vanti.inventarios.conexion.ConexionBD;
import com.vanti.inventarios.modelo.Ubicacion;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/*
 * UbicacionDAO.java
 * Operaciones CRUD para la tabla ubicaciones.
 *
 * Proyecto : Control de Inventario de Activos Fijos - Vanti S.A.S
 * Autores  : Steven Galeano - Andres Nino
 * Fecha    : 2024
 */
public class UbicacionDAO implements IGenericoDAO<Ubicacion, Integer> {

    private final Connection conexion;

    private static final String SQL_INSERTAR        = "INSERT INTO ubicaciones (sede, area, ciudad) VALUES (?, ?, ?)";
    private static final String SQL_CONSULTAR_TODOS = "SELECT * FROM ubicaciones ORDER BY ciudad, sede";
    private static final String SQL_POR_ID          = "SELECT * FROM ubicaciones WHERE id_ubicacion = ?";
    private static final String SQL_ACTUALIZAR      = "UPDATE ubicaciones SET sede=?, area=?, ciudad=? WHERE id_ubicacion=?";
    private static final String SQL_ELIMINAR        = "DELETE FROM ubicaciones WHERE id_ubicacion=?";

    public UbicacionDAO() {
        this.conexion = ConexionBD.obtenerInstancia().obtenerConexion();
    }

    @Override
    public boolean insertar(Ubicacion ub) {
        try {
            PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR);
            ps.setString(1, ub.getSede());
            ps.setString(2, ub.getArea());
            ps.setString(3, ub.getCiudad());
            boolean ok = ps.executeUpdate() > 0;
            ps.close();
            return ok;
        } catch (SQLException e) {
            System.err.println("Error insertar ubicacion: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Ubicacion> consultarTodos() {
        List<Ubicacion> lista = new ArrayList<>();
        try {
            Statement stmt = conexion.createStatement();
            ResultSet rs   = stmt.executeQuery(SQL_CONSULTAR_TODOS);
            while (rs.next()) {
                lista.add(new Ubicacion(rs.getInt("id_ubicacion"),
                                        rs.getString("sede"),
                                        rs.getString("area"),
                                        rs.getString("ciudad")));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error consultar ubicaciones: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public Ubicacion consultarPorId(Integer id) {
        try {
            PreparedStatement ps = conexion.prepareStatement(SQL_POR_ID);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Ubicacion u = new Ubicacion(rs.getInt("id_ubicacion"),
                                            rs.getString("sede"),
                                            rs.getString("area"),
                                            rs.getString("ciudad"));
                rs.close(); ps.close();
                return u;
            }
        } catch (SQLException e) {
            System.err.println("Error consultar ubicacion por ID: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean actualizar(Ubicacion ub) {
        try {
            PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR);
            ps.setString(1, ub.getSede());
            ps.setString(2, ub.getArea());
            ps.setString(3, ub.getCiudad());
            ps.setInt(4,    ub.getIdUbicacion());
            boolean ok = ps.executeUpdate() > 0;
            ps.close();
            return ok;
        } catch (SQLException e) {
            System.err.println("Error actualizar ubicacion: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean eliminar(Integer id) {
        try {
            PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR);
            ps.setInt(1, id);
            boolean ok = ps.executeUpdate() > 0;
            ps.close();
            return ok;
        } catch (SQLException e) {
            System.err.println("Error eliminar ubicacion: " + e.getMessage());
            return false;
        }
    }
}
