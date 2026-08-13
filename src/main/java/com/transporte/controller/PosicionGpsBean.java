package com.transporte.controller;

import com.transporte.dao.PosicionGpsDAO;
import com.transporte.dao.VehiculoDAO;
import com.transporte.model.PosicionGps;
import com.transporte.model.Vehiculo;

import javax.faces.view.ViewScoped;
import javax.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Random;

@Named
@ViewScoped
public class PosicionGpsBean implements Serializable {

    private final PosicionGpsDAO dao = new PosicionGpsDAO();
    private final VehiculoDAO vehiculoDAO = new VehiculoDAO();
    private final Random random = new Random();

    private List<PosicionGps> lista;
    private PosicionGps seleccionado = new PosicionGps();
    private boolean nuevo;

    // ===== Simulacion de rastreo =====
    private final List<double[]> ruta = construirRuta();
    private int pasoActual = 0;
    private boolean simulando = false;
    private Integer vehiculoSimuladoId;
    private double velocidadActual = 60;
    private Date ultimaActualizacion;

    private static List<double[]> construirRuta() {
        // Tegucigalpa (14.0723,-87.1921) -> Comayagua (14.4522,-87.6414), 9 waypoints interpolados
        double latOrigen = 14.0723, lonOrigen = -87.1921;
        double latDestino = 14.4522, lonDestino = -87.6414;
        int puntos = 9;
        List<double[]> waypoints = new ArrayList<>();
        for (int i = 0; i < puntos; i++) {
            double t = i / (double) (puntos - 1);
            double lat = latOrigen + (latDestino - latOrigen) * t;
            double lon = lonOrigen + (lonDestino - lonOrigen) * t;
            waypoints.add(new double[]{lat, lon});
        }
        return waypoints;
    }

    public List<PosicionGps> getLista() {
        if (lista == null) {
            lista = dao.listar();
        }
        return lista;
    }

    public List<Vehiculo> getVehiculos() {
        return vehiculoDAO.listarActivos();
    }

    public PosicionGps getSeleccionado() { return seleccionado; }
    public void setSeleccionado(PosicionGps seleccionado) { this.seleccionado = seleccionado; }

    public void prepararNuevo() {
        seleccionado = new PosicionGps();
        seleccionado.setFechaHora(new Date());
        nuevo = true;
    }

    public void prepararEdicion(PosicionGps g) {
        seleccionado = g;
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

    public void eliminar(PosicionGps g) {
        dao.eliminar(g.getId());
        lista = null;
    }

    // ===== Simulacion =====
    public Integer getVehiculoSimuladoId() { return vehiculoSimuladoId; }
    public void setVehiculoSimuladoId(Integer vehiculoSimuladoId) { this.vehiculoSimuladoId = vehiculoSimuladoId; }

    public boolean isSimulando() { return simulando; }

    public double getVelocidadActual() { return velocidadActual; }
    public Date getUltimaActualizacion() { return ultimaActualizacion; }

    public double getProgresoPorcentaje() {
        if (ruta.size() <= 1) return 0;
        return (pasoActual * 100.0) / (ruta.size() - 1);
    }

    public double[] getPosicionActual() {
        int idx = Math.min(pasoActual, ruta.size() - 1);
        return ruta.get(idx);
    }

    public void iniciarSimulacion() {
        if (vehiculoSimuladoId == null) {
            return;
        }
        simulando = true;
        pasoActual = 0;
        velocidadActual = 40 + random.nextInt(41);
        ultimaActualizacion = new Date();
    }

    public void detenerSimulacion() {
        simulando = false;
    }

    public void avanzarSimulacion() {
        if (!simulando || vehiculoSimuladoId == null) {
            return;
        }
        if (pasoActual >= ruta.size() - 1) {
            simulando = false;
            return;
        }
        pasoActual++;

        double[] punto = ruta.get(pasoActual);
        double jitterLat = (random.nextDouble() - 0.5) * 0.01;
        double jitterLon = (random.nextDouble() - 0.5) * 0.01;

        PosicionGps nueva = new PosicionGps();
        nueva.setVehiculoId(vehiculoSimuladoId);
        nueva.setLatitud(punto[0] + jitterLat);
        nueva.setLongitud(punto[1] + jitterLon);
        nueva.setFechaHora(new Date());
        dao.crear(nueva);

        velocidadActual = 40 + random.nextInt(41);
        ultimaActualizacion = new Date();
        lista = null;

        if (pasoActual >= ruta.size() - 1) {
            simulando = false;
        }
    }
}
