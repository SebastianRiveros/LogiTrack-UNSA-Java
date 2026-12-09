# LogiTrack UNSA — Sistema de Envíos y Logística (Java MVC + Patrones)

**UNIVERSIDAD NACIONAL DE SAN AGUSTÍN DE AREQUIPA**  
**Facultad de Ingeniería de Producción y Servicios — Escuela Profesional de Ingeniería de Sistemas**  
**Asignatura:** Tecnología de Objetos | **Guía de Práctica 07:** MVC y Patrones de Diseño  
**Docente:** Diego Alonso Iquira Becerra

### Integrantes
* Arce Valencia Anderson Lino
* Auccacusi Conde Brayan Carlos
* Riveros Valeriano Sebastian Alfredo

---

## Descripción del Proyecto

**LogiTrack UNSA** es una aplicación de escritorio desarrollada en **Java (Swing + JDBC SQLite)** para la gestión integral de envíos y logística de paquetería. Implementa una arquitectura **Modelo-Vista-Controlador (MVC)** estricta, principios sólidos de **Programación Orientada a Objetos (POO)** y tres patrones de diseño de categorías complementarias (**Abstract Factory**, **Adapter** y **Observer**), con persistencia relacional en **SQLite**.

> Documentación técnica completa disponible en [docs/DOCUMENTACION_TECNICA.md](docs/DOCUMENTACION_TECNICA.md).

---

## Funcionalidades Principales

* **Gestión de Clientes (CRUD completo):** Registro, consulta, actualización y eliminación de remitentes y destinatarios con validación de DNI/RUC (8 u 11 dígitos), teléfono y dirección, protegiendo la integridad referencial frente a envíos asociados.
* **Cotización Dinámica de Envíos (Adapter + Polimorfismo):** Convierte distancias en millas y tarifas en USD desde una API heredada a kilómetros y soles (PEN) mediante **Adapter**, y aplica recargos automáticos según el tipo de paquete (*ESTANDAR* 0%, *FRAGIL* +15%, *REFRIGERADO* +25%) mediante **polimorfismo**.
* **Asignación Compatible de Recursos (Abstract Factory):** Instancia familias coherentes de transporte y embalaje según la modalidad (*TERRESTRE* → `CamionCarga` + `CajaReforzada`; *AEREO* → `AvionCargo` + `ContenedorPresurizado`).
* **Registro, Consulta, Anulación y Tracking:** Emisión de códigos únicos `TRK-2026-XXXX`, búsqueda por tracking/ciudad/DNI, filtro por estado y anulación controlada de envíos en estado `REGISTRADO`.
* **Control de Estados y Auditoría en Vivo (Observer):** Máquina de estados (`REGISTRADO` → `EN_ALMACEN` → `EN_RUTA` → `ENTREGADO` / `INCIDENCIA`) que bloquea transiciones inválidas mediante excepciones personalizadas y notifica simultáneamente a SQLite (`AuditoriaDBObserver`) y a la interfaz (`MainView`).

---

## Capturas de Pantalla

### 1. Cotización y Registro de Nuevo Envío (Adapter + Abstract Factory + Polimorfismo)
![Cotización y Nuevo Envío](screenshots/01_cotizacion_nuevo_envio.png)

### 2. Centro de Rastreo, Filtros y Bitácora en Vivo (Observer + SQLite)
![Centro de Rastreo y Auditoría Observer](screenshots/02_rastreo_observer_auditoria.png)

### 3. Gestión de Clientes (CRUD Completo)
![Gestión de Clientes CRUD](screenshots/03_gestion_clientes_crud.png)

---

## Arquitectura MVC y Patrones de Diseño

