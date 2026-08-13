package com.transporte.model;

import java.io.Serializable;
import java.util.Date;

public class Combustible implements Serializable {
    private int id;
    private Integer vehiculoId;
    private Date fecha;
    private double litros;
    private double costo;
    private boolean activo = true;

    private String vehiculoPlaca;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public Integer getVehiculoId() { return vehiculoId; }
    public void setVehiculoId(Integer vehiculoId) { this.vehiculoId = vehiculoId; }

    public Date getFecha() { return fecha; }
    public void setFecha(Date fecha) { this.fecha = fecha; }

    public double getLitros() { return litros; }
    public void setLitros(double litros) { this.litros = litros; }

    public double getCosto() { return costo; }
    public void setCosto(double costo) { this.costo = costo; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public String getVehiculoPlaca() { return vehiculoPlaca; }
    public void setVehiculoPlaca(String vehiculoPlaca) { this.vehiculoPlaca = vehiculoPlaca; }
}
