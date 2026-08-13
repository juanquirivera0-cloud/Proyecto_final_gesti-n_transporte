package com.transporte.dao;

import com.transporte.model.PosicionGps;
import com.transporte.util.ConexionMySQL;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PosicionGpsDAO {

    private static final String SELECT_JOIN =
        "SELECT g.*, v.placa AS vehiculo_placa FROM posicion_gps g " +
        "LEFT JOIN vehiculo v ON g.vehiculo_id = v.id " +
        "ORDER BY g.fecha_hora DESC";

    public List<PosicionGps> listar() {
        List<PosicionGps> lista = new ArrayList<>();
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_JOIN);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listando posiciones GPS", e);
        }
        return lista;
    }

    public List<PosicionGps> listarUltimas(int limite) {
        String sql = "SELECT g.*, v.placa AS vehiculo_placa FROM posicion_gps g " +
                "LEFT JOIN vehiculo v ON g.vehiculo_id = v.id " +
                "ORDER BY g.fecha_hora DESC LIMIT ?";
        List<PosicionGps> lista = new ArrayList<>();
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listando ultimas posiciones GPS", e);
        }
        return lista;
    }

    public void crear(PosicionGps g) {
        String sql = "INSERT INTO posicion_gps (vehiculo_id, latitud, longitud, fecha_hora) VALUES (?,?,?,?)";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, g.getVehiculoId());
            ps.setDouble(2, g.getLatitud());
            ps.setDouble(3, g.getLongitud());
            ps.setTimestamp(4, new java.sql.Timestamp(g.getFechaHora().getTime()));
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error creando posicion GPS", e);
        }
    }

    public void actualizar(PosicionGps g) {
        String sql = "UPDATE posicion_gps SET vehiculo_id=?, latitud=?, longitud=?, fecha_hora=? WHERE id=?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, g.getVehiculoId());
            ps.setDouble(2, g.getLatitud());
            ps.setDouble(3, g.getLongitud());
            ps.setTimestamp(4, new java.sql.Timestamp(g.getFechaHora().getTime()));
            ps.setInt(5, g.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando posicion GPS", e);
        }
    }

    /** Eliminacion fisica: los registros GPS son historicos, no aplica soft delete. */
    public void eliminar(int id) {
        String sql = "DELETE FROM posicion_gps WHERE id = ?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error eliminando posicion GPS", e);
        }
    }

    private PosicionGps mapear(ResultSet rs) throws SQLException {
        PosicionGps g = new PosicionGps();
        g.setId(rs.getInt("id"));
        int vehiculoId = rs.getInt("vehiculo_id");
        g.setVehiculoId(rs.wasNull() ? null : vehiculoId);
        g.setLatitud(rs.getDouble("latitud"));
        g.setLongitud(rs.getDouble("longitud"));
        g.setFechaHora(rs.getTimestamp("fecha_hora"));
        g.setVehiculoPlaca(rs.getString("vehiculo_placa"));
        return g;
    }
}
