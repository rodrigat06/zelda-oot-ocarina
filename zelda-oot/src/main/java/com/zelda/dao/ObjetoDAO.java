package com.zelda.dao;

import com.zelda.exception.DatabaseException;
import com.zelda.model.Objeto;
import com.zelda.util.DatabaseHelper;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ObjetoDAO {

    /**
     * Crea un nuevo objeto en la base de datos.
     */
    public int create(Objeto objeto) throws DatabaseException {
        String sql = "INSERT INTO objetos (nombre, tipo, descripcion) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, objeto.getNombre());
            ps.setString(2, objeto.getTipo());
            ps.setString(3, objeto.getDescripcion());
            int affected = ps.executeUpdate();

            if (affected == 0) {
                throw new DatabaseException("No se pudo crear el objeto. No se afectaron filas.");
            }

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    objeto.setId(rs.getInt(1));
                    return rs.getInt(1);
                }
            }
            throw new DatabaseException("No se pudo obtener el ID generado.");

        } catch (SQLException e) {
            throw new DatabaseException("Error al crear el objeto: " + objeto.getNombre(), e);
        }
    }

    /**
     * Obtiene un objeto por su ID.
     */
    public Objeto findById(int id) throws DatabaseException {
        String sql = "SELECT id, nombre, tipo, descripcion FROM objetos WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRowToObjeto(rs);
                }
            }
            return null;

        } catch (SQLException e) {
            throw new DatabaseException("Error al buscar objeto con ID: " + id, e);
        }
    }

    /**
     * Obtiene todos los objetos.
     */
    public List<Objeto> findAll() throws DatabaseException {
        String sql = "SELECT id, nombre, tipo, descripcion FROM objetos ORDER BY id";
        List<Objeto> objetos = new ArrayList<>();

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                objetos.add(mapRowToObjeto(rs));
            }
            return objetos;

        } catch (SQLException e) {
            throw new DatabaseException("Error al obtener todos los objetos", e);
        }
    }

    /**
     * Obtiene objetos por tipo (ej. "corazon", "llave", "item", "medicina").
     */
    public List<Objeto> findByTipo(String tipo) throws DatabaseException {
        String sql = "SELECT id, nombre, tipo, descripcion FROM objetos WHERE tipo = ? ORDER BY id";
        List<Objeto> objetos = new ArrayList<>();

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, tipo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    objetos.add(mapRowToObjeto(rs));
                }
            }
            return objetos;

        } catch (SQLException e) {
            throw new DatabaseException("Error al buscar objetos por tipo: " + tipo, e);
        }
    }

    /**
     * Actualiza un objeto existente.
     */
    public boolean update(Objeto objeto) throws DatabaseException {
        String sql = "UPDATE objetos SET nombre = ?, tipo = ?, descripcion = ? WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, objeto.getNombre());
            ps.setString(2, objeto.getTipo());
            ps.setString(3, objeto.getDescripcion());
            ps.setInt(4, objeto.getId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Error al actualizar el objeto: " + objeto.getNombre(), e);
        }
    }

    /**
     * Elimina un objeto por su ID.
     */
    public boolean delete(int id) throws DatabaseException {
        String sql = "DELETE FROM objetos WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Error al eliminar el objeto con ID: " + id, e);
        }
    }

    private Objeto mapRowToObjeto(ResultSet rs) throws SQLException {
        Objeto objeto = new Objeto();
        objeto.setId(rs.getInt("id"));
        objeto.setNombre(rs.getString("nombre"));
        objeto.setTipo(rs.getString("tipo"));
        objeto.setDescripcion(rs.getString("descripcion"));
        return objeto;
    }
}
