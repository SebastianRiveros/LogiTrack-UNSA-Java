package com.unsa.logitrack.view;

import com.unsa.logitrack.controller.LogisticaController;
import com.unsa.logitrack.model.entity.Cliente;
import com.unsa.logitrack.model.entity.Cotizacion;
import com.unsa.logitrack.model.entity.Envio;
import com.unsa.logitrack.model.exception.LogisticaException;
import com.unsa.logitrack.model.observer.EnvioObserver;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.Locale;

/** Vista principal Swing (MVC) libre de reglas de negocio; implementa EnvioObserver para refresco en vivo. */
public class MainView extends JFrame implements EnvioObserver {
    private static final String[] CIUDADES = {"Arequipa", "Lima", "Cusco", "Tacna", "Trujillo"};
    private static final String[] ESTADOS_FILTRO = {"TODOS", "REGISTRADO", "EN_ALMACEN", "EN_RUTA", "ENTREGADO", "INCIDENCIA"};

    private final LogisticaController controller;
    private final JLabel lblStatus = new JLabel(" Sistema listo | Persistencia SQLite conectada.");
    private final JTabbedPane tabs = new JTabbedPane();

    // Tab 1: Nuevo Envío
    private final JComboBox<String> cbRemitente = new JComboBox<>();
    private final JComboBox<String> cbDestinatario = new JComboBox<>();
    private final JComboBox<String> cbOrigen = new JComboBox<>(CIUDADES);
    private final JComboBox<String> cbDestino = new JComboBox<>(new String[]{"Lima", "Arequipa", "Cusco", "Tacna", "Trujillo"});
    private final JComboBox<String> cbModalidad = new JComboBox<>(new String[]{"TERRESTRE", "AEREO"});
    private final JComboBox<String> cbTipo = new JComboBox<>(new String[]{"ESTANDAR", "FRAGIL", "REFRIGERADO"});
    private final JTextField txtPeso = new JTextField("5.0", 12);
    private final JTextArea txtResumen = new JTextArea(7, 50);

    // Tab 2: Rastreo y Operaciones
    private final JTextField txtBuscarEnvio = new JTextField(18);
    private final JComboBox<String> cbFiltroEstado = new JComboBox<>(ESTADOS_FILTRO);
    private final DefaultTableModel modelEnvios = tablaSoloLectura(
        "Tracking", "Remitente -> Destinatario", "Ruta", "Modalidad", "Paquete", "Transporte + Embalaje", "Total (S/)", "Estado"
    );
    private final JTable tblEnvios = new JTable(modelEnvios);
    private final DefaultTableModel modelHistorial = tablaSoloLectura(
        "Fecha y Hora", "Estado Anterior", "Estado Nuevo", "Detalle de Auditoría"
    );
    private final JTable tblHistorial = new JTable(modelHistorial);

    // Tab 3: Clientes
    private final JTextField txtDni = new JTextField(12);
    private final JTextField txtNombre = new JTextField(20);
    private final JTextField txtTel = new JTextField(12);
    private final JTextField txtDir = new JTextField(22);
    private final DefaultTableModel modelClientes = tablaSoloLectura(
        "DNI / RUC", "Nombre Completo", "Teléfono", "Dirección"
    );
    private final JTable tblClientes = new JTable(modelClientes);

    public MainView(LogisticaController controller) {
        this.controller = controller;
        this.controller.registrarUiObserver(this);

        setTitle("LogiTrack UNSA - Sistema de Envíos y Logística (Java MVC + Patrones)");
        setSize(1100, 700);
        setMinimumSize(new Dimension(960, 620));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(crearHeader(), BorderLayout.NORTH);

        tabs.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabs.addTab("1. Nuevo Envío y Cotización", crearPanelEnvios());
        tabs.addTab("2. Centro de Rastreo y Operaciones", crearPanelRastreo());
        tabs.addTab("3. Gestión de Clientes (CRUD)", crearPanelClientes());
        add(tabs, BorderLayout.CENTER);

        lblStatus.setOpaque(true);
        lblStatus.setBackground(new Color(226, 232, 240));
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblStatus.setBorder(BorderFactory.createEmptyBorder(7, 14, 7, 14));
        add(lblStatus, BorderLayout.SOUTH);

        refrescarClientes();
        refrescarEnvios(null);
    }

