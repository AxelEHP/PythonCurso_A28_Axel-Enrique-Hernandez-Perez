# Fase 1: Análisis, Diseño y Documentación Previa — Sistema de Renta de Vehículos

## 1. Alcance y Confirmación de Especificaciones

Este documento establece la base arquitectónica, funcional y de diseño del proyecto **Sistema de Renta de Vehículos**, alineado estrictamente con el stack tecnológico y reglas de negocio definidos:

- **Base de Datos:** PostgreSQL 17 ejecutado en contenedor local mediante `docker-compose.yml` (Docker se utiliza exclusivamente para la BD).
- **Backend:** Java 21, Maven 3.6.3+, Spring Boot 4.2.0 (Spring Framework 7 / Spring Security 7 / Jakarta EE 11).
- **Frontend:** Angular 22 (arquitectura standalone, Signals, `provideHttpClient` con `withFetch()` e interceptores funcionales) sobre Node.js 24 LTS.
- **Seguridad:** Autenticación stateless con JWT (JSON Web Token) y contraseñas encriptadas con BCrypt, exclusiva para el rol único `EMPLOYEE`.
- **Control de Versiones:** Estructura preparada para Git con archivos `.gitignore` adecuados para backend, frontend y raíz.
- **Arquitectura y Buenas Prácticas:** Separación por capas (`controller`, `service`, `repository`, `model`, `dto`, `security`, `exception`, `strategy`), uso estricto de DTOs, validación con `jakarta.validation`, manejo global de excepciones con `@RestControllerAdvice`, principios SOLID, patrones de diseño (`Repository`, `DTO`, `Strategy`, `Builder`) y pruebas unitarias/integración con JUnit 5 + Mockito.

---

## 2. Requerimientos Funcionales y No Funcionales

### 2.1 Requerimientos Funcionales (RF)

| Código | Nombre | Descripción Detallada y Reglas Asociadas |
| :--- | :--- | :--- |
| **RF-01** | **Autenticación de Empleado (`EMPLOYEE`)** | El sistema debe permitir el inicio de sesión únicamente a empleados previamente registrados en la base de datos (`role = 'EMPLOYEE'` y `active = true`). Se valida usuario/número de empleado y contraseña (BCrypt) y se retorna un token JWT junto con los datos básicos del empleado. No existe pantalla ni módulo de administración de roles o parámetros globales. |
| **RF-02** | **Gestión de Clientes (CRUD)** | El empleado autenticado puede registrar, listar, buscar, consultar por ID, editar y desactivar/eliminar clientes. Datos obligatorios: nombre completo, dirección, fecha de nacimiento (validando edad mínima configurable en `application.properties`, ej. 18 años) y número telefónico. Un cliente con rentas históricas se desactiva lógicamente (`active = false`) para preservar la integridad del historial. |
| **RF-03** | **Gestión de Categorías de Vehículos** | El sistema soporta las categorías precargadas **Económico**, **Sedán** y **SUV**, diferenciando descripción, características base y tarifa diaria sugerida. Expone endpoints para consultar categorías (y opcionalmente consultar su detalle/tarifas). |
| **RF-04** | **Gestión de Vehículos (CRUD y Estado)** | El empleado puede registrar, listar, filtrar, consultar, editar y actualizar el estado de los vehículos. Atributos: categoría (`Económico`, `Sedán`, `SUV`), marca, modelo, año, placa única, color, características específicas, tarifa diaria (`> 0`), estado actual (`AVAILABLE`, `RENTED`, `MECHANICAL_FAILURE`, `MAINTENANCE`) y notas de estado. |
| **RF-05** | **Validación de Disponibilidad de Vehículo** | **Regla crítica:** Antes de iniciar una renta, el sistema debe mostrar el estado actual del vehículo seleccionado y validar que su estado sea `AVAILABLE` y que NO exista ninguna renta con estado `ACTIVE` para ese vehículo. Si el vehículo está en `MECHANICAL_FAILURE`, `MAINTENANCE` o `RENTED`, la renta debe ser rechazada. |
| **RF-06** | **Registro de Renta y Cálculo de Tarifa** | Flujo: seleccionar cliente activo → seleccionar vehículo y visualizar su estado actual → validar disponibilidad → definir periodo (`startDate`, `expectedEndDate`) → calcular días contratados y tarifa estimada mediante `TariffCalculationStrategy` → registrar la renta (`ACTIVE`) con snapshot de tarifa y estado inicial (`AVAILABLE`) → cambiar atómicamente el estado del vehículo a `RENTED`. |
| **RF-07** | **Proceso de Devolución y Liberación** | Permite cerrar una renta `ACTIVE` registrando fecha real de devolución (`actualReturnDate`), estado resultante del vehículo (`AVAILABLE`, `MECHANICAL_FAILURE` o `MAINTENANCE`) y observaciones. Recalcula la tarifa final (aplicando recargo por mora si `actualReturnDate > expectedEndDate` según `app.rental.late-fee-multiplier`), cambia la renta a `RETURNED` y actualiza el estado del vehículo (liberándolo a `AVAILABLE` únicamente si no presenta fallas ni requiere mantenimiento). |
| **RF-08** | **Reportes Básicos Operativos** | El sistema debe generar 3 reportes protegidos por JWT:<br>1. **Rentas realizadas (histórico):** Listado completo de rentas (`ACTIVE` y `RETURNED`, filtrable por estado o rango de fechas) con totales estimados/finales.<br>2. **Rentas activas:** Listado de rentas en curso (`ACTIVE`) con cliente, vehículo, fecha esperada de devolución e indicador de retraso.<br>3. **Disponibilidad de vehículos:** Resumen cuantitativo y listado de flota agrupado por estado (`AVAILABLE`, `RENTED`, `MECHANICAL_FAILURE`, `MAINTENANCE`) y categoría. |

