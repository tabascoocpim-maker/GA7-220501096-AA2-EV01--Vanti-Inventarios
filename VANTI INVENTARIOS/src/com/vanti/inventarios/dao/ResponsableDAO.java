package com.vanti.inventarios.dao;

import com.vanti.inventarios.conexion.ConexionBD;
import com.vanti.inventarios.modelo.Responsable;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/*
 * ResponsableDAO.java
 * Operaciones CRUD para la tabla responsables.
 *
 * Proyecto : Control de Inventario de Activos Fijos - Vanti S.A.S
 * Autores  : Steven Galeano - Andres Nino
 * Fecha    : 2024
 */
public class ResponsableDAO implements IGenericoDAO<Responsable, Integer> {

    private final Connection conexion;

    private static final String SQL_INSERTAR        = "INSERT INTO responsables (nombre, apellido, cargo, correo, telefono) VALUES (?, ?, ?, ?, ?)";
    private static final String SQL_CONSULTAR_TODOS = "SELECT * FROM responsables ORDER BY apellido, nombre";
    private static final String SQL_POR_ID          = "SELECT * FROM responsables WHERE id_responsable = ?";
    private static final String SQL_ACTUALIZAR      = "UPDATE responsables SET nombre=?, apellido=?, cargo=?, correo=?, telefono=? WHERE id_responsable=?";
    private static final String SQL_ELIMINAR        = "DELETE FROM responsables WHERE id_responsable=?";

    public ResponsableDAO() {
        this.conexion = ConexionBD.obtenerInstancia().obtenerConexion();
    }

    @Override
    public boolean insertar(Responsable resp) {
        try {
            PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR);
            ps.setString(1, resp.getNombre());
            ps.setString(2, resp.getApellido());
            ps.setString(3, resp.getCargo());
            ps.setString(4, resp.getCorreo());
            ps.setString(5, resp.getTelefono());
            boolean ok = ps.executeUpdate() > 0;
            ps.close();
            return ok;
        } catch (SQLException e) {
            System.err.println("Error insertar responsable: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Responsable> consultarTodos() {
        List<Responsable> lista = new ArrayList<>();
        try {
            Statement stmt = conexion.createStatement();
            ResultSet rs   = stmt.executeQuery(SQL_CONSULTAR_TODOS);
            while (rs.next()) {
                lista.add(new Responsable(
                        rs.getInt("id_responsable"),
                        rs.getString("nombre"),   rs.getString("apellido"),
                        rs.getString("cargo"),    rs.getString("correo"),
                        rs.getString("telefono")));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error consultar responsables: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public Responsable consultarPorId(Integer id) {
        try {
            PreparedStatement ps = conexion.prepareStatement(SQL_POR_ID);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Responsable r = new Responsable(
                        rs.getInt("id_responsable"),
                        rs.getString("nombre"),   rs.getString("apellido"),
                        rs.getString("cargo"),    rs.getString("correo"),
                        rs.getString("telefono"));
                rs.close(); ps.close();
                return r;
            }
        } catch (SQLException e) {
            System.err.println("Error consultar responsable por ID: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean actualizar(Responsable resp) {
        try {
            PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR);
            ps.setString(1, resp.getNombre());
            ps.setString(2, resp.getApellido());
            ps.setString(3, resp.getCargo());
            ps.setString(4, resp.getCorreo());
            ps.setString(5, resp.getTelefono());
            ps.setInt(6,    resp.getIdResponsable());
            boolean ok = ps.executeUpdate() > 0;
            ps.close();
            return ok;
        } catch (SQLException e) {
            System.err.println("Error actualizar responsable: " + e.getMessage());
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
            System.err.println("Error eliminar responsable: " + e.getMessage());
            return false;
        }
    }
}
