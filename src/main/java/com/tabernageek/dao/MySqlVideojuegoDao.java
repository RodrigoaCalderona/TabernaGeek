package com.tabernageek.dao;

import com.tabernageek.model.Cliente;
import com.tabernageek.model.Videojuego;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MySqlVideojuegoDao implements ItemDao<Videojuego> {
    private static final String SQL_LISTAR =
            "SELECT v.id, v.codigo, v.titulo, v.editorial, v.anio_lanzamiento, v.piezas, v.estado, "
                    + "v.plataforma, v.clasificacion_edad, "
                    + "c.id AS cliente_id, c.rut, c.nombre, c.telefono "
                    + "FROM videojuego v "
                    + "JOIN cliente c ON c.id = v.cliente_id "
                    + "ORDER BY v.codigo";
    private static final String SQL_INSERTAR =
            "INSERT INTO videojuego (codigo, titulo, editorial, anio_lanzamiento, piezas, estado, cliente_id, "
                    + "plataforma, clasificacion_edad) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE videojuego SET titulo = ?, editorial = ?, anio_lanzamiento = ?, piezas = ?, estado = ?, "
                    + "cliente_id = ?, plataforma = ?, clasificacion_edad = ? WHERE id = ?";
    private static final String SQL_ELIMINAR = "DELETE FROM videojuego WHERE id = ?";

    @Override
    public List<Videojuego> listar() throws SQLException {
        List<Videojuego> juegos = new ArrayList<>();
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cliente cliente = new Cliente(rs.getString("rut"), rs.getString("nombre"), rs.getString("telefono"));
                cliente.setId(rs.getInt("cliente_id"));
                Videojuego juego = new Videojuego(
                        rs.getString("codigo"),
                        rs.getString("titulo"),
                        rs.getString("editorial"),
                        rs.getInt("anio_lanzamiento"),
                        rs.getInt("piezas"),
                        rs.getString("estado"),
                        cliente,
                        rs.getString("plataforma"),
                        rs.getString("clasificacion_edad"));
                juego.setId(rs.getInt("id"));
                juegos.add(juego);
            }
        }
        return juegos;
    }

    @Override
    public void insertar(Videojuego juego) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, juego.getCodigo());
            ps.setString(2, juego.getTitulo());
            ps.setString(3, juego.getEditorial());
            ps.setInt(4, juego.getAnioLanzamiento());
            ps.setInt(5, juego.getPiezas());
            ps.setString(6, juego.getEstado());
            ps.setInt(7, juego.getCliente().getId());
            ps.setString(8, juego.getPlataforma());
            ps.setString(9, juego.getClasificacion());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No se insertó el videojuego " + juego.getCodigo() + ".");
            }
            try (ResultSet claves = ps.getGeneratedKeys()) {
                if (claves.next()) {
                    juego.setId(claves.getInt(1));
                }
            }
        }
    }

    @Override
    public void actualizar(Videojuego juego) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, juego.getTitulo());
            ps.setString(2, juego.getEditorial());
            ps.setInt(3, juego.getAnioLanzamiento());
            ps.setInt(4, juego.getPiezas());
            ps.setString(5, juego.getEstado());
            ps.setInt(6, juego.getCliente().getId());
            ps.setString(7, juego.getPlataforma());
            ps.setString(8, juego.getClasificacion());
            ps.setInt(9, juego.getId());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No existe un videojuego con ID: " + juego.getId() + ".");
            }
        }
    }

    @Override
    public void eliminar(Videojuego juego) throws SQLException {
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ELIMINAR)) {
            ps.setInt(1, juego.getId());
            int filas = ps.executeUpdate();
            if (filas == 0) {
                throw new SQLException("No existe un videojuego con ID: " + juego.getId() + ".");
            }
        }
    }
}
