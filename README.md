# ObraFlow — FEZU CONSTRUCCIONES S. A.

Incremento 1 de desarrollo local. Java 21, Spring Boot, MySQL y Thymeleaf.

## Ejecución en CMD (Windows)

Configurar `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME` y `SPRING_DATASOURCE_PASSWORD` como variables de entorno. No escribir contraseñas en el repositorio. Crear previamente una base de datos `obraflow` y una cuenta exclusiva con permisos sobre ella.

Ejecutar `mvnw.cmd --no-transfer-progress test`. En el primer inicio, establecer `OBRAFLOW_ADMIN_PASSWORD` (12–128 caracteres; elegir una clave distinta de MySQL). Se crea la cuenta `admin` solo si no existe. Borrar la variable de inicialización después del arranque inicial. No restablece una cuenta existente.

Ejecutar `mvnw.cmd --no-transfer-progress spring-boot:run` y abrir http://127.0.0.1:8082/login. El servidor solo escucha en el equipo local. Para desarrollo se usa `ddl-auto=update`.

## Alcance del incremento

- Inicio y cierre de sesión con Spring Security y persistencia de usuarios MySQL.
- Argon2id, sal individual, parámetros de memoria 19 MiB, 2 iteraciones y paralelismo 1.
- Cinco roles; gestión de cuentas accesible exclusivamente al administrador.
- Registro y listado inicial de cuentas. Validaciones básicas de usuario, nombre y contraseña.
- Diseño responsive inicial en CSS local. No hay datos operativos ficticios en el panel.

Pendiente: cambio obligatorio de contraseña inicial, recuperación, política completa, auditoría, bloqueo por intentos, permisos por obra, flujos de edición y gestión de estados, integración de módulos operativos, Bootstrap, IA, migraciones versionadas, TLS para despliegue y pruebas de aceptación. No constituye una versión de producción ni afirma completar todas las historias relacionadas.

## Incremento 2: Core

Acceso a `/obras` para propietarios y jefes autorizados. Crear una cuenta CLIENTE desde el administrador antes de registrar una obra. El propietario autoriza jefes desde el detalle. El tablero permite filtrar y abrir formularios de transición. Se conservan reportes, impedimentos y eventos de tickets.

Alcance parcial: todavía no incorpora fichas/asignaciones de trabajadores, evidencias fotográficas, expediente documental, publicaciones al cliente, auditoría unificada, todas las operaciones de edición/cancelación ni pruebas integrales de todas las historias. Las fechas usan el reloj local del servidor. Los permisos de publicación se almacenan, pero publicar aún no está implementado. No usar datos reales ni exponer el servidor fuera de localhost.

## Bloque 3 — Personal, inventario y análisis predictivo demostrativo
Ejecutar desde la raíz del repositorio; el motor usa `python/riesgo.py` y el Python de `%USERPROFILE%/ObraFlow/.venv` o la variable `OBRAFLOW_PYTHON`. No se agregan dependencias Maven. El propietario entrena y autoriza un modelo por oficio; el administrador activa. Las métricas corresponden exclusivamente a un conjunto sintético reproducible de 500 tareas, no a datos reales de FEZU. La captura usa el inventario, disponibilidad de personal, dependencias y estado del Core; cada análisis queda persistido. La importación de datos históricos autorizados, validación de producción, asignación detallada de personal, evidencia documental y alertas no leídas permanecen pendientes.
