package com.unsa.logitrack.model.entity;

import com.unsa.logitrack.model.exception.DatosInvalidosException;
import com.unsa.logitrack.model.exception.PesoExcedidoException;

public class PaqueteEstandar extends Paquete {
    public PaqueteEstandar(double pesoKg) throws DatosInvalidosException, PesoExcedidoException {
        super(pesoKg);
    }

    @Override
    public double calcularRecargo(double tarifaBase) {
        return 0.0;
    }

    @Override
    public String getTipo() {
        return "ESTANDAR";
    }
}
