package com.unsa.logitrack.model.entity;

import com.unsa.logitrack.model.exception.DatosInvalidosException;

public abstract class Persona {
    private String dni;
    private String nombre;
    private String telefono;
    private String direccion;

    public Persona(String dni, String nombre, String telefono, String direccion) throws DatosInvalidosException {
        setDni(dni);
        setNombre(nombre);
        setTelefono(telefono);
        setDireccion(direccion);
    }

    public final String getDni() { return dni; }
    public final void setDni(String dni) throws DatosInvalidosException {
        String clean = dni == null ? "" : dni.trim();
        if (!clean.matches("\\d{8}|\\d{11}")) {
            throw new DatosInvalidosException("El DNI/RUC debe contener 8 u 11 dígitos numéricos.");
        }
        this.dni = clean;
    }

    public final String getNombre() { return nombre; }
    public final void setNombre(String nombre) throws DatosInvalidosException {
        String clean = nombre == null ? "" : nombre.trim();
        if (clean.length() < 3) {
            throw new DatosInvalidosException("El nombre debe tener al menos 3 caracteres.");
        }
        this.nombre = clean;
    }

    public final String getTelefono() { return telefono; }
    public final void setTelefono(String telefono) throws DatosInvalidosException {
        String clean = telefono == null ? "" : telefono.trim();
        String digits = clean.replaceAll("[^\\d]", "");
        if (digits.length() < 6 || !clean.matches("[+\\d\\s()-]{6,20}")) {
            throw new DatosInvalidosException("Ingrese un número de teléfono válido (mínimo 6 dígitos).");
        }
        this.telefono = clean;
    }

    public final String getDireccion() { return direccion; }
    public final void setDireccion(String direccion) throws DatosInvalidosException {
        String clean = direccion == null ? "" : direccion.trim();
        if (clean.length() < 4) {
            throw new DatosInvalidosException("Ingrese una dirección válida.");
        }
        this.direccion = clean;
    }

    public abstract String getRol();
}
