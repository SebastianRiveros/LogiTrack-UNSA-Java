package com.unsa.logitrack.model.entity;

import com.unsa.logitrack.model.exception.DatosInvalidosException;
import com.unsa.logitrack.model.exception.PesoExcedidoException;

public abstract class Paquete {
    private final double pesoKg;

    public Paquete(double pesoKg) throws DatosInvalidosException, PesoExcedidoException {
        if (pesoKg <= 0) {
            throw new DatosInvalidosException("El peso debe ser mayor a 0 kg.");
        }
        if (pesoKg > 500) {
            throw new PesoExcedidoException("El peso máximo permitido por encomienda es 500 kg.");
        }
        this.pesoKg = pesoKg;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public abstract double calcularRecargo(double tarifaBase);
    public abstract String getTipo();
}
