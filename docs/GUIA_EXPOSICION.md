# Guía de Exposición — LogiTrack UNSA (10 Diapositivas - Sección 4.3)

Estructura alineada a los 10 puntos obligatorios de la Guía de Práctica 07:

1. **Presentación del proyecto:** LogiTrack UNSA — Sistema de Envíos y Logística de Paquetería (Java Swing + SQLite). Integrantes: Arce Valencia Anderson Lino, Auccacusi Conde Brayan Carlos, Riveros Valeriano Sebastian Alfredo.
2. **Problema identificado:** Acoplamiento UI/lógica, APIs geográficas legacy incompatibles (millas/USD), asignación inconsistente de transporte/embalaje y falta de auditoría de estados.
3. **Objetivos y funcionalidades:** CRUD completo de clientes, cotización dinámica (km/PEN), asignación automática de recursos, emisión de tracking (`TRK-2026-XXXX`), filtros de búsqueda y trazabilidad en vivo.
4. **Tecnologías utilizadas:** Java (JDK 17+ / 26), Swing UI, JDBC SQLite (`sqlite-jdbc.jar`), patrón DAO y Mermaid para diagramación.
5. **Arquitectura MVC:** `MainView` (Vista) ↔ `LogisticaController` (Controlador) ↔ `LogisticaService` + `model.*` + `dao.*` (Modelo). Ver [01_arquitectura_mvc.png](diagramas/01_arquitectura_mvc.png) y [05_secuencia_mvc.png](diagramas/05_secuencia_mvc.png).
6. **Diseño orientado a objetos:** Herencia (`Persona` → `Cliente`, `Paquete` → `PaqueteEstandar`/`PaqueteFragil`/`PaqueteRefrigerado`), polimorfismo (`calcularRecargo()`), interfaces y jerarquía `LogisticaException`. Ver [02_diagrama_clases.png](diagramas/02_diagrama_clases.png).
7. **Patrones de diseño:** Abstract Factory (`LogisticaFactory`), Adapter (`GeoServicioAdapter`) y Observer (`EnvioSubject`). Ver [03_patrones_diseno.png](diagramas/03_patrones_diseno.png).
8. **Estructura del código:** Organización modular en `model/{entity,service,factory,adapter,observer,exception}`, `dao/`, `controller/`, `view/`, `database/` y `docs/`.
9. **Demostración de la aplicación:** Flujo en vivo apoyado en [01_cotizacion_nuevo_envio.png](../screenshots/01_cotizacion_nuevo_envio.png), [02_rastreo_observer_auditoria.png](../screenshots/02_rastreo_observer_auditoria.png) y [03_gestion_clientes_crud.png](../screenshots/03_gestion_clientes_crud.png).
10. **Conclusiones y mejoras:** Beneficios de MVC y los 3 patrones; mejoras futuras (comprobante PDF/QR, API REST detrás de `ICalculadorRuta`, roles sobre `Persona`).
