package com.zelda.model;

public class Mazmorra {
    private Integer id;
    private String nombre;
    private String jefe;
    private String objeto;
    private Integer regionId;

    public Mazmorra() {}

    public Mazmorra(Integer id, String nombre, String jefe, String objeto, Integer regionId) {
        this.id = id;
        this.nombre = nombre;
        this.jefe = jefe;
        this.objeto = objeto;
        this.regionId = regionId;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getJefe() { return jefe; }
    public void setJefe(String jefe) { this.jefe = jefe; }

    public String getObjeto() { return objeto; }
    public void setObjeto(String objeto) { this.objeto = objeto; }

    public Integer getRegionId() { return regionId; }
    public void setRegionId(Integer regionId) { this.regionId = regionId; }
}
