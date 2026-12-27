# Sistema de Renta de Vehículos

Aplicación Full-Stack para la gestión operativa de una agencia de renta de vehículos, construida con arquitectura limpia en capas, autenticación stateless mediante **JWT** para el rol único `EMPLOYEE`, persistencia en **PostgreSQL 17** sobre Docker, backend en **Spring Boot 4.2.0 (Java 21)** y frontend SPA standalone en **Angular 22 (Node.js 24 LTS)**.

---

## 1. Explicación General del Sistema y Arquitectura

El sistema centraliza la operación diaria de los empleados (`EMPLOYEE`) de la agencia cubriendo el ciclo completo de negocio:

1. **Autenticación segura (`EMPLOYEE`):** Únicamente empleados precargados en base de datos pueden iniciar sesión y obtener un token JWT Bearer. No existen módulos administrativos de gestión de roles ni edición de parámetros globales desde la interfaz (los parámetros se configuran en `application.properties`).
2. **Gestión de Clientes:** Alta, edición, búsqueda y desactivación lógica de clientes validando nombre completo, dirección, teléfono y edad mínima (`18` años configurables).
3. **Gestión de Vehículos y Categorías:** Administración de la flota clasificada en **Económico**, **Sedán** y **SUV**, controlando características, tarifa diaria y estado operativo (`AVAILABLE`, `RENTED`, `MECHANICAL_FAILURE`, `MAINTENANCE`).
4. **Flujo de Rentas y Devoluciones:**
   - Selección de cliente activo y vehículo mostrando explícitamente el **estado actual** del vehículo.
   - **Regla crítica:** Si el vehículo tiene fallas mecánicas (`MECHANICAL_FAILURE`), se encuentra en mantenimiento (`MAINTENANCE`) o tiene una renta activa (`RENTED` / registro `ACTIVE`), el sistema **bloquea la renta**.
   - Cálculo estimado de tarifa mediante el patrón **Strategy**, registro de renta `ACTIVE` y transición atómica del vehículo a `RENTED`.
   - En la devolución se calcula el importe definitivo (aplicando recargo por mora si `actualReturnDate > expectedEndDate`), se actualiza el estado del vehículo y se libera a `AVAILABLE` únicamente si no presenta fallas.
5. **Reportes Operativos:**
   - **Disponibilidad de vehículos** (resumen por estado y categoría).
   - **Rentas activas** (seguimiento de vencimientos e indicador de retraso).
   - **Rentas realizadas (histórico)** (filtrable por estado y rango de fechas).

### Flujo General de Arquitectura

```mermaid
flowchart LR
    UI["Angular 22 SPA (localhost:4200)"] -->|"HTTP + Bearer JWT (authInterceptor)"| SEC["Spring Security 7 + JwtAuthenticationFilter"]
    SEC -->|"ROLE_EMPLOYEE"| CTRL["Controllers REST (DTOs + jakarta.validation)"]
    CTRL --> SVC["Services (@Transactional)"]
    SVC --> STRAT["TariffCalculatorService (Strategy)"]
    SVC --> REPO["Spring Data JPA Repositories"]
    REPO --> DB[("PostgreSQL 17 (Docker :5433)")]
    CTRL -.->|"Excepciones"| ADV["GlobalExceptionHandler (@RestControllerAdvice)"]
```

### Estructura de Carpetas del Repositorio

