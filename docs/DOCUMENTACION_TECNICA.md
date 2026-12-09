# Documentación Técnica — LogiTrack UNSA

**Universidad Nacional de San Agustín de Arequipa**  
**Facultad de Ingeniería de Producción y Servicios — Escuela Profesional de Ingeniería de Sistemas**  
**Asignatura:** Tecnología de Objetos — **Práctica 07:** Desarrollo de una Aplicación utilizando MVC y Patrones de Diseño  
**Docente:** Diego Alonso Iquira Becerra  

**Integrantes:**
* Arce Valencia Anderson Lino
* Auccacusi Conde Brayan Carlos
* Riveros Valeriano Sebastian Alfredo

---

## 1. Introducción y Descripción del Proyecto

**LogiTrack UNSA** es una aplicación de escritorio desarrollada en **Java (Swing + JDBC SQLite)** para la gestión integral de envíos, cotización de encomiendas y seguimiento operativo en tiempo real. El sistema ha sido diseñado aplicando los principios de **Programación Orientada a Objetos (POO)**, la arquitectura **Modelo-Vista-Controlador (MVC)** y tres patrones de diseño de distintas categorías (**Abstract Factory**, **Adapter** y **Observer**), respaldados por persistencia relacional en **SQLite**.

---

## 2. Problema Abordado y Justificación

Las agencias regionales de paquetería suelen enfrentar problemas operativos y de diseño cuando gestionan órdenes de forma manual o mediante sistemas monolíticos:
1. **Acoplamiento entre interfaz y reglas de negocio:** Dificulta modificar tarifas, validaciones o vistas sin romper el sistema.
2. **Incompatibilidad con servicios externos:** Las APIs heredadas de cálculo de rutas expresan distancias en millas y tarifas en dólares (USD), mientras que la operación local requiere kilómetros y soles (PEN).
3. **Inconsistencias en recursos logísticos:** Asignar manualmente transporte y embalaje puede generar combinaciones incompatibles (por ejemplo, envío aéreo con caja estándar no presurizada).
4. **Falta de trazabilidad y auditoría:** Cambios de estado sin validación ni registro histórico provocan pérdida de control operativo.

**Justificación:** LogiTrack UNSA resuelve estos puntos separando responsabilidades con MVC, encapsulando las reglas del dominio en el Modelo, desacoplando integraciones mediante patrones de diseño y garantizando persistencia e integridad referencial en SQLite.

---

## 3. Arquitectura General de la Solución (MVC)

La aplicación divide sus componentes en cuatro paquetes principales bajo `com.unsa.logitrack`:

* **Vista (`view.MainView`):** Interfaz gráfica Swing organizada en tres pestañas (*Nuevo Envío y Cotización*, *Centro de Rastreo y Operaciones*, *Gestión de Clientes*). No contiene lógica de negocio ni acceso directo a base de datos; implementa `EnvioObserver` para refrescarse automáticamente ante cambios de estado.
* **Controlador (`controller.LogisticaController`):** Recibe los eventos de la Vista, coordina las operaciones con `LogisticaService`, invoca los DAOs y configura los observadores en `EnvioSubject`.
* **Modelo (`model.*`):** Concentra las entidades (`Persona`, `Cliente`, `Envio`, `Cotizacion`, jerarquía `Paquete`), la lógica de negocio (`LogisticaService`), las excepciones personalizadas (`LogisticaException`) y los patrones de diseño (`factory`, `adapter`, `observer`).
* **Persistencia (`dao.*`):** `DatabaseManager`, `ClienteDAO` y `EnvioDAO` gestionan la conexión JDBC a `database/logitrack.db` con `PRAGMA foreign_keys = ON`.

### Diagrama de Arquitectura MVC

![Arquitectura MVC](diagramas/01_arquitectura_mvc.png)

### Diagrama de Interacción (Secuencia MVC + Patrones)

![Secuencia MVC](diagramas/05_secuencia_mvc.png)

---

## 4. Diseño Orientado a Objetos y Diagrama de Clases

