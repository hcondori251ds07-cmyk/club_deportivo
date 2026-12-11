package com.club.deportivo.model;

public class Equipo {
    public long id;
    public String dniDelegado;
    public String nombre;
    public String logotipoUrl;
    public String estado = EstadoEquipo.ACTIVO;
    public String nombreDelegado;
}
