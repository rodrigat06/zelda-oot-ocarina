package com.zelda.service;

import com.zelda.dao.MazmorraDAO;
import com.zelda.dao.RegionDAO;
import com.zelda.dto.RegionDTO;
import com.zelda.exception.DatabaseException;
import com.zelda.model.Region;

import java.util.ArrayList;
import java.util.List;

public class RegionService {

    private final RegionDAO regionDAO;
    private final MazmorraDAO mazmorraDAO;

    public RegionService() {
        this.regionDAO = new RegionDAO();
        this.mazmorraDAO = new MazmorraDAO();
    }

    /**
     * Crea una nueva región con validaciones de negocio.
     * - El nombre no puede estar vacío ni ser nulo.
     * - No puede existir otra región con el mismo nombre.
     */
    public RegionDTO create(String nombre, String descripcion) throws ServiceException {
        validarNombre(nombre);

        try {
            List<Region> existentes = regionDAO.findAll();
            for (Region r : existentes) {
                if (r.getNombre().equalsIgnoreCase(nombre)) {
                    throw new ServiceException("Ya existe una región con el nombre: " + nombre);
                }
            }

            Region region = new Region();
            region.setNombre(nombre);
            region.setDescripcion(descripcion);
            regionDAO.create(region);
            return toDTO(region);
        } catch (DatabaseException e) {
            throw new ServiceException("Error al crear la región", e);
        }
    }

    /**
     * Obtiene una región por su ID. Devuelve null si no existe.
     */
    public RegionDTO findById(int id) throws ServiceException {
        try {
            Region region = regionDAO.findById(id);
            if (region == null) {
                return null;
            }
            return toDTO(region);
        } catch (DatabaseException e) {
            throw new ServiceException("Error al buscar la región con ID: " + id, e);
        }
    }

    /**
     * Obtiene todas las regiones con el conteo de mazmorras.
     */
    public List<RegionDTO> findAll() throws ServiceException {
        List<RegionDTO> resultado = new ArrayList<>();
        try {
            List<Region> regiones = regionDAO.findAll();
            for (Region region : regiones) {
                resultado.add(toDTO(region));
            }
            return resultado;
        } catch (DatabaseException e) {
            throw new ServiceException("Error al obtener las regiones", e);
        }
    }

    /**
     * Actualiza una región existente.
     * - La región debe existir.
     * - El nombre no puede estar vacío.
     * - No puede haber otra región con el mismo nombre (excluyendo la actual).
     */
    public RegionDTO update(int id, String nombre, String descripcion) throws ServiceException {
        validarNombre(nombre);

        try {
            Region existente = regionDAO.findById(id);
            if (existente == null) {
                throw new ServiceException("No se encontró la región con ID: " + id);
            }

            List<Region> todas = regionDAO.findAll();
            for (Region r : todas) {
                if (!r.getId().equals(id) && r.getNombre().equalsIgnoreCase(nombre)) {
                    throw new ServiceException("Ya existe otra región con el nombre: " + nombre);
                }
            }

            Region region = new Region();
            region.setId(id);
            region.setNombre(nombre);
            region.setDescripcion(descripcion);
            regionDAO.update(region);
            return toDTO(region);
        } catch (DatabaseException e) {
            throw new ServiceException("Error al actualizar la región", e);
        }
    }

    /**
     * Elimina una región por su ID.
     * - La región debe existir.
     * - No se puede eliminar si tiene mazmorras asociadas (ON DELETE RESTRICT).
     */
    public boolean delete(int id) throws ServiceException {
        try {
            Region existente = regionDAO.findById(id);
            if (existente == null) {
                throw new ServiceException("No se encontró la región con ID: " + id);
            }

            List<com.zelda.model.Mazmorra> mazmorras = mazmorraDAO.findByRegionId(id);
            if (!mazmorras.isEmpty()) {
                throw new ServiceException("No se puede eliminar la región porque tiene " + mazmorras.size() + " mazmorra(s) asociada(s)");
            }

            return regionDAO.delete(id);
        } catch (DatabaseException e) {
            throw new ServiceException("Error al eliminar la región con ID: " + id, e);
        }
    }

    /**
     * Convierte un modelo Region a RegionDTO con el conteo de mazmorras.
     */
    private RegionDTO toDTO(Region region) throws ServiceException {
        try {
            List<com.zelda.model.Mazmorra> mazmorras = mazmorraDAO.findByRegionId(region.getId());
            RegionDTO dto = new RegionDTO();
            dto.setId(region.getId());
            dto.setNombre(region.getNombre());
            dto.setDescripcion(region.getDescripcion());
            dto.setTotalMazmorras(mazmorras.size());
            return dto;
        } catch (DatabaseException e) {
            throw new ServiceException("Error al convertir región a DTO", e);
        }
    }

    private void validarNombre(String nombre) throws ServiceException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ServiceException("El nombre de la región no puede estar vacío");
        }
    }
}
