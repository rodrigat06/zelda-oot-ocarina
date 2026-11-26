package com.zelda.service;

import com.zelda.dao.MazmorraDAO;
import com.zelda.dao.MazmorraObjetosDAO;
import com.zelda.dao.ObjetoDAO;
import com.zelda.dao.RegionDAO;
import com.zelda.dto.MazmorraDTO;
import com.zelda.dto.ObjetoDTO;
import com.zelda.exception.DatabaseException;
import com.zelda.model.Mazmorra;

import java.util.ArrayList;
import java.util.List;

public class MazmorraService {

    private final MazmorraDAO mazmorraDAO;
    private final RegionDAO regionDAO;
    private final MazmorraObjetosDAO mazmorraObjetosDAO;
    private final ObjetoDAO objetoDAO;

    public MazmorraService() {
        this.mazmorraDAO = new MazmorraDAO();
        this.regionDAO = new RegionDAO();
        this.mazmorraObjetosDAO = new MazmorraObjetosDAO();
        this.objetoDAO = new ObjetoDAO();
    }

    /**
     * Crea una nueva mazmorra con validaciones de negocio.
     * - Los campos nombre, jefe, objeto no pueden estar vacíos.
     * - La región referenciada debe existir.
     */
    public MazmorraDTO create(String nombre, String jefe, String objeto, int regionId) throws ServiceException {
        validarCamposObligatorios(nombre, jefe, objeto);

        try {
            // Verificar que la región existe
            if (regionDAO.findById(regionId) == null) {
                throw new ServiceException("No se encontró la región con ID: " + regionId);
            }

            Mazmorra mazmorra = new Mazmorra();
            mazmorra.setNombre(nombre);
            mazmorra.setJefe(jefe);
            mazmorra.setObjeto(objeto);
            mazmorra.setRegionId(regionId);
            mazmorraDAO.create(mazmorra);
            return toDTO(mazmorra);
        } catch (DatabaseException e) {
            throw new ServiceException("Error al crear la mazmorra", e);
        }
    }

    /**
     * Obtiene una mazmorra por su ID, enriquecida con región y objetos.
     */
    public MazmorraDTO findById(int id) throws ServiceException {
        try {
            Mazmorra mazmorra = mazmorraDAO.findById(id);
            if (mazmorra == null) {
                return null;
            }
            return toDTO(mazmorra);
        } catch (DatabaseException e) {
            throw new ServiceException("Error al buscar la mazmorra con ID: " + id, e);
        }
    }

    /**
     * Obtiene todas las mazmorras enriquecidas.
     */
    public List<MazmorraDTO> findAll() throws ServiceException {
        List<MazmorraDTO> resultado = new ArrayList<>();
        try {
            List<Mazmorra> mazmorras = mazmorraDAO.findAll();
            for (Mazmorra m : mazmorras) {
                resultado.add(toDTO(m));
            }
            return resultado;
        } catch (DatabaseException e) {
            throw new ServiceException("Error al obtener las mazmorras", e);
        }
    }

    /**
     * Obtiene las mazmorras de una región dada.
     */
    public List<MazmorraDTO> findByRegionId(int regionId) throws ServiceException {
        List<MazmorraDTO> resultado = new ArrayList<>();
        try {
            // Verificar que la región existe
            if (regionDAO.findById(regionId) == null) {
                throw new ServiceException("No se encontró la región con ID: " + regionId);
            }

            List<Mazmorra> mazmorras = mazmorraDAO.findByRegionId(regionId);
            for (Mazmorra m : mazmorras) {
                resultado.add(toDTO(m));
            }
            return resultado;
        } catch (DatabaseException e) {
            throw new ServiceException("Error al obtener mazmorras de la región: " + regionId, e);
        }
    }

