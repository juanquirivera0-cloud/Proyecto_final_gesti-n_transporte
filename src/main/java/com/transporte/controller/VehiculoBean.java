package com.transporte.controller;

import com.transporte.dao.ConductorDAO;
import com.transporte.dao.VehiculoDAO;
import com.transporte.model.Conductor;
import com.transporte.model.Vehiculo;
import com.transporte.util.CatalogoVehiculos;

import javax.faces.view.ViewScoped;
import javax.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Named
@ViewScoped
public class VehiculoBean implements Serializable {

    private final VehiculoDAO dao = new VehiculoDAO();
    private final ConductorDAO conductorDAO = new ConductorDAO();

    private List<Vehiculo> lista;
    private Vehiculo seleccionado = new Vehiculo();
    private boolean nuevo;

    public List<Vehiculo> getLista() {
        if (lista == null) {
            lista = dao.listarActivos();
        }
        return lista;
    }

    public List<Conductor> getConductoresDisponibles() {
        return conductorDAO.listarActivos();
    }

    public List<String> getMarcas() {
        return new ArrayList<>(CatalogoVehiculos.getMarcasModelos().keySet());
    }

    public List<String> getModelosDisponibles() {
        if (seleccionado == null || seleccionado.getMarca() == null) {
            return Arrays.asList();
        }
        return CatalogoVehiculos.getModelos(seleccionado.getMarca());
    }

    public void onMarcaChange() {
        seleccionado.setModelo(null);
    }

    public Vehiculo getSeleccionado() { return seleccionado; }
    public void setSeleccionado(Vehiculo seleccionado) { this.seleccionado = seleccionado; }

    public void prepararNuevo() {
        seleccionado = new Vehiculo();
        nuevo = true;
    }

    public void prepararEdicion(Vehiculo v) {
        seleccionado = v;
        nuevo = false;
    }

    public void guardar() {
        if (nuevo) {
            dao.crear(seleccionado);
        } else {
            dao.actualizar(seleccionado);
        }
        lista = null;
    }

    public void eliminar(Vehiculo v) {
        dao.eliminar(v.getId());
        lista = null;
    }
}
