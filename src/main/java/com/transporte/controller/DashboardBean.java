package com.transporte.controller;

import com.transporte.dao.CombustibleDAO;
import com.transporte.dao.ConductorDAO;
import com.transporte.dao.MantenimientoDAO;
import com.transporte.dao.RutaDAO;
import com.transporte.dao.VehiculoDAO;
import com.transporte.model.Combustible;
import com.transporte.model.Conductor;
import com.transporte.model.Ruta;
import com.transporte.model.Vehiculo;
import org.primefaces.model.charts.ChartData;
import org.primefaces.model.charts.bar.BarChartDataSet;
import org.primefaces.model.charts.bar.BarChartModel;
import org.primefaces.model.charts.donut.DonutChartDataSet;
import org.primefaces.model.charts.donut.DonutChartModel;
import org.primefaces.model.charts.pie.PieChartDataSet;
import org.primefaces.model.charts.pie.PieChartModel;

import javax.faces.view.ViewScoped;
import javax.inject.Named;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;

@Named
@ViewScoped
public class DashboardBean implements Serializable {

    private final VehiculoDAO vehiculoDAO = new VehiculoDAO();
    private final ConductorDAO conductorDAO = new ConductorDAO();
    private final RutaDAO rutaDAO = new RutaDAO();
    private final MantenimientoDAO mantenimientoDAO = new MantenimientoDAO();
    private final CombustibleDAO combustibleDAO = new CombustibleDAO();

    private BarChartModel chartVehiculosEstado;
    private PieChartModel chartVehiculosTipo;
    private DonutChartModel chartConductoresEstado;
    private BarChartModel chartMantenimientoTipo;

    
    private String vista = "general";

    public String getVista() { return vista; }
    public void setVista(String vista) { this.vista = vista; }

    public void mostrarVistaGeneral() { this.vista = "general"; }
    public void mostrarVistaDatos() { this.vista = "datos"; }

    // KPIs
    public int getTotalVehiculos() { return vehiculoDAO.contarActivos(); }
    public int getTotalConductores() { return conductorDAO.contarActivos(); }
    public int getTotalRutas() { return rutaDAO.contarActivos(); }
    public int getVehiculosEnMantenimiento() { return vehiculoDAO.contarPorEstado("MANTENIMIENTO"); }

    public double getGastoCombustibleMes() { return combustibleDAO.totalMesActual(); }

    public String getGastoCombustibleMesFormateado() {
        return String.format("L %,.2f", getGastoCombustibleMes());
    }

    // Datos para vista de tablas
    public List<Vehiculo> getVehiculos() { return vehiculoDAO.listarActivos(); }
    public List<Conductor> getConductores() { return conductorDAO.listarActivos(); }
    public List<Ruta> getRutas() { return rutaDAO.listarActivos(); }
    public List<Combustible> getRegistrosCombustible() { return combustibleDAO.listarActivos(); }

    // Vehiculos por estado (barras)
    public BarChartModel getChartVehiculosEstado() {
        if (chartVehiculosEstado == null) {
            chartVehiculosEstado = construirBarChart(
                    vehiculoDAO.contarPorEstadoAgrupado(), "Vehiculos", "rgb(27,111,201)");
        }
        return chartVehiculosEstado;
    }

    // Vehiculos por tipo (pastel) 
    public PieChartModel getChartVehiculosTipo() {
        if (chartVehiculosTipo == null) {
            chartVehiculosTipo = construirPieChart(vehiculoDAO.contarPorTipoAgrupado());
        }
        return chartVehiculosTipo;
    }

    //  Conductores por estado (dona) 
    public DonutChartModel getChartConductoresEstado() {
        if (chartConductoresEstado == null) {
            chartConductoresEstado = construirDonutChart(conductorDAO.contarPorEstadoAgrupado());
        }
        return chartConductoresEstado;
    }

    //  Costo de mantenimiento por tipo (barras) 
    public BarChartModel getChartMantenimientoTipo() {
        if (chartMantenimientoTipo == null) {
            LinkedHashMap<String, Double> costos = mantenimientoDAO.costoPorTipoAgrupado();
            LinkedHashMap<String, Integer> convertido = new LinkedHashMap<>();
            costos.forEach((k, v) -> convertido.put(k, (int) Math.round(v)));
            chartMantenimientoTipo = construirBarChart(convertido, "Costo (L)", "rgb(217,130,43)");
        }
        return chartMantenimientoTipo;
    }

    private BarChartModel construirBarChart(LinkedHashMap<String, Integer> valores, String etiqueta, String color) {
        BarChartDataSet dataSet = new BarChartDataSet();
        dataSet.setLabel(etiqueta);
        dataSet.setData(new ArrayList<>(valores.values()));
        dataSet.setBackgroundColor(color);
        dataSet.setBorderColor(color);

        ChartData data = new ChartData();
        data.addChartDataSet(dataSet);
        data.setLabels(new ArrayList<>(valores.keySet()));

        BarChartModel model = new BarChartModel();
        model.setData(data);
        return model;
    }

    private PieChartModel construirPieChart(LinkedHashMap<String, Integer> valores) {
        PieChartDataSet dataSet = new PieChartDataSet();
        dataSet.setData(new ArrayList<>(valores.values()));
        dataSet.setBackgroundColor(paletaColores(valores.size()));

        ChartData data = new ChartData();
        data.addChartDataSet(dataSet);
        data.setLabels(new ArrayList<>(valores.keySet()));

        PieChartModel model = new PieChartModel();
        model.setData(data);
        return model;
    }

    private DonutChartModel construirDonutChart(LinkedHashMap<String, Integer> valores) {
        DonutChartDataSet dataSet = new DonutChartDataSet();
        dataSet.setData(new ArrayList<>(valores.values()));
        dataSet.setBackgroundColor(paletaColores(valores.size()));

        ChartData data = new ChartData();
        data.addChartDataSet(dataSet);
        data.setLabels(new ArrayList<>(valores.keySet()));

        DonutChartModel model = new DonutChartModel();
        model.setData(data);
        return model;
    }

    private List<String> paletaColores(int cantidad) {
        List<String> base = Arrays.asList(
                "rgb(15,139,141)", "rgb(27,111,201)", "rgb(217,130,43)",
                "rgb(192,57,43)", "rgb(26,156,94)", "rgb(142,68,173)");
        List<String> resultado = new ArrayList<>();
        for (int i = 0; i < cantidad; i++) {
            resultado.add(base.get(i % base.size()));
        }
        return resultado;
    }
}