    private static void ajustarAnchos(JTable tabla, int... anchos) {
        for (int i = 0; i < anchos.length && i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
    }

    private static DefaultTableModel tablaSoloLectura(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    private JPanel crearHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 41, 59));
        header.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        JLabel title = new JLabel("LOGITRACK UNSA | Gestión Logística y Paquetería");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 17));

        JLabel subtitle = new JLabel("MVC + Abstract Factory + Adapter + Observer | SQLite");
        subtitle.setForeground(new Color(148, 163, 184));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        header.add(title, BorderLayout.WEST);
        header.add(subtitle, BorderLayout.EAST);
        return header;
    }

    @Override
    public void actualizar(String codigoTracking, String estadoAnterior, String estadoNuevo, String fechaHora) {
        lblStatus.setText(" [OBSERVER " + fechaHora + "] Envío " + codigoTracking + ": " + estadoAnterior + " -> " + estadoNuevo);
        refrescarEnvios(codigoTracking);
        cargarHistorial(codigoTracking);
    }

    private JPanel crearPanelEnvios() {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createTitledBorder("Datos del Envío"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 10, 10, 10);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 0.25;

        g.gridx = 0; g.gridy = 0; form.add(new JLabel("Remitente:"), g);
        g.gridx = 1; form.add(cbRemitente, g);
        g.gridx = 2; form.add(new JLabel("Destinatario:"), g);
        g.gridx = 3; form.add(cbDestinatario, g);

        g.gridx = 0; g.gridy = 1; form.add(new JLabel("Ciudad Origen:"), g);
        g.gridx = 1; form.add(cbOrigen, g);
        g.gridx = 2; form.add(new JLabel("Ciudad Destino:"), g);
        g.gridx = 3; form.add(cbDestino, g);

        g.gridx = 0; g.gridy = 2; form.add(new JLabel("Modalidad (Abstract Factory):"), g);
        g.gridx = 1; form.add(cbModalidad, g);
        g.gridx = 2; form.add(new JLabel("Tipo Paquete (Polimorfismo):"), g);
        g.gridx = 3; form.add(cbTipo, g);

        g.gridx = 0; g.gridy = 3; form.add(new JLabel("Peso (kg, máx 500):"), g);
        g.gridx = 1; form.add(txtPeso, g);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 6));
        JButton btnCotizar = new JButton("Calcular Cotización (Adapter + Factory)");
        JButton btnCrear = new JButton("Registrar Envío y Generar Tracking");
        btns.add(btnCotizar);
        btns.add(btnCrear);

        g.gridx = 0; g.gridy = 4; g.gridwidth = 4;
        form.add(btns, g);

        txtResumen.setEditable(false);
        txtResumen.setFont(new Font("Consolas", Font.PLAIN, 13));
        txtResumen.setBackground(new Color(224, 242, 254));
        txtResumen.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        txtResumen.setText("Complete los datos y presione 'Calcular Cotización' para ver el desglose.");

        JScrollPane spResumen = new JScrollPane(txtResumen);
        spResumen.setBorder(BorderFactory.createTitledBorder("Resumen de Cotización y Comprobante"));

        wrapper.add(form, BorderLayout.NORTH);
        wrapper.add(spResumen, BorderLayout.CENTER);

        btnCotizar.addActionListener(e -> accionCotizar());
        btnCrear.addActionListener(e -> accionCrearEnvio());
        return wrapper;
    }

    private JPanel crearPanelRastreo() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        // Barra de búsqueda y filtro
        JPanel filterBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        filterBar.setBorder(BorderFactory.createTitledBorder("Consulta y Filtros"));
        JButton btnBuscar = new JButton("Buscar");
        JButton btnLimpiarFiltro = new JButton("Mostrar Todos");
        filterBar.add(new JLabel("Tracking / Ciudad / DNI:"));
        filterBar.add(txtBuscarEnvio);
        filterBar.add(new JLabel("Estado:"));
        filterBar.add(cbFiltroEstado);
        filterBar.add(btnBuscar);
        filterBar.add(btnLimpiarFiltro);
        p.add(filterBar, BorderLayout.NORTH);

        // Tabla de Envíos + Controles Observer
        configurarTablaEnvios();
        JPanel topPanel = new JPanel(new BorderLayout(6, 6));
        topPanel.add(new JScrollPane(tblEnvios), BorderLayout.CENTER);

        JPanel ctrl = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        ctrl.setBorder(BorderFactory.createTitledBorder("Operaciones de Estado (Dispara Patrón Observer)"));
        for (String est : new String[]{"EN_ALMACEN", "EN_RUTA", "ENTREGADO", "INCIDENCIA"}) {
            JButton b = new JButton("Marcar -> " + est);
            b.addActionListener(e -> accionCambiarEstado(est));
            ctrl.add(b);
        }
        JButton btnAnular = new JButton("Anular Envío");
        btnAnular.addActionListener(e -> accionAnularEnvio());
        ctrl.add(btnAnular);
        topPanel.add(ctrl, BorderLayout.SOUTH);

        // Bitácora de auditoría
        tblHistorial.setRowHeight(22);
        tblHistorial.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ajustarAnchos(tblHistorial, 145, 130, 130, 420);
        JPanel histPanel = new JPanel(new BorderLayout());
        histPanel.setBorder(BorderFactory.createTitledBorder("Bitácora de Auditoría en Tiempo Real (Observer -> SQLite)"));
        histPanel.add(new JScrollPane(tblHistorial), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, topPanel, histPanel);
        split.setResizeWeight(0.58);
        split.setDividerLocation(270);
        p.add(split, BorderLayout.CENTER);

        tblEnvios.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int row = tblEnvios.getSelectedRow();
                if (row >= 0) cargarHistorial((String) modelEnvios.getValueAt(row, 0));
            }
        });
        btnBuscar.addActionListener(e -> refrescarEnvios(null));
        txtBuscarEnvio.addActionListener(e -> refrescarEnvios(null));
        cbFiltroEstado.addActionListener(e -> refrescarEnvios(null));
        btnLimpiarFiltro.addActionListener(e -> {
            txtBuscarEnvio.setText("");
            cbFiltroEstado.setSelectedIndex(0);
            refrescarEnvios(null);
        });
        return p;
    }

    private void configurarTablaEnvios() {
        tblEnvios.setRowHeight(24);
        tblEnvios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        ajustarAnchos(tblEnvios, 105, 145, 125, 80, 125, 255, 70, 95);
        tblEnvios.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                lbl.setFont(lbl.getFont().deriveFont(Font.BOLD));
                if (!isSelected && value != null) {
                    lbl.setForeground(switch (value.toString()) {
                        case "REGISTRADO" -> new Color(37, 99, 235);
                        case "EN_ALMACEN" -> new Color(180, 83, 9);
                        case "EN_RUTA" -> new Color(109, 40, 217);
                        case "ENTREGADO" -> new Color(21, 128, 61);
                        case "INCIDENCIA" -> new Color(185, 28, 28);
                        default -> Color.DARK_GRAY;
                    });
                }
                return lbl;
            }
        });
    }

    private JPanel crearPanelClientes() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JPanel form = new JPanel(new GridLayout(3, 4, 10, 8));
        form.setBorder(BorderFactory.createTitledBorder("Datos del Cliente"));
        form.add(new JLabel("DNI / RUC:")); form.add(txtDni);
        form.add(new JLabel("Nombre Completo:")); form.add(txtNombre);
        form.add(new JLabel("Teléfono:")); form.add(txtTel);
        form.add(new JLabel("Dirección:")); form.add(txtDir);

        JButton bGuardar = new JButton("Guardar Nuevo");
        JButton bEditar = new JButton("Actualizar");
        JButton bEliminar = new JButton("Eliminar");
        JButton bLimpiar = new JButton("Limpiar");
        form.add(bGuardar); form.add(bEditar); form.add(bEliminar); form.add(bLimpiar);

        p.add(form, BorderLayout.NORTH);
        tblClientes.setRowHeight(24);
        tblClientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        p.add(new JScrollPane(tblClientes), BorderLayout.CENTER);

        tblClientes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int r = tblClientes.getSelectedRow();
                if (r >= 0) {
                    txtDni.setText((String) modelClientes.getValueAt(r, 0));
                    txtNombre.setText((String) modelClientes.getValueAt(r, 1));
                    txtTel.setText((String) modelClientes.getValueAt(r, 2));
                    txtDir.setText((String) modelClientes.getValueAt(r, 3));
                }
            }
        });

        bGuardar.addActionListener(e -> {
            try {
                controller.registrarCliente(txtDni.getText(), txtNombre.getText(), txtTel.getText(), txtDir.getText());
                lblStatus.setText(" Cliente registrado correctamente: " + txtDni.getText().trim());
                limpiarCliente();
                refrescarClientes();
            } catch (LogisticaException ex) { mostrarError(ex.getMessage()); }
        });
        bEditar.addActionListener(e -> {
            try {
                controller.actualizarCliente(txtDni.getText(), txtNombre.getText(), txtTel.getText(), txtDir.getText());
                refrescarClientes();
                lblStatus.setText(" Cliente actualizado correctamente: " + txtDni.getText().trim());
                JOptionPane.showMessageDialog(this, "Cliente actualizado correctamente.");
            } catch (LogisticaException ex) { mostrarError(ex.getMessage()); }
        });
        bEliminar.addActionListener(e -> {
            String dni = txtDni.getText().trim();
            if (dni.isEmpty()) { mostrarError("Seleccione un cliente de la tabla o ingrese su DNI/RUC."); return; }
            int opt = JOptionPane.showConfirmDialog(this, "¿Eliminar al cliente con DNI/RUC " + dni + "?",
                "Confirmar Eliminación", JOptionPane.YES_NO_OPTION);
            if (opt != JOptionPane.YES_OPTION) return;
            try {
                controller.eliminarCliente(dni);
                lblStatus.setText(" Cliente eliminado: " + dni);
                limpiarCliente();
                refrescarClientes();
            } catch (LogisticaException ex) { mostrarError(ex.getMessage()); }
        });
        bLimpiar.addActionListener(e -> limpiarCliente());
        return p;
    }

    private String extraerDni(JComboBox<String> cb) {
        String val = (String) cb.getSelectedItem();
        return (val != null && val.contains(" - ")) ? val.split(" - ")[0].trim() : "";
    }

    private void accionCotizar() {
        try {
            Cotizacion c = controller.cotizarEnvio(
                (String) cbOrigen.getSelectedItem(), (String) cbDestino.getSelectedItem(),
                (String) cbModalidad.getSelectedItem(), (String) cbTipo.getSelectedItem(), txtPeso.getText()
            );
            txtResumen.setText(String.format(Locale.US,
                "Ruta: %s -> %s (%s | %s)\n" +
                "Distancia (GeoServicioAdapter): %.1f km\n" +
                "Transporte (Abstract Factory):  %s\n" +
                "Embalaje (Abstract Factory):    %s\n" +
                "Tarifa Base: S/ %.2f  |  Recargo Polimórfico: S/ %.2f\n" +
                "TOTAL A PAGAR: S/ %.2f",
                cbOrigen.getSelectedItem(), cbDestino.getSelectedItem(),
                cbModalidad.getSelectedItem(), cbTipo.getSelectedItem(),
                c.distanciaKm(), c.transporte(), c.embalaje(),
                c.tarifaBase(), c.recargo(), c.total()
            ));
            lblStatus.setText(" Cotización calculada exitosamente.");
        } catch (LogisticaException ex) { mostrarError(ex.getMessage()); }
    }

    private void accionCrearEnvio() {
        try {
            Envio envio = controller.crearEnvio(
                extraerDni(cbRemitente), extraerDni(cbDestinatario),
                (String) cbOrigen.getSelectedItem(), (String) cbDestino.getSelectedItem(),
                (String) cbModalidad.getSelectedItem(), (String) cbTipo.getSelectedItem(), txtPeso.getText()
            );
            txtResumen.setText(String.format(Locale.US,
                "COMPROBANTE DE ENVÍO REGISTRADO\n" +
                "Código Tracking: %s  |  Fecha: %s\n" +
                "Ruta: %s -> %s (%s | %s %.1f kg)\n" +
                "Transporte: %s  |  Embalaje: %s\n" +
                "TOTAL COBRADO: S/ %.2f  |  Estado: %s",
                envio.getCodigoTracking(), envio.getFechaRegistro(),
                envio.getOrigen(), envio.getDestino(), envio.getModalidad(), envio.getTipoPaquete(), envio.getPesoKg(),
                envio.getTransporteAsignado(), envio.getEmbalajeAsignado(), envio.getCostoTotal(), envio.getEstadoActual()
            ));
            lblStatus.setText(" Envío registrado: " + envio.getCodigoTracking());
            refrescarEnvios(envio.getCodigoTracking());
            cargarHistorial(envio.getCodigoTracking());
            JOptionPane.showMessageDialog(this, "Envío registrado con éxito.\nTracking: " + envio.getCodigoTracking());
        } catch (LogisticaException ex) { mostrarError(ex.getMessage()); }
    }

    private void accionCambiarEstado(String nuevoEstado) {
        int row = tblEnvios.getSelectedRow();
        if (row < 0) { mostrarError("Seleccione un envío de la tabla."); return; }
        String codigo = (String) modelEnvios.getValueAt(row, 0);
        try {
            controller.cambiarEstadoEnvio(codigo, nuevoEstado);
        } catch (LogisticaException ex) { mostrarError(ex.getMessage()); }
    }

    private void accionAnularEnvio() {
        int row = tblEnvios.getSelectedRow();
        if (row < 0) { mostrarError("Seleccione un envío de la tabla."); return; }
        String codigo = (String) modelEnvios.getValueAt(row, 0);
        int opt = JOptionPane.showConfirmDialog(this, "¿Anular y eliminar el envío " + codigo + "?",
            "Confirmar Anulación", JOptionPane.YES_NO_OPTION);
        if (opt != JOptionPane.YES_OPTION) return;
        try {
            controller.anularEnvio(codigo);
            modelHistorial.setRowCount(0);
            refrescarEnvios(null);
            lblStatus.setText(" Envío anulado: " + codigo);
        } catch (LogisticaException ex) { mostrarError(ex.getMessage()); }
    }

    public void seleccionarTab(int idx) {
        tabs.setSelectedIndex(idx);
    }

    public void seleccionarEnvio(String codigoTracking) {
        for (int i = 0; i < modelEnvios.getRowCount(); i++) {
            if (codigoTracking.equals(modelEnvios.getValueAt(i, 0))) {
                tblEnvios.setRowSelectionInterval(i, i);
                cargarHistorial(codigoTracking);
                break;
            }
        }
    }

    private void refrescarClientes() {
        modelClientes.setRowCount(0);
        cbRemitente.removeAllItems();
        cbDestinatario.removeAllItems();
        for (Cliente c : controller.listarClientes()) {
            modelClientes.addRow(new Object[]{c.getDni(), c.getNombre(), c.getTelefono(), c.getDireccion()});
            String item = c.getDni() + " - " + c.getNombre();
            cbRemitente.addItem(item);
            cbDestinatario.addItem(item);
        }
        if (cbDestinatario.getItemCount() > 1) cbDestinatario.setSelectedIndex(1);
    }

    private void refrescarEnvios(String codigoASeleccionar) {
        modelEnvios.setRowCount(0);
        String filtro = txtBuscarEnvio.getText();
        String estado = (String) cbFiltroEstado.getSelectedItem();
        for (Envio e : controller.listarEnvios(filtro, estado)) {
            modelEnvios.addRow(new Object[]{
                e.getCodigoTracking(),
                e.getRemitenteDni() + " -> " + e.getDestinatarioDni(),
                e.getOrigen() + " -> " + e.getDestino(),
                e.getModalidad(),
                String.format(Locale.US, "%s (%.1f kg)", e.getTipoPaquete(), e.getPesoKg()),
                e.getTransporteAsignado() + " + " + e.getEmbalajeAsignado(),
                String.format(Locale.US, "%.2f", e.getCostoTotal()),
                e.getEstadoActual()
            });
        }
        if (codigoASeleccionar != null) {
            seleccionarEnvio(codigoASeleccionar);
        } else if (modelEnvios.getRowCount() > 0) {
            tblEnvios.setRowSelectionInterval(0, 0);
        }
    }

    private void cargarHistorial(String codigo) {
        modelHistorial.setRowCount(0);
        for (String[] h : controller.obtenerHistorial(codigo)) modelHistorial.addRow(h);
    }

    private void limpiarCliente() {
        txtDni.setText(""); txtNombre.setText(""); txtTel.setText(""); txtDir.setText("");
        tblClientes.clearSelection();
    }

    private void mostrarError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Validación de Negocio", JOptionPane.WARNING_MESSAGE);
    }
}
