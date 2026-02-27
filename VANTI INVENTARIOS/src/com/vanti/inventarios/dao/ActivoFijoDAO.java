package com.vanti.inventarios.dao;

import com.vanti.inventarios.conexion.ConexionBD;
import com.vanti.inventarios.modelo.ActivoFijo;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/*
 * ActivoFijoDAO.java
 * Clase que maneja todas las operaciones de base de datos para activos fijos.
 * Utiliza PreparedStatement para evitar inyeccion SQL.
 * Implementa la interfaz IGenericoDAO con las cuatro operaciones CRUD.
 *
 * Proyecto : Control de Inventario de Activos Fijos - Vanti S.A.S
 * Autores  : Steven Galeano - Andres Nino
 * Programa : Analisis y Desarrollo de Software (ADSO)
 * Fecha    : 2024
 */
public class ActivoFijoDAO implements IGenericoDAO<ActivoFijo, Integer> {

    private final Connection conexion;

    // Consulta para insertar un activo nuevo
    private static final String SQL_INSERTAR =
        "INSERT INTO activos_fijos (codigo_placa, nombre, descripcion, marca, modelo, " +
        "numero_serie, id_categoria, id_ubicacion, id_responsable, fecha_adquisicion, " +
        "valor_adquisicion, vida_util_anos, estado, observaciones) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    // Consulta con JOIN para traer datos completos de categoría, ubicación y responsable
    private static final String SQL_CONSULTAR_TODOS =
        "SELECT a.*, " +
        "c.nombre AS nombre_categoria, " +
        "CONCAT(u.sede, ' - ', u.area, ' (', u.ciudad, ')') AS nombre_ubicacion, " +
        "CONCAT(r.nombre, ' ', r.apellido, ' - ', r.cargo) AS nombre_responsable " +
        "FROM activos_fijos a " +
        "JOIN categorias c ON a.id_categoria = c.id_categoria " +
        "JOIN ubicaciones u ON a.id_ubicacion = u.id_ubicacion " +
        "JOIN responsables r ON a.id_responsable = r.id_responsable " +
        "ORDER BY a.codigo_placa";

    // Misma consulta pero filtrando por ID
    private static final String SQL_CONSULTAR_POR_ID =
        "SELECT a.*, " +
        "c.nombre AS nombre_categoria, " +
        "CONCAT(u.sede, ' - ', u.area, ' (', u.ciudad, ')') AS nombre_ubicacion, " +
        "CONCAT(r.nombre, ' ', r.apellido, ' - ', r.cargo) AS nombre_responsable " +
        "FROM activos_fijos a " +
        "JOIN categorias c ON a.id_categoria = c.id_categoria " +
        "JOIN ubicaciones u ON a.id_ubicacion = u.id_ubicacion " +
        "JOIN responsables r ON a.id_responsable = r.id_responsable " +
        "WHERE a.id_activo = ?";

    // Actualiza todos los campos de un activo existente
    private static final String SQL_ACTUALIZAR =
        "UPDATE activos_fijos SET codigo_placa=?, nombre=?, descripcion=?, marca=?, " +
        "modelo=?, numero_serie=?, id_categoria=?, id_ubicacion=?, id_responsable=?, " +
        "fecha_adquisicion=?, valor_adquisicion=?, vida_util_anos=?, estado=?, observaciones=? " +
        "WHERE id_activo=?";

    // Elimina un activo por su ID
    private static final String SQL_ELIMINAR =
        "DELETE FROM activos_fijos WHERE id_activo=?";

    // Busqueda por codigo, nombre o marca (LIKE)
    private static final String SQL_BUSCAR =
        "SELECT a.*, " +
        "c.nombre AS nombre_categoria, " +
        "CONCAT(u.sede, ' - ', u.area, ' (', u.ciudad, ')') AS nombre_ubicacion, " +
        "CONCAT(r.nombre, ' ', r.apellido, ' - ', r.cargo) AS nombre_responsable " +
        "FROM activos_fijos a " +
        "JOIN categorias c ON a.id_categoria = c.id_categoria " +
        "JOIN ubicaciones u ON a.id_ubicacion = u.id_ubicacion " +
        "JOIN responsables r ON a.id_responsable = r.id_responsable " +
        "WHERE a.codigo_placa LIKE ? OR a.nombre LIKE ? OR a.marca LIKE ? " +
        "ORDER BY a.codigo_placa";

    public ActivoFijoDAO() {
        this.conexion = ConexionBD.obtenerInstancia().obtenerConexion();
    }

    // Inserta un nuevo activo en la base de datos
    @Override
    public boolean insertar(ActivoFijo activo) {
        try {
            PreparedStatement ps = conexion.prepareStatement(SQL_INSERTAR);
            ps.setString(1,      activo.getCodigoPlaca());
            ps.setString(2,      activo.getNombre());
            ps.setString(3,      activo.getDescripcion());
            ps.setString(4,      activo.getMarca());
            ps.setString(5,      activo.getModelo());
            ps.setString(6,      activo.getNumeroSerie());
            ps.setInt(7,         activo.getIdCategoria());
            ps.setInt(8,         activo.getIdUbicacion());
            ps.setInt(9,         activo.getIdResponsable());
            ps.setDate(10,       Date.valueOf(activo.getFechaAdquisicion()));
            ps.setBigDecimal(11, activo.getValorAdquisicion());
            ps.setInt(12,        activo.getVidaUtilAnos());
            ps.setString(13,     activo.getEstado());
            ps.setString(14,     activo.getObservaciones());

            int filas = ps.executeUpdate();
            ps.close();
            return filas > 0;

        } catch (SQLException e) {
            System.err.println("Error insertar activo: " + e.getMessage());
            return false;
        }
    }

