package com.vanti.inventarios.dao;

import com.vanti.inventarios.conexion.ConexionBD;
import com.vanti.inventarios.modelo.Categoria;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/*
 * CategoriaDAO.java
 * Operaciones CRUD para la tabla categorias.
 *
 * Proyecto : Control de Inventario de Activos Fijos - Vanti S.A.S
 * Autores  : Steven Galeano - Andres Nino
 * Fecha    : 2024
 */
public class CategoriaDAO implements IGenericoDAO<Categoria, Integer> {

    private final Connection conexion;

    private static final String SQL_INSERTAR        = "INSERT INTO categorias (nombre, descripcion) VALUES (?, ?)";
    private static final String SQL_CONSULTAR_TODOS = "SELECT * FROM categorias ORDER BY nombre";
    private static final String SQL_POR_ID          = "SELECT * FROM categorias WHERE id_categoria = ?";
    private static final String SQL_ACTUALIZAR      = "UPDATE categorias SET nombre=?, descripcion=? WHERE id_categoria=?";
    private static final String SQL_ELIMINAR        = "DELETE FROM categorias WHERE id_categoria=?";

    public CategoriaDAO() {
        this.conexion = ConexionBD.obtenerInstancia().obtenerConexion();
    }

    @Override
    public boolean insertar(Categoria cat) {
        try {
            PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR);
            ps.setString(1, cat.getNombre());
            ps.setString(2, cat.getDescripcion());
            boolean ok = ps.executeUpdate() > 0;
            ps.close();
            return ok;
        } catch (SQLException e) {
            System.err.println("Error insertar categoria: " + e.getMessage());
            return false;
        }
    }

    @Override
    public List<Categoria> consultarTodos() {
        List<Categoria> lista = new ArrayList<>();
        try {
            Statement stmt = conexion.createStatement();
            ResultSet rs   = stmt.executeQuery(SQL_CONSULTAR_TODOS);
            while (rs.next()) {
                lista.add(new Categoria(rs.getInt("id_categoria"),
                                        rs.getString("nombre"),
                                        rs.getString("descripcion")));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error consultar categorias: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public Categoria consultarPorId(Integer id) {
        try {
            PreparedStatement ps = conexion.prepareStatement(SQL_POR_ID);
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Categoria c = new Categoria(rs.getInt("id_categoria"),
                                            rs.getString("nombre"),
                                            rs.getString("descripcion"));
                rs.close(); ps.close();
                return c;
            }
        } catch (SQLException e) {
            System.err.println("Error consultar categoria por ID: " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean actualizar(Categoria cat) {
        try {
            PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR);
            ps.setString(1, cat.getNombre());
            ps.setString(2, cat.getDescripcion());
            ps.setInt(3,    cat.getIdCategoria());
            boolean ok = ps.executeUpdate() > 0;
            ps.close();
            return ok;
        } catch (SQLException e) {
            System.err.println("Error actualizar categoria: " + e.getMessage());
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
            System.err.println("Error eliminar categoria: " + e.getMessage());
            return false;
        }
    }
}
