package com.zelda.service;

import com.zelda.dao.OcarinaDAO;
import com.zelda.dto.OcarinaScoreDTO;
import com.zelda.dto.OcarinaSongDTO;
import com.zelda.exception.DatabaseException;
import com.zelda.model.OcarinaScore;
import com.zelda.model.OcarinaSong;

import java.util.ArrayList;
import java.util.List;

public class OcarinaService {

    private final OcarinaDAO ocarinaDAO;

    public OcarinaService() {
        this(new OcarinaDAO());
    }

    public OcarinaService(OcarinaDAO ocarinaDAO) {
        this.ocarinaDAO = ocarinaDAO;
    }

    public void initialize() throws ServiceException {
        try {
            ocarinaDAO.initialize();
        } catch (DatabaseException e) {
            throw new ServiceException("Error al inicializar el juego de la ocarina", e);
        }
    }

    public List<OcarinaSongDTO> findSongs() throws ServiceException {
        try {
            List<OcarinaSongDTO> songs = new ArrayList<>();
            for (OcarinaSong song : ocarinaDAO.findAllSongs()) {
                songs.add(toSongDTO(song));
            }
            return songs;
        } catch (DatabaseException e) {
            throw new ServiceException("Error al obtener las canciones de la ocarina", e);
        }
    }

    public List<OcarinaScoreDTO> findTopScores() throws ServiceException {
        try {
            List<OcarinaScoreDTO> scores = new ArrayList<>();
            for (OcarinaScore score : ocarinaDAO.findTopScores()) {
                scores.add(toScoreDTO(score));
            }
            return scores;
        } catch (DatabaseException e) {
            throw new ServiceException("Error al obtener las puntuaciones", e);
        }
    }

    public void saveScore(String jugador, Integer cancionId, Integer puntuacion) throws ServiceException {
        String nombreValidado = validarJugador(jugador);
        if (cancionId == null || cancionId < 1) {
            throw new ServiceException("Selecciona una canción válida");
        }
        if (puntuacion == null || puntuacion < 0 || puntuacion > 100) {
            throw new ServiceException("La puntuación debe estar entre 0 y 100");
        }

        try {
            if (ocarinaDAO.findSongById(cancionId) == null) {
                throw new ServiceException("No se encontró la canción con ID: " + cancionId);
            }
            ocarinaDAO.createScore(nombreValidado, cancionId, puntuacion);
        } catch (DatabaseException e) {
            throw new ServiceException("Error al guardar la puntuación", e);
        }
    }

    private String validarJugador(String jugador) throws ServiceException {
        if (jugador == null || jugador.trim().isEmpty()) {
            throw new ServiceException("Escribe un nombre para guardar la puntuación");
        }
        String nombre = jugador.trim();
        if (nombre.length() > 30) {
            throw new ServiceException("El nombre no puede superar los 30 caracteres");
        }
        return nombre;
    }

    private OcarinaSongDTO toSongDTO(OcarinaSong song) {
        OcarinaSongDTO dto = new OcarinaSongDTO();
        dto.setId(song.getId());
        dto.setNombre(song.getNombre());
        dto.setDescripcion(song.getDescripcion());
        dto.setSecuencia(song.getSecuencia());
        return dto;
    }

    private OcarinaScoreDTO toScoreDTO(OcarinaScore score) {
        OcarinaScoreDTO dto = new OcarinaScoreDTO();
        dto.setId(score.getId());
        dto.setJugador(score.getJugador());
        dto.setCancionId(score.getCancionId());
        dto.setCancion(score.getCancion());
        dto.setPuntuacion(score.getPuntuacion());
        dto.setFecha(score.getFecha());
        return dto;
    }
}