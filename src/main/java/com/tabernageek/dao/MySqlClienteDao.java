package com.tabernageek.dao;

import com.tabernageek.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MySqlClienteDao implements ClienteDao {
    private static final String SQL_LISTAR =
            "SELECT id, rut, nombre, telefono FROM cliente ORDER BY nombre";
    private static final String SQL_INSERTAR =
            "INSERT INTO cliente (rut, nombre, telefono) VALUES (?, ?, ?)";

    @Override
    public List<Cliente> listar() throws SQLException {
        List<Cliente> clientes = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));
                cliente.setId(rs.getInt("id"));
                clientes.add(cliente);
            }
        }
        return clientes;
    }

    @Override
    public void insertar(Cliente cliente) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombre());
            ps.setString(3, cliente.getTelefono());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se insertó al cliente con RUT " + cliente.getRut() + ".");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    cliente.setId(claves.getInt(1));
                }
            }
        }
    }
}
