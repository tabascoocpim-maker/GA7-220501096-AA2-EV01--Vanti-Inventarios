package com.vanti.inventarios.dao;

import java.util.List;

/*
 * IGenericoDAO.java
 * Interfaz generica que define las operaciones basicas CRUD.
 * Todos los DAOs del proyecto deben implementar esta interfaz.
 *
 * Proyecto : Control de Inventario de Activos Fijos - Vanti S.A.S
 * Autores  : Steven Galeano - Andres Nino
 * Programa : Analisis y Desarrollo de Software (ADSO)
 * Fecha    : 2024
 */
public interface IGenericoDAO<T, ID> {

    // Inserta un nuevo registro en la tabla correspondiente
    boolean insertar(T entidad);

    // Retorna todos los registros de la tabla
    List<T> consultarTodos();

    // Busca un registro especifico por su llave primaria
    T consultarPorId(ID id);

    // Actualiza los datos de un registro ya existente
    boolean actualizar(T entidad);

    // Elimina un registro segun su llave primaria
    boolean eliminar(ID id);
}
