package com.zelda.service;

import com.zelda.dao.OcarinaDAO;
import com.zelda.exception.DatabaseException;
import com.zelda.model.OcarinaSong;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OcarinaServiceTest {

    @Test
    void saveScoreTrimsPlayerAndAcceptsScoreBoundaries() throws ServiceException {
        TestOcarinaDAO dao = new TestOcarinaDAO();
        OcarinaService service = new OcarinaService(dao);

        service.saveScore("  Link  ", 1, 0);
        service.saveScore("Zelda", 1, 100);

        assertEquals("Link", dao.firstPlayer);
        assertEquals(100, dao.lastScore);
        assertEquals(2, dao.savedScores);
    }

    @Test
    void saveScoreRejectsBlankOrOverlongPlayerNames() {
        OcarinaService service = new OcarinaService(new TestOcarinaDAO());

        assertThrows(ServiceException.class, () -> service.saveScore("   ", 1, 50));
        assertThrows(ServiceException.class, () -> service.saveScore("a".repeat(31), 1, 50));
    }

    @Test
    void saveScoreRejectsScoresOutsideTheGameRange() {
        OcarinaService service = new OcarinaService(new TestOcarinaDAO());

        assertThrows(ServiceException.class, () -> service.saveScore("Link", 1, -1));
        assertThrows(ServiceException.class, () -> service.saveScore("Link", 1, 101));
    }

    @Test
    void saveScoreRequiresAnExistingSong() {
        TestOcarinaDAO dao = new TestOcarinaDAO();
        OcarinaService service = new OcarinaService(dao);

        assertThrows(ServiceException.class, () -> service.saveScore("Link", 2, 50));
        assertEquals(0, dao.savedScores);
    }

    private static class TestOcarinaDAO extends OcarinaDAO {
        private String lastPlayer;
        private String firstPlayer;
        private int lastScore;
        private int savedScores;

        @Override
        public OcarinaSong findSongById(int id) throws DatabaseException {
            if (id != 1) return null;
            OcarinaSong song = new OcarinaSong();
            song.setId(id);
            song.setNombre("Nana de Zelda");
            return song;
        }

        @Override
        public void createScore(String jugador, int cancionId, int puntuacion) {
            if (savedScores == 0) firstPlayer = jugador;
            lastPlayer = jugador;
            lastScore = puntuacion;
            savedScores++;
        }
    }
}