### 2.2 Requerimientos No Funcionales (RNF)

| Código | Categoría | Especificación |
| :--- | :--- | :--- |
| **RNF-01** | **Arquitectura Limpia** | Backend organizado estrictamente en paquetes `controller`, `service`, `repository`, `model`, `dto`, `security`, `exception`, `strategy`, `config` y `mapper`, respetando inversión de dependencias e inyección por constructor. |
| **RNF-02** | **Seguridad Stateless (JWT)** | Todos los endpoints de negocio (`/api/customers/**`, `/api/vehicles/**`, `/api/categories/**`, `/api/rentals/**`, `/api/reports/**`, `/api/auth/me`) requieren token Bearer válido y autoridad `ROLE_EMPLOYEE`. Solo `/api/auth/login` es público. |
| **RNF-03** | **Integridad y Transaccionalidad** | Uso de PostgreSQL 17 con llaves primarias/foráneas, restricciones `CHECK`, índice único parcial (`UNIQUE (vehicle_id) WHERE status = 'ACTIVE'`) para evitar condiciones de carrera en rentas simultáneas, y `@Transactional` en servicios de renta/devolución. |
| **RNF-04** | **Contratos DTO y Validación** | Prohibido exponer entidades JPA en controladores. Todas las entradas usan DTOs validados con `jakarta.validation` (`@NotNull`, `@NotBlank`, `@Positive`, `@Past`, `@Pattern`, `@Size`). |
| **RNF-05** | **Manejo Centralizado de Errores** | Implementación de `@RestControllerAdvice` devolviendo un objeto JSON uniforme (`ApiErrorResponse`) con `timestamp`, `status`, `error`, `message`, `path` y `validationErrors`. |
| **RNF-06** | **Patrones y Principios SOLID** | Uso explícito de **Repository** (persistencia), **DTO** (aislamiento de contratos), **Strategy** (`TariffCalculationStrategy` para cálculo estándar y con recargo por mora), **Builder** (construcción limpia de entidades/DTOs/errores) y principios SRP/OCP/DIP. |
| **RNF-07** | **Pruebas Automatizadas** | Pruebas unitarias y de integración con **JUnit 5** y **Mockito** cubriendo casos exitosos y escenarios de error críticos (auto con falla mecánica, auto ya rentado, devolución con falla, cálculo de recargo por retraso). |
| **RNF-08** | **Usabilidad Frontend** | Aplicación SPA en Angular 22 con rutas protegidas por `authGuard`, `authInterceptor` que adjunta automáticamente el JWT y maneja errores `401`, mostrando claramente el estado actual del vehículo al rentar y devolver. |
| **RNF-09** | **Configurabilidad y Despliegue Local** | Parámetros de negocio (`app.jwt.*`, `app.rental.min-days`, `app.rental.late-fee-multiplier`, `app.customer.min-age-years`) centralizados en `application.properties`. Base de datos reproducible mediante `docker-compose.yml`, `schema.sql` y `data.sql`. |

