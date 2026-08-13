package com.transporte.controller;

import com.transporte.dao.ConductorDAO;
import com.transporte.model.Conductor;

import javax.faces.view.ViewScoped;
import javax.inject.Named;
import java.io.Serializable;
import java.util.List;

@Named
@ViewScoped
public class ConductorBean implements Serializable {

    private final ConductorDAO dao = new ConductorDAO();

    private List<Conductor> lista;
    private Conductor seleccionado = new Conductor();
    private boolean nuevo;

    public List<Conductor> getLista() {
        if (lista == null) {
            lista = dao.listarActivos();
        }
        return lista;
    }

    public Conductor getSeleccionado() { return seleccionado; }
    public void setSeleccionado(Conductor seleccionado) { this.seleccionado = seleccionado; }

    public void prepararNuevo() {
        seleccionado = new Conductor();
        nuevo = true;
    }

    public void prepararEdicion(Conductor c) {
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

    public void eliminar(Conductor c) {
        dao.eliminar(c.getId());
        lista = null;
    }
}
