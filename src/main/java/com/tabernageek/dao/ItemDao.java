package com.tabernageek.dao;

import java.sql.SQLException;
import java.util.List;

public interface ItemDao<T> {
    List<T> listar() throws SQLException;

    void insertar(T item) throws SQLException;

    void actualizar(T item) throws SQLException;

    void eliminar(T item) throws SQLException;
}