### 2.3 Máquina de Estados del Vehículo

```
                 [Alta de Vehículo]
                         │
                         ▼
               ┌───────────────────┐
       ┌──────►│     AVAILABLE     │◄──────────────┐
       │       └─────────┬─────────┘               │
       │                 │ Iniciar Renta           │ Devolución sin fallas
       │                 ▼                         │
       │       ┌───────────────────┐               │
       │       │      RENTED       ├───────────────┘
       │       └─────────┬─────────┘
       │                 │ Devolución con falla / mantenimiento
       │                 ▼
       │       ┌───────────────────────────────────┐
       └───────┤ MECHANICAL_FAILURE / MAINTENANCE  │
  Reparación   └───────────────────────────────────┘
  completada
```

- **Regla de bloqueo:** Solo el estado `AVAILABLE` habilita el flujo de renta. Los estados `RENTED`, `MECHANICAL_FAILURE` y `MAINTENANCE` bloquean cualquier nueva renta.

---

## 3. Diagramas de Diseño (Mermaid)

### 3.1 Diagrama Entidad-Relación (DER)

```mermaid
erDiagram
    EMPLOYEES {
        bigint id PK
        varchar employee_number UK
        varchar full_name
        date birth_date
        varchar phone
        varchar username UK
        varchar password_hash
        varchar role
        boolean active
        timestamp created_at
        timestamp updated_at
    }

    CUSTOMERS {
        bigint id PK
        varchar full_name
        varchar address
        date birth_date
        varchar phone
        boolean active
        timestamp created_at
        timestamp updated_at
    }

    VEHICLE_CATEGORIES {
        bigint id PK
        varchar code UK
        varchar name UK
        varchar description
        text features
        decimal base_daily_rate
        timestamp created_at
        timestamp updated_at
    }

    VEHICLES {
        bigint id PK
        bigint category_id FK
        varchar brand
        varchar model
        integer model_year
        varchar license_plate UK
        varchar color
        text characteristics
        decimal daily_rate
        varchar status
        varchar status_notes
        timestamp created_at
        timestamp updated_at
    }

    RENTALS {
        bigint id PK
        varchar rental_code UK
        bigint customer_id FK
        bigint vehicle_id FK
        bigint employee_id FK
        bigint return_employee_id FK
        date start_date
        date expected_end_date
        date actual_return_date
        decimal daily_rate_applied
        integer planned_days
        decimal estimated_total
        decimal late_fee_applied
        decimal final_total
        varchar vehicle_status_at_start
        varchar vehicle_status_at_return
        varchar status
        varchar notes
        timestamp created_at
        timestamp updated_at
    }

    VEHICLE_CATEGORIES ||--o{ VEHICLES : "clasifica"
    CUSTOMERS ||--o{ RENTALS : "realiza"
    VEHICLES ||--o{ RENTALS : "es_asignado_en"
    EMPLOYEES ||--o{ RENTALS : "registra_renta"
    EMPLOYEES ||--o{ RENTALS : "procesa_devolucion"
```