```text
Evaluación Final/
├── .env.example                           # Plantilla opcional de variables PostgreSQL
├── .gitignore                             # Reglas Git globales del proyecto
├── docker-compose.yml                     # Contenedor PostgreSQL 17 + montaje initdb
├── README.md                              # Documentación técnica y guía de ejecución
├── docs/
│   └── 01-analisis-y-diseno.md            # Fase 1: Requerimientos, DER, Clases, Secuencia y Pseudocódigo
├── database/
│   ├── schema.sql                         # DDL PostgreSQL 17 (tablas, PK, FK, checks e índices)
│   └── data.sql                           # DML semilla (empleados BCrypt, categorías, flota, clientes, rentas)
├── backend/
│   ├── .gitignore
│   ├── pom.xml                            # Maven + Spring Boot 4.2.0 + Java 21 + JJWT + JUnit 5
│   └── src/
│       ├── main/java/com/vehiclerental/
│       │   ├── VehicleRentalApplication.java
│       │   ├── config/                    # AppRentalProperties
│       │   ├── controller/                # Auth, Customer, Category, Vehicle, Rental, Report
│       │   ├── dto/                       # Contratos estrictos de entrada/salida y ApiErrorResponse
│       │   ├── exception/                 # Excepciones de negocio + GlobalExceptionHandler
│       │   ├── mapper/                    # Conversores Entidad <-> DTO
│       │   ├── model/                     # Entidades JPA + Enums (EmployeeRole, VehicleStatus, RentalStatus)
│       │   ├── repository/                # Repositorios Spring Data JPA
│       │   ├── security/                  # SecurityConfig, JwtService, JwtAuthenticationFilter, EntryPoints
│       │   ├── service/                   # Reglas de negocio transaccionales
│       │   └── strategy/                  # TariffCalculationStrategy + implementaciones
│       ├── main/resources/
│       │   └── application.properties     # Conexión PostgreSQL, JWT y parámetros de negocio
│       └── test/java/com/vehiclerental/   # Suite JUnit 5 + Mockito + MockMvc (45 pruebas)
└── frontend/
    ├── .gitignore
    ├── angular.json                       # Builder @angular/build:application
    ├── package.json                       # Angular 22 + RxJS + TypeScript 6
    └── src/app/
        ├── app.config.ts                  # provideHttpClient(withFetch(), withInterceptors([authInterceptor]))
        ├── app.routes.ts                  # Rutas standalone protegidas con authGuard / guestGuard
        ├── models/                        # Interfaces TypeScript y parser de ApiErrorResponse
        ├── core/
        │   ├── config/api.config.ts       # API_BASE_URL = http://localhost:8080/api
        │   ├── guards/auth.guard.ts
        │   ├── interceptors/auth.interceptor.ts
        │   └── services/                  # Auth, Customer, Category, Vehicle, Rental, Report
        ├── shared/components/             # Navbar, ErrorAlertComponent, VehicleStatusBadgeComponent
        └── features/                      # Login, Dashboard/Reportes, Clientes, Vehículos, Rentas, Devoluciones
```

---

## 2. Documentación Previa de Análisis y Diseño

Toda la especificación de la **Fase 1** se encuentra disponible en:

- **[docs/01-analisis-y-diseno.md](docs/01-analisis-y-diseno.md)** — Incluye:
  - Requerimientos Funcionales (`RF-01` a `RF-08`) y No Funcionales (`RNF-01` a `RNF-09`).
  - Máquina de estados del vehículo (`AVAILABLE`, `RENTED`, `MECHANICAL_FAILURE`, `MAINTENANCE`).
  - Diagrama Entidad-Relación (DER) en formato Mermaid.
  - Diagrama de Clases en formato Mermaid.
  - Diagrama de Secuencia del flujo completo de renta y devolución en formato Mermaid.
  - Pseudocódigo de las reglas críticas: validación de disponibilidad, cálculo de tarifa y procesamiento transaccional de devolución.

---

## 3. Herramientas y Versiones Utilizadas

| Componente | Tecnología / Versión | Propósito |
| :--- | :--- | :--- |
| **Base de Datos** | PostgreSQL `17` (`postgres:17-alpine`) | Motor relacional ejecutado exclusivamente en Docker |
| **Contenedores** | Docker / Docker Compose v2 | Orquestación de la instancia PostgreSQL 17 |
| **Lenguaje Backend** | Java `21` LTS (verificado con JDK `21.0.12`) | Runtime del API REST |
| **Build Backend** | Apache Maven `3.10.0` (requiere `3.6.3+`) | Gestión de dependencias, compilación y pruebas |
| **Framework Backend** | Spring Boot `4.2.0` (Spring Security 7, JPA/Hibernate, Jackson 3) | API REST, seguridad stateless y persistencia |
| **Seguridad JWT** | JJWT `0.13.0` + BCrypt | Emisión/validación de tokens HMAC-SHA256 y hashing |
| **Testing Backend** | JUnit 5 + Mockito + Spring `MockMvc` (`@WebMvcTest`) | Pruebas unitarias y de seguridad/controladores |
| **Runtime Frontend** | Node.js `24.19.0` LTS / npm `12.2.1` | Entorno de compilación y servidor de desarrollo |
| **Framework Frontend** | Angular `22.2.5` (Standalone + Signals, `@angular/build`) | Aplicación web SPA reactiva |

