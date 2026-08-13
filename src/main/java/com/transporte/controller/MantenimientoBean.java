package com.transporte.controller;

import com.transporte.dao.MantenimientoDAO;
import com.transporte.dao.VehiculoDAO;
import com.transporte.model.Mantenimiento;
import com.transporte.model.Vehiculo;

import javax.faces.view.ViewScoped;
import javax.inject.Named;
import java.io.Serializable;
import java.util.Date;
import java.util.List;

@Named
@ViewScoped
public class MantenimientoBean implements Serializable {

    private final MantenimientoDAO dao = new MantenimientoDAO();
    private final VehiculoDAO vehiculoDAO = new VehiculoDAO();

    private List<Mantenimiento> lista;
    private Mantenimiento seleccionado = new Mantenimiento();
    private boolean nuevo;

    public List<Mantenimiento> getLista() {
        if (lista == null) {
            lista = dao.listarActivos();
        }
        return lista;
    }

    public List<Vehiculo> getVehiculos() {
        return vehiculoDAO.listarActivos();
    }

    public Mantenimiento getSeleccionado() { return seleccionado; }
    public void setSeleccionado(Mantenimiento seleccionado) { this.seleccionado = seleccionado; }

    public void prepararNuevo() {
        seleccionado = new Mantenimiento();
        seleccionado.setFecha(new Date());
        nuevo = true;
    }

    public void prepararEdicion(Mantenimiento m) {
        seleccionado = m;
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

    public void eliminar(Mantenimiento m) {
        dao.eliminar(m.getId());
        lista = null;
    }
}