### 3.2 Diagrama de Clases (Arquitectura Limpia y Patrones)

```mermaid
classDiagram
    direction TB

    class EmployeeRole {
        <<enumeration>>
        EMPLOYEE
    }

    class VehicleStatus {
        <<enumeration>>
        AVAILABLE
        RENTED
        MECHANICAL_FAILURE
        MAINTENANCE
    }

    class RentalStatus {
        <<enumeration>>
        ACTIVE
        RETURNED
    }

    class Employee {
        -Long id
        -String employeeNumber
        -String fullName
        -LocalDate birthDate
        -String phone
        -String username
        -String passwordHash
        -EmployeeRole role
        -Boolean active
    }

    class Customer {
        -Long id
        -String fullName
        -String address
        -LocalDate birthDate
        -String phone
        -Boolean active
    }

    class VehicleCategory {
        -Long id
        -String code
        -String name
        -String description
        -String features
        -BigDecimal baseDailyRate
    }

    class Vehicle {
        -Long id
        -VehicleCategory category
        -String brand
        -String model
        -Integer modelYear
        -String licensePlate
        -String color
        -String characteristics
        -BigDecimal dailyRate
        -VehicleStatus status
        -String statusNotes
    }

    class Rental {
        -Long id
        -String rentalCode
        -Customer customer
        -Vehicle vehicle
        -Employee employee
        -Employee returnEmployee
        -LocalDate startDate
        -LocalDate expectedEndDate
        -LocalDate actualReturnDate
        -BigDecimal dailyRateApplied
        -Integer plannedDays
        -BigDecimal estimatedTotal
        -BigDecimal lateFeeApplied
        -BigDecimal finalTotal
        -VehicleStatus vehicleStatusAtStart
        -VehicleStatus vehicleStatusAtReturn
        -RentalStatus status
        -String notes
    }

    class TariffCalculationStrategy {
        <<interface>>
        +supports(LocalDate expectedEndDate, LocalDate actualReturnDate) boolean
        +calculateFinalCharge(BigDecimal dailyRate, LocalDate startDate, LocalDate expectedEndDate, LocalDate actualReturnDate) TariffBreakdown
    }

    class StandardTariffStrategy {
        -int minDays
        +supports(LocalDate expectedEndDate, LocalDate actualReturnDate) boolean
        +calculateFinalCharge(BigDecimal dailyRate, LocalDate startDate, LocalDate expectedEndDate, LocalDate actualReturnDate) TariffBreakdown
    }

    class LateReturnTariffStrategy {
        -int minDays
        -BigDecimal lateFeeMultiplier
        +supports(LocalDate expectedEndDate, LocalDate actualReturnDate) boolean
        +calculateFinalCharge(BigDecimal dailyRate, LocalDate startDate, LocalDate expectedEndDate, LocalDate actualReturnDate) TariffBreakdown
    }

    class TariffCalculatorService {
        -List~TariffCalculationStrategy~ strategies
        +calculateEstimated(BigDecimal dailyRate, LocalDate startDate, LocalDate expectedEndDate) TariffBreakdown
        +calculateFinal(BigDecimal dailyRate, LocalDate startDate, LocalDate expectedEndDate, LocalDate actualReturnDate) TariffBreakdown
    }

    class VehicleRepository {
        <<interface>>
        +findByStatus(VehicleStatus status) List~Vehicle~
        +existsByLicensePlateIgnoreCase(String licensePlate) boolean
    }

    class RentalRepository {
        <<interface>>
        +existsByVehicleIdAndStatus(Long vehicleId, RentalStatus status) boolean
        +findByStatusOrderByStartDateDesc(RentalStatus status) List~Rental~
        +findAllByOrderByCreatedAtDesc() List~Rental~
    }

    class CustomerRepository {
        <<interface>>
        +findByActiveTrueOrderByFullNameAsc() List~Customer~
    }

    class VehicleService {
        -VehicleRepository vehicleRepository
        -VehicleCategoryRepository categoryRepository
        -RentalRepository rentalRepository
        +validateAvailabilityForRental(Long vehicleId) Vehicle
        +updateStatus(Long vehicleId, VehicleStatus status, String notes) VehicleResponseDto
    }

    class RentalService {
        -RentalRepository rentalRepository
        -CustomerRepository customerRepository
        -VehicleService vehicleService
        -EmployeeRepository employeeRepository
        -TariffCalculatorService tariffCalculatorService
        +createRental(RentalCreateRequestDto dto, String username) RentalResponseDto
        +returnRental(Long rentalId, RentalReturnRequestDto dto, String username) RentalResponseDto
    }

    class ReportService {
        -RentalRepository rentalRepository
        -VehicleRepository vehicleRepository
        +getRentalHistoryReport() List~RentalResponseDto~
        +getActiveRentalsReport() List~RentalResponseDto~
        +getVehicleAvailabilityReport() AvailabilityReportDto
    }

    class RentalController {
        -RentalService rentalService
        +createRental(RentalCreateRequestDto dto, Principal principal) ResponseEntity~RentalResponseDto~
        +returnRental(Long id, RentalReturnRequestDto dto, Principal principal) ResponseEntity~RentalResponseDto~
        +getById(Long id) ResponseEntity~RentalResponseDto~
    }

    class AuthController {
        -AuthService authService
        +login(LoginRequestDto dto) ResponseEntity~AuthResponseDto~
        +me(Principal principal) ResponseEntity~EmployeeProfileDto~
    }

    class GlobalExceptionHandler {
        +handleVehicleNotAvailable(VehicleNotAvailableException ex) ResponseEntity~ApiErrorResponse~
        +handleResourceNotFound(ResourceNotFoundException ex) ResponseEntity~ApiErrorResponse~
        +handleValidationErrors(MethodArgumentNotValidException ex) ResponseEntity~ApiErrorResponse~
    }

    VehicleCategory "1" --> "*" Vehicle : clasifica
    Customer "1" --> "*" Rental : solicita
    Vehicle "1" --> "*" Rental : asignado
    Employee "1" --> "*" Rental : gestiona
    Employee --> EmployeeRole
    Vehicle --> VehicleStatus
    Rental --> RentalStatus
    Rental --> VehicleStatus

    TariffCalculationStrategy <|.. StandardTariffStrategy
    TariffCalculationStrategy <|.. LateReturnTariffStrategy
    TariffCalculatorService o-- TariffCalculationStrategy

    RentalController --> RentalService
    RentalService --> RentalRepository
    RentalService --> CustomerRepository
    RentalService --> VehicleService
    RentalService --> TariffCalculatorService
    VehicleService --> VehicleRepository
    VehicleService --> RentalRepository
    ReportService --> RentalRepository
    ReportService --> VehicleRepository
```

