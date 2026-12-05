package com.unsa.logitrack.model.entity;

/** Entidad de dominio que representa una orden de envío registrada. */
public class Envio {
    private final String codigoTracking;
    private final String remitenteDni;
    private final String destinatarioDni;
    private final String origen;
    private final String destino;
    private final String modalidad;
    private final String tipoPaquete;
    private final double pesoKg;
    private final String transporteAsignado;
    private final String embalajeAsignado;
    private final double costoTotal;
    private final String estadoActual;
    private final String fechaRegistro;

    public Envio(String codigoTracking, String remitenteDni, String destinatarioDni,
                 String origen, String destino, String modalidad, String tipoPaquete,
                 double pesoKg, String transporteAsignado, String embalajeAsignado,
                 double costoTotal, String estadoActual, String fechaRegistro) {
        this.codigoTracking = codigoTracking;
        this.remitenteDni = remitenteDni;
        this.destinatarioDni = destinatarioDni;
        this.origen = origen;
        this.destino = destino;
        this.modalidad = modalidad;
        this.tipoPaquete = tipoPaquete;
        this.pesoKg = pesoKg;
        this.transporteAsignado = transporteAsignado;
        this.embalajeAsignado = embalajeAsignado;
        this.costoTotal = costoTotal;
        this.estadoActual = estadoActual;
        this.fechaRegistro = fechaRegistro;
    }

    public String getCodigoTracking() { return codigoTracking; }
    public String getRemitenteDni() { return remitenteDni; }
    public String getDestinatarioDni() { return destinatarioDni; }
    public String getOrigen() { return origen; }
    public String getDestino() { return destino; }
    public String getModalidad() { return modalidad; }
    public String getTipoPaquete() { return tipoPaquete; }
    public double getPesoKg() { return pesoKg; }
    public String getTransporteAsignado() { return transporteAsignado; }
    public String getEmbalajeAsignado() { return embalajeAsignado; }
    public double getCostoTotal() { return costoTotal; }
    public String getEstadoActual() { return estadoActual; }
    public String getFechaRegistro() { return fechaRegistro; }
}
