# Backend adaptado a GestionAcademica

- El frontend Angular no se modifica.
- La base de datos objetivo es dbo.GestionAcademica.
- Se ajustaron los mapeos JPA de las entidades académicas principales a los nombres de tablas/columnas del script SQL entregado.
- Los campos que no existen en el esquema entregado se dejaron como @Transient para conservar propiedades Java/API sin generar SQL contra columnas inexistentes.

IMPORTANTE:
Este paquete contiene una adaptación de mapeos, no una validación end-to-end. No se pudo ejecutar Maven en este entorno porque el wrapper requiere descargar Maven y no hay acceso al repositorio Maven. Antes de desplegar, compilar localmente y revisar los endpoints restantes, especialmente autenticación/usuarios y los módulos que no tienen tabla equivalente en el esquema (administrator, user, audit_log). No ejecutar scripts que creen una base alternativa.
