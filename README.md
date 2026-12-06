# PagoFlex · Microservicios

Backend de la app Android PagoFlex (DSY1105 Desarrollo de Aplicaciones Móviles, Duoc UC). Reemplaza la base de datos local de la app por cuatro microservicios Spring Boot registrados en Eureka y publicados a través de un API Gateway.

- Microservicios (este repositorio): https://github.com/Daniloko12/PagoFlex-microservicios
- App Android: https://github.com/Daniloko12/PagoFlex

## Integrantes

| Integrante | Usuario GitHub |
|---|---|
| Felipe Veliz | velizntd |
| Danilo Poblete | Daniloko12 |

## Arquitectura

| Módulo | Puerto | Base de datos MySQL | Responsabilidad |
|---|---|---|---|
| eureka-server | 8761 | — | Registro y descubrimiento de servicios |
| api-gateway | 8080 | — | Punto de entrada único de la app; enruta con `lb://` hacia cada servicio |
| ms-usuarios | 8081 | pagoflex_usuarios | Cuentas y roles, inicio de sesión, recuperación de contraseña, comunas, reconocimientos, fotos de perfil |
| ms-compromisos | 8082 | pagoflex_compromisos | Empresas, compromisos, boletas, anulaciones, reportes y recomendaciones |
| ms-pagos | 8083 | pagoflex_pagos | Pagos y tarjetas guardadas |
| ms-movimientos | 8084 | pagoflex_movimientos | Historial de movimientos de toda la app |

- Los servicios se comunican entre sí con OpenFeign (por ejemplo, ms-pagos marca el compromiso como pagado en ms-compromisos y registra el movimiento en ms-movimientos).
- Cada base de datos se crea sola al iniciar (`createDatabaseIfNotExist=true`) y se llena con `datos.sql` si está vacía.
- Roles: `USUARIO_FINAL`, `ADMINISTRADOR`, `EMPRESA` (asociado a una empresa con `id_empresa`) y `SOPORTE`. Solo un administrador o la empresa dueña registra compromisos.
- Las fotos de perfil y de boletas se guardan como archivo en el servidor (`~/pagoflex-archivos`, o la carpeta de la variable `PAGOFLEX_ARCHIVOS`). La base de datos guarda solo la URL, por ejemplo `/api/archivos/boletas/boleta-113-1764619200000.jpg`.

## Endpoints

Todas las rutas se consumen a través del Gateway: `http://localhost:8080`.

### ms-usuarios

| Método | Ruta | Descripción |
|---|---|---|
| GET | /api/usuarios | Lista de usuarios |
| GET | /api/usuarios/{id} | Un usuario |
| POST | /api/usuarios | Registrar usuario |
| POST | /api/usuarios/login | Iniciar sesión |
| PUT | /api/usuarios/{id} | Actualizar datos |
| PUT | /api/usuarios/{id}/avatar | Cambiar foto de perfil (guarda el archivo y la URL) |
| PUT | /api/usuarios/{id}/clave | Cambiar contraseña |
| POST | /api/recuperacion/codigos | Crear código de recuperación |
| POST | /api/recuperacion/verificar | Verificar código |
| POST | /api/recuperacion/clave | Guardar contraseña nueva |
| GET | /api/comunas | Comunas |
| GET | /api/reconocimientos | Reconocimientos disponibles |
| GET, POST | /api/reconocimientos/obtenidos | Reconocimientos obtenidos |
| GET | /api/archivos/avatares/{nombre} | Imagen de perfil |
| POST | /api/admin/usuarios/restablecer | Volver a los datos de prueba |

### ms-compromisos

| Método | Ruta | Descripción |
|---|---|---|
| GET | /api/empresas | Empresas cliente |
| GET | /api/rubros | Rubros |
| GET | /api/compromisos | Lista de compromisos |
| GET | /api/compromisos/{id} | Un compromiso |
| POST | /api/compromisos | Registrar compromiso (exige `idAdminRegistro`; boleta opcional) |
| PUT | /api/compromisos | Actualizar uno o más compromisos |
| GET | /api/compromisos/{id}/boleta | URL de la boleta del compromiso |
| GET | /api/archivos/boletas/{nombre} | Imagen de la boleta |
| GET, POST | /api/anulaciones | Anulaciones |
| GET, POST | /api/reportes | Reportes de clientes |
| PUT | /api/reportes/{id} | Tomar o resolver un reporte |
| GET, POST | /api/recomendaciones | Recomendaciones de organizaciones |
| PUT | /api/recomendaciones/{id}/estado | Avanzar o descartar una recomendación |
| GET | /api/recomendaciones/contactos | Contactos de las recomendaciones |
| GET | /api/recomendaciones/historial | Historial de estados |
| POST | /api/admin/compromisos/restablecer | Volver a los datos de prueba |

