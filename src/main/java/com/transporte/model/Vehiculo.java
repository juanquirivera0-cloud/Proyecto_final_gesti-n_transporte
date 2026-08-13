package com.transporte.model;

import java.io.Serializable;

public class Vehiculo implements Serializable {
    private int id;
    private String placa;
    private String marca;
    private String modelo;
    private int anio;
    private int capacidad;
    private String tipo = "BUS";
    private boolean elegible = true;
    private Integer conductorId;
    private String estado = "DISPONIBLE";
    private boolean activo = true;

    private String conductorNombre;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }

    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }

    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }

    public int getAnio() { return anio; }
    public void setAnio(int anio) { this.anio = anio; }

    public int getCapacidad() { return capacidad; }
    public void setCapacidad(int capacidad) { this.capacidad = capacidad; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public boolean isElegible() { return elegible; }
    public void setElegible(boolean elegible) { this.elegible = elegible; }

    public Integer getConductorId() { return conductorId; }
    public void setConductorId(Integer conductorId) { this.conductorId = conductorId; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }

    public String getConductorNombre() { return conductorNombre; }
    public void setConductorNombre(String conductorNombre) { this.conductorNombre = conductorNombre; }

    @Override
    public String toString() {
        return placa + " - " + marca + " " + modelo;
    }
}
