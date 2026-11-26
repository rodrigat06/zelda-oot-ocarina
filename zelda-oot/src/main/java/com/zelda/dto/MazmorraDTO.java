package com.zelda.dto;

import java.util.List;

public class MazmorraDTO {
    private Integer id;
    private String nombre;
    private String jefe;
    private String objeto;
    private String regionNombre;
    private List<ObjetoDTO> objetos;

    public MazmorraDTO() {}

    public MazmorraDTO(Integer id, String nombre, String jefe, String objeto,
                       String regionNombre, List<ObjetoDTO> objetos) {
        this.id = id;
        this.nombre = nombre;
        this.jefe = jefe;
        this.objeto = objeto;
        this.regionNombre = regionNombre;
        this.objetos = objetos;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getJefe() { return jefe; }
    public void setJefe(String jefe) { this.jefe = jefe; }

    public String getObjeto() { return objeto; }
    public void setObjeto(String objeto) { this.objeto = objeto; }

    public String getRegionNombre() { return regionNombre; }
    public void setRegionNombre(String regionNombre) { this.regionNombre = regionNombre; }

    public List<ObjetoDTO> getObjetos() { return objetos; }
    public void setObjetos(List<ObjetoDTO> objetos) { this.objetos = objetos; }
}
