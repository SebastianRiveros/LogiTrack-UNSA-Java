package com.unsa.logitrack.model.observer;

import com.unsa.logitrack.dao.EnvioDAO;

public class AuditoriaDBObserver implements EnvioObserver {
    private final EnvioDAO envioDAO;

    public AuditoriaDBObserver(EnvioDAO envioDAO) {
        this.envioDAO = envioDAO;
    }

    @Override
    public void actualizar(String codigoTracking, String estadoAnterior, String estadoNuevo, String fechaHora) {
        envioDAO.actualizarEstado(codigoTracking, estadoNuevo);
        envioDAO.registrarHistorial(
            codigoTracking, estadoAnterior, estadoNuevo, fechaHora,
            "Bitácora automática vía Observer (" + estadoAnterior + " -> " + estadoNuevo + ")"
        );
    }
}