El diseño aplica los principios fundamentales de la POO:
* **Encapsulamiento:** Validación estricta en `Persona` (DNI de 8 u 11 dígitos, nombre, teléfono y dirección) y `Paquete` (peso positivo hasta 500 kg).
* **Herencia y Clases Abstractas:** `Cliente` extiende `Persona`; `PaqueteEstandar`, `PaqueteFragil` y `PaqueteRefrigerado` extienden `Paquete`.
* **Polimorfismo e Interfaces:** `Paquete.calcularRecargo(tarifaBase)` aplica 0 %, +15 % o +25 % según la subclase concreta. Las interfaces `LogisticaFactory`, `Transporte`, `Embalaje`, `ICalculadorRuta` y `EnvioObserver` permiten programar contra abstracciones.
* **Manejo de Excepciones:** Jerarquía controlada `LogisticaException` (`DatosInvalidosException`, `PesoExcedidoException`, `TransicionEstadoInvalidaException`).

### Diagrama de Clases

![Diagrama de Clases](diagramas/02_diagrama_clases.png)

### Modelo Entidad-Relación (SQLite)

![Modelo de Base de Datos](diagramas/04_modelo_bd.png)

---

## 5. Descripción de los Patrones de Diseño Implementados

![Patrones de Diseño](diagramas/03_patrones_diseno.png)

1. **Abstract Factory (Creacional — `model.factory`):**  
   *Problema:* Garantizar que el transporte y el embalaje asignados pertenezcan siempre a la misma modalidad logística.  
   *Solución:* `LogisticaFactory` define `crearTransporte()` y `crearEmbalaje()`. `LogisticaTerrestreFactory` produce `CamionCarga` + `CajaReforzada`; `LogisticaAereaFactory` produce `AvionCargo` + `ContenedorPresurizado`.

2. **Adapter (Estructural — `model.adapter`):**  
   *Problema:* `ExternalGeoApiLegacy` expone `fetchLegacyQuote()` devolviendo millas y dólares (USD), incompatible con la interfaz de negocio `ICalculadorRuta`.  
   *Solución:* `GeoServicioAdapter` implementa `ICalculadorRuta` y convierte los valores a kilómetros (`× 1.60934`) y soles peruanos (`× 3.75`), validando además que origen y destino no coincidan.

3. **Observer (De Comportamiento — `model.observer`):**  
   *Problema:* Cada transición de estado (`REGISTRADO` → `EN_ALMACEN` → `EN_RUTA` → `ENTREGADO` / `INCIDENCIA`) debe persistir el nuevo estado, auditar la bitácora y actualizar la UI sin acoplar el sujeto a SQLite ni a Swing.  
   *Solución:* `EnvioSubject` valida la máquina de estados y notifica a `AuditoriaDBObserver` (que actualiza `envios` e inserta en `historial_estados`) y a `MainView` (que refresca la tabla, el historial y la barra de estado).

---

## 6. Principales Decisiones de Diseño

* **Separación estricta de `LogisticaService` en el Modelo:** Las fórmulas de tarifa, factores por modalidad y selección de fábricas residen en `model.service.LogisticaService`, manteniendo a `LogisticaController` como coordinador puro.
* **Objetos de dominio tipados (`Envio`, `Cotizacion`, `Cliente`):** Reemplazan arreglos crudos y mapas genéricos entre capas, reduciendo errores en tiempo de ejecución.
* **SQLite con JDBC puro y DDL externo (`database/schema.sql`):** Permite persistencia portátil entre ejecuciones sin depender de frameworks ORM pesados, demostrando control explícito sobre DAO y SQL.
* **Orden de notificación en Observer:** `AuditoriaDBObserver` se suscribe antes que `MainView` para que al refrescar la interfaz los datos ya estén confirmados en SQLite.

---

## 7. Conclusiones y Posibles Mejoras

### Conclusiones
* La arquitectura **MVC** mantuvo la vista Swing desacoplada de las reglas de tarificación, transiciones de estado y sentencias SQL.
* La combinación de **Abstract Factory**, **Adapter** y **Observer** resolvió necesidades reales de compatibilidad de recursos, integración heredada y auditoría reactiva.
* Las validaciones de dominio con excepciones personalizadas evitan estados inconsistentes tanto en memoria como en la base de datos.

### Posibles Mejoras
* Incorporar exportación de comprobantes de envío en PDF o impresión térmica de etiquetas con código QR.
* Integrar un servicio geográfico REST real detrás de `ICalculadorRuta` aprovechando la abstracción ya implementada por el patrón Adapter.
* Añadir autenticación por roles (operador de almacén vs. administrador) extendiendo la clase abstracta `Persona`.
