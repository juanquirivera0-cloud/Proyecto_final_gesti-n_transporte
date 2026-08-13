package com.transporte.dao;

import com.transporte.model.Vehiculo;
import com.transporte.util.ConexionMySQL;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDAO {

    private static final String SELECT_JOIN =
        "SELECT v.*, c.nombre AS conductor_nombre FROM vehiculo v " +
        "LEFT JOIN conductor c ON v.conductor_id = c.id " +
        "WHERE v.activo = 1 ORDER BY v.id DESC";

    public List<Vehiculo> listarActivos() {
        List<Vehiculo> lista = new ArrayList<>();
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_JOIN);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listando vehiculos", e);
        }
        return lista;
    }

    public int contarActivos() {
        String sql = "SELECT COUNT(*) FROM vehiculo WHERE activo = 1";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error contando vehiculos", e);
        }
    }

    public int contarPorEstado(String estado) {
        String sql = "SELECT COUNT(*) FROM vehiculo WHERE activo = 1 AND estado = ?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error contando vehiculos por estado", e);
        }
    }

    /** Cantidad de vehiculos activos agrupados por estado (para graficas del dashboard). */
    public java.util.LinkedHashMap<String, Integer> contarPorEstadoAgrupado() {
        java.util.LinkedHashMap<String, Integer> resultado = new java.util.LinkedHashMap<>();
        String sql = "SELECT estado, COUNT(*) AS total FROM vehiculo WHERE activo = 1 GROUP BY estado ORDER BY estado";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.put(rs.getString("estado"), rs.getInt("total"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error agrupando vehiculos por estado", e);
        }
        return resultado;
    }

    /** Cantidad de vehiculos activos agrupados por tipo de unidad (para graficas del dashboard). */
    public java.util.LinkedHashMap<String, Integer> contarPorTipoAgrupado() {
        java.util.LinkedHashMap<String, Integer> resultado = new java.util.LinkedHashMap<>();
        String sql = "SELECT tipo, COUNT(*) AS total FROM vehiculo WHERE activo = 1 GROUP BY tipo ORDER BY total DESC";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.put(rs.getString("tipo"), rs.getInt("total"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error agrupando vehiculos por tipo", e);
        }
        return resultado;
    }

    public void crear(Vehiculo v) {
        String sql = "INSERT INTO vehiculo (placa, marca, modelo, anio, capacidad, tipo, elegible, conductor_id, estado, activo) VALUES (?,?,?,?,?,?,?,?,?,1)";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, v.getPlaca());
            ps.setString(2, v.getMarca());
            ps.setString(3, v.getModelo());
            ps.setInt(4, v.getAnio());
            ps.setInt(5, v.getCapacidad());
            ps.setString(6, v.getTipo());
            ps.setBoolean(7, v.isElegible());
            ps.setObject(8, v.getConductorId());
            ps.setString(9, v.getEstado());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error creando vehiculo", e);
        }
    }

    public void actualizar(Vehiculo v) {
        String sql = "UPDATE vehiculo SET placa=?, marca=?, modelo=?, anio=?, capacidad=?, tipo=?, elegible=?, conductor_id=?, estado=? WHERE id=?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, v.getPlaca());
            ps.setString(2, v.getMarca());
            ps.setString(3, v.getModelo());
            ps.setInt(4, v.getAnio());
            ps.setInt(5, v.getCapacidad());
            ps.setString(6, v.getTipo());
            ps.setBoolean(7, v.isElegible());
            ps.setObject(8, v.getConductorId());
            ps.setString(9, v.getEstado());
            ps.setInt(10, v.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando vehiculo", e);
        }
    }

    public void eliminar(int id) {
        String sql = "UPDATE vehiculo SET activo = 0 WHERE id = ?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error eliminando vehiculo", e);
        }
    }

    private Vehiculo mapear(ResultSet rs) throws SQLException {
        Vehiculo v = new Vehiculo();
        v.setId(rs.getInt("id"));
        v.setPlaca(rs.getString("placa"));
        v.setMarca(rs.getString("marca"));
        v.setModelo(rs.getString("modelo"));
        v.setAnio(rs.getInt("anio"));
        v.setCapacidad(rs.getInt("capacidad"));
        v.setTipo(rs.getString("tipo"));
        v.setElegible(rs.getBoolean("elegible"));
        int conductorId = rs.getInt("conductor_id");
        v.setConductorId(rs.wasNull() ? null : conductorId);
        v.setEstado(rs.getString("estado"));
        v.setActivo(rs.getBoolean("activo"));
        v.setConductorNombre(rs.getString("conductor_nombre"));
        return v;
    }
}
