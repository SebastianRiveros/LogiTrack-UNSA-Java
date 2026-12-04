CREATE TABLE IF NOT EXISTS clientes (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    dni TEXT UNIQUE NOT NULL,
    nombre TEXT NOT NULL,
    telefono TEXT NOT NULL,
    direccion TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS envios (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo_tracking TEXT UNIQUE NOT NULL,
    remitente_dni TEXT NOT NULL,
    destinatario_dni TEXT NOT NULL,
    origen TEXT NOT NULL,
    destino TEXT NOT NULL,
    modalidad TEXT NOT NULL,
    tipo_paquete TEXT NOT NULL,
    peso_kg REAL NOT NULL,
    transporte_asignado TEXT NOT NULL,
    embalaje_asignado TEXT NOT NULL,
    costo_total REAL NOT NULL,
    estado_actual TEXT NOT NULL,
    fecha_registro TEXT NOT NULL,
    FOREIGN KEY (remitente_dni) REFERENCES clientes(dni),
    FOREIGN KEY (destinatario_dni) REFERENCES clientes(dni)
);

CREATE TABLE IF NOT EXISTS historial_estados (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    codigo_tracking TEXT NOT NULL,
    estado_anterior TEXT NOT NULL,
    estado_nuevo TEXT NOT NULL,
    fecha_hora TEXT NOT NULL,
    observacion TEXT NOT NULL,
    FOREIGN KEY (codigo_tracking) REFERENCES envios(codigo_tracking) ON DELETE CASCADE
);
