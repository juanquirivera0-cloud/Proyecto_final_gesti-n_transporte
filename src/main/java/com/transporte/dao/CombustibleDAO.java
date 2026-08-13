package com.transporte.dao;

import com.transporte.model.Combustible;
import com.transporte.util.ConexionMySQL;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CombustibleDAO {

    private static final String SELECT_JOIN =
        "SELECT c.*, v.placa AS vehiculo_placa FROM combustible c " +
        "LEFT JOIN vehiculo v ON c.vehiculo_id = v.id " +
        "WHERE c.activo = 1 ORDER BY c.fecha DESC";

    public List<Combustible> listarActivos() {
        List<Combustible> lista = new ArrayList<>();
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_JOIN);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listando combustible", e);
        }
        return lista;
    }

    /** Suma de costo de combustible agrupado por mes (para el chart del dashboard). */
    public java.util.LinkedHashMap<String, Double> totalPorMes() {
        java.util.LinkedHashMap<String, Double> resultado = new java.util.LinkedHashMap<>();
        String sql = "SELECT DATE_FORMAT(fecha, '%Y-%m') AS mes, SUM(costo) AS total " +
                "FROM combustible WHERE activo = 1 GROUP BY mes ORDER BY mes";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.put(rs.getString("mes"), rs.getDouble("total"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error calculando totales de combustible", e);
        }
        return resultado;
    }

    /** Suma de costo de combustible del mes/año actual (para el KPI del dashboard, en Lempiras). */
    public double totalMesActual() {
        String sql = "SELECT COALESCE(SUM(costo),0) AS total FROM combustible " +
                "WHERE activo = 1 AND YEAR(fecha) = YEAR(CURDATE()) AND MONTH(fecha) = MONTH(CURDATE())";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble("total") : 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error calculando total de combustible del mes", e);
        }
    }

    public void crear(Combustible c) {
        String sql = "INSERT INTO combustible (vehiculo_id, fecha, litros, costo, activo) VALUES (?,?,?,?,1)";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, c.getVehiculoId());
            ps.setDate(2, new java.sql.Date(c.getFecha().getTime()));
            ps.setDouble(3, c.getLitros());
            ps.setDouble(4, c.getCosto());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error creando registro de combustible", e);
        }
    }

    public void actualizar(Combustible c) {
        String sql = "UPDATE combustible SET vehiculo_id=?, fecha=?, litros=?, costo=? WHERE id=?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setObject(1, c.getVehiculoId());
            ps.setDate(2, new java.sql.Date(c.getFecha().getTime()));
            ps.setDouble(3, c.getLitros());
            ps.setDouble(4, c.getCosto());
            ps.setInt(5, c.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando registro de combustible", e);
        }
    }

    public void eliminar(int id) {
        String sql = "UPDATE combustible SET activo = 0 WHERE id = ?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error eliminando registro de combustible", e);
        }
    }

    private Combustible mapear(ResultSet rs) throws SQLException {
        Combustible c = new Combustible();
        c.setId(rs.getInt("id"));
        int vehiculoId = rs.getInt("vehiculo_id");
        c.setVehiculoId(rs.wasNull() ? null : vehiculoId);
        c.setFecha(rs.getDate("fecha"));
        c.setLitros(rs.getDouble("litros"));
        c.setCosto(rs.getDouble("costo"));
        c.setActivo(rs.getBoolean("activo"));
        c.setVehiculoPlaca(rs.getString("vehiculo_placa"));
        return c;
    }
}
