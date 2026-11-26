package com.zelda.control;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zelda.exception.DatabaseException;
import com.zelda.service.OcarinaService;
import com.zelda.service.ServiceException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet(value = "/api/ocarina/*", loadOnStartup = 1)
public class OcarinaServlet extends HttpServlet {

    private final OcarinaService ocarinaService = new OcarinaService();
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void init() throws ServletException {
        try {
            ocarinaService.initialize();
        } catch (ServiceException e) {
            throw new ServletException("No se pudo inicializar el juego de la ocarina", e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        prepareJson(resp);
        try {
            String path = req.getPathInfo();
            if ("/canciones".equals(path)) {
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().write(objectMapper.writeValueAsString(ocarinaService.findSongs()));
            } else if ("/puntuaciones".equals(path)) {
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().write(objectMapper.writeValueAsString(ocarinaService.findTopScores()));
            } else {
                writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Ruta de ocarina no encontrada");
            }
        } catch (ServiceException e) {
            writeError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "No se pudieron cargar los datos de la ocarina");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        prepareJson(resp);
        if (!"/puntuaciones".equals(req.getPathInfo())) {
            writeError(resp, HttpServletResponse.SC_NOT_FOUND, "Ruta de ocarina no encontrada");
            return;
        }

        JsonNode body;
        try {
            body = objectMapper.readTree(req.getReader());
        } catch (IOException e) {
            writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "El cuerpo JSON no es válido");
            return;
        }
        if (body == null || !body.isObject()) {
            writeError(resp, HttpServletResponse.SC_BAD_REQUEST, "El cuerpo JSON no es válido");
            return;
        }

        String jugador = body.path("jugador").asText(null);
        Integer cancionId = body.path("cancionId").isIntegralNumber()
                ? body.path("cancionId").intValue() : null;
        Integer puntuacion = body.path("puntuacion").isIntegralNumber()
                ? body.path("puntuacion").intValue() : null;

        try {
            ocarinaService.saveScore(jugador, cancionId, puntuacion);
            resp.setStatus(HttpServletResponse.SC_CREATED);
            resp.getWriter().write(objectMapper.writeValueAsString(Map.of("guardado", true)));
        } catch (ServiceException e) {
            int status = e.getCause() instanceof DatabaseException
                    ? HttpServletResponse.SC_INTERNAL_SERVER_ERROR : HttpServletResponse.SC_BAD_REQUEST;
            writeError(resp, status, status == HttpServletResponse.SC_BAD_REQUEST
                    ? e.getMessage() : "No se pudo guardar la puntuación");
        }
    }

    private void prepareJson(HttpServletResponse resp) {
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
    }

    private void writeError(HttpServletResponse resp, int status, String message) throws IOException {
        resp.setStatus(status);
        Map<String, String> error = new HashMap<>();
        error.put("error", message);
        resp.getWriter().write(objectMapper.writeValueAsString(error));
    }
}