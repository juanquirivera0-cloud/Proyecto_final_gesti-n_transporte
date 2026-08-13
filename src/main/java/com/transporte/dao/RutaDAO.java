package com.transporte.dao;

import com.transporte.model.Ruta;
import com.transporte.util.ConexionMySQL;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RutaDAO {

    private static final String SELECT_JOIN =
        "SELECT r.*, v.placa AS vehiculo_placa, c.nombre AS conductor_nombre " +
        "FROM ruta r " +
        "LEFT JOIN vehiculo v ON r.vehiculo_id = v.id " +
        "LEFT JOIN conductor c ON r.conductor_id = c.id " +
        "WHERE r.activo = 1 ORDER BY r.id DESC";

    public List<Ruta> listarActivos() {
        List<Ruta> lista = new ArrayList<>();
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_JOIN);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listando rutas", e);
        }
        return lista;
    }

    public int contarActivos() {
        String sql = "SELECT COUNT(*) FROM ruta WHERE activo = 1";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error contando rutas", e);
        }
    }

    /** Distancia en km por ruta (origen-destino), para graficas del dashboard. Limitado a las mas largas. */
    public java.util.LinkedHashMap<String, Double> distanciaPorRuta() {
        java.util.LinkedHashMap<String, Double> resultado = new java.util.LinkedHashMap<>();
        String sql = "SELECT origen, destino, distancia_km FROM ruta WHERE activo = 1 ORDER BY distancia_km DESC LIMIT 6";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String etiqueta = rs.getString("origen") + " - " + rs.getString("destino");
                resultado.put(etiqueta, rs.getDouble("distancia_km"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error obteniendo distancias de rutas", e);
        }
        return resultado;
    }

    public void crear(Ruta r) {
        String sql = "INSERT INTO ruta (origen, destino, distancia_km, vehiculo_id, conductor_id, activo) VALUES (?,?,?,?,?,1)";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, r.getOrigen());
            ps.setString(2, r.getDestino());
            ps.setDouble(3, r.getDistanciaKm());
            ps.setObject(4, r.getVehiculoId());
            ps.setObject(5, r.getConductorId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error creando ruta", e);
        }
    }

    public void actualizar(Ruta r) {
        String sql = "UPDATE ruta SET origen=?, destino=?, distancia_km=?, vehiculo_id=?, conductor_id=? WHERE id=?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, r.getOrigen());
            ps.setString(2, r.getDestino());
            ps.setDouble(3, r.getDistanciaKm());
            ps.setObject(4, r.getVehiculoId());
            ps.setObject(5, r.getConductorId());
            ps.setInt(6, r.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando ruta", e);
        }
    }

    public void eliminar(int id) {
        String sql = "UPDATE ruta SET activo = 0 WHERE id = ?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error eliminando ruta", e);
        }
    }

    private Ruta mapear(ResultSet rs) throws SQLException {
        Ruta r = new Ruta();
        r.setId(rs.getInt("id"));
        r.setOrigen(rs.getString("origen"));
        r.setDestino(rs.getString("destino"));
        r.setDistanciaKm(rs.getDouble("distancia_km"));
        int vehiculoId = rs.getInt("vehiculo_id");
        r.setVehiculoId(rs.wasNull() ? null : vehiculoId);
        int conductorId = rs.getInt("conductor_id");
        r.setConductorId(rs.wasNull() ? null : conductorId);
        r.setActivo(rs.getBoolean("activo"));
        r.setVehiculoPlaca(rs.getString("vehiculo_placa"));
        r.setConductorNombre(rs.getString("conductor_nombre"));
        return r;
    }
}
