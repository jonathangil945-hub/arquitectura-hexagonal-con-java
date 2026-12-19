# Préstamo de implementos deportivos — Colegio

Proyecto integrador · Desarrollo Orientado a Servicios 2026-2 · Universidad Santo Tomás, Tunja.

## Propuesta (en tres frases)

1. **Problema:** el colegio presta balones, raquetas, conos, mallas y demás implementos deportivos sin un registro confiable, así que no sabe quién tiene cada implemento, cuándo debe devolverlo ni cuántas unidades se han perdido.
2. **A quién le sirve:** al **coordinador de deportes** (administra el inventario y los estudiantes) y a los **docentes de educación física** (entregan y reciben los implementos en cada clase o entrenamiento).
3. **Qué datos guarda y consulta:** estudiantes (documento, nombre, grado), implementos (código, categoría, unidades totales y disponibles) y préstamos (quién, qué, cuántas unidades, fecha de préstamo, fecha límite, devolución y estado: activo, devuelto o perdido).

## Tecnologías

| Pieza | Tecnología |
|---|---|
| Lenguaje / build | Java 21 · Gradle 8.14 (wrapper incluido) |
| Vistas HTML | Spring Boot 3.5 · Spring MVC · Thymeleaf · Spring Security · Bootstrap 5 |
| API REST | Javalin 7 (puerto 7171) |
| Persistencia | JDBI 3 · PostgreSQL 17 (perfil `h2` opcional para demostraciones) |
| Reportes | OpenPDF |
| Pruebas | JUnit 5 |

## Arquitectura hexagonal

```
co.edu.usta.schoolsports
├── core/                          ← DOMINIO (no depende de nadie, sin anotaciones de framework)
│   ├── model/                     Student, Equipment, Loan, LoanStatus, EquipmentCategory, LoanReport
│   ├── exception/                 DomainException, NotFoundException
│   └── service/                   StudentService, EquipmentService, LoanService, ReportService (casos de uso)
├── port/
│   ├── in/                        Puertos de ENTRADA (casos de uso): StudentUseCase, EquipmentUseCase, LoanUseCase, ReportUseCase
│   └── out/                       Puertos de SALIDA: StudentRepositoryPort, EquipmentRepositoryPort, LoanRepositoryPort, ReportGeneratorPort
├── adapter/
│   ├── in/web/                    Adaptador de ENTRADA: vistas Thymeleaf + Spring (controladores, formularios, seguridad, errores)
│   ├── in/rest/                   Adaptador de ENTRADA: API REST con Javalin (controladores, DTO, manejo de errores)
│   ├── out/persistence/           Adaptador de SALIDA: JDBI (entity = fila de la tabla, mapper = dominio ↔ entity, repository)
│   └── out/pdf/                   Adaptador de SALIDA: OpenPdfReportGenerator
└── config/BeanConfiguration       Raíz de composición: conecta los adaptadores con los puertos
```

**Regla de dependencias:** todo apunta hacia `core`. Los servicios del dominio solo conocen interfaces (`port`). Se puede comprobar con:

```bash
grep -rn "import org.springframework\|import org.jdbi\|import io.javalin\|import com.lowagie" src/main/java/co/edu/usta/schoolsports/core src/main/java/co/edu/usta/schoolsports/port
# no debe imprimir nada
```

Flujo de una petición, por ejemplo **registrar un préstamo**:

```
Navegador ─► LoanWebController (adapter/in/web) ─► LoanUseCase (port/in) ─► LoanService (core)
                                                                              │ Loan.open(...) aplica las reglas
                                                                              ▼
                                       JdbiLoanRepository (adapter/out) ◄─ LoanRepositoryPort (port/out)
                                              │  guarda el préstamo + el nuevo stock en UNA transacción
                                              ▼
                                          PostgreSQL
```

La API REST (`LoanRestController`) llama exactamente al mismo `LoanUseCase`: dos entradas, un solo dominio.

## Reglas de negocio (en el dominio)

- **Estudiante:** documento de 6 a 12 dígitos, nombre de 3 a 100 caracteres, grado de 1 a 11 con letra (ej. `6A`, `10B`), correo opcional pero válido. Un estudiante **inactivo** no puede recibir préstamos.
- **Implemento:** código con formato `AAA-000`, unidades entre 0 y 500. No se puede prestar más de lo disponible. Al editar el total se conservan las unidades prestadas.
- **Préstamo:** de 1 a 5 unidades; la fecha límite no puede ser anterior a la del préstamo ni pasar de 15 días. Estados: `ACTIVE → RETURNED` (repone el inventario) o `ACTIVE → LOST` (descuenta del total y exige descripción). Un préstamo cerrado no se puede volver a cerrar.
- **Caso de uso:** máximo 3 préstamos activos por estudiante, y no se presta a quien tenga un préstamo vencido.

## Cómo ejecutar

### 1. Abrir en IntelliJ IDEA
`File → Open…` y elegir la carpeta del proyecto (la que tiene `build.gradle`) para que IntelliJ lo cargue como proyecto **Gradle** (panel Gradle a la derecha; si no aparece, el código sale todo en rojo). IntelliJ detecta Gradle y descarga las dependencias. Verifique en `File → Project Structure` que el SDK sea **Java 21**.

### 2. Base de datos PostgreSQL (pgAdmin)
En pgAdmin, con el usuario `postgres`, ejecutar una sola vez:
```sql
CREATE ROLE school_sports LOGIN PASSWORD 'school_sports_2026';
CREATE DATABASE school_sports OWNER school_sports ENCODING 'UTF8';
```
Valores por defecto (se pueden cambiar con variables de entorno): `DB_HOST=localhost`, `DB_PORT=5432`, `DB_NAME=school_sports`, `DB_USER=school_sports`, `DB_PASSWORD=school_sports_2026`.

