package com.unsa.logitrack.model.observer;

import com.unsa.logitrack.model.exception.TransicionEstadoInvalidaException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class EnvioSubject {
    private static final Map<String, List<String>> TRANSICIONES = Map.of(
        "REGISTRADO", List.of("EN_ALMACEN", "EN_RUTA"),
        "EN_ALMACEN", List.of("EN_RUTA"),
        "EN_RUTA", List.of("ENTREGADO", "INCIDENCIA"),
        "INCIDENCIA", List.of("EN_RUTA"),
        "ENTREGADO", List.of()
    );

    private final String codigoTracking;
    private String estadoActual;
    private final List<EnvioObserver> observadores = new ArrayList<>();

    public EnvioSubject(String codigoTracking, String estadoActual) {
        this.codigoTracking = codigoTracking;
        this.estadoActual = estadoActual;
    }

    public void suscribir(EnvioObserver obs) {
        observadores.add(obs);
    }

    public void cambiarEstado(String nuevoEstado) throws TransicionEstadoInvalidaException {
        List<String> permitidos = TRANSICIONES.getOrDefault(estadoActual, List.of());
        if (!permitidos.contains(nuevoEstado)) {
            throw new TransicionEstadoInvalidaException(
                "Transición inválida: no se puede pasar de '" + estadoActual + "' a '" + nuevoEstado + "'."
            );
        }
        String anterior = this.estadoActual;
        this.estadoActual = nuevoEstado;
        String fechaHora = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        for (EnvioObserver obs : observadores) {
            obs.actualizar(codigoTracking, anterior, nuevoEstado, fechaHora);
        }
    }
}
