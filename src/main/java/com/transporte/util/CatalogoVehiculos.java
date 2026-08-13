package com.transporte.util;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;


public final class CatalogoVehiculos {

    private static final LinkedHashMap<String, List<String>> MARCAS_MODELOS = new LinkedHashMap<>();

    static {
        MARCAS_MODELOS.put("Toyota", Arrays.asList("Hiace", "Coaster", "Land Cruiser", "Hilux"));
        MARCAS_MODELOS.put("Mercedes-Benz", Arrays.asList("Sprinter", "OF-1721", "OH-1628"));
        MARCAS_MODELOS.put("Hino", Arrays.asList("AK", "FC", "RK"));
        MARCAS_MODELOS.put("Isuzu", Arrays.asList("NPR", "NQR", "LT"));
        MARCAS_MODELOS.put("Volvo", Arrays.asList("B270", "B7R"));
        MARCAS_MODELOS.put("International", Arrays.asList("3800", "4700"));
        MARCAS_MODELOS.put("Freightliner", Arrays.asList("FS-65", "Columbia"));
        MARCAS_MODELOS.put("Nissan", Arrays.asList("Urvan", "NV350"));
        MARCAS_MODELOS.put("Hyundai", Arrays.asList("County", "H1"));
        MARCAS_MODELOS.put("Mitsubishi Fuso", Arrays.asList("Rosa", "Canter"));
        MARCAS_MODELOS.put("Yutong", Arrays.asList("ZK6122"));
        MARCAS_MODELOS.put("King Long", Arrays.asList("XMQ6127"));
    }

    private CatalogoVehiculos() { }

    public static LinkedHashMap<String, List<String>> getMarcasModelos() {
        return MARCAS_MODELOS;
    }

    public static List<String> getMarcas() {
        return new java.util.ArrayList<>(MARCAS_MODELOS.keySet());
    }

    public static List<String> getModelos(String marca) {
        if (marca == null || !MARCAS_MODELOS.containsKey(marca)) {
            return Collections.emptyList();
        }
        return MARCAS_MODELOS.get(marca);
    }
}