    /**
     * Actualiza una mazmorra existente.
     * - La mazmorra debe existir.
     * - Los campos obligatorios no pueden estar vacíos.
     * - La región referenciada debe existir.
     */
    public MazmorraDTO update(int id, String nombre, String jefe, String objeto, int regionId) throws ServiceException {
        validarCamposObligatorios(nombre, jefe, objeto);

        try {
            Mazmorra existente = mazmorraDAO.findById(id);
            if (existente == null) {
                throw new ServiceException("No se encontró la mazmorra con ID: " + id);
            }

            if (regionDAO.findById(regionId) == null) {
                throw new ServiceException("No se encontró la región con ID: " + regionId);
            }

            Mazmorra mazmorra = new Mazmorra();
            mazmorra.setId(id);
            mazmorra.setNombre(nombre);
            mazmorra.setJefe(jefe);
            mazmorra.setObjeto(objeto);
            mazmorra.setRegionId(regionId);
            mazmorraDAO.update(mazmorra);
            return toDTO(mazmorra);
        } catch (DatabaseException e) {
            throw new ServiceException("Error al actualizar la mazmorra", e);
        }
    }

    /**
     * Elimina una mazmorra por su ID. Las asociaciones con objetos se eliminan en cascada.
     */
    public boolean delete(int id) throws ServiceException {
        try {
            Mazmorra existente = mazmorraDAO.findById(id);
            if (existente == null) {
                throw new ServiceException("No se encontró la mazmorra con ID: " + id);
            }

            return mazmorraDAO.delete(id);
        } catch (DatabaseException e) {
            throw new ServiceException("Error al eliminar la mazmorra con ID: " + id, e);
        }
    }

    /**
     * Asigna un objeto a una mazmorra con una cantidad dada.
     * - Ambos deben existir.
     * - La cantidad debe ser mayor a 0.
     */
    public void asignarObjeto(int mazmorraId, int objetoId, int cantidad) throws ServiceException {
        if (cantidad <= 0) {
            throw new ServiceException("La cantidad debe ser mayor a 0");
        }

        try {
            // Verificar que la mazmorra existe
            if (mazmorraDAO.findById(mazmorraId) == null) {
                throw new ServiceException("No se encontró la mazmorra con ID: " + mazmorraId);
            }

            // Verificar que el objeto existe
            if (objetoDAO.findById(objetoId) == null) {
                throw new ServiceException("No se encontró el objeto con ID: " + objetoId);
            }

            mazmorraObjetosDAO.assignObjectToMazmorra(mazmorraId, objetoId, cantidad);
        } catch (DatabaseException e) {
            throw new ServiceException("Error al asignar el objeto a la mazmorra", e);
        }
    }

    /**
     * Convierte un modelo Mazmorra a MazmorraDTO enriquecido con región y objetos.
     */
    private MazmorraDTO toDTO(Mazmorra mazmorra) throws ServiceException {
        try {
            // Obtener nombre de la región
            String regionNombre = "";
            com.zelda.model.Region region = regionDAO.findById(mazmorra.getRegionId());
            if (region != null) {
                regionNombre = region.getNombre();
            }

            // Obtener objetos de la mazmorra (el DAO ya devuelve ObjetoDTO con cantidad)
            List<ObjetoDTO> objetosDTO = mazmorraObjetosDAO.findObjectsByMazmorraId(mazmorra.getId());

            MazmorraDTO dto = new MazmorraDTO();
            dto.setId(mazmorra.getId());
            dto.setNombre(mazmorra.getNombre());
            dto.setJefe(mazmorra.getJefe());
            dto.setObjeto(mazmorra.getObjeto());
            dto.setRegionNombre(regionNombre);
            dto.setObjetos(objetosDTO);
            return dto;
        } catch (DatabaseException e) {
            throw new ServiceException("Error al convertir mazmorra a DTO", e);
        }
    }

    private void validarCamposObligatorios(String nombre, String jefe, String objeto) throws ServiceException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ServiceException("El nombre de la mazmorra no puede estar vacío");
        }
        if (jefe == null || jefe.trim().isEmpty()) {
            throw new ServiceException("El jefe de la mazmorra no puede estar vacío");
        }
        if (objeto == null || objeto.trim().isEmpty()) {
            throw new ServiceException("El objeto de la mazmorra no puede estar vacío");
        }
    }
}
