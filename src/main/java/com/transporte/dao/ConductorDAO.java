package com.transporte.dao;

import com.transporte.model.Conductor;
import com.transporte.util.ConexionMySQL;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ConductorDAO {

    public List<Conductor> listarActivos() {
        List<Conductor> lista = new ArrayList<>();
        String sql = "SELECT * FROM conductor WHERE activo = 1 ORDER BY id DESC";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listando conductores", e);
        }
        return lista;
    }

    public int contarActivos() {
        String sql = "SELECT COUNT(*) FROM conductor WHERE activo = 1";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        } catch (SQLException e) {
            throw new RuntimeException("Error contando conductores", e);
        }
    }

    /** Cantidad de conductores activos agrupados por estado (para graficas del dashboard). */
    public java.util.LinkedHashMap<String, Integer> contarPorEstadoAgrupado() {
        java.util.LinkedHashMap<String, Integer> resultado = new java.util.LinkedHashMap<>();
        String sql = "SELECT estado, COUNT(*) AS total FROM conductor WHERE activo = 1 GROUP BY estado ORDER BY estado";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.put(rs.getString("estado"), rs.getInt("total"));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error agrupando conductores por estado", e);
        }
        return resultado;
    }

    public void crear(Conductor c) {
        String sql = "INSERT INTO conductor (nombre, licencia, tipo_licencia, telefono, estado, activo) VALUES (?,?,?,?,?,1)";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getLicencia());
            ps.setString(3, c.getTipoLicencia());
            ps.setString(4, c.getTelefono());
            ps.setString(5, c.getEstado());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error creando conductor", e);
        }
    }

    public void actualizar(Conductor c) {
        String sql = "UPDATE conductor SET nombre=?, licencia=?, tipo_licencia=?, telefono=?, estado=? WHERE id=?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getLicencia());
            ps.setString(3, c.getTipoLicencia());
            ps.setString(4, c.getTelefono());
            ps.setString(5, c.getEstado());
            ps.setInt(6, c.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando conductor", e);
        }
    }

    public void eliminar(int id) {
        String sql = "UPDATE conductor SET activo = 0 WHERE id = ?";
        try (Connection con = ConexionMySQL.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error eliminando conductor", e);
        }
    }

    private Conductor mapear(ResultSet rs) throws SQLException {
        Conductor c = new Conductor();
        c.setId(rs.getInt("id"));
        c.setNombre(rs.getString("nombre"));
        c.setLicencia(rs.getString("licencia"));
        c.setTipoLicencia(rs.getString("tipo_licencia"));
        c.setTelefono(rs.getString("telefono"));
        c.setEstado(rs.getString("estado"));
        c.setActivo(rs.getBoolean("activo"));
        return c;
    }
}