---

## 4. Patrones de Diseño Utilizados

1. **Repository Pattern (`repository/`):** Abstrae el acceso a PostgreSQL mediante interfaces Spring Data JPA (`CustomerRepository`, `VehicleRepository`, `RentalRepository`, `VehicleCategoryRepository`, `EmployeeRepository`) y `JpaSpecificationExecutor` para consultas filtradas dinámicas sin SQL nulo ambiguo.
2. **DTO Pattern (`dto/` + `mapper/`):** Aísla completamente las entidades JPA de la capa HTTP. Todos los endpoints reciben/retornan DTOs validados con `jakarta.validation`.
3. **Strategy Pattern (`strategy/`):** Desacopla el cálculo de tarifas finales en devoluciones mediante la interfaz `TariffCalculationStrategy`:
   - `StandardTariffStrategy`: aplica cuando `actualReturnDate <= expectedEndDate` (sin recargos).
   - `LateReturnTariffStrategy`: aplica cuando `actualReturnDate > expectedEndDate` (agrega mora configurable `app.rental.late-fee-multiplier=1.5`).
4. **Builder Pattern (`model/` + `ApiErrorResponse`):** Construcción fluida e inmutable/consistente de entidades (`Employee`, `Customer`, `VehicleCategory`, `Vehicle`, `Rental`) y respuestas estructuradas de error (`ApiErrorResponse`).
5. **Functional Interceptor & Route Guard (Frontend Angular 22):** `authInterceptor` centraliza la inyección del header `Authorization: Bearer <JWT>` y la redirección ante HTTP `401`; `authGuard` y `guestGuard` protegen las vistas privadas.

```mermaid
classDiagram
    class TariffCalculationStrategy {
        <<interface>>
        +supports(expectedEndDate, actualReturnDate) boolean
        +calculateFinalCharge(dailyRate, startDate, expectedEndDate, actualReturnDate) TariffBreakdown
    }
    class StandardTariffStrategy {
        -int minDays
        +supports(expectedEndDate, actualReturnDate) boolean
        +calculateFinalCharge(...) TariffBreakdown
    }
    class LateReturnTariffStrategy {
        -int minDays
        -BigDecimal lateFeeMultiplier
        +supports(expectedEndDate, actualReturnDate) boolean
        +calculateFinalCharge(...) TariffBreakdown
    }
    class TariffCalculatorService {
        -List~TariffCalculationStrategy~ strategies
        +calculateEstimated(dailyRate, startDate, expectedEndDate) TariffBreakdown
        +calculateFinal(dailyRate, startDate, expectedEndDate, actualReturnDate) TariffBreakdown
    }

    TariffCalculationStrategy <|.. StandardTariffStrategy
    TariffCalculationStrategy <|.. LateReturnTariffStrategy
    TariffCalculatorService o-- TariffCalculationStrategy
```

---

## 5. Configuración y Ejecución Paso a Paso

### Requisitos Previos
- **Docker Desktop** abierto y en ejecución.
- **JDK 21** y **Maven 3.6.3+**.
- **Node.js 24 LTS** y **npm**.

### Paso 1: Levantar PostgreSQL 17 con Docker

Desde la carpeta `Evaluación Final`:

```bash
docker compose up -d
```

- `docker-compose.yml` levanta `vehicle-rental-postgres` en el puerto local `5433` (mapeado al `5432` del contenedor para evitar conflictos con instancias locales de PostgreSQL en Windows), crea la base `vehicle_rental_db` (usuario `rental_user`, contraseña `rental_pass_2026`) y monta `database/schema.sql` (`01-schema.sql`) y `database/data.sql` (`02-data.sql`) en `/docker-entrypoint-initdb.d/`.
- Verifica que el contenedor esté saludable:

```bash
docker compose ps
```

> **Nota para reinicializar datos desde cero:** si necesitas volver a ejecutar `schema.sql` y `data.sql` tras pruebas, ejecuta `docker compose down -v` y luego `docker compose up -d`.