### 3.3 Diagrama de Secuencia — Flujo Completo de Renta y Devolución

```mermaid
sequenceDiagram
    actor Emp as Empleado (Angular 22)
    participant Int as AuthInterceptor (JWT)
    participant Ctrl as RentalController
    participant Svc as RentalService
    participant VSvc as VehicleService
    participant Strat as TariffCalculatorService
    participant Repo as Repositories / PostgreSQL 17
    participant Adv as GlobalExceptionHandler

    Note over Emp,Repo: Flujo 1: Inicio y Registro de Renta
    Emp->>Int: Selecciona Cliente y Vehículo (muestra estado actual)
    Int->>Ctrl: GET /api/vehicles/{id} (Authorization: Bearer JWT)
    Ctrl->>VSvc: getById(vehicleId)
    VSvc->>Repo: findById(vehicleId)
    Repo-->>VSvc: Vehicle (status actual)
    VSvc-->>Emp: VehicleResponseDto (muestra estado: AVAILABLE / RENTED / MECHANICAL_FAILURE)

    Emp->>Int: Confirma renta (customerId, vehicleId, startDate, expectedEndDate)
    Int->>Ctrl: POST /api/rentals (Bearer JWT + RentalCreateRequestDto)
    Ctrl->>Svc: createRental(dto, employeeUsername)
    Svc->>Repo: findActiveCustomer(customerId)
    Svc->>VSvc: validateAvailabilityForRental(vehicleId)
    VSvc->>Repo: findById(vehicleId) & existsByVehicleIdAndStatus(id, ACTIVE)

    alt Vehículo con Falla Mecánica, Mantenimiento o Renta Activa
        VSvc-->>Adv: throws VehicleNotAvailableException
        Adv-->>Emp: 409 Conflict (ApiErrorResponse con motivo exacto)
    else Vehículo AVAILABLE y sin renta activa
        VSvc-->>Svc: Vehicle validado (status = AVAILABLE)
        Svc->>Strat: calculateEstimated(dailyRate, startDate, expectedEndDate)
        Strat-->>Svc: plannedDays y estimatedTotal
        Svc->>Repo: Guardar Rental (ACTIVE, vehicleStatusAtStart = AVAILABLE)
        Svc->>Repo: Actualizar Vehicle (status = RENTED)
        Svc-->>Ctrl: RentalResponseDto
        Ctrl-->>Emp: 201 Created (Renta registrada y vehículo RENTED)
    end

    Note over Emp,Repo: Flujo 2: Devolución y Actualización de Estado
    Emp->>Int: Registra devolución (actualReturnDate, returnedStatus, notes)
    Int->>Ctrl: POST /api/rentals/{rentalId}/return (Bearer JWT + RentalReturnRequestDto)
    Ctrl->>Svc: returnRental(rentalId, dto, employeeUsername)
    Svc->>Repo: findById(rentalId)

    alt Renta no existe o ya fue devuelta
        Svc-->>Adv: throws ResourceNotFoundException / BusinessRuleException
        Adv-->>Emp: 404 / 409 ApiErrorResponse
    else Renta ACTIVE válida
        Svc->>Strat: calculateFinal(dailyRateApplied, startDate, expectedEndDate, actualReturnDate)
        Strat-->>Svc: lateFeeApplied y finalTotal
        alt Sin fallas mecánicas (returnedStatus == AVAILABLE)
            Svc->>Repo: Actualizar Vehicle.status = AVAILABLE (libera disponibilidad)
        else Reporta falla o mantenimiento (MECHANICAL_FAILURE / MAINTENANCE)
            Svc->>Repo: Actualizar Vehicle.status = MECHANICAL_FAILURE/MAINTENANCE y statusNotes
        end
        Svc->>Repo: Actualizar Rental (status = RETURNED, actualReturnDate, finalTotal, vehicleStatusAtReturn)
        Svc-->>Ctrl: RentalResponseDto
        Ctrl-->>Emp: 200 OK (Devolución procesada)
    end
```

