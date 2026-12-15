package com.tabernageek.dao;

import com.tabernageek.model.Cliente;
import com.tabernageek.model.JuegoMesa;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MySqlJuegoMesaDao implements ItemDao<JuegoMesa> {
    private static final String SQL_LISTAR =
            "SELECT j.id, j.codigo, j.titulo, j.editorial, j.anio_lanzamiento, j.piezas, j.estado, "
                    + "j.min_jugadores, j.duracion_min, "
                    + "c.id AS cliente_id, c.rut, c.nombre, c.telefono "
                    + "FROM juego_mesa j "
                    + "JOIN cliente c ON c.id = j.cliente_id "
                    + "ORDER BY j.codigo";
    private static final String SQL_INSERTAR =
            "INSERT INTO juego_mesa (codigo, titulo, editorial, anio_lanzamiento, piezas, estado, cliente_id, "
                    + "min_jugadores, duracion_min) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE juego_mesa SET titulo = ?, editorial = ?, anio_lanzamiento = ?, piezas = ?, estado = ?, "
                    + "cliente_id = ?, min_jugadores = ?, duracion_min = ? WHERE id = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM juego_mesa WHERE id = ?";

    @Override
    public List<JuegoMesa> listar() throws SQLException {
        List<JuegoMesa> juegos = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));
                cliente.setId(rs.getInt("cliente_id"));
                JuegoMesa juego = new JuegoMesa(
                        rs.getString("codigo"),
                        rs.getString("titulo"),
                        rs.getString("editorial"),
                        rs.getInt("anio_lanzamiento"),
                        rs.getInt("piezas"),
                        rs.getString("estado"),
                        cliente,
                        rs.getInt("min_jugadores"),
                        rs.getInt("duracion_min"));
                juego.setId(rs.getInt("id"));
                juegos.add(juego);
            }
        }
        return juegos;
    }

    @Override
    public void insertar(JuegoMesa juego) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, juego.getCodigo());
            ps.setString(2, juego.getTitulo());
            ps.setString(3, juego.getEditorial());
            ps.setInt(4, juego.getAnioLanzamiento());
            ps.setInt(5, juego.getPiezas());
            ps.setString(6, juego.getEstado());
            ps.setInt(7, juego.getCliente().getId());
            ps.setInt(8, juego.getMinJugadores());
            ps.setInt(9, juego.getDuracionMinutos());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se insertó el juego de mesa " + juego.getCodigo() + ".");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    juego.setId(claves.getInt(1));
                }
            }
        }
    }

    @Override
    public void actualizar(JuegoMesa juego) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, juego.getTitulo());
            ps.setString(2, juego.getEditorial());
            ps.setInt(3, juego.getAnioLanzamiento());
            ps.setInt(4, juego.getPiezas());
            ps.setString(5, juego.getEstado());
            ps.setInt(6, juego.getCliente().getId());
            ps.setInt(7, juego.getMinJugadores());
            ps.setInt(8, juego.getDuracionMinutos());
            ps.setInt(9, juego.getId());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No existe un juego de mesa con ID: " + juego.getId() + ".");
            }
        }
    }

    @Override
    public void eliminar(JuegoMesa juego) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, juego.getId());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No existe un juego de mesa con ID: " + juego.getId() + ".");
            }
        }
    }
}
