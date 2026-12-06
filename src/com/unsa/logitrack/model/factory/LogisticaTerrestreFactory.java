package com.unsa.logitrack.model.factory;

public class LogisticaTerrestreFactory implements LogisticaFactory {
    @Override
    public Transporte crearTransporte() { return new CamionCarga(); }

    @Override
    public Embalaje crearEmbalaje() { return new CajaReforzada(); }
}
