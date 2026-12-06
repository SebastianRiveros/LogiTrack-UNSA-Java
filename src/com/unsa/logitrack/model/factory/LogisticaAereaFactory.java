package com.unsa.logitrack.model.factory;

public class LogisticaAereaFactory implements LogisticaFactory {
    @Override
    public Transporte crearTransporte() { return new AvionCargo(); }

    @Override
    public Embalaje crearEmbalaje() { return new ContenedorPresurizado(); }
}
