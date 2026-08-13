package com.transporte.controller;

import com.transporte.dao.ConductorDAO;
import com.transporte.dao.RutaDAO;
import com.transporte.dao.VehiculoDAO;
import com.transporte.model.Conductor;
import com.transporte.model.Ruta;
import com.transporte.model.Vehiculo;

import javax.faces.view.ViewScoped;
import javax.inject.Named;
import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class RutaBean implements Serializable {

    private final RutaDAO dao = new RutaDAO();
    private final VehiculoDAO vehiculoDAO = new VehiculoDAO();
    private final ConductorDAO conductorDAO = new ConductorDAO();

    private List<Ruta> lista;
    private Ruta seleccionado = new Ruta();
    private boolean nuevo;

    public List<Ruta> getLista() {
        if (lista == null) {
            lista = dao.listarActivos();
        }
        return lista;
    }

    public List<Vehiculo> getVehiculos() {
        return vehiculoDAO.listarActivos();
    }

    public List<Conductor> getConductores() {
        return conductorDAO.listarActivos();
    }

    public Ruta getSeleccionado() { return seleccionado; }
    public void setSeleccionado(Ruta seleccionado) { this.seleccionado = seleccionado; }

    public void prepararNuevo() {
        seleccionado = new Ruta();
        nuevo = true;
    }

    public void prepararEdicion(Ruta r) {
        seleccionado = r;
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

    public void eliminar(Ruta r) {
        dao.eliminar(r.getId());
        lista = null;
    }
}
