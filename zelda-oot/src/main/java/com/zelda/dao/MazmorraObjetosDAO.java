package com.zelda.dao;

import com.zelda.dto.MazmorraObjetosDTO;
import com.zelda.dto.ObjetoDTO;
import com.zelda.exception.DatabaseException;
import com.zelda.util.DatabaseHelper;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MazmorraObjetosDAO {

    /**
     * Asigna un objeto a una mazmorra con una cantidad dada.
     */
    public void assignObjectToMazmorra(int mazmorraId, int objetoId, int cantidad) throws DatabaseException {
        String sql = "INSERT INTO mazmorra_objetos (mazmorra_id, objeto_id, cantidad) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, mazmorraId);
            ps.setInt(2, objetoId);
            ps.setInt(3, cantidad);
            ps.executeUpdate();

        } catch (SQLException e) {
            throw new DatabaseException(
                "Error al asignar objeto " + objetoId + " a mazmorra " + mazmorraId, e);
        }
    }

    /**
     * Obtiene todos los objetos de una mazmorra dada.
     */
    public List<ObjetoDTO> findObjectsByMazmorraId(int mazmorraId) throws DatabaseException {
        String sql = """
            SELECT o.id, o.nombre, o.tipo, o.descripcion, mo.cantidad
            FROM mazmorra_objetos mo
            JOIN objetos o ON mo.objeto_id = o.id
            WHERE mo.mazmorra_id = ?
            ORDER BY o.id
            """;
        List<ObjetoDTO> objetos = new ArrayList<>();

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, mazmorraId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ObjetoDTO dto = new ObjetoDTO();
                    dto.setId(rs.getInt("id"));
                    dto.setNombre(rs.getString("nombre"));
                    dto.setTipo(rs.getString("tipo"));
                    dto.setDescripcion(rs.getString("descripcion"));
                    dto.setCantidad(rs.getInt("cantidad"));
                    objetos.add(dto);
                }
            }
            return objetos;

        } catch (SQLException e) {
            throw new DatabaseException("Error al obtener objetos de la mazmorra: " + mazmorraId, e);
        }
    }

    /**
     * Obtiene todas las asociaciones de una mazmorra.
     */
    public List<MazmorraObjetosDTO> findAllByMazmorraId(int mazmorraId) throws DatabaseException {
        String sql = "SELECT mazmorra_id, objeto_id, cantidad FROM mazmorra_objetos WHERE mazmorra_id = ? ORDER BY objeto_id";
        List<MazmorraObjetosDTO> lista = new ArrayList<>();

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, mazmorraId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MazmorraObjetosDTO dto = new MazmorraObjetosDTO();
                    dto.setMazmorraId(rs.getInt("mazmorra_id"));
                    dto.setObjetoId(rs.getInt("objeto_id"));
                    dto.setCantidad(rs.getInt("cantidad"));
                    lista.add(dto);
                }
            }
            return lista;

        } catch (SQLException e) {
            throw new DatabaseException("Error al obtener asociaciones de la mazmorra: " + mazmorraId, e);
        }
    }

    /**
     * Actualiza la cantidad de un objeto en una mazmorra.
     */
    public boolean updateCantidad(int mazmorraId, int objetoId, int cantidad) throws DatabaseException {
        String sql = "UPDATE mazmorra_objetos SET cantidad = ? WHERE mazmorra_id = ? AND objeto_id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, cantidad);
            ps.setInt(2, mazmorraId);
            ps.setInt(3, objetoId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                "Error al actualizar cantidad del objeto " + objetoId + " en mazmorra " + mazmorraId, e);
        }
    }

    /**
     * Elimina la asociación entre un objeto y una mazmorra.
     */
    public boolean delete(int mazmorraId, int objetoId) throws DatabaseException {
        String sql = "DELETE FROM mazmorra_objetos WHERE mazmorra_id = ? AND objeto_id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, mazmorraId);
            ps.setInt(2, objetoId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException(
                "Error al eliminar objeto " + objetoId + " de mazmorra " + mazmorraId, e);
        }
    }

    /**
     * Elimina todas las asociaciones de una mazmorra.
     */
    public boolean deleteAllByMazmorraId(int mazmorraId) throws DatabaseException {
        String sql = "DELETE FROM mazmorra_objetos WHERE mazmorra_id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, mazmorraId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new DatabaseException("Error al eliminar todas las asociaciones de la mazmorra: " + mazmorraId, e);
        }
    }
}
