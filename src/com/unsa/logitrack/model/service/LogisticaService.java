package com.unsa.logitrack.model.service;

import com.unsa.logitrack.model.adapter.ICalculadorRuta;
import com.unsa.logitrack.model.entity.*;
import com.unsa.logitrack.model.exception.*;
import com.unsa.logitrack.model.factory.*;

/**
 * Servicio de dominio (Capa Modelo) que encapsula las reglas de negocio:
 * cotización de rutas, selección de Abstract Factory y polimorfismo de paquetes.
 */
public class LogisticaService {
    private final ICalculadorRuta calculadorRuta;

    public LogisticaService(ICalculadorRuta calculadorRuta) {
        this.calculadorRuta = calculadorRuta;
    }

    public Paquete crearPaquete(String tipo, double pesoKg) throws DatosInvalidosException, PesoExcedidoException {
        return switch (tipo) {
            case "FRAGIL" -> new PaqueteFragil(pesoKg);
            case "REFRIGERADO" -> new PaqueteRefrigerado(pesoKg);
            default -> new PaqueteEstandar(pesoKg);
        };
    }

    public LogisticaFactory obtenerFactory(String modalidad) {
        return "AEREO".equals(modalidad) ? new LogisticaAereaFactory() : new LogisticaTerrestreFactory();
    }

    public double parsearPeso(String pesoStr) throws DatosInvalidosException {
        try {
            String normalizado = pesoStr == null ? "" : pesoStr.trim().replace(',', '.');
            return Double.parseDouble(normalizado);
        } catch (NumberFormatException e) {
            throw new DatosInvalidosException("Ingrese un peso numérico válido (ej. 5.0).");
        }
    }

    public Cotizacion cotizar(String origen, String destino, String modalidad, String tipoPaquete, String pesoStr)
            throws LogisticaException {
        double peso = parsearPeso(pesoStr);
        Paquete paquete = crearPaquete(tipoPaquete, peso);
        double[] ruta = calculadorRuta.calcularRutaPen(origen, destino);

        double factorModalidad = "AEREO".equals(modalidad) ? 1.6 : 1.0;
        double tarifaBase = redondear((ruta[1] + peso * 2.5) * factorModalidad);
        double recargo = paquete.calcularRecargo(tarifaBase);
        double total = redondear(tarifaBase + recargo);

        LogisticaFactory factory = obtenerFactory(modalidad);
        return new Cotizacion(
            ruta[0], tarifaBase, recargo, total,
            factory.crearTransporte().getDescripcion(),
            factory.crearEmbalaje().getDescripcion()
        );
    }

    private double redondear(double valor) {
        return Math.round(valor * 100.0) / 100.0;
    }
}
