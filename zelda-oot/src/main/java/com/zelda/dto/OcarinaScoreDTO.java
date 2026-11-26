package com.zelda.dto;

public class OcarinaScoreDTO {
    private Integer id;
    private String jugador;
    private Integer cancionId;
    private String cancion;
    private Integer puntuacion;
    private String fecha;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getJugador() { return jugador; }
    public void setJugador(String jugador) { this.jugador = jugador; }

    public Integer getCancionId() { return cancionId; }
    public void setCancionId(Integer cancionId) { this.cancionId = cancionId; }

    public String getCancion() { return cancion; }
    public void setCancion(String cancion) { this.cancion = cancion; }

    public Integer getPuntuacion() { return puntuacion; }
    public void setPuntuacion(Integer puntuacion) { this.puntuacion = puntuacion; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
}