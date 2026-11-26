package com.zelda.control;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.zelda.dto.RegionDTO;
import com.zelda.service.RegionService;
import com.zelda.service.ServiceException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet("/api/regiones")
public class RegionServlet extends HttpServlet {

    private final RegionService regionService;
    private final ObjectMapper objectMapper;

    public RegionServlet() {
        this.regionService = new RegionService();
        this.objectMapper = new ObjectMapper();
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");

            String idParam = req.getParameter("id");

            if (idParam != null) {
                // GET /api/regiones?id=1 → obtener una región
                int id;
                try {
                    id = Integer.parseInt(idParam);
                } catch (NumberFormatException e) {
                    resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                    resp.getWriter().write(objectMapper.writeValueAsString(errorResponse("El ID debe ser un número válido")));
                    return;
                }

                RegionDTO dto = regionService.findById(id);
                if (dto == null) {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    resp.getWriter().write(objectMapper.writeValueAsString(errorResponse("Región no encontrada con ID: " + id)));
                    return;
                }

                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().write(objectMapper.writeValueAsString(dto));
            } else {
                // GET /api/regiones → obtener todas las regiones
                List<RegionDTO> regiones = regionService.findAll();
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.getWriter().write(objectMapper.writeValueAsString(regiones));
            }
        } catch (ServiceException e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write(objectMapper.writeValueAsString(errorResponse(e.getMessage())));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write(objectMapper.writeValueAsString(errorResponse("Error interno del servidor")));
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");

            Map<String, String> body = readBody(req);
            String nombre = body.get("nombre");
            String descripcion = body.get("descripcion");

            RegionDTO dto = regionService.create(nombre, descripcion);
            resp.setStatus(HttpServletResponse.SC_CREATED);
            resp.getWriter().write(objectMapper.writeValueAsString(dto));
        } catch (ServiceException e) {
            // Validaciones de negocio fallidas → 400 Bad Request
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write(objectMapper.writeValueAsString(errorResponse(e.getMessage())));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write(objectMapper.writeValueAsString(errorResponse("Error interno del servidor")));
        }
    }

    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");

            String idParam = req.getParameter("id");
            if (idParam == null) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write(objectMapper.writeValueAsString(errorResponse("El parámetro 'id' es obligatorio")));
                return;
            }

            int id;
            try {
                id = Integer.parseInt(idParam);
            } catch (NumberFormatException e) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write(objectMapper.writeValueAsString(errorResponse("El ID debe ser un número válido")));
                return;
            }

            Map<String, String> body = readBody(req);
            String nombre = body.get("nombre");
            String descripcion = body.get("descripcion");

            RegionDTO dto = regionService.update(id, nombre, descripcion);
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.getWriter().write(objectMapper.writeValueAsString(dto));
        } catch (ServiceException e) {
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().write(objectMapper.writeValueAsString(errorResponse(e.getMessage())));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write(objectMapper.writeValueAsString(errorResponse("Error interno del servidor")));
        }
    }

    @Override
    protected void doDelete(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            resp.setContentType("application/json");
            resp.setCharacterEncoding("UTF-8");

            String idParam = req.getParameter("id");
            if (idParam == null) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write(objectMapper.writeValueAsString(errorResponse("El parámetro 'id' es obligatorio")));
                return;
            }

            int id;
            try {
                id = Integer.parseInt(idParam);
            } catch (NumberFormatException e) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                resp.getWriter().write(objectMapper.writeValueAsString(errorResponse("El ID debe ser un número válido")));
                return;
            }

            boolean eliminado = regionService.delete(id);
            if (eliminado) {
                resp.setStatus(HttpServletResponse.SC_OK);
                Map<String, String> response = new HashMap<>();
                response.put("mensaje", "Región eliminada correctamente");
                resp.getWriter().write(objectMapper.writeValueAsString(response));
            } else {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                resp.getWriter().write(objectMapper.writeValueAsString(errorResponse("Región no encontrada con ID: " + id)));
            }
        } catch (ServiceException e) {
            // Si la región tiene mazmorras asociadas, es 400; si no existe, es 404
            if (e.getMessage().contains("No se encontró")) {
                resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            }
            resp.getWriter().write(objectMapper.writeValueAsString(errorResponse(e.getMessage())));
        } catch (Exception e) {
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().write(objectMapper.writeValueAsString(errorResponse("Error interno del servidor")));
        }
    }

    /**
     * Lee el cuerpo de la petición JSON y lo convierte a un Map.
     */
    private Map<String, String> readBody(HttpServletRequest req) throws IOException {
        String body = req.getReader().lines().reduce("", (a, b) -> a + b + b);
        if (body.isEmpty()) {
            return Collections.emptyMap();
        }
        try {
            Map<String, String> map = objectMapper.readValue(body, Map.class);
            return map;
        } catch (JsonProcessingException e) {
            throw new IOException("Cuerpo JSON inválido", e);
        }
    }

    /**
     * Crea un mapa de error para la respuesta JSON.
     */
    private Map<String, String> errorResponse(String mensaje) {
        Map<String, String> error = new HashMap<>();
        error.put("error", mensaje);
        return error;
    }
}
