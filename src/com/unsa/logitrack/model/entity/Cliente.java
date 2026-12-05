package com.unsa.logitrack.model.entity;

import com.unsa.logitrack.model.exception.DatosInvalidosException;

public class Cliente extends Persona {
    public Cliente(String dni, String nombre, String telefono, String direccion) throws DatosInvalidosException {
        super(dni, nombre, telefono, direccion);
    }

    @Override
    public String getRol() {
        return "CLIENTE";
    }
}
