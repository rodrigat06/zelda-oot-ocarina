package com.zelda.dto;

public class MazmorraObjetosDTO {
    private Integer mazmorraId;
    private Integer objetoId;
    private Integer cantidad;

    public MazmorraObjetosDTO() {}

    public MazmorraObjetosDTO(Integer mazmorraId, Integer objetoId, Integer cantidad) {
        this.mazmorraId = mazmorraId;
        this.objetoId = objetoId;
        this.cantidad = cantidad;
    }

    public Integer getMazmorraId() { return mazmorraId; }
    public void setMazmorraId(Integer mazmorraId) { this.mazmorraId = mazmorraId; }

    public Integer getObjetoId() { return objetoId; }
    public void setObjetoId(Integer objetoId) { this.objetoId = objetoId; }

    public Integer getCantidad() { return cantidad; }
    public void setCantidad(Integer cantidad) { this.cantidad = cantidad; }
}