---

## 4. Pseudocódigo de Reglas de Negocio Críticas

### 4.1 Validar Disponibilidad del Vehículo (`validarDisponibilidadVehiculo`)

```text
FUNCION validarDisponibilidadVehiculo(vehiculoId: Long) -> Vehicle
    SI vehiculoId ES NULO ENTONCES
        LANZAR BadRequestException("El identificador del vehículo es obligatorio.")
    FIN SI

    vehiculo <- VehicleRepository.findById(vehiculoId)
    SI vehiculo NO EXISTE ENTONCES
        LANZAR ResourceNotFoundException("Vehículo no encontrado con id: " + vehiculoId)
    FIN SI

    // Regla crítica 1: Bloqueo por falla mecánica o mantenimiento
    SI vehiculo.status == MECHANICAL_FAILURE O vehiculo.status == MAINTENANCE ENTONCES
        LANZAR VehicleNotAvailableException(
            "El vehículo con placa " + vehiculo.licensePlate +
            " no puede rentarse porque presenta estado: " + vehiculo.status
        )
    FIN SI

    // Regla crítica 2: Bloqueo por estado RENTED o existencia de renta ACTIVE en BD
    tieneRentaActiva <- RentalRepository.existsByVehicleIdAndStatus(vehiculo.id, RentalStatus.ACTIVE)
    SI vehiculo.status == RENTED O tieneRentaActiva ES VERDADERO ENTONCES
        LANZAR VehicleNotAvailableException(
            "El vehículo con placa " + vehiculo.licensePlate +
            " ya cuenta con una renta activa."
        )
    FIN SI

    // Salvaguarda adicional: solo el estado AVAILABLE permite rentar
    SI vehiculo.status != AVAILABLE ENTONCES
        LANZAR VehicleNotAvailableException(
            "El vehículo no se encuentra disponible para renta. Estado actual: " + vehiculo.status
        )
    FIN SI

    RETORNAR vehiculo
FIN FUNCION
```

