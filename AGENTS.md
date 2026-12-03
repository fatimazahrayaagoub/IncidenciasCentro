# Guía del proyecto

## Contexto del proyecto

Aplicación REST para registrar y gestionar incidencias de un centro. El backend
está implementado en Java 17 con Spring Boot 4.2, Spring MVC, Spring Data JPA,
MySQL, Spring Security y JWT. Se utiliza Maven para la compilación y las
dependencias. Lombok está presente en el proyecto.

El código Java se encuentra en
`src/main/java/org/example/incidenciascentro` y sigue estas capas:

- `controller`: endpoints REST.
- `DTOs`: objetos de entrada y salida de la API.
- `service`: lógica de negocio.
- `repository`: acceso a datos con Spring Data JPA.
- `entity`: entidades y enumeraciones JPA.
- `security`: configuración de Spring Security.

## Convenciones de implementación

- Mantén Java 17 y las dependencias y patrones que ya utiliza el proyecto.
- Respeta la separación entre controladores, servicios, repositorios, DTOs y
  entidades. Usa inyección por constructor y las convenciones de nombres en
  español ya presentes.
- Valida las entradas en el backend con Jakarta Validation; no confíes en la
  validación o las restricciones de la interfaz de usuario.
- Mantén las contraseñas con BCrypt y la autenticación stateless mediante JWT.
  La clave debe configurarse con `JWT_SECRET`; no añadas secretos al código ni
  a los archivos versionados.
- Protege los endpoints en Spring Security y aplica los permisos también en el
  backend. Un `ROLE_USER` solo puede consultar sus propias incidencias; la
  identidad y el autor deben proceder de la autenticación, no de datos
  controlados por el cliente.
- Los roles admitidos son `ROLE_USER`, `ROLE_TECNICO` y `ROLE_ADMIN`. Valida
  cualquier cambio de rol en el servidor.
- No serialices contraseñas ni datos sensibles en las respuestas.
- Conserva los estados de incidencia `ABIERTA`, `EN_PROCESO` y `RESUELTA`.
- Añade o actualiza pruebas cuando cambie el comportamiento y ejecuta las
  pruebas o comprobaciones Maven pertinentes.
