package com.unsa.logitrack.model.entity;

import com.unsa.logitrack.model.exception.DatosInvalidosException;
import com.unsa.logitrack.model.exception.PesoExcedidoException;

public class PaqueteFragil extends Paquete {
    public PaqueteFragil(double pesoKg) throws DatosInvalidosException, PesoExcedidoException {
        super(pesoKg);
    }

    @Override
    public double calcularRecargo(double tarifaBase) {
        return Math.round(tarifaBase * 0.15 * 100.0) / 100.0; // +15% manipulación especial
    }

    @Override
    public String getTipo() {
        return "FRAGIL";
    }
}
