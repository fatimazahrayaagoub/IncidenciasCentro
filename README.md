# Gestión de incidencias del centro

API REST para registrar incidencias y gestionar su estado según el rol del
usuario. Está desarrollada con Java 17, Spring Boot 4.2, Spring MVC, Spring
Data JPA, Spring Security, JWT y MySQL. Maven gestiona la compilación.

## Requisitos

- JDK 17 o compatible.
- MySQL accesible desde la aplicación.
- Una clave JWT configurada en la variable de entorno `JWT_SECRET` (al menos
  32 caracteres).

La conexión a MySQL se configura en
`src/main/resources/application.properties`. Ajusta allí la URL, el usuario y
la contraseña para que coincidan con tu instalación. No guardes contraseñas
reales en el repositorio.

## Ejecutar desde IntelliJ IDEA

1. Inicia MySQL y comprueba los datos de conexión en
   `application.properties`.
2. Configura `JWT_SECRET` en la configuración de ejecución de IntelliJ:
   **Run > Edit Configurations > Environment variables**. Usa una clave propia
   de al menos 32 caracteres.
3. Ejecuta `IncidenciasCentroApplication`.

La aplicación utiliza el puerto `8080` por defecto. Si está ocupado, detén la
otra aplicación que lo esté usando o configura `server.port` en
`application.properties`.

También se puede ejecutar desde PowerShell, en la raíz del proyecto:

```powershell
$env:JWT_SECRET = "pon-aqui-una-clave-propia-de-al-menos-32-caracteres"
.\mvnw.cmd spring-boot:run
```

## Operaciones principales

La autenticación está disponible en `POST /auth/registro` y
`POST /auth/login`. El resto de rutas protegidas requieren el JWT de acceso en
la cabecera `Authorization: Bearer <token>`.

El frontend básico está en `src/main/resources/static/index.html` y
`src/main/resources/static/app.js`. Se sirve desde la misma aplicación al
abrir `http://localhost:8080/` (o el puerto configurado). Permite registrar e
iniciar sesión, guardar el JWT en el navegador, crear y consultar incidencias,
y ofrece las acciones de técnico/administrador según el rol del token. La API
sigue siendo la responsable de autorizar cada petición.

Las incidencias se gestionan bajo `/api/incidencias`: se pueden crear con
`POST /api/incidencias`, consultar las propias con `GET /api/incidencias` y
consultar una incidencia por identificador con
`GET /api/incidencias/{id}`. El listado completo está en
`GET /api/incidencias/todas`; el cambio de estado en
`PUT /api/incidencias/{id}/estado` y la eliminación en
`DELETE /api/incidencias/{id}`.

| Operación | USER | TECNICO | ADMIN |
|---|---:|---:|---:|
| Crear incidencias y consultar las propias | Sí | Sí | Sí |
| Consultar cualquier incidencia y cambiar su estado | No | Sí | Sí |
| Eliminar incidencias y gestionar usuarios/roles | No | No | Sí |

La API de administración de usuarios está bajo `/api/usuarios`. El servidor
valida los roles admitidos y verifica que una incidencia consultada por un
usuario pertenezca a su identidad autenticada.

## Uso de inteligencia artificial

Se ha utilizado **ChatGPT** como herramienta de IA conversacional (chat) y
ayuda durante el desarrollo. Se empleó para revisar los requisitos, analizar
el proyecto y ayudar a completar y documentar la aplicación.