### 4.2 Calcular Tarifa de Renta (`calcularTarifaRenta` — Patrón Strategy)

```text
FUNCION calcularTarifaEstimada(
    tarifaDiaria: Decimal,
    fechaInicio: Fecha,
    fechaEsperadaFin: Fecha,
    diasMinimos: Entero // configurable en application.properties (app.rental.min-days = 1)
) -> TariffBreakdown

    SI tarifaDiaria <= 0 ENTONCES
        LANZAR BusinessRuleException("La tarifa diaria debe ser mayor a cero.")
    FIN SI
    SI fechaEsperadaFin < fechaInicio ENTONCES
        LANZAR BusinessRuleException("La fecha esperada de fin no puede ser anterior a la fecha de inicio.")
    FIN SI

    diferenciaDias <- diasEntre(fechaInicio, fechaEsperadaFin)
    diasPlaneados <- MAX(diasMinimos, diferenciaDias)
    montoEstimado <- REDONDEAR_HALF_UP(tarifaDiaria * diasPlaneados, 2)

    RETORNAR TariffBreakdown(
        diasCobrados = diasPlaneados,
        diasMora = 0,
        recargoMora = 0.00,
        montoTotal = montoEstimado
    )
FIN FUNCION

FUNCION calcularTarifaFinal(
    tarifaDiariaAplicada: Decimal,
    fechaInicio: Fecha,
    fechaEsperadaFin: Fecha,
    fechaDevolucionReal: Fecha,
    diasMinimos: Entero,             // app.rental.min-days = 1
    multiplicadorMora: Decimal       // app.rental.late-fee-multiplier = 1.5
) -> TariffBreakdown

    SI fechaDevolucionReal < fechaInicio ENTONCES
        LANZAR BusinessRuleException("La fecha real de devolución no puede ser menor a la fecha de inicio.")
    FIN SI

    // Selección dinámica de estrategia según cumplimiento de fecha pactada
    SI fechaDevolucionReal <= fechaEsperadaFin ENTONCES
        // StandardTariffStrategy: sin recargo por mora
        diasReales <- MAX(diasMinimos, diasEntre(fechaInicio, fechaDevolucionReal))
        montoFinal <- REDONDEAR_HALF_UP(tarifaDiariaAplicada * diasReales, 2)

        RETORNAR TariffBreakdown(
            diasCobrados = diasReales,
            diasMora = 0,
            recargoMora = 0.00,
            montoTotal = montoFinal
        )
    SINO
        // LateReturnTariffStrategy: días contratados + recargo por días de retraso
        diasBase <- MAX(diasMinimos, diasEntre(fechaInicio, fechaEsperadaFin))
        diasMora <- diasEntre(fechaEsperadaFin, fechaDevolucionReal)

        montoBase <- tarifaDiariaAplicada * diasBase
        recargoMora <- REDONDEAR_HALF_UP(tarifaDiariaAplicada * diasMora * multiplicadorMora, 2)
        montoFinal <- REDONDEAR_HALF_UP(montoBase + recargoMora, 2)

        RETORNAR TariffBreakdown(
            diasCobrados = diasBase + diasMora,
            diasMora = diasMora,
            recargoMora = recargoMora,
            montoTotal = montoFinal
        )
    FIN SI
FIN FUNCION
```

