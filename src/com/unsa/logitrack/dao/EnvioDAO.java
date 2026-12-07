package com.unsa.logitrack.dao;

import com.unsa.logitrack.model.entity.Envio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EnvioDAO {
    public String generarSiguienteCodigo() {
        try (Connection conn = DatabaseManager.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COALESCE(MAX(id), 0) FROM envios")) {
            int next = (rs.next() ? rs.getInt(1) : 0) + 1;
            return String.format("TRK-2026-%04d", next);
        } catch (SQLException e) {
            return "TRK-2026-0001";
        }
    }

    public void guardarEnvio(Envio envio) {
        String sql = """
            INSERT INTO envios (codigo_tracking, remitente_dni, destinatario_dni, origen, destino,
            modalidad, tipo_paquete, peso_kg, transporte_asignado, embalaje_asignado,
            costo_total, estado_actual, fecha_registro) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)
            """;
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, envio.getCodigoTracking());
            ps.setString(2, envio.getRemitenteDni());
            ps.setString(3, envio.getDestinatarioDni());
            ps.setString(4, envio.getOrigen());
            ps.setString(5, envio.getDestino());
            ps.setString(6, envio.getModalidad());
            ps.setString(7, envio.getTipoPaquete());
            ps.setDouble(8, envio.getPesoKg());
            ps.setString(9, envio.getTransporteAsignado());
            ps.setString(10, envio.getEmbalajeAsignado());
            ps.setDouble(11, envio.getCostoTotal());
            ps.setString(12, envio.getEstadoActual());
            ps.setString(13, envio.getFechaRegistro());
            ps.executeUpdate();

            registrarHistorial(
                envio.getCodigoTracking(), "NINGUNO", envio.getEstadoActual(),
                envio.getFechaRegistro(), "Envío registrado en agencia"
            );
        } catch (SQLException e) {
            throw new RuntimeException("Error guardando envío: " + e.getMessage(), e);
        }
    }

    public List<Envio> listarEnvios(String filtroTexto, String estadoFiltro) {
        List<Envio> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT codigo_tracking, remitente_dni, destinatario_dni, origen, destino,
                   modalidad, tipo_paquete, peso_kg, transporte_asignado, embalaje_asignado,
                   costo_total, estado_actual, fecha_registro
            FROM envios WHERE 1=1
            """);
        List<String> params = new ArrayList<>();
        if (filtroTexto != null && !filtroTexto.isBlank()) {
            String like = "%" + filtroTexto.trim().toLowerCase() + "%";
            sql.append(" AND (LOWER(codigo_tracking) LIKE ? OR LOWER(origen) LIKE ? OR LOWER(destino) LIKE ? OR remitente_dni LIKE ? OR destinatario_dni LIKE ?)");
            for (int i = 0; i < 5; i++) params.add(like);
        }
        if (estadoFiltro != null && !"TODOS".equals(estadoFiltro)) {
            sql.append(" AND estado_actual = ?");
            params.add(estadoFiltro);
        }
        sql.append(" ORDER BY id DESC");

        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Envio(
                        rs.getString(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getString(5), rs.getString(6),
                        rs.getString(7), rs.getDouble(8), rs.getString(9),
                        rs.getString(10), rs.getDouble(11), rs.getString(12),
                        rs.getString(13)
                    ));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listando envíos: " + e.getMessage(), e);
        }
        return lista;
    }

    public String obtenerEstadoActual(String codigo) {
        if (codigo == null || codigo.isBlank()) return null;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT estado_actual FROM envios WHERE codigo_tracking = ?")) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            return null;
        }
    }

    public void actualizarEstado(String codigo, String nuevoEstado) {
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE envios SET estado_actual = ? WHERE codigo_tracking = ?")) {
            ps.setString(1, nuevoEstado);
            ps.setString(2, codigo);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error actualizando estado: " + e.getMessage(), e);
        }
    }

    public void eliminarEnvio(String codigo) {
        try (Connection conn = DatabaseManager.getConnection()) {
            try (PreparedStatement delHist = conn.prepareStatement("DELETE FROM historial_estados WHERE codigo_tracking = ?")) {
                delHist.setString(1, codigo);
                delHist.executeUpdate();
            }
            try (PreparedStatement delEnv = conn.prepareStatement("DELETE FROM envios WHERE codigo_tracking = ?")) {
                delEnv.setString(1, codigo);
                delEnv.executeUpdate();
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error eliminando envío: " + e.getMessage(), e);
        }
    }

    public void registrarHistorial(String codigo, String anterior, String nuevo, String fechaHora, String obs) {
        String sql = "INSERT INTO historial_estados (codigo_tracking, estado_anterior, estado_nuevo, fecha_hora, observacion) VALUES (?,?,?,?,?)";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            ps.setString(2, anterior);
            ps.setString(3, nuevo);
            ps.setString(4, fechaHora);
            ps.setString(5, obs);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error registrando historial: " + e.getMessage(), e);
        }
    }

    public List<String[]> obtenerHistorial(String codigo) {
        List<String[]> lista = new ArrayList<>();
        if (codigo == null || codigo.isBlank()) return lista;
        String sql = "SELECT fecha_hora, estado_anterior, estado_nuevo, observacion FROM historial_estados WHERE codigo_tracking = ? ORDER BY id ASC";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new String[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)});
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error obteniendo historial: " + e.getMessage(), e);
        }
        return lista;
    }
}
