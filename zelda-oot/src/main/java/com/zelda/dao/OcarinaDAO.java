package com.zelda.dao;

import com.zelda.exception.DatabaseException;
import com.zelda.model.OcarinaScore;
import com.zelda.model.OcarinaSong;
import com.zelda.util.DatabaseHelper;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class OcarinaDAO {

    public void initialize() throws DatabaseException {
        String createSongs = "CREATE TABLE IF NOT EXISTS ocarina_canciones ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, nombre VARCHAR(80) NOT NULL UNIQUE, "
                + "descripcion VARCHAR(255) NOT NULL, secuencia VARCHAR(120) NOT NULL) ENGINE=InnoDB";
        String createScores = "CREATE TABLE IF NOT EXISTS ocarina_puntuaciones ("
                + "id INT AUTO_INCREMENT PRIMARY KEY, jugador VARCHAR(30) NOT NULL, "
                + "cancion_id INT NOT NULL, puntuacion TINYINT UNSIGNED NOT NULL, "
                + "creado_en TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                + "INDEX idx_ocarina_puntuaciones (puntuacion, creado_en), "
                + "FOREIGN KEY (cancion_id) REFERENCES ocarina_canciones(id) "
                + "ON DELETE RESTRICT ON UPDATE CASCADE) ENGINE=InnoDB";

        try (Connection conn = DatabaseHelper.getConnection(); Statement statement = conn.createStatement()) {
            statement.execute(createSongs);
            statement.execute(createScores);
            insertSeedSongs(conn);
        } catch (SQLException e) {
            throw new DatabaseException("Error al inicializar las tablas de la ocarina", e);
        }
    }

    public List<OcarinaSong> findAllSongs() throws DatabaseException {
        String sql = "SELECT id, nombre, descripcion, secuencia FROM ocarina_canciones ORDER BY id";
        List<OcarinaSong> songs = new ArrayList<>();

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                songs.add(mapSong(rs));
            }
            return songs;
        } catch (SQLException e) {
            throw new DatabaseException("Error al obtener las canciones de la ocarina", e);
        }
    }

    public OcarinaSong findSongById(int id) throws DatabaseException {
        String sql = "SELECT id, nombre, descripcion, secuencia FROM ocarina_canciones WHERE id = ?";
        try (Connection conn = DatabaseHelper.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapSong(rs) : null;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Error al buscar la canción con ID: " + id, e);
        }
    }

    public List<OcarinaScore> findTopScores() throws DatabaseException {
        String sql = "SELECT p.id, p.jugador, p.cancion_id, c.nombre AS cancion, p.puntuacion, p.creado_en "
                + "FROM ocarina_puntuaciones p JOIN ocarina_canciones c ON c.id = p.cancion_id "
                + "ORDER BY p.puntuacion DESC, p.creado_en DESC, p.id DESC LIMIT 10";
        List<OcarinaScore> scores = new ArrayList<>();

        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                scores.add(mapScore(rs));
            }
            return scores;
        } catch (SQLException e) {
            throw new DatabaseException("Error al obtener las puntuaciones de la ocarina", e);
        }
    }

    public void createScore(String jugador, int cancionId, int puntuacion) throws DatabaseException {
        String sql = "INSERT INTO ocarina_puntuaciones (jugador, cancion_id, puntuacion) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, jugador);
            ps.setInt(2, cancionId);
            ps.setInt(3, puntuacion);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Error al guardar la puntuación de la ocarina", e);
        }
    }

    private void insertSeedSongs(Connection conn) throws SQLException {
        String sql = "INSERT INTO ocarina_canciones (nombre, descripcion, secuencia) VALUES (?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE descripcion = VALUES(descripcion), secuencia = VALUES(secuencia)";
        String[][] songs = {
                {"Nana de Zelda", "Una melodía real que abre puertas y evoca a la princesa.",
                        "izquierda,arriba,derecha,izquierda,arriba,derecha"},
                {"Canción de Epona", "Una tonada sencilla para llamar a tu fiel compañera.",
                        "arriba,izquierda,derecha,arriba,izquierda,derecha"},
                {"Canción de Saria", "El alegre saludo de Saria desde el Bosque Kokiri.",
                        "abajo,derecha,izquierda,abajo,derecha,izquierda"},
                {"Canción del Sol", "Un canto que hace alternar el día y la noche.",
                        "derecha,abajo,arriba,derecha,abajo,arriba"},
                {"Canción del Tiempo", "El canto ancestral de la familia real de Hyrule.",
                        "derecha,a,abajo,derecha,a,abajo"},
                {"Canción de las Tormentas", "Una melodía misteriosa que convoca lluvia y truenos.",
                        "a,abajo,arriba,a,abajo,arriba"}
        };

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (String[] song : songs) {
                ps.setString(1, song[0]);
                ps.setString(2, song[1]);
                ps.setString(3, song[2]);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private OcarinaSong mapSong(ResultSet rs) throws SQLException {
        OcarinaSong song = new OcarinaSong();
        song.setId(rs.getInt("id"));
        song.setNombre(rs.getString("nombre"));
        song.setDescripcion(rs.getString("descripcion"));
        song.setSecuencia(rs.getString("secuencia"));
        return song;
    }

    private OcarinaScore mapScore(ResultSet rs) throws SQLException {
        OcarinaScore score = new OcarinaScore();
        score.setId(rs.getInt("id"));
        score.setJugador(rs.getString("jugador"));
        score.setCancionId(rs.getInt("cancion_id"));
        score.setCancion(rs.getString("cancion"));
        score.setPuntuacion(rs.getInt("puntuacion"));
        Timestamp fecha = rs.getTimestamp("creado_en");
        score.setFecha(fecha == null ? null : fecha.toLocalDateTime().toString());
        return score;
    }
}