Opción con Docker: `docker compose up -d` (levanta PostgreSQL 17 con esos mismos datos).

Al arrancar, `schema.sql` crea las tablas y `data.sql` carga los datos de prueba (10 estudiantes, 9 implementos, 7 préstamos con fechas relativas a hoy: activos, vencidos, devueltos y perdidos). Cada bloque solo inserta si su tabla está vacía, así que se pueden ejecutar muchas veces sin duplicar datos.

### 3. Ejecutar
Desde IntelliJ: clic derecho en `SchoolSportsApplication` → **Run**. O en la terminal:
```bash
./gradlew bootRun            # Linux / macOS
gradlew.bat bootRun          # Windows
```

Sin PostgreSQL (base en memoria H2, solo para demostración):
```bash
./gradlew bootRun --args='--spring.profiles.active=h2'
```
En IntelliJ: *Edit Configurations → Active profiles:* `h2`.

### 4. Usar
| Qué | Dónde |
|---|---|
| Vistas HTML | http://localhost:8080 |
| API REST | http://localhost:7171/api (encabezado `X-API-KEY: colegio-2026`) |

Usuarios de prueba:

| Usuario | Contraseña | Rol | Puede |
|---|---|---|---|
| `admin` | `admin123` | ADMIN (coordinador) | Todo: estudiantes, implementos, préstamos y reportes |
| `docente` | `docente123` | TEACHER (docente) | Prestar, recibir, reportar pérdidas y descargar reportes (no edita estudiantes ni implementos → página 403) |

### 5. Pruebas
```bash
./gradlew test
```
Incluye pruebas de las entidades con validación (`StudentTest`, `EquipmentTest`, `LoanTest`) y de los casos de uso con repositorios en memoria (`LoanServiceTest`), que no necesitan base de datos.

## API REST (Javalin)

Todas las rutas `/api/**` (excepto `/api/health`) exigen el encabezado `X-API-KEY`. El archivo **`api-requests.http`** trae todas las peticiones listas para ejecutar desde IntelliJ.

| Método | Ruta | Descripción |
|---|---|---|
| GET | `/api/students` · `/api/students/{id}` | Listar / consultar estudiantes |
| POST | `/api/students` | Crear estudiante |
| PUT | `/api/students/{id}` | Actualizar estudiante |
| GET | `/api/equipment` · `/api/equipment/{id}` | Listar / consultar implementos |
| POST | `/api/equipment` | Crear implemento |
| PUT | `/api/equipment/{id}` | Actualizar implemento |
| GET | `/api/loans?status=ACTIVE` | Listar préstamos (filtro opcional) |
| GET | `/api/loans/overdue` | Préstamos vencidos |
| GET | `/api/loans/{id}` | Consultar préstamo |
| POST | `/api/loans` | Registrar préstamo |
| PATCH | `/api/loans/{id}/return` | Cambiar estado a devuelto |
| PATCH | `/api/loans/{id}/lost` | Cambiar estado a perdido/dañado |
| GET | `/api/reports/loans?from=&to=&status=` | Reporte PDF por rango de fechas |
| GET | `/api/reports/loans/{id}/receipt` | Comprobante PDF |

Errores en JSON: `400` (regla de negocio o datos inválidos), `401` (sin API key), `404` (no existe), `500` (inesperado).

## Vistas HTML (Thymeleaf + Spring)

- **Inicio:** préstamos activos, vencidos, unidades disponibles e implementos agotados.
- **Préstamos:** listar y filtrar por estado o vencidos, crear, ver detalle, devolver o reportar pérdida (cambio de estado).
- **Implementos** y **Estudiantes:** listar, crear y editar (solo ADMIN).
- **Reportes:** PDF de préstamos por rango de fechas y estado; comprobante PDF por préstamo para firmar.
- **Errores amigables:** páginas propias para 400, 403, 404 y 500 (`templates/error/`).
- **Estilos:** Bootstrap 5 + `static/css/styles.css`.
- **Autenticación:** formulario de login con Spring Security y dos roles.

## Cumplimiento de los lineamientos

| Lineamiento | Dónde está |
|---|---|
| Arquitectura hexagonal (`core`, `port`, adaptadores) | Paquetes `core`, `port`, `adapter`, `config` |
| Persistencia con JDBI | `adapter/out/persistence` (repositorios, entities y mappers) |
| API REST con Javalin | `adapter/in/rest/JavalinRestServer` |
| Vistas Thymeleaf con Spring | `adapter/in/web` + `resources/templates` |
| Manejo de errores con páginas amigables | `GlobalWebExceptionHandler` + `templates/error/*.html` |
| CSS / framework CSS | Bootstrap 5 + `static/css/styles.css` |
| Autenticación con mínimo 1 rol | `SecurityConfig` (roles ADMIN y TEACHER) |
| Reporte PDF descargable desde la vista | `OpenPdfReportGenerator`, vista **Reportes** y botón **Comprobante PDF** |
| Flujo completo: crear, listar, cambiar estado | Préstamos: crear → listar → devolver / reportar pérdida |
| Pruebas unitarias de entidades con validación | `src/test/java/.../core/model` |
| Identificadores en inglés | Todas las clases, atributos y métodos |
| Datos de prueba y README | `data.sql` y este archivo |

> **Nota:** en la sección "Qué debe llevar la entrega" el documento menciona "JPA", pero el resto de los lineamientos exige **JDBI** como adaptador de persistencia; este proyecto usa JDBI. El proyecto usa PostgreSQL; para otra base basta con cambiar `spring.datasource.*` en `application.properties` y el driver en `build.gradle`; el dominio no cambia.
