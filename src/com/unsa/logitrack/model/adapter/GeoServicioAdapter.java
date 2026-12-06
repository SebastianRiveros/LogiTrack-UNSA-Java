package com.unsa.logitrack.model.adapter;

import com.unsa.logitrack.model.exception.DatosInvalidosException;

// Adapter que traduce de millas/USD a kilómetros/soles (PEN)
public class GeoServicioAdapter implements ICalculadorRuta {
    private static final double MILLA_A_KM = 1.60934;
    private static final double USD_A_PEN = 3.75;
    private final ExternalGeoApiLegacy legacyApi;

    public GeoServicioAdapter(ExternalGeoApiLegacy legacyApi) {
        this.legacyApi = legacyApi;
    }

    @Override
    public double[] calcularRutaPen(String origen, String destino) throws DatosInvalidosException {
        if (origen.equals(destino)) {
            throw new DatosInvalidosException("La ciudad de origen y destino no pueden ser iguales.");
        }
        double[] raw = legacyApi.fetchLegacyQuote(origen, destino);
        double km = Math.round(raw[0] * MILLA_A_KM * 10.0) / 10.0;
        double pen = Math.round(raw[1] * USD_A_PEN * 100.0) / 100.0;
        return new double[]{km, pen};
    }
}
