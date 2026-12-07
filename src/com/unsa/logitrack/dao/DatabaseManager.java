package com.unsa.logitrack.dao;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:database/logitrack.db";

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    public static void inicializarBD() {
        try {
            Files.createDirectories(Path.of("database"));
            String schema = Files.readString(Path.of("database/schema.sql"));
            try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
                for (String sql : schema.split(";")) {
                    if (!sql.trim().isEmpty()) {
                        st.execute(sql.trim());
                    }
                }
                try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM clientes")) {
                    if (rs.next() && rs.getInt(1) == 0) {
                        st.executeUpdate("INSERT INTO clientes (dni, nombre, telefono, direccion) VALUES " +
                            "('72345678', 'Carlos Mendoza', '958112233', 'Av. Ejército 402, Arequipa')," +
                            "('41234567', 'Lucía Paredes', '987654321', 'Av. Javier Prado 1200, Lima')," +
                            "('29654321', 'Jorge Quispe', '944556677', 'Calle Real 310, Cusco')");
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Error inicializando SQLite: " + e.getMessage(), e);
        }
    }
}
