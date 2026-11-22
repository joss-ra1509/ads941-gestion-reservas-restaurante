# Sistema de Gestión y Reservas de Restaurante (ADS941 · Fase 3)

Entrega final del proyecto de la asignatura Análisis y Diseño de Sistemas Informáticos (Universidad Don Bosco).

**Tecnologías:** Java 17+ · Spring Boot 3.3.5 · Thymeleaf · Spring Security · JDBC / MySQL 8 · Maven · CSS responsivo.

## Estado del producto

Versión final sin errores conocidos. Se implementaron los 19 casos de uso del documento y se corrigieron las rutas `/reservas/nueva` y `/espera`, que en la Fase 2 devolvían error 500. Se agregó el módulo de perfil con cambio de contraseña, el logotipo SVG y el diseño adaptativo para celular.

## Módulos

| Módulo | Descripción |
|---|---|
| Seguridad | Inicio de sesión, roles ADMINISTRADOR / RECEPCIONISTA / MESERO, BCrypt |
| Clientes | Registro y consulta de clientes con validación de correo único |
| Reservas | Consulta de disponibilidad, alta, modificación (hasta 2 h antes), cancelación y llegada |
| Mesas | Mapa de mesas por zona y cambio de estado |
| Confirmación | Enlace público con token UUID para confirmar o cancelar asistencia |
| Administración | Altas de mesas, zonas, usuarios y roles; reportes y exportación CSV |
| Notificaciones | Registro de comprobantes, recordatorios y cancelaciones |
| Lista de espera | Registro de clientes en espera y aviso de mesa disponible |
| Perfil | Datos del usuario y cambio de contraseña validando la clave actual |

## Ejecutar

1. Instalar JDK 17+ y MySQL 8.
2. Crear la base de datos `restaurante` e importar `datos_prueba.sql` (122 registros).
3. Abrir la carpeta como proyecto Maven, o ejecutar `mvn spring-boot:run`.
4. Si MySQL usa otra configuración, definir `DB_USER` y `DB_PASS`, o sobrescribir `SPRING_DATASOURCE_URL`.
5. Abrir http://localhost:8080.

Usuarios de prueba (clave `Clave123!`): `admin@rest.com`, `recepcion@rest.com`, `mesero@rest.com`.

Para generar el ejecutable: `mvn -B -DskipTests package` y luego `java -jar target/reservas-1.0.0.jar`.

## Arquitectura por capas

`WebController` (presentación) → `RestauranteService` (reglas de negocio RN01–RN05) → MySQL (JdbcTemplate, consultas parametrizadas).

`SecurityConfig` define la cadena de filtros, el codificador BCrypt y las rutas públicas (`/login`, `/css/**`, `/img/**`, `/confirmar/**`). `schema.sql` crea las tablas con `CREATE TABLE IF NOT EXISTS`. `templates/` contiene las vistas y `static/css/style.css` los estilos, incluidas las consultas de medios para pantallas de 900 px y 640 px.

## Diseño responsivo

- **≤ 900 px:** la navegación reduce márgenes y el formulario de sesión ocupa todo el ancho.
- **≤ 640 px:** la marca se centra, se reduce la tipografía, las tablas permiten desplazamiento horizontal y los campos y botones ocupan el ancho disponible.

## Nota sobre notificaciones

El sistema registra cada comprobante, recordatorio y cancelación en la pantalla *Notificaciones* y genera el enlace de confirmación, pero no conecta con un servidor de correo, SMS o WhatsApp. Para envío real se debe configurar `spring-boot-starter-mail` o un proveedor externo en `RestauranteService.notificar`.

## Control de versiones

El historial de Git está organizado en commits por funcionalidad. Para publicar en GitHub, seguir las instrucciones de `GUIA_GITHUB.txt` incluida en el paquete de entrega.