### Paso 2: Ejecutar el Backend (Spring Boot 4.2.0)

Desde la carpeta `Evaluación Final/backend`:

En **PowerShell (Windows)** (si `JAVA_HOME` no está configurado globalmente, apúntalo al JDK 21):

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.12"
mvn spring-boot:run
```

O en terminal estándar si `JAVA_HOME` ya apunta a Java 21:

```bash
mvn spring-boot:run
```

- El backend iniciará en `http://localhost:8080`.
- `spring.jpa.hibernate.ddl-auto=validate` validará que las entidades coincidan con el esquema creado por `schema.sql` sin modificarlo.
- Parámetros configurables en [backend/src/main/resources/application.properties](backend/src/main/resources/application.properties):
  - `app.rental.min-days=1`
  - `app.rental.late-fee-multiplier=1.5`
  - `app.customer.min-age-years=18`
  - `app.jwt.expiration-ms=28800000` (8 horas)

### Paso 3: Ejecutar el Frontend (Angular 22)

Desde la carpeta `Evaluación Final/frontend`:

```bash
npm install
npm start
```

- Abre el navegador en **`http://localhost:4200`**.

---

## 6. Guía Paso a Paso para Probar el Aplicativo

### 6.1 Credenciales de Prueba Precargadas (`EMPLOYEE`)

Estos 3 empleados se cargan automáticamente en `database/data.sql` (con hash BCrypt `$2a$10$`):

| Número de Empleado | Usuario | Contraseña | Rol |
| :--- | :--- | :--- | :--- |
| `EMP-001` | `carlos.mendoza` | `Emp2026!` | `EMPLOYEE` |
| `EMP-002` | `ana.torres` | `Renta2026!` | `EMPLOYEE` |
| `EMP-003` | `luis.ramirez` | `Vehiculo2026!` | `EMPLOYEE` |

*(El formulario de Login acepta tanto el **usuario** como el **número de empleado**).*

### 6.2 Endpoints Principales de la API REST

| Módulo | Método y Ruta | Protección | Descripción |
| :--- | :--- | :--- | :--- |
| **Auth** | `POST /api/auth/login` | Público | Autenticación y emisión de JWT |
| **Auth** | `GET /api/auth/me` | JWT (`EMPLOYEE`) | Perfil del empleado en sesión |
| **Clientes** | `GET/POST/PUT/DELETE /api/customers` | JWT (`EMPLOYEE`) | CRUD y desactivación lógica |
| **Categorías** | `GET /api/categories` | JWT (`EMPLOYEE`) | Catálogo Económico, Sedán, SUV |
| **Vehículos** | `GET/POST/PUT/DELETE /api/vehicles` | JWT (`EMPLOYEE`) | Gestión de flota |
| **Vehículos** | `PATCH /api/vehicles/{id}/status` | JWT (`EMPLOYEE`) | Cambio de estado operativo |
| **Rentas** | `GET /api/rentals/estimate` | JWT (`EMPLOYEE`) | Pre-cálculo de tarifa estimada |
| **Rentas** | `POST /api/rentals` | JWT (`EMPLOYEE`) | Validar disponibilidad y registrar renta |
| **Devoluciones** | `POST /api/rentals/{id}/return` | JWT (`EMPLOYEE`) | Liquidación, mora y liberación/bloqueo |
| **Reportes** | `GET /api/reports/vehicles/availability` | JWT (`EMPLOYEE`) | Disponibilidad por estado y categoría |
| **Reportes** | `GET /api/reports/rentals/active` | JWT (`EMPLOYEE`) | Rentas activas en curso |
| **Reportes** | `GET /api/reports/rentals/history` | JWT (`EMPLOYEE`) | Histórico filtrable por estado/fechas |

### 6.3 Escenarios Funcionales de Prueba

1. **Inicio de sesión y protección de rutas:**
   - Navega a `http://localhost:4200`. Sin sesión activa serás redirigido a `/login`.
   - Prueba ingresar una contraseña errónea para ver el mensaje estructurado `401` devuelto por el backend.
   - Inicia sesión con `carlos.mendoza` / `Emp2026!`. El interceptor adjuntará el JWT automáticamente.