### ms-pagos

| Método | Ruta | Descripción |
|---|---|---|
| GET | /api/pagos | Lista de pagos |
| POST | /api/pagos | Registrar un pago (marca el compromiso, crea la cuota siguiente y los movimientos) |
| GET | /api/tarjetas | Tarjetas guardadas |
| POST | /api/tarjetas | Guardar tarjeta (solo marca y últimos 4 dígitos) |
| DELETE | /api/tarjetas/{id} | Quitar tarjeta |
| POST | /api/admin/pagos/restablecer | Volver a los datos de prueba |

### ms-movimientos

| Método | Ruta | Descripción |
|---|---|---|
| GET | /api/movimientos | Historial de movimientos |
| POST | /api/movimientos | Registrar movimientos (lo usan los otros servicios) |
| POST | /api/admin/movimientos/restablecer | Volver a los datos de prueba |

Cada servicio publica su documentación Swagger en `http://localhost:<puerto>/swagger-ui.html` (8081, 8082, 8083 y 8084).

## Cómo ejecutar

Requisitos: Java 21 (sirve el JDK que trae Android Studio, carpeta `jbr`) y MySQL 8 o MariaDB en `localhost:3306` con usuario `root` sin contraseña. Maven no hace falta: el repositorio trae Maven Wrapper.

### Windows con Laragon

1. Abrir Laragon y presionar Start All (deja MySQL en el puerto 3306).
2. Abrir esta carpeta en VS Code. En Run and Debug elegir **Todos los microservicios** y presionar ▶. Arranca Eureka, los cuatro servicios y el Gateway.
3. Sin VS Code, en una terminal por módulo y en este orden:

```bat
set JAVA_HOME=C:\Program Files\Android\Android Studio\jbr
.\mvnw.cmd -pl eureka-server spring-boot:run
.\mvnw.cmd -pl ms-usuarios spring-boot:run
.\mvnw.cmd -pl ms-compromisos spring-boot:run
.\mvnw.cmd -pl ms-pagos spring-boot:run
.\mvnw.cmd -pl ms-movimientos spring-boot:run
.\mvnw.cmd -pl api-gateway spring-boot:run
```

### Linux

```bash
podman run -d --name pagoflex-mysql -p 3306:3306 -e MYSQL_ALLOW_EMPTY_PASSWORD=yes mysql:8
./mvnw -pl eureka-server spring-boot:run
./mvnw -pl ms-usuarios spring-boot:run
./mvnw -pl ms-compromisos spring-boot:run
./mvnw -pl ms-pagos spring-boot:run
./mvnw -pl ms-movimientos spring-boot:run
./mvnw -pl api-gateway spring-boot:run
```

Cuando todo está arriba, http://localhost:8761 muestra los cinco servicios registrados y la app se conecta a `http://<IP del PC>:8080`.

Variables opcionales: `DB_HOST`, `DB_PORT`, `DB_USER`, `DB_PASSWORD` y `PAGOFLEX_ARCHIVOS`.

## Pruebas unitarias y cobertura

Pruebas con JUnit 5 y Mockito sobre servicios, controladores, entidades y almacenamiento de archivos. JaCoCo exige al menos 80 % de cobertura de líneas en cada microservicio.

```bash
./mvnw verify
```

En Windows: `.\mvnw.cmd verify`. El comando compila los seis módulos, ejecuta las pruebas y falla si algún servicio baja del 80 %. El reporte de cada servicio queda en `<servicio>/target/site/jacoco/index.html`.

| Servicio | Pruebas | Cobertura de líneas |
|---|---|---|
| ms-usuarios | 55 | 98,6 % |
| ms-compromisos | 59 | 99,2 % |
| ms-pagos | 35 | 100 % |
| ms-movimientos | 14 | 100 % |

## Trabajo colaborativo

| Integrante | Usuario GitHub | Commits en main |
|---|---|---|
| Felipe Veliz | velizntd | 7 |
| Danilo Poblete | Daniloko12 | 10 |

Los cambios entraron a `main` mediante pull request. El detalle por persona está en [Contributors](https://github.com/Daniloko12/PagoFlex-microservicios/graphs/contributors) y en el [historial de commits](https://github.com/Daniloko12/PagoFlex-microservicios/commits/main).
