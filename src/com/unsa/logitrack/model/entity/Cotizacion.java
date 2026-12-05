package com.unsa.logitrack.model.entity;

/** Resultado inmutable de la cotización de un envío. */
public record Cotizacion(
    double distanciaKm,
    double tarifaBase,
    double recargo,
    double total,
    String transporte,
    String embalaje
) {}