    // Retorna la lista completa de activos registrados
    @Override
    public List<ActivoFijo> consultarTodos() {
        List<ActivoFijo> lista = new ArrayList<>();
        try {
            Statement stmt = conexion.createStatement();
            ResultSet rs   = stmt.executeQuery(SQL_CONSULTAR_TODOS);
            while (rs.next()) {
                lista.add(mapearFila(rs));
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            System.err.println("Error consultar todos: " + e.getMessage());
        }
        return lista;
    }

    // Busca un activo por su ID
    @Override
    public ActivoFijo consultarPorId(Integer idActivo) {
        ActivoFijo activo = null;
        try {
            PreparedStatement ps = conexion.prepareStatement(SQL_CONSULTAR_POR_ID);
            ps.setInt(1, idActivo);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                activo = mapearFila(rs);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.err.println("Error consultar por ID: " + e.getMessage());
        }
        return activo;
    }

    // Actualiza los datos de un activo ya guardado
    @Override
    public boolean actualizar(ActivoFijo activo) {
        try {
            PreparedStatement ps = conexion.prepareStatement(SQL_ACTUALIZAR);
            ps.setString(1,      activo.getCodigoPlaca());
            ps.setString(2,      activo.getNombre());
            ps.setString(3,      activo.getDescripcion());
            ps.setString(4,      activo.getMarca());
            ps.setString(5,      activo.getModelo());
            ps.setString(6,      activo.getNumeroSerie());
            ps.setInt(7,         activo.getIdCategoria());
            ps.setInt(8,         activo.getIdUbicacion());
            ps.setInt(9,         activo.getIdResponsable());
            ps.setDate(10,       Date.valueOf(activo.getFechaAdquisicion()));
            ps.setBigDecimal(11, activo.getValorAdquisicion());
            ps.setInt(12,        activo.getVidaUtilAnos());
            ps.setString(13,     activo.getEstado());
            ps.setString(14,     activo.getObservaciones());
            ps.setInt(15,        activo.getIdActivo());

            int filas = ps.executeUpdate();
            ps.close();
            return filas > 0;

        } catch (SQLException e) {
            System.err.println("Error actualizar activo: " + e.getMessage());
            return false;
        }
    }

    // Elimina un activo segun su ID
    @Override
    public boolean eliminar(Integer idActivo) {
        try {
            PreparedStatement ps = conexion.prepareStatement(SQL_ELIMINAR);
            ps.setInt(1, idActivo);
            int filas = ps.executeUpdate();
            ps.close();
            return filas > 0;
        } catch (SQLException e) {
            System.err.println("Error eliminar activo: " + e.getMessage());
            return false;
        }
    }

    // Busqueda libre por texto en codigo, nombre o marca
    public List<ActivoFijo> buscarPorTermino(String texto) {
        List<ActivoFijo> lista = new ArrayList<>();
        String patron = "%" + texto + "%";
        try {
            PreparedStatement ps = conexion.prepareStatement(SQL_BUSCAR);
            ps.setString(1, patron);
            ps.setString(2, patron);
            ps.setString(3, patron);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lista.add(mapearFila(rs));
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            System.err.println("Error buscar activo: " + e.getMessage());
        }
        return lista;
    }

    // Convierte una fila del ResultSet en un objeto ActivoFijo
    private ActivoFijo mapearFila(ResultSet rs) throws SQLException {
        ActivoFijo a = new ActivoFijo();
        a.setIdActivo(rs.getInt("id_activo"));
        a.setCodigoPlaca(rs.getString("codigo_placa"));
        a.setNombre(rs.getString("nombre"));
        a.setDescripcion(rs.getString("descripcion"));
        a.setMarca(rs.getString("marca"));
        a.setModelo(rs.getString("modelo"));
        a.setNumeroSerie(rs.getString("numero_serie"));
        a.setIdCategoria(rs.getInt("id_categoria"));
        a.setNombreCategoria(rs.getString("nombre_categoria"));
        a.setIdUbicacion(rs.getInt("id_ubicacion"));
        a.setNombreUbicacion(rs.getString("nombre_ubicacion"));
        a.setIdResponsable(rs.getInt("id_responsable"));
        a.setNombreResponsable(rs.getString("nombre_responsable"));

        Date fecha = rs.getDate("fecha_adquisicion");
        a.setFechaAdquisicion(fecha != null ? fecha.toLocalDate() : LocalDate.now());

        BigDecimal valor = rs.getBigDecimal("valor_adquisicion");
        a.setValorAdquisicion(valor != null ? valor : BigDecimal.ZERO);

        a.setVidaUtilAnos(rs.getInt("vida_util_anos"));
        a.setEstado(rs.getString("estado"));
        a.setObservaciones(rs.getString("observaciones"));
        return a;
    }
}
