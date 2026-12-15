package com.tabernageek.dao;

import com.tabernageek.model.Cliente;

import java.sql.SQLException;
import java.util.List;

public interface ClienteDao {
    List<Cliente> listar() throws SQLException;

    void insertar(Cliente cliente) throws SQLException;
}
