package com.zelda.service;

import com.zelda.dao.ObjetoDAO;
import com.zelda.dto.ObjetoDTO;
import com.zelda.exception.DatabaseException;
import com.zelda.model.Objeto;

import java.util.ArrayList;
import java.util.List;

public class ObjetoService {

    private final ObjetoDAO objetoDAO;

    private static final String[] TIPOS_VALIDOS = {"corazon", "llave", "item", "medicina"};

    public ObjetoService() {
        this.objetoDAO = new ObjetoDAO();
    }

    /**
     * Crea un nuevo objeto con validaciones de negocio.
     * - El nombre no puede estar vacío ni ser nulo.
     * - El tipo debe ser uno de: corazon, llave, item, medicina.
     * - No puede existir otro objeto con el mismo nombre.
     */
    public ObjetoDTO create(String nombre, String tipo, String descripcion) throws ServiceException {
        validarNombre(nombre);
        validarTipo(tipo);

        try {
            List<Objeto> existentes = objetoDAO.findAll();
            for (Objeto o : existentes) {
                if (o.getNombre().equalsIgnoreCase(nombre)) {
                    throw new ServiceException("Ya existe un objeto con el nombre: " + nombre);
                }
            }

            Objeto objeto = new Objeto();
            objeto.setNombre(nombre);
            objeto.setTipo(tipo);
            objeto.setDescripcion(descripcion);
            objetoDAO.create(objeto);
            return toDTO(objeto);
        } catch (DatabaseException e) {
            throw new ServiceException("Error al crear el objeto", e);
        }
    }

    /**
     * Obtiene un objeto por su ID.
     */
    public ObjetoDTO findById(int id) throws ServiceException {
        try {
            Objeto objeto = objetoDAO.findById(id);
            if (objeto == null) {
                return null;
            }
            return toDTO(objeto);
        } catch (DatabaseException e) {
            throw new ServiceException("Error al buscar el objeto con ID: " + id, e);
        }
    }

    /**
     * Obtiene todos los objetos.
     */
    public List<ObjetoDTO> findAll() throws ServiceException {
        List<ObjetoDTO> resultado = new ArrayList<>();
        try {
            List<Objeto> objetos = objetoDAO.findAll();
            for (Objeto o : objetos) {
                resultado.add(toDTO(o));
            }
            return resultado;
        } catch (DatabaseException e) {
            throw new ServiceException("Error al obtener los objetos", e);
        }
    }

    /**
     * Obtiene objetos filtrados por tipo.
     */
    public List<ObjetoDTO> findByTipo(String tipo) throws ServiceException {
        validarTipo(tipo);
        List<ObjetoDTO> resultado = new ArrayList<>();
        try {
            List<Objeto> objetos = objetoDAO.findByTipo(tipo);
            for (Objeto o : objetos) {
                resultado.add(toDTO(o));
            }
            return resultado;
        } catch (DatabaseException e) {
            throw new ServiceException("Error al buscar objetos por tipo: " + tipo, e);
        }
    }

    /**
     * Actualiza un objeto existente.
     * - El objeto debe existir.
     * - El nombre no puede estar vacío.
     * - El tipo debe ser válido.
     * - No puede haber otro objeto con el mismo nombre (excluyendo el actual).
     */
    public ObjetoDTO update(int id, String nombre, String tipo, String descripcion) throws ServiceException {
        validarNombre(nombre);
        validarTipo(tipo);

        try {
            Objeto existente = objetoDAO.findById(id);
            if (existente == null) {
                throw new ServiceException("No se encontró el objeto con ID: " + id);
            }

            List<Objeto> todas = objetoDAO.findAll();
            for (Objeto o : todas) {
                if (!o.getId().equals(id) && o.getNombre().equalsIgnoreCase(nombre)) {
                    throw new ServiceException("Ya existe otro objeto con el nombre: " + nombre);
                }
            }

            Objeto objeto = new Objeto();
            objeto.setId(id);
            objeto.setNombre(nombre);
            objeto.setTipo(tipo);
            objeto.setDescripcion(descripcion);
            objetoDAO.update(objeto);
            return toDTO(objeto);
        } catch (DatabaseException e) {
            throw new ServiceException("Error al actualizar el objeto", e);
        }
    }

    /**
     * Elimina un objeto por su ID.
     * - El objeto debe existir.
     * - No se puede eliminar si está asociado a alguna mazmorra (ON DELETE RESTRICT).
     */
    public boolean delete(int id) throws ServiceException {
        try {
            Objeto existente = objetoDAO.findById(id);
            if (existente == null) {
                throw new ServiceException("No se encontró el objeto con ID: " + id);
            }

            return objetoDAO.delete(id);
        } catch (DatabaseException e) {
            throw new ServiceException("Error al eliminar el objeto con ID: " + id, e);
        }
    }

    /**
     * Convierte un modelo Objeto a ObjetoDTO.
     */
    private ObjetoDTO toDTO(Objeto objeto) {
        ObjetoDTO dto = new ObjetoDTO();
        dto.setId(objeto.getId());
        dto.setNombre(objeto.getNombre());
        dto.setTipo(objeto.getTipo());
        dto.setDescripcion(objeto.getDescripcion());
        dto.setCantidad(null);
        return dto;
    }

    private void validarNombre(String nombre) throws ServiceException {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new ServiceException("El nombre del objeto no puede estar vacío");
        }
    }

    private void validarTipo(String tipo) throws ServiceException {
        if (tipo == null || tipo.trim().isEmpty()) {
            throw new ServiceException("El tipo del objeto no puede estar vacío");
        }
        for (String t : TIPOS_VALIDOS) {
            if (t.equalsIgnoreCase(tipo)) {
                return;
            }
        }
        throw new ServiceException("Tipo de objeto no válido: " + tipo + ". Tipos válidos: " + String.join(", ", TIPOS_VALIDOS));
    }
}
