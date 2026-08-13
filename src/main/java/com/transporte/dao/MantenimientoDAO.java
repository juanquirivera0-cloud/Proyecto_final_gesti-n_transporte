package com.transporte.dao;

import com.transporte.model.Mantenimiento;
import com.transporte.util.ConexionMySQL;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MantenimientoDAO {

    private static final String SELECT_JOIN =
        "SELECT m.*, v.placa AS vehiculo_placa FROM mantenimiento m " +
        "LEFT JOIN vehiculo v ON m.vehiculo_id = v.id " +
        "WHERE m.activo = 1 ORDER BY m.fecha DESC";

    public List<Mantenimiento> listarActivos() {
        List<Mantenimiento> lista = new ArrayList<>();
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_JOIN);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listando mantenimientos", e);
        }
        return lista;
    }

    public int contarActivos() {
        String sql = "SELECT COUNT(*) FROM mantenimiento WHERE activo = 1";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error contando mantenimientos", e);
        }
    }

    /** Costo total de mantenimiento agrupado por tipo (Preventivo/Correctivo), para graficas del dashboard. */
    public java.util.LinkedHashMap<String, Double> costoPorTipoAgrupado() {
        java.util.LinkedHashMap<String, Double> resultado = new java.util.LinkedHashMap<>();
        String sql = "SELECT tipo, SUM(costo) AS total FROM mantenimiento WHERE activo = 1 GROUP BY tipo ORDER BY tipo";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.put(rs.getString("tipo"), rs.getDouble("total"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error agrupando costos de mantenimiento por tipo", e);
        }
        return resultado;
    }

    public List<Mantenimiento> listarPorVehiculo(int vehiculoId) {
        String sql = "SELECT m.*, v.placa AS vehiculo_placa FROM mantenimiento m " +
                "LEFT JOIN vehiculo v ON m.vehiculo_id = v.id " +
                "WHERE m.activo = 1 AND m.vehiculo_id = ? ORDER BY m.fecha DESC";
        List<Mantenimiento> lista = new ArrayList<>();
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, vehiculoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listando mantenimientos por vehiculo", e);
        }
        return lista;
    }

    public void crear(Mantenimiento m) {
        String sql = "INSERT INTO mantenimiento (vehiculo_id, fecha, tipo, costo, descripcion, activo) VALUES (?,?,?,?,?,1)";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, m.getVehiculoId());
            ps.setDate(2, new java.sql.Date(m.getFecha().getTime()));
            ps.setString(3, m.getTipo());
            ps.setDouble(4, m.getCosto());
            ps.setString(5, m.getDescripcion());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error creando mantenimiento", e);
        }
    }

    public void actualizar(Mantenimiento m) {
        String sql = "UPDATE mantenimiento SET vehiculo_id=?, fecha=?, tipo=?, costo=?, descripcion=? WHERE id=?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, m.getVehiculoId());
            ps.setDate(2, new java.sql.Date(m.getFecha().getTime()));
            ps.setString(3, m.getTipo());
            ps.setDouble(4, m.getCosto());
            ps.setString(5, m.getDescripcion());
            ps.setInt(6, m.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando mantenimiento", e);
        }
    }

    public void eliminar(int id) {
        String sql = "UPDATE mantenimiento SET activo = 0 WHERE id = ?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error eliminando mantenimiento", e);
        }
    }

    private Mantenimiento mapear(ResultSet rs) throws SQLException {
        Mantenimiento m = new Mantenimiento();
        m.setId(rs.getInt("id"));
        int vehiculoId = rs.getInt("vehiculo_id");
        m.setVehiculoId(rs.wasNull() ? null : vehiculoId);
        m.setFecha(rs.getDate("fecha"));
        m.setTipo(rs.getString("tipo"));
        m.setCosto(rs.getDouble("costo"));
        m.setDescripcion(rs.getString("descripcion"));
        m.setActivo(rs.getBoolean("activo"));
        m.setVehiculoPlaca(rs.getString("vehiculo_placa"));
        return m;
    }
}
