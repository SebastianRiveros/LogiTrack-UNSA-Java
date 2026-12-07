package com.unsa.logitrack.dao;

import com.unsa.logitrack.model.entity.Cliente;
import com.unsa.logitrack.model.exception.DatosInvalidosException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {
    public void guardar(Cliente c) throws DatosInvalidosException {
        String sql = "INSERT INTO clientes (dni, nombre, telefono, direccion) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getDni());
            ps.setString(2, c.getNombre());
            ps.setString(3, c.getTelefono());
            ps.setString(4, c.getDireccion());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new DatosInvalidosException("Ya existe un cliente registrado con el DNI/RUC " + c.getDni() + ".");
        }
    }

    public List<Cliente> listarTodos() {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT dni, nombre, telefono, direccion FROM clientes ORDER BY id DESC";
        try (Connection conn = DatabaseManager.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                try {
                    lista.add(new Cliente(rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)));
                } catch (DatosInvalidosException ignored) {
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error listando clientes: " + e.getMessage(), e);
        }
        return lista;
    }

    public boolean existeDni(String dni) {
        if (dni == null || dni.isBlank()) return false;
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT 1 FROM clientes WHERE dni = ?")) {
            ps.setString(1, dni.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public void actualizar(Cliente c) throws DatosInvalidosException {
        String sql = "UPDATE clientes SET nombre = ?, telefono = ?, direccion = ? WHERE dni = ?";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getTelefono());
            ps.setString(3, c.getDireccion());
            ps.setString(4, c.getDni());
            if (ps.executeUpdate() == 0) {
                throw new DatosInvalidosException("No se encontró cliente con DNI/RUC " + c.getDni() + ".");
            }
        } catch (SQLException e) {
            throw new DatosInvalidosException("Error al actualizar cliente: " + e.getMessage());
        }
    }

    public void eliminar(String dni) throws DatosInvalidosException {
        String cleanDni = dni == null ? "" : dni.trim();
        if (cleanDni.isEmpty()) {
            throw new DatosInvalidosException("Seleccione o ingrese el DNI/RUC del cliente a eliminar.");
        }
        try (Connection conn = DatabaseManager.getConnection()) {
            try (PreparedStatement check = conn.prepareStatement(
                    "SELECT COUNT(*) FROM envios WHERE remitente_dni = ? OR destinatario_dni = ?")) {
                check.setString(1, cleanDni);
                check.setString(2, cleanDni);
                try (ResultSet rs = check.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new DatosInvalidosException("No se puede eliminar: el cliente tiene envíos asociados.");
                    }
                }
            }
            try (PreparedStatement del = conn.prepareStatement("DELETE FROM clientes WHERE dni = ?")) {
                del.setString(1, cleanDni);
                if (del.executeUpdate() == 0) {
                    throw new DatosInvalidosException("No se encontró cliente con DNI/RUC " + cleanDni + ".");
                }
            }
        } catch (SQLException e) {
            throw new DatosInvalidosException("Error al eliminar cliente: " + e.getMessage());
        }
    }
}
