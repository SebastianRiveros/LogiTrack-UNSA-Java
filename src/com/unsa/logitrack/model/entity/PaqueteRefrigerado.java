package com.unsa.logitrack.model.entity;

import com.unsa.logitrack.model.exception.DatosInvalidosException;
import com.unsa.logitrack.model.exception.PesoExcedidoException;

public class PaqueteRefrigerado extends Paquete {
    public PaqueteRefrigerado(double pesoKg) throws DatosInvalidosException, PesoExcedidoException {
        super(pesoKg);
    }

    @Override
    public double calcularRecargo(double tarifaBase) {
        return Math.round(tarifaBase * 0.25 * 100.0) / 100.0; // +25% cadena de frío
    }

    @Override
    public String getTipo() {
        return "REFRIGERADO";
    }
}
