package com.unsa.logitrack.model.observer;

public interface EnvioObserver {
    void actualizar(String codigoTracking, String estadoAnterior, String estadoNuevo, String fechaHora);
}
