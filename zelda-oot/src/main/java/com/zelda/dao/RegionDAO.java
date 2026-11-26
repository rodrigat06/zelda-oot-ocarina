package com.zelda.dao;

import com.zelda.exception.DatabaseException;
import com.zelda.model.Region;
import com.zelda.util.DatabaseHelper;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RegionDAO {

    /**
     * Crea una nueva región en la base de datos.
     */
    public int create(Region region) throws DatabaseException {
        String sql = "INSERT INTO regiones (nombre, descripcion) VALUES (?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, region.getNombre());
            ps.setString(2, region.getDescripcion());
            int affected = ps.executeUpdate();

            if (affected == 0) {
                throw new DatabaseException("No se pudo crear la región. No se afectaron filas.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    region.setId(rs.getInt(1));
                    return rs.getInt(1);
                }
            }
            throw new DatabaseException("No se pudo obtener el ID generado.");

        } catch (SQLException e) {
            throw new DatabaseException("Error al crear la región: " + region.getNombre(), e);
        }
    }

    /**
     * Obtiene una región por su ID.
     */
    public Region findById(int id) throws DatabaseException {
        String sql = "SELECT id, nombre, descripcion FROM regiones WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToRegion(rs);
                }
            }
            return null;

        } catch (SQLException e) {
            throw new DatabaseException("Error al buscar región con ID: " + id, e);
        }
    }

    /**
     * Obtiene todas las regiones.
     */
    public List<Region> findAll() throws DatabaseException {
        String sql = "SELECT id, nombre, descripcion FROM regiones ORDER BY id";
        List<Region> regiones = new ArrayList<>();

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                regiones.add(mapRowToRegion(rs));
            }
            return regiones;

        } catch (SQLException e) {
            throw new DatabaseException("Error al obtener todas las regiones", e);
        }
    }

    /**
     * Actualiza una región existente.
     */
    public boolean update(Region region) throws DatabaseException {
        String sql = "UPDATE regiones SET nombre = ?, descripcion = ? WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, region.getNombre());
            ps.setString(2, region.getDescripcion());
            ps.setInt(3, region.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Error al actualizar la región: " + region.getNombre(), e);
        }
    }

    /**
     * Elimina una región por su ID.
     */
    public boolean delete(int id) throws DatabaseException {
        String sql = "DELETE FROM regiones WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Error al eliminar la región con ID: " + id, e);
        }
    }

    private Region mapRowToRegion(ResultSet rs) throws SQLException {
        Region region = new Region();
        region.setId(rs.getInt("id"));
        region.setNombre(rs.getString("nombre"));
        region.setDescripcion(rs.getString("descripcion"));
        return region;
    }
}
