package com.transporte.controller;

import com.transporte.dao.CombustibleDAO;
import com.transporte.dao.VehiculoDAO;
import com.transporte.model.Combustible;
import com.transporte.model.Vehiculo;

import javax.faces.view.ViewScoped;
import javax.inject.Named;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Named
@ViewScoped
public class CombustibleBean implements Serializable {

    private final CombustibleDAO dao = new CombustibleDAO();
    private final VehiculoDAO vehiculoDAO = new VehiculoDAO();

    private List<Combustible> lista;
    private Combustible seleccionado = new Combustible();
    private boolean nuevo;

    public List<Combustible> getLista() {
        if (lista == null) {
            lista = dao.listarActivos();
        }
        return lista;
    }

    public List<Vehiculo> getVehiculos() {
        return vehiculoDAO.listarActivos();
    }

    public Combustible getSeleccionado() { return seleccionado; }
    public void setSeleccionado(Combustible seleccionado) { this.seleccionado = seleccionado; }

    public void prepararNuevo() {
        seleccionado = new Combustible();
        seleccionado.setFecha(new Date());
        nuevo = true;
    }

    public void prepararEdicion(Combustible c) {
        seleccionado = c;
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

    public void eliminar(Combustible c) {
        dao.eliminar(c.getId());
        lista = null;
    }
}