2. **Validación de Clientes:**
   - Ve a **Clientes** e intenta registrar un cliente menor de 18 años para comprobar el mensaje de regla de negocio (`400 Bad Request`).
   - Registra un cliente válido mayor de edad; aparecerá en el listado listo para rentar.
3. **Regla crítica — Bloqueo de vehículo con falla mecánica / mantenimiento / renta activa:**
   - Ve a **Nueva Renta** y selecciona un cliente activo.
   - En el selector de vehículos elige el **Mazda CX-5 (`GHI-302-F`)**, precargado en estado **`Falla Mecánica` (`MECHANICAL_FAILURE`)**.
   - Verifica que en el panel derecho se muestra explícitamente su estado actual, el motivo registrado y el bloqueo del botón de confirmación (en API directa también devuelve `409 Conflict` con `VehicleNotAvailableException`).
   - Puedes repetir la comprobación con **Hyundai Grand i10 (`ABC-103-G`)** (`MAINTENANCE`) o **Honda Civic (`DEF-202-D`)** (`RENTED`).
4. **Registro exitoso de una Renta:**
   - En **Nueva Renta**, selecciona el vehículo disponible **Nissan March (`ABC-101-A`)** o **Toyota RAV4 (`GHI-301-E`)**, verifica el badge verde **`Disponible`** y selecciona un periodo (ej. 3 días).
   - Observa el cálculo automático de tarifa estimada desde el backend y presiona **Confirmar y Registrar Renta**.
   - El sistema genera el folio (`RNT-2026-...`), pasa la renta a `ACTIVE` y cambia el vehículo a **`Rentado` (`RENTED`)**.
5. **Devolución de Vehículo (Normal y con Falla / Mora):**
   - Ve a **Devoluciones** (o pulsa **Devolver** desde **Dashboard > Rentas Activas**).
   - **Caso A (Sin fallas):** Deja `Disponible` y confirma; la renta se cierra en `RETURNED` y el vehículo vuelve a estar `AVAILABLE`.
   - **Caso B (Con falla mecánica o retraso):** Marca **El vehículo presenta falla mecánica al devolverse**, describe la falla en observaciones (obligatorio) y/o selecciona una fecha posterior a la esperada para verificar el recargo `1.5x` por día de mora y que el vehículo quede bloqueado en `MECHANICAL_FAILURE` (nunca `AVAILABLE`).
6. **Validación de Reportes:**
   - En **Dashboard y Reportes**, inspecciona las 3 pestañas: **Disponibilidad de Vehículos** (conteos por categoría y tabla de flota), **Rentas Activas** e **Histórico de Rentas Realizadas** (filtrando por fechas o estado).

---

## 7. Estado de Verificación Técnica

Resultados verificados en compilación, pruebas automatizadas y ejecución integrada del sistema:

| Verificación | Comando / Flujo | Resultado |
| :--- | :--- | :--- |
| **Validación Docker Compose** | `docker compose config` | Exitoso (`exit code 0`), mapeo `5433:5432` y montaje ordenado `01-schema.sql` / `02-data.sql` |
| **Compilación Backend** | `mvn test-compile` | `BUILD SUCCESS` — 65 archivos Java 21 compilados con Spring Boot `4.2.0` |
| **Pruebas Backend** | `mvn test` | `Tests run: 45, Failures: 0, Errors: 0, Skipped: 0` (`BUILD SUCCESS`) |
| **Compilación Frontend** | `npm run build` (`ng build`) | Exitoso (`exit code 0`) — bundle Angular `22.2.5` generado en `frontend/dist/frontend` |
| **Ejecución en vivo (End-to-End)** | `docker compose up -d` + `mvn spring-boot:run` + `npm start` | Verificado en ejecución: PostgreSQL 17 (`localhost:5433`), Backend (`localhost:8080`) y Frontend (`localhost:4200`) conectados con login JWT (`EMPLOYEE`) y dashboard operativo |

> **Nota operativa:** Asegúrate de tener **Docker Desktop** iniciado antes de ejecutar `docker compose up -d`. Si el puerto local `5433` estuviera ocupado, puede redefinirse mediante `POSTGRES_PORT` en `.env` y `DB_URL` en `application.properties`.
