package com.transporte.model;

import java.io.Serializable;
import java.util.Date;

public class PosicionGps implements Serializable {
    private int id;
    private Integer vehiculoId;
    private double latitud;
    private double longitud;
    private Date fechaHora;

    private String vehiculoPlaca;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Integer getVehiculoId() { return vehiculoId; }
    public void setVehiculoId(Integer vehiculoId) { this.vehiculoId = vehiculoId; }

    public double getLatitud() { return latitud; }
    public void setLatitud(double latitud) { this.latitud = latitud; }

    public double getLongitud() { return longitud; }
    public void setLongitud(double longitud) { this.longitud = longitud; }

    public Date getFechaHora() { return fechaHora; }
    public void setFechaHora(Date fechaHora) { this.fechaHora = fechaHora; }

    public String getVehiculoPlaca() { return vehiculoPlaca; }
    public void setVehiculoPlaca(String vehiculoPlaca) { this.vehiculoPlaca = vehiculoPlaca; }
}
