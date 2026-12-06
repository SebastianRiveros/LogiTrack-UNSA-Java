package com.unsa.logitrack.model.adapter;

import com.unsa.logitrack.model.exception.DatosInvalidosException;

public interface ICalculadorRuta {
    double[] calcularRutaPen(String origen, String destino) throws DatosInvalidosException;
}
