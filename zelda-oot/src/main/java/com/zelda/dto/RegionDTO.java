package com.zelda.dto;

public class RegionDTO {
    private Integer id;
    private String nombre;
    private String descripcion;
    private Integer totalMazmorras;

    public RegionDTO() {}

    public RegionDTO(Integer id, String nombre, String descripcion, Integer totalMazmorras) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.totalMazmorras = totalMazmorras;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public Integer getTotalMazmorras() { return totalMazmorras; }
    public void setTotalMazmorras(Integer totalMazmorras) { this.totalMazmorras = totalMazmorras; }
}
