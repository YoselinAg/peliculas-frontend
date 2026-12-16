# Cineva · Frontend

Cineva es el panel de administración de un catálogo de películas y actores. Este proyecto contiene el microservicio de presentación del trabajo inicial de **Frameworks Backend y Microservicios** de la Universidad de Alcalá.

## Funciones

- **Películas.** Alta, edición, baja con confirmación, listado y consulta de fichas con portada, sinopsis y reparto. Búsqueda por título, género y actor.
- **Actores.** Alta, edición, baja con confirmación y listado. Búsqueda por nombre y país de nacimiento. Ordenación por nombre, fecha o país de nacimiento.
- **Catálogo.** Paginación de 10 registros en ambos listados y formularios con validación. El reparto de una película se selecciona desde el directorio de actores.

## Requisitos y arranque

Necesitas un **JDK 17 o posterior** y el proyecto **Películas Backend** en ejecución. Para preparar MySQL y arrancar el backend, sigue su README. El script de creación de la base de datos está en `database/schema.sql` dentro de ese proyecto.

1. Arranca MySQL, Eureka, los backends y el Gateway. Comprueba el acceso al catálogo en [localhost:8082/api/actores](http://localhost:8082/api/actores).
2. Desde la raíz de este repositorio, arranca el frontend con el Maven Wrapper.

   ```bash
   ./mvnw spring-boot:run
   ```

   En Windows, usa `mvnw.cmd spring-boot:run`.
3. Abre [Películas](http://localhost:8083/peliculas). Con una cuenta administradora puedes abrir también [Actores](http://localhost:8083/actores).

### Configuración

| Variable de entorno | Valor predeterminado | Uso |
| --- | --- | --- |
| `FRONTEND_PORT` | `8083` | Puerto de Cineva |
| `CATALOGO_API_URL` | `http://localhost:8082` | Dirección base del Gateway, sin el sufijo `/api` |

Para ejecutar la prueba de arranque del frontend, usa `./mvnw test` o `mvnw.cmd test` en Windows.

## Arquitectura

El frontend usa Java 17, Spring Boot, Spring MVC y Thymeleaf. Los controladores gestionan las rutas y los formularios. `ActorCliente` y `PeliculaCliente` consumen la API REST mediante `RestClient`. El backend gestiona la persistencia con JPA y MySQL.

- `src/main/java/com/example/peliculas_frontend/actores/` contiene los controladores, formularios y el cliente REST de actores.
- `src/main/java/com/example/peliculas_frontend/peliculas/` contiene los equivalentes para películas.
- `src/main/resources/templates/` contiene las vistas Thymeleaf y el menú compartido.
- `src/main/resources/static/css/catalogo.css` contiene los estilos de Cineva.

## Autoría

**Yoselin Andrango**

Máster Universitario en Desarrollo Ágil de Software para la Web · Universidad de Alcalá

Frameworks Backend y Microservicios · Curso 2026–2027


## Administración del catálogo

Entra con una cuenta `ROLE_ADMIN` de usuarios para crear, editar o eliminar películas y actores. Las cuentas normales y los visitantes pueden consultar las películas, buscar por actor y ver el reparto de cada ficha. Las escrituras pasan por el Gateway y el catálogo verifica una credencial temporal emitida por usuarios. La credencial dura 30 minutos. Si caduca, vuelve a iniciar sesión para editar el catálogo.

Para probar los permisos, entra con ambos perfiles y abre `/actores/nuevo` o `/peliculas/nueva`. El administrador puede abrir y enviar los formularios. Una cuenta normal recibe `403 Forbidden`.


## Críticas y nota media

La sección **Críticas** de cada ficha muestra las valoraciones y su nota media. Para publicar, inicia sesión, elige una nota del 1 al 10 y escribe un comentario. Cada cuenta puede publicar una crítica por película.


## Administración de usuarios y críticas

Con una cuenta administradora aparecen **Usuarios** y **Críticas** en el menú lateral. En **Usuarios** puedes crear cuentas, editar sus datos y desactivarlas. Una cuenta desactivada conserva sus críticas y pierde el acceso. En **Críticas** puedes consultar el listado y eliminar una crítica tras confirmar la operación. La nota media de la ficha se actualiza al recargar.