| Patrón | Categoría | Paquete / Clases Clave | Propósito en LogiTrack |
| :--- | :--- | :--- | :--- |
| **MVC** | Arquitectónico | `MainView`, `LogisticaController`, `LogisticaService`, `dao.*` | Separa interfaz Swing, coordinación de eventos, reglas de negocio y persistencia SQLite. |
| **Abstract Factory** | Creacional | `LogisticaFactory`, `LogisticaTerrestreFactory`, `LogisticaAereaFactory` | Crea familias compatibles de `Transporte` y `Embalaje` sin acoplar al cliente a clases concretas. |
| **Adapter** | Estructural | `ICalculadorRuta`, `GeoServicioAdapter`, `ExternalGeoApiLegacy` | Adapta millas/USD de una API heredada a kilómetros/PEN esperados por el dominio. |
| **Observer** | Comportamiento | `EnvioSubject`, `EnvioObserver`, `AuditoriaDBObserver`, `MainView` | Sincroniza la bitácora en SQLite y la vista Swing automáticamente en cada cambio de estado. |

### Diagramas del Sistema (`/docs/diagramas`)

<details>
<summary>Ver diagramas de Arquitectura MVC, Clases, Patrones, Secuencia y Base de Datos</summary>

#### Arquitectura MVC
![Arquitectura MVC](docs/diagramas/01_arquitectura_mvc.png)

#### Secuencia de Interacción MVC + Patrones
![Secuencia MVC](docs/diagramas/05_secuencia_mvc.png)

#### Diagrama de Clases
![Diagrama de Clases](docs/diagramas/02_diagrama_clases.png)

#### Patrones de Diseño
![Patrones de Diseño](docs/diagramas/03_patrones_diseno.png)

#### Modelo Entidad-Relación (SQLite)
![Modelo de Base de Datos](docs/diagramas/04_modelo_bd.png)

</details>

---

## Estructura del Repositorio

```text
LogiTrack-UNSA-Java/
├── database/
│   ├── schema.sql                  # Script DDL de creación de tablas SQLite
│   └── logitrack.db                # Base de datos SQLite persistente
├── docs/
│   ├── DOCUMENTACION_TECNICA.md    # Documento técnico completo del proyecto
│   └── diagramas/                  # Fuentes Mermaid (.mmd) y exportaciones (.png)
├── lib/                            # Drivers JDBC SQLite y SLF4J
├── screenshots/                    # Capturas de pantalla de la aplicación
├── src/com/unsa/logitrack/
│   ├── model/
│   │   ├── entity/                 # Persona, Cliente, Paquete (+ subclases), Envio, Cotizacion
│   │   ├── service/                # LogisticaService (reglas de negocio y cotización)
│   │   ├── factory/                # Abstract Factory (Transporte y Embalaje)
│   │   ├── adapter/                # Adapter (ICalculadorRuta / GeoServicioAdapter)
│   │   ├── observer/               # Observer (EnvioSubject / AuditoriaDBObserver)
│   │   └── exception/              # Excepciones personalizadas de dominio
│   ├── dao/                        # DatabaseManager, ClienteDAO, EnvioDAO
│   ├── controller/                 # LogisticaController (coordinador MVC)
│   ├── view/                       # MainView (Swing UI + EnvioObserver)
│   └── Main.java                   # Punto de entrada
└── run.ps1                         # Script de compilación y ejecución
```

---

## Requisitos, Instalación y Ejecución

### Requisitos Previos
* **Java JDK 17 o superior** (probado con JDK 26).
* Las dependencias (`sqlite-jdbc.jar`, `slf4j-api.jar`, `slf4j-nop.jar`) ya se encuentran incluidas en `lib/`.

### Ejecución Rápida (PowerShell)
Desde la carpeta `LogiTrack-UNSA-Java/`:
```powershell
.\run.ps1
```

### Compilación y Ejecución Manual
```powershell
javac -encoding UTF-8 -cp "lib/*" -d bin (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
java --enable-native-access=ALL-UNNAMED -cp "bin;lib/*" com.unsa.logitrack.Main
```

Al iniciar, `DatabaseManager.inicializarBD()` ejecuta `database/schema.sql` de forma idempotente, crea `database/logitrack.db` si no existe y carga clientes iniciales de ejemplo.
