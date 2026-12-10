# FitZone API

Backend de **FitZone**, una aplicación de gestión de gimnasio.
Es una API REST hecha con **Spring Boot** que usa el frontend en Angular (repositorio FitZoneWeb).

## Tecnologías

- Java 25
- Spring Boot 4 (Web, Data JPA, Validation, Security, Mail)
- PostgreSQL
- JWT para la autenticación
- Lombok
- Maven

## Funcionalidades

- Login con JWT y roles: **ADMIN**, **RECEPCION** y **SOCIO**
- Gestión de socios, usuarios, planes, monitores y actividades
- Cuotas: generación, pago y listado de morosos (con tarea programada)
- Control de accesos (entrada/salida por DNI) y aforo del gimnasio
- Reservas de actividades por parte de los socios
- Informes de ingresos
- Envío de correo al socio con su contraseña al registrarlo

## Requisitos

- Java 25
- PostgreSQL

## Configuración

La configuración está en `FitZone/src/main/resources/application.properties` y usa estas variables de entorno:

| Variable        | Descripción                         |
| --------------- | ----------------------------------- |
| `DB_URL`        | URL de la base de datos PostgreSQL  |
| `DB_USER`       | Usuario de la base de datos         |
| `DB_PASSWORD`   | Contraseña de la base de datos      |
| `DB_SECRET`     | Clave para firmar los JWT           |
| `MAIL_HOST`     | Servidor SMTP (por defecto Gmail)   |
| `MAIL_PORT`     | Puerto SMTP (por defecto 587)       |
| `MAIL_USERNAME` | Correo desde el que se envía        |
| `MAIL_PASSWORD` | Contraseña del correo               |

## Instalación y uso

```bash
cd FitZone
./mvnw spring-boot:run
```

La API se levanta en `http://localhost:8080`.

Para cargar datos de prueba, ejecuta el script `FitZone.sql` en la base de datos.

## Endpoints

Todos los endpoints empiezan por `/api/v1`:

| Ruta          | Descripción                    |
| ------------- | ------------------------------ |
| `/auth`       | Login, registro y recuperar contraseña |
| `/socio`      | Socios y perfil del socio      |
| `/usuario`    | Usuarios del sistema           |
| `/plan`       | Planes del gimnasio            |
| `/monitor`    | Monitores                      |
| `/actividad`  | Actividades                    |
| `/reserva`    | Reservas de actividades        |
| `/cuota`      | Cuotas, pagos e informes       |
| `/acceso`     | Entradas, salidas y aforo      |

En la raíz del repo está `FitZone.postman_collection.json` para probar la API con Postman.

## Estructura

```
FitZone/src/main/java/es/safareyes/fitzone/
├── controller/   # Controladores REST
├── service/      # Lógica de negocio
├── repository/   # Acceso a datos (JPA)
├── model/        # Entidades
├── dto/          # Objetos de petición/respuesta
├── segurity/     # Seguridad, JWT y autenticación
├── filter/       # Filtros
├── scheduler/    # Tareas programadas
├── validation/   # Validaciones
└── exception/    # Gestión de errores
```
