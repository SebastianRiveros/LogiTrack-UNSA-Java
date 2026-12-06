package com.unsa.logitrack.model.adapter;

import java.util.Map;

// Servicio externo incompatible (retorna millas y dólares USD)
public class ExternalGeoApiLegacy {
    private static final Map<String, double[]> RUTAS_MILLAS = Map.of(
        "Arequipa-Lima", new double[]{630.0, 12.0},
        "Arequipa-Cusco", new double[]{320.0, 8.5},
        "Arequipa-Tacna", new double[]{230.0, 6.0},
        "Arequipa-Trujillo", new double[]{965.0, 18.0},
        "Lima-Cusco", new double[]{685.0, 14.0},
        "Lima-Tacna", new double[]{795.0, 15.5},
        "Lima-Trujillo", new double[]{345.0, 7.5},
        "Cusco-Tacna", new double[]{510.0, 11.0},
        "Cusco-Trujillo", new double[]{995.0, 19.0},
        "Tacna-Trujillo", new double[]{1140.0, 21.5}
    );

    public double[] fetchLegacyQuote(String origin, String dest) {
        String k1 = origin + "-" + dest;
        String k2 = dest + "-" + origin;
        if (RUTAS_MILLAS.containsKey(k1)) return RUTAS_MILLAS.get(k1);
        if (RUTAS_MILLAS.containsKey(k2)) return RUTAS_MILLAS.get(k2);
        return new double[]{260.0, 7.5};
    }
}
