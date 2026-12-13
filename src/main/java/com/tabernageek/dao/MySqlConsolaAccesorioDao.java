package com.tabernageek.dao;

import com.tabernageek.model.Cliente;
import com.tabernageek.model.ConsolaAccesorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MySqlConsolaAccesorioDao implements ItemDao<ConsolaAccesorio> {
    private static final String SQL_LISTAR =
            "SELECT k.id, k.codigo, k.titulo, k.editorial, k.anio_lanzamiento, k.piezas, k.estado, "
                    + "k.tipo_equipo, k.condicion_energia, "
                    + "c.id AS cliente_id, c.rut, c.nombre, c.telefono "
                    + "FROM consola_accesorio k "
                    + "JOIN cliente c ON c.id = k.cliente_id "
                    + "ORDER BY k.codigo";
    private static final String SQL_INSERTAR =
            "INSERT INTO consola_accesorio (codigo, titulo, editorial, anio_lanzamiento, piezas, estado, cliente_id, "
                    + "tipo_equipo, condicion_energia) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE consola_accesorio SET titulo = ?, editorial = ?, anio_lanzamiento = ?, piezas = ?, estado = ?, "
                    + "cliente_id = ?, tipo_equipo = ?, condicion_energia = ? WHERE id = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM consola_accesorio WHERE id = ?";

    @Override
    public List<ConsolaAccesorio> listar() throws SQLException {
        List<ConsolaAccesorio> equipos = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));
                cliente.setId(rs.getInt("cliente_id"));
                ConsolaAccesorio equipo = new ConsolaAccesorio(
                        rs.getString("codigo"),
                        rs.getString("titulo"),
                        rs.getString("editorial"),
                        rs.getInt("anio_lanzamiento"),
                        rs.getInt("piezas"),
                        rs.getString("estado"),
                        cliente,
                        rs.getString("tipo_equipo"),
                        rs.getString("condicion_energia"));
                equipo.setId(rs.getInt("id"));
                equipos.add(equipo);
            }
        }
        return equipos;
    }

    @Override
    public void insertar(ConsolaAccesorio equipo) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, equipo.getCodigo());
            ps.setString(2, equipo.getTitulo());
            ps.setString(3, equipo.getEditorial());
            ps.setInt(4, equipo.getAnioLanzamiento());
            ps.setInt(5, equipo.getPiezas());
            ps.setString(6, equipo.getEstado());
            ps.setInt(7, equipo.getCliente().getId());
            ps.setString(8, equipo.getTipoEquipo());
            ps.setString(9, equipo.getCondicionEnergia());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se insertó el equipo " + equipo.getCodigo() + ".");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    equipo.setId(claves.getInt(1));
                }
            }
        }
    }

    @Override
    public void actualizar(ConsolaAccesorio equipo) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, equipo.getTitulo());
            ps.setString(2, equipo.getEditorial());
            ps.setInt(3, equipo.getAnioLanzamiento());
            ps.setInt(4, equipo.getPiezas());
            ps.setString(5, equipo.getEstado());
            ps.setInt(6, equipo.getCliente().getId());
            ps.setString(7, equipo.getTipoEquipo());
            ps.setString(8, equipo.getCondicionEnergia());
            ps.setInt(9, equipo.getId());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No existe un equipo con ID: " + equipo.getId() + ".");
            }
        }
    }

    @Override
    public void eliminar(ConsolaAccesorio equipo) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, equipo.getId());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No existe un equipo con ID: " + equipo.getId() + ".");
            }
        }
    }
}
