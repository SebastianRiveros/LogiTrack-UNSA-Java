package com.unsa.logitrack.controller;

import com.unsa.logitrack.dao.ClienteDAO;
import com.unsa.logitrack.dao.EnvioDAO;
import com.unsa.logitrack.model.adapter.ExternalGeoApiLegacy;
import com.unsa.logitrack.model.adapter.GeoServicioAdapter;
import com.unsa.logitrack.model.entity.Cliente;
import com.unsa.logitrack.model.entity.Cotizacion;
import com.unsa.logitrack.model.entity.Envio;
import com.unsa.logitrack.model.exception.DatosInvalidosException;
import com.unsa.logitrack.model.exception.LogisticaException;
import com.unsa.logitrack.model.exception.TransicionEstadoInvalidaException;
import com.unsa.logitrack.model.observer.AuditoriaDBObserver;
import com.unsa.logitrack.model.observer.EnvioObserver;
import com.unsa.logitrack.model.observer.EnvioSubject;
import com.unsa.logitrack.model.service.LogisticaService;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Controlador MVC que coordina la Vista con la lógica de negocio y persistencia. */
public class LogisticaController {
    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final EnvioDAO envioDAO = new EnvioDAO();
    private final LogisticaService logisticaService = new LogisticaService(
        new GeoServicioAdapter(new ExternalGeoApiLegacy())
    );
    private final List<EnvioObserver> uiObservers = new ArrayList<>();

    public void registrarUiObserver(EnvioObserver observer) {
        uiObservers.add(observer);
    }

    // --- CRUD CLIENTES ---
    public void registrarCliente(String dni, String nombre, String tel, String dir) throws DatosInvalidosException {
        clienteDAO.guardar(new Cliente(dni, nombre, tel, dir));
    }

    public void actualizarCliente(String dni, String nombre, String tel, String dir) throws DatosInvalidosException {
        clienteDAO.actualizar(new Cliente(dni, nombre, tel, dir));
    }

    public void eliminarCliente(String dni) throws DatosInvalidosException {
        clienteDAO.eliminar(dni);
    }

    public List<Cliente> listarClientes() {
        return clienteDAO.listarTodos();
    }

    // --- OPERACIONES DE ENVÍO ---
    public Cotizacion cotizarEnvio(String origen, String destino, String modalidad,
                                   String tipoPaquete, String pesoStr) throws LogisticaException {
        return logisticaService.cotizar(origen, destino, modalidad, tipoPaquete, pesoStr);
    }

    public Envio crearEnvio(String remDni, String destDni, String origen, String destino,
                            String modalidad, String tipoPaquete, String pesoStr) throws LogisticaException {
        if (remDni == null || remDni.isBlank() || destDni == null || destDni.isBlank()) {
            throw new DatosInvalidosException("Seleccione un remitente y un destinatario válidos.");
        }
        if (remDni.equals(destDni)) {
            throw new DatosInvalidosException("El remitente y el destinatario no pueden ser la misma persona.");
        }
        if (!clienteDAO.existeDni(remDni) || !clienteDAO.existeDni(destDni)) {
            throw new DatosInvalidosException("Verifique que ambos clientes existan en la base de datos.");
        }

        Cotizacion cot = cotizarEnvio(origen, destino, modalidad, tipoPaquete, pesoStr);
        double peso = logisticaService.parsearPeso(pesoStr);
        String codigo = envioDAO.generarSiguienteCodigo();
        String fecha = LocalDateTime.now().format(FORMATO_FECHA);

        Envio envio = new Envio(
            codigo, remDni, destDni, origen, destino, modalidad, tipoPaquete,
            peso, cot.transporte(), cot.embalaje(), cot.total(), "REGISTRADO", fecha
        );
        envioDAO.guardarEnvio(envio);
        return envio;
    }

    public void anularEnvio(String codigo) throws LogisticaException {
        String actual = envioDAO.obtenerEstadoActual(codigo);
        if (actual == null) {
            throw new DatosInvalidosException("Seleccione un envío válido de la tabla.");
        }
        if (!"REGISTRADO".equals(actual)) {
            throw new TransicionEstadoInvalidaException(
                "Solo se pueden anular envíos en estado 'REGISTRADO'. Estado actual: " + actual
            );
        }
        envioDAO.eliminarEnvio(codigo);
    }

    // --- PATRÓN OBSERVER ---
    public void cambiarEstadoEnvio(String codigo, String nuevoEstado) throws LogisticaException {
        String actual = envioDAO.obtenerEstadoActual(codigo);
        if (actual == null) {
            throw new DatosInvalidosException("Seleccione un envío válido de la tabla.");
        }

        EnvioSubject subject = new EnvioSubject(codigo, actual);
        // AuditoriaDBObserver actualiza SQLite primero para que la Vista lea el estado persistido
        subject.suscribir(new AuditoriaDBObserver(envioDAO));
        for (EnvioObserver obs : uiObservers) {
            subject.suscribir(obs);
        }
        subject.cambiarEstado(nuevoEstado);
    }

    public List<Envio> listarEnvios(String filtroTexto, String estadoFiltro) {
        return envioDAO.listarEnvios(filtroTexto, estadoFiltro);
    }

    public List<String[]> obtenerHistorial(String codigo) {
        return envioDAO.obtenerHistorial(codigo);
    }
}