### 4.3 Procesar Devolución y Liberación del Vehículo (`procesarDevolucionVehiculo`)

```text
TRANSACCION procesarDevolucionVehiculo(
    rentaId: Long,
    actualReturnDate: Fecha,
    estadoResultanteVehiculo: VehicleStatus, // AVAILABLE | MECHANICAL_FAILURE | MAINTENANCE
    tieneFallaMecanica: Booleano,
    observaciones: Texto,
    usernameEmpleado: Texto
) -> RentalResponseDto

    renta <- RentalRepository.findById(rentaId)
    SI renta NO EXISTE ENTONCES
        LANZAR ResourceNotFoundException("Renta no encontrada con id: " + rentaId)
    FIN SI

    SI renta.status != RentalStatus.ACTIVE ENTONCES
        LANZAR BusinessRuleException("La renta " + renta.rentalCode + " ya fue cerrada previamente.")
    FIN SI

    empleadoReceptor <- EmployeeRepository.findByUsernameAndActiveTrue(usernameEmpleado)
    SI empleadoReceptor NO EXISTE ENTONCES
        LANZAR ResourceNotFoundException("Empleado autenticado no válido.")
    FIN SI

    // Validar estado objetivo del vehículo al devolver
    SI estadoResultanteVehiculo == VehicleStatus.RENTED ENTONCES
        LANZAR BusinessRuleException("Al devolver un vehículo su estado no puede permanecer como RENTED.")
    FIN SI

    // Coherencia estricta: si se reporta falla mecánica, jamás se libera como AVAILABLE
    SI tieneFallaMecanica ES VERDADERO ENTONCES
        SI estadoResultanteVehiculo == VehicleStatus.AVAILABLE ENTONCES
            estadoResultanteVehiculo <- VehicleStatus.MECHANICAL_FAILURE
        FIN SI
        SI observaciones ES VACIO ENTONCES
            LANZAR BusinessRuleException("Debe registrar observaciones al reportar una falla mecánica o mantenimiento.")
        FIN SI
    FIN SI

    // Calcular monto final y recargos
    desglose <- calcularTarifaFinal(
        renta.dailyRateApplied,
        renta.startDate,
        renta.expectedEndDate,
        actualReturnDate,
        config.minDays,
        config.lateFeeMultiplier
    )

    // Actualizar estado del vehículo (solo se libera si queda AVAILABLE)
    vehiculo <- renta.vehicle
    vehiculo.status <- estadoResultanteVehiculo
    SI estadoResultanteVehiculo == VehicleStatus.AVAILABLE ENTONCES
        vehiculo.statusNotes <- NULO
    SINO
        vehiculo.statusNotes <- observaciones
    FIN SI
    VehicleRepository.save(vehiculo)

    // Cerrar registro de renta
    renta.actualReturnDate <- actualReturnDate
    renta.lateFeeApplied <- desglose.recargoMora
    renta.finalTotal <- desglose.montoTotal
    renta.vehicleStatusAtReturn <- estadoResultanteVehiculo
    renta.returnEmployee <- empleadoReceptor
    renta.notes <- combinarNotas(renta.notes, observaciones)
    renta.status <- RentalStatus.RETURNED

    rentaActualizada <- RentalRepository.save(renta)
    RETORNAR Mapper.toRentalResponseDto(rentaActualizada)
FIN TRANSACCION
```
