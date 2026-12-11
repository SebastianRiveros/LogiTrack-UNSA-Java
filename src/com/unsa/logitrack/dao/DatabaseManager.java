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
                            "('29654321', 'Jorge Quispe', '944556677', 'Calle Real 310, Cusco')," +
                            "('45891234', 'Valeria Torres', '951234876', 'Calle Mercaderes 215, Arequipa')," +
                            "('70129834', 'Diego Huamán', '984765123', 'Av. El Sol 890, Cusco')," +
                            "('43987612', 'Camila Rojas', '991827364', 'Jr. de la Unión 540, Lima')," +
                            "('29456123', 'Andrés Salazar', '959321654', 'Urb. Yanahuara Mz. B Lt. 4, Arequipa')," +
                            "('74561289', 'Sofía Castillo', '963852741', 'Av. Larco 780, Trujillo')," +
                            "('40982345', 'Mateo Vargas', '974123987', 'Av. Bolognesi 312, Tacna')," +
                            "('71829345', 'Elena Flores', '952468135', 'Jr. Puno 418, Puno')");
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Error inicializando SQLite: " + e.getMessage(), e);
        }
    }
}