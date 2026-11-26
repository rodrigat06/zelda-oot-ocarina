package com.zelda.dao;

import com.zelda.exception.DatabaseException;
import com.zelda.model.Mazmorra;
import com.zelda.util.DatabaseHelper;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MazmorraDAO {

    /**
     * Crea una nueva mazmorra en la base de datos.
     */
    public int create(Mazmorra mazmorra) throws DatabaseException {
        String sql = "INSERT INTO mazmorras (nombre, jefe, objeto, region_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, mazmorra.getNombre());
            ps.setString(2, mazmorra.getJefe());
            ps.setString(3, mazmorra.getObjeto());
            ps.setInt(4, mazmorra.getRegionId());
            int affected = ps.executeUpdate();

            if (affected == 0) {
                throw new DatabaseException("No se pudo crear la mazmorra. No se afectaron filas.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    mazmorra.setId(rs.getInt(1));
                    return rs.getInt(1);
                }
            }
            throw new DatabaseException("No se pudo obtener el ID generado.");

        } catch (SQLException e) {
            throw new DatabaseException("Error al crear la mazmorra: " + mazmorra.getNombre(), e);
        }
    }

    /**
     * Obtiene una mazmorra por su ID.
     */
    public Mazmorra findById(int id) throws DatabaseException {
        String sql = "SELECT id, nombre, jefe, objeto, region_id FROM mazmorras WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToMazmorra(rs);
                }
            }
            return null;

        } catch (SQLException e) {
            throw new DatabaseException("Error al buscar mazmorra con ID: " + id, e);
        }
    }

    /**
     * Obtiene todas las mazmorras.
     */
    public List<Mazmorra> findAll() throws DatabaseException {
        String sql = "SELECT id, nombre, jefe, objeto, region_id FROM mazmorras ORDER BY id";
        List<Mazmorra> mazmorras = new ArrayList<>();

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                mazmorras.add(mapRowToMazmorra(rs));
            }
            return mazmorras;

        } catch (SQLException e) {
            throw new DatabaseException("Error al obtener todas las mazmorras", e);
        }
    }

    /**
     * Obtiene las mazmorras de una región dada.
     */
    public List<Mazmorra> findByRegionId(int regionId) throws DatabaseException {
        String sql = "SELECT id, nombre, jefe, objeto, region_id FROM mazmorras WHERE region_id = ? ORDER BY id";
        List<Mazmorra> mazmorras = new ArrayList<>();

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, regionId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    mazmorras.add(mapRowToMazmorra(rs));
                }
            }
            return mazmorras;

        } catch (SQLException e) {
            throw new DatabaseException("Error al obtener mazmorras de la región: " + regionId, e);
        }
    }

    /**
     * Actualiza una mazmorra existente.
     */
    public boolean update(Mazmorra mazmorra) throws DatabaseException {
        String sql = "UPDATE mazmorras SET nombre = ?, jefe = ?, objeto = ?, region_id = ? WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, mazmorra.getNombre());
            ps.setString(2, mazmorra.getJefe());
            ps.setString(3, mazmorra.getObjeto());
            ps.setInt(4, mazmorra.getRegionId());
            ps.setInt(5, mazmorra.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Error al actualizar la mazmorra: " + mazmorra.getNombre(), e);
        }
    }

    /**
     * Elimina una mazmorra por su ID.
     */
    public boolean delete(int id) throws DatabaseException {
        String sql = "DELETE FROM mazmorras WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Error al eliminar la mazmorra con ID: " + id, e);
        }
    }

    private Mazmorra mapRowToMazmorra(ResultSet rs) throws SQLException {
        Mazmorra mazmorra = new Mazmorra();
        mazmorra.setId(rs.getInt("id"));
        mazmorra.setNombre(rs.getString("nombre"));
        mazmorra.setJefe(rs.getString("jefe"));
        mazmorra.setObjeto(rs.getString("objeto"));
        mazmorra.setRegionId(rs.getInt("region_id"));
        return mazmorra;
    }
}
