# Banco App — Backend

API REST para la gestión bancaria desarrollada con **Spring Boot 3** y **arquitectura hexagonal**. Gestiona clientes, cuentas y movimientos con validaciones de negocio, generación de reportes en PDF y despliegue en Docker.

---

## Tecnologías

| Tecnología | Versión | Uso |
|---|---|---|
| Java | 21 | Lenguaje de programación |
| Spring Boot | 3.2.x | Framework principal |
| Spring Data JPA | 3.2.x | Persistencia |
| PostgreSQL | 15 | Base de datos relacional |
| MapStruct | 1.5.5 | Mapeo de objetos |
| Lombok | 1.18.34 | Reducción de boilerplate |
| iTextPDF | 5.5.13 | Generación de PDF |
| JUnit 5 + Mockito | - | Testing unitario |
| AssertJ | - | Assertions fluidas |
| Docker + Docker Compose | - | Despliegue |

---

## Requisitos previos

- Java `21`
- Maven `3.9+`
- Docker y Docker Compose
- PostgreSQL `15` (o usar Docker Compose)

---

## Instalación y ejecución

### Opción 1 — Docker Compose (recomendado)

```bash
# Clonar el repositorio
git clone <url-del-repositorio>
cd banco-app

# Compilar el JAR
mvn clean package -DskipTests

# Levantar la aplicación y la base de datos
DOCKER_BUILDKIT=0 docker-compose up --build -d

# Ver logs
docker-compose logs -f banco-app
```

La API estará disponible en: `http://localhost:8080/api`

### Opción 2 — Ejecución local

```bash
# Levantar solo PostgreSQL con Docker
docker-compose up postgres -d

# Ejecutar la aplicación
mvn spring-boot:run
```

### Script de despliegue

```bash
chmod +x deploy.sh
./deploy.sh
```

---

## Configuración

### `application.properties`

```properties
server.port=${SERVER_PORT:8080}

spring.datasource.url=jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/${DB_NAME:bancodb}
spring.datasource.username=${DB_USER:postgres}
spring.datasource.password=${DB_PASSWORD:postgres}

spring.jpa.hibernate.ddl-auto=${JPA_DDL_AUTO:update}
spring.jpa.show-sql=${JPA_SHOW_SQL:false}
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.PostgreSQLDialect
```

### `.env`

```env
DB_HOST=postgres
DB_PORT=5432
DB_NAME=bancodb
DB_USER=postgres
DB_PASSWORD=postgres
SERVER_PORT=8080
JPA_DDL_AUTO=update
```

---

## Estructura del proyecto

```
src/
├── main/
│   ├── java/com/banco/bancoapp/
│   │   ├── BancoAppApplication.java
│   │   │
│   │   ├── domain/                          # Núcleo — sin dependencias externas
│   │   │   ├── exception/
│   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   ├── SaldoInsuficienteException.java
│   │   │   │   └── CupoDiarioExcedidoException.java
│   │   │   ├── model/
│   │   │   │   ├── Persona.java
│   │   │   │   ├── Cliente.java             # Hereda de Persona
│   │   │   │   ├── Cuenta.java
│   │   │   │   ├── Movimiento.java
│   │   │   │   ├── enums/
│   │   │   │   │   ├── TipoCuenta.java      # AHORRO, CORRIENTE
│   │   │   │   │   └── TipoMovimiento.java  # CREDITO, DEBITO
│   │   │   │   └── valueObject/
│   │   │   │       └── Dinero.java          # Value Object para dinero
│   │   │   └── port/
│   │   │       ├── in/                      # Casos de uso (interfaces)
│   │   │       │   ├── ClienteUseCase.java
│   │   │       │   ├── CuentaUseCase.java
│   │   │       │   ├── MovimientoUseCase.java
│   │   │       │   ├── ReporteUseCase.java
│   │   │       │   └── PdfReporteUseCase.java
│   │   │       └── out/                     # Puertos de salida (interfaces)
│   │   │           ├── ClienteRepositoryPort.java
│   │   │           ├── CuentaRepositoryPort.java
│   │   │           └── MovimientoRepositoryPort.java
│   │   │
│   │   ├── application/                     # Casos de uso implementados
│   │   │   └── service/
│   │   │       ├── ClienteService.java
│   │   │       ├── CuentaService.java
│   │   │       ├── MovimientoService.java
│   │   │       ├── ReporteService.java
│   │   │       └── PdfReporteService.java
│   │   │
│   │   └── infrastructure/                  # Adaptadores externos
│   │       ├── adapter/
│   │       │   ├── in/rest/
│   │       │   │   ├── controllers/         # REST Controllers
│   │       │   │   │   ├── ClienteController.java
│   │       │   │   │   ├── CuentaController.java
│   │       │   │   │   ├── MovimientoController.java
│   │       │   │   │   └── ReporteController.java
│   │       │   │   ├── exception/
│   │       │   │   │   └── GlobalExceptionHandler.java
│   │       │   │   └── mapper/              # MapStruct REST
│   │       │   │       ├── ClienteRestMapper.java
│   │       │   │       ├── CuentaRestMapper.java
│   │       │   │       └── MovimientoRestMapper.java
│   │       │   └── out/persistence/
│   │       │       ├── ClienteJpaAdapter.java
│   │       │       ├── CuentaJpaAdapter.java
│   │       │       ├── MovimientoJpaAdapter.java
│   │       │       ├── entity/              # Entidades JPA
│   │       │       │   ├── PersonaEntity.java
│   │       │       │   ├── ClienteEntity.java
│   │       │       │   ├── CuentaEntity.java
│   │       │       │   ├── MovimientoEntity.java
│   │       │       │   └── enums/
│   │       │       │       ├── TipoCuentaEntity.java
│   │       │       │       └── TipoMovimientoEntity.java
│   │       │       ├── mapper/              # MapStruct JPA
│   │       │       │   ├── ClientePersistenceMapper.java
│   │       │       │   ├── CuentaPersistenceMapper.java
│   │       │       │   └── MovimientoPersistenceMapper.java
│   │       │       └── repository/          # Spring Data JPA
│   │       │           ├── ClienteJpaRepository.java
│   │       │           ├── CuentaJpaRepository.java
│   │       │           └── MovimientoJpaRepository.java
│   │       ├── config/
│   │       │   ├── AuditConfig.java
│   │       │   ├── BeanConfig.java
│   │       │   └── CorsConfig.java
│   │       └── dto/
│   │           ├── request/
│   │           │   ├── ClienteRequest.java
│   │           │   ├── CuentaRequest.java
│   │           │   └── MovimientoRequest.java
│   │           └── response/
│   │               ├── ApiResponse.java
│   │               ├── ClienteResponse.java
│   │               ├── CuentaResponse.java
│   │               ├── MovimientoResponse.java
│   │               ├── EstadoCuentaResponse.java
│   │               └── ReporteResponse.java
│   └── resources/
│       └── application.properties
│
└── test/
    └── java/com/banco/bancoapp/
        ├── BancoAppApplicationTests.java
        ├── domain/model/valueObject/
        │   └── DineroTest.java
        ├── application/service/
        │   ├── ClienteServiceTest.java
        │   ├── CuentaServiceTest.java
        │   ├── MovimientoServiceTest.java
        │   ├── PdfReporteServiceTest.java
        │   └── ReporteServiceTest.java
        └── infrastructure/adapter/in/rest/controllers/
            ├── ClienteControllerTest.java
            ├── CuentaControllerTest.java
            ├── MovimientoControllerTest.java
            └── ReporteControllerTest.java
```

---

## Arquitectura Hexagonal

El proyecto implementa **arquitectura hexagonal (Ports & Adapters)** que garantiza que el dominio sea independiente de cualquier framework o tecnología externa.

```
┌─────────────────────────────────────────────────┐
│                   DOMINIO                        │
│                                                  │
│  Persona → Cliente    Cuenta    Movimiento       │
│  Value Object: Dinero                            │
│  Excepciones de dominio                          │
│                                                  │
│  Ports IN  (interfaces de casos de uso)          │
│  Ports OUT (interfaces de repositorios)          │
└──────────────┬──────────────────────────────────┘
               │
┌──────────────▼──────────────────────────────────┐
│              APPLICATION                         │
│                                                  │
│  ClienteService    CuentaService                 │
│  MovimientoService ReporteService                │
│  PdfReporteService                               │
└──────────────┬──────────────────────────────────┘
               │
┌──────────────▼──────────────────────────────────┐
│            INFRASTRUCTURE                        │
│                                                  │
│  Adapters IN:  Controllers REST                  │
│  Adapters OUT: JPA Adapters + Repositories       │
│  Config:       CORS, Auditing, Beans             │
│  DTO:          Request / Response                │
└─────────────────────────────────────────────────┘
```

### Ventajas de esta arquitectura

- El **dominio** no conoce Spring, JPA ni ninguna tecnología
- Los **servicios** solo dependen de interfaces (ports), no de implementaciones
- Los **adaptadores** son intercambiables sin afectar la lógica de negocio
- Las **entidades JPA** están separadas de los modelos de dominio

---

## Modelo de dominio

### Jerarquía de herencia

```
Persona (modelo base)
└── Cliente (hereda Persona + agrega clienteId, contraseña, estado)

Cuenta (asociada a Cliente por clienteId)
└── Movimiento (asociado a Cuenta por numeroCuenta)
```

### Value Object `Dinero`

```java
public record Dinero(BigDecimal valor) {
    public static final Dinero CERO          = new Dinero(BigDecimal.ZERO);
    public static final Dinero LIMITE_DIARIO = new Dinero(new BigDecimal("1000.00"));

    // Operaciones
    public Dinero sumar(Dinero otro)
    public Dinero restar(Dinero otro)

    // Comparaciones
    public boolean esNegativo()
    public boolean esCero()
    public boolean esMayorQue(Dinero otro)
    public boolean esMenorQue(Dinero otro)
    public boolean esMayorOIgualQue(Dinero otro)
}
```

Garantiza escala de 2 decimales con redondeo `HALF_EVEN` (estándar bancario).

---

## API Reference

Todos los endpoints tienen el prefijo `/api`. El formato de respuesta es siempre:

```json
{
  "success": true,
  "message": "Mensaje opcional",
  "data": { ... },
  "timestamp": "2022-10-02T00:00:00"
}
```

---

### Clientes — `/api/clientes`

| Método | Endpoint | Descripción | Status |
|---|---|---|---|
| GET | `/api/clientes` | Lista todos los clientes | 200 |
| GET | `/api/clientes/{clienteId}` | Obtiene un cliente | 200 / 404 |
| POST | `/api/clientes` | Crea un cliente | 201 / 400 / 409 |
| PUT | `/api/clientes/{clienteId}` | Actualiza un cliente | 200 / 404 |
| PATCH | `/api/clientes/{clienteId}` | Actualización parcial | 200 / 404 |
| DELETE | `/api/clientes/{clienteId}` | Elimina un cliente | 204 / 404 |

**Request — POST/PUT:**
```json
{
  "clienteId": "jose123",
  "nombre": "Jose Lema",
  "genero": "Masculino",
  "edad": 30,
  "identificacion": "1234567890",
  "direccion": "Otavalo sn y principal",
  "telefono": "098254785",
  "contrasena": "1234",
  "estado": true
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "clienteId": "jose123",
    "nombre": "Jose Lema",
    "genero": "Masculino",
    "edad": 30,
    "identificacion": "1234567890",
    "direccion": "Otavalo sn y principal",
    "telefono": "098254785",
    "estado": true
  }
}
```

---

### Cuentas — `/api/cuentas`

| Método | Endpoint | Descripción | Status |
|---|---|---|---|
| GET | `/api/cuentas` | Lista todas las cuentas | 200 |
| GET | `/api/cuentas/{numeroCuenta}` | Obtiene una cuenta | 200 / 404 |
| POST | `/api/cuentas` | Crea una cuenta | 201 / 400 / 404 / 409 |
| PUT | `/api/cuentas/{numeroCuenta}` | Actualiza una cuenta | 200 / 404 |
| PATCH | `/api/cuentas/{numeroCuenta}` | Actualización parcial | 200 / 404 |
| DELETE | `/api/cuentas/{numeroCuenta}` | Elimina una cuenta | 204 / 404 |

**Request — POST/PUT:**
```json
{
  "numeroCuenta": "478758",
  "tipoCuenta": "AHORRO",
  "saldoInicial": 2000.00,
  "estado": true,
  "clienteId": "jose123"
}
```

**Tipos de cuenta:** `AHORRO`, `CORRIENTE`

---

### Movimientos — `/api/movimientos`

| Método | Endpoint | Descripción | Status |
|---|---|---|---|
| GET | `/api/movimientos` | Lista todos los movimientos | 200 |
| GET | `/api/movimientos/{id}` | Obtiene un movimiento | 200 / 404 |
| POST | `/api/movimientos` | Registra un movimiento | 201 / 400 / 404 |
| PUT | `/api/movimientos/{id}` | Actualiza un movimiento | 200 / 404 |
| DELETE | `/api/movimientos/{id}` | Elimina un movimiento | 204 / 404 |

**Request — POST:**
```json
{
  "tipoMovimiento": "DEBITO",
  "valor": 575.00,
  "numeroCuenta": "478758"
}
```

**Response:**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "fecha": "2022-10-02T00:00:00",
    "tipoMovimiento": "DEBITO",
    "valor": -575.00,
    "saldo": 1425.00,
    "numeroCuenta": "478758"
  }
}
```

> Los débitos se almacenan con valor **negativo**. Los créditos son positivos.

---

### Reportes — `/api/reportes`

| Método | Endpoint | Descripción | Status |
|---|---|---|---|
| GET | `/api/reportes` | Estado de cuenta en JSON + PDF base64 | 200 / 404 |
| GET | `/api/reportes/pdf` | Descarga directa del PDF | 200 / 404 |

**Parámetros:**

| Parámetro | Tipo | Ejemplo | Descripción |
|---|---|---|---|
| `fecha` | string | `2022-01-01,2022-12-31` | Rango separado por coma |
| `cliente` | string | `mariana456` | ClienteId del cliente |

**Ejemplo:**
```
GET /api/reportes?fecha=2022-01-01,2022-12-31&cliente=mariana456
```

**Response:**
```json
{
  "success": true,
  "data": {
    "clienteId": "mariana456",
    "clienteNombre": "Marianela Montalvo",
    "movimientos": [
      {
        "fecha": "2022-10-02T00:00:00",
        "cliente": "Marianela Montalvo",
        "numeroCuenta": "225487",
        "tipoCuenta": "CORRIENTE",
        "saldoInicial": 100.00,
        "estado": true,
        "movimiento": 600.00,
        "saldoDisponible": 700.00
      }
    ],
    "resumenCuentas": [
      {
        "numeroCuenta": "225487",
        "tipoCuenta": "CORRIENTE",
        "saldoInicial": 100.00,
        "saldoDisponible": 700.00,
        "totalCreditos": 600.00,
        "totalDebitos": 0.00,
        "estado": true
      }
    ],
    "totalCreditos": 600.00,
    "totalDebitos": 540.00,
    "pdfBase64": "JVBERi0xLjM..."
  }
}
```

---

## Reglas de negocio

### Movimientos

| Regla | Descripción |
|---|---|
| Débito con saldo cero | Lanza `SaldoInsuficienteException` → HTTP 400 `"Saldo no disponible"` |
| Débito con saldo insuficiente | Lanza `SaldoInsuficienteException` → HTTP 400 `"Saldo no disponible"` |
| Cupo diario excedido | Límite de $1000 diarios en débitos → HTTP 400 `"Cupo diario Excedido"` |
| Valor de débito | Se almacena como negativo en la BD |
| Valor de crédito | Se almacena como positivo en la BD |
| Saldo disponible | Se actualiza en cada transacción (suma o resta) |

### Cuentas

| Regla | Descripción |
|---|---|
| saldoDisponible inicial | Se asigna igual al `saldoInicial` al crear la cuenta |
| Número de cuenta único | No se permiten duplicados → HTTP 409 |
| Cliente obligatorio | El cliente referenciado debe existir → HTTP 404 |

---

## Manejo de excepciones

Todas las excepciones son manejadas por `GlobalExceptionHandler`:

| Excepción | HTTP Status | Mensaje |
|---|---|---|
| `ResourceNotFoundException` | 404 | `"{Recurso} no encontrado con {campo}: '{valor}'"` |
| `SaldoInsuficienteException` | 400 | `"Saldo no disponible"` |
| `CupoDiarioExcedidoException` | 400 | `"Cupo diario Excedido"` |
| `IllegalArgumentException` | 409 | Mensaje de la excepción |
| `MethodArgumentNotValidException` | 400 | Mapa de `campo → mensaje` |
| `Exception` (general) | 500 | `"Error interno del servidor"` |

**Ejemplo de error de validación:**
```json
{
  "success": false,
  "message": "Error de validación",
  "data": {
    "nombre": "El nombre es obligatorio",
    "telefono": "El teléfono no es válido"
  }
}
```

---

## Testing

### Ejecutar los tests

```bash
# Todos los tests
mvn test

# Solo una clase
mvn test -Dtest=MovimientoServiceTest

# Con reporte de cobertura (JaCoCo)
mvn verify
```

### Cobertura por suite

| Suite | Clase | Tests |
|---|---|---|
| Value Object | `DineroTest` | 9 |
| Services | `ClienteServiceTest` | 12 |
| Services | `CuentaServiceTest` | 20 |
| Services | `MovimientoServiceTest` | 10 |
| Services | `PdfReporteServiceTest` | 10 |
| Services | `ReporteServiceTest` | 17 |
| Controllers | `ClienteControllerTest` | 11 |
| Controllers | `CuentaControllerTest` | 12 |
| Controllers | `MovimientoControllerTest` | 10 |
| Controllers | `ReporteControllerTest` | 8 |
| Integration | `BancoAppApplicationTests` | 1 |

### Herramientas y patrones

```java
// BDD con Mockito
given(repositoryPort.findByClienteId("jose123"))
    .willReturn(Optional.of(cliente));

// ArgumentCaptor — verifica qué se persiste
ArgumentCaptor<Cuenta> captor = ArgumentCaptor.forClass(Cuenta.class);
then(repositoryPort).should().save(captor.capture());
assertThat(captor.getValue().getSaldoDisponible().valor())
    .isEqualByComparingTo("1500.00");

// AssertJ para excepciones
assertThatExceptionOfType(SaldoInsuficienteException.class)
    .isThrownBy(() -> service.registrarMovimiento("478758", movimiento))
    .withMessage("Saldo no disponible");

// WebMvcTest para controllers
mockMvc.perform(post("/api/movimientos")
        .contentType(MediaType.APPLICATION_JSON)
        .content(objectMapper.writeValueAsString(request)))
    .andExpect(status().isCreated())
    .andExpect(jsonPath("$.data.numeroCuenta").value("225487"));
```

---

## Docker

### `Dockerfile`

```dockerfile
FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests -B

FROM eclipse-temurin:21-jre-jammy
WORKDIR /app
COPY target/*.jar app.jar
EXPOSE 8080
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

### `docker-compose.yml` — servicios

| Servicio | Imagen | Puerto |
|---|---|---|
| `postgres` | `postgres:15-alpine` | `5432` |
| `banco-app` | Build local | `8080` |

### Comandos Docker

```bash
# Levantar todo
DOCKER_BUILDKIT=0 docker-compose up --build -d

# Ver logs
docker-compose logs -f banco-app

# Detener
docker-compose down

# Detener y limpiar volúmenes (BD desde cero)
docker-compose down -v
```

---

## Base de datos

El script `BaseDatos.sql` crea el esquema e inserta los datos de ejemplo del enunciado:

### Tablas

```sql
-- Clientes (hereda campos de Persona)
CREATE TABLE clientes (
    id               BIGSERIAL PRIMARY KEY,
    cliente_id       VARCHAR(50) UNIQUE NOT NULL,
    nombre           VARCHAR(100) NOT NULL,
    genero           VARCHAR(20) NOT NULL,
    edad             INTEGER NOT NULL,
    identificacion   VARCHAR(20) UNIQUE NOT NULL,
    direccion        VARCHAR(200) NOT NULL,
    telefono         VARCHAR(15) NOT NULL,
    contrasena       VARCHAR(255) NOT NULL,
    estado           BOOLEAN DEFAULT TRUE,
    creado_en        TIMESTAMP,
    actualizado_en   TIMESTAMP
);

-- Cuentas
CREATE TABLE cuentas (
    id                BIGSERIAL PRIMARY KEY,
    numero_cuenta     VARCHAR(20) UNIQUE NOT NULL,
    tipo_cuenta       VARCHAR(20) NOT NULL,
    saldo_inicial     NUMERIC(19,2) NOT NULL,
    saldo_disponible  NUMERIC(19,2) NOT NULL,
    estado            BOOLEAN DEFAULT TRUE,
    cliente_id        BIGINT REFERENCES clientes(id)
);

-- Movimientos
CREATE TABLE movimientos (
    id               BIGSERIAL PRIMARY KEY,
    fecha            TIMESTAMP NOT NULL DEFAULT NOW(),
    tipo_movimiento  VARCHAR(20) NOT NULL,
    valor            NUMERIC(19,2) NOT NULL,
    saldo            NUMERIC(19,2) NOT NULL,
    cuenta_id        BIGINT REFERENCES cuentas(id)
);
```

### Índices

```sql
-- Performance en consultas de movimientos
CREATE INDEX idx_cuentas_cliente_id ON cuentas(cliente_id);
CREATE INDEX idx_movimientos_cuenta_id ON movimientos(cuenta_id);
CREATE INDEX idx_movimientos_fecha ON movimientos(fecha);
CREATE INDEX idx_movimientos_cuenta_fecha ON movimientos(cuenta_id, fecha);
```

---

## Buenas prácticas implementadas

**Arquitectura y diseño**
- Arquitectura hexagonal (Ports & Adapters) — dominio desacoplado de infraestructura
- Principio de responsabilidad única en cada capa
- Value Object `Dinero` para operaciones monetarias con escala bancaria
- `@Transactional(readOnly = true)` en servicios, `@Transactional` solo en escrituras

**Seguridad**
- Contraseñas encriptadas con `BCryptPasswordEncoder`
- CORS configurado explícitamente para el frontend

**Código**
- Lombok para reducir boilerplate manteniendo legibilidad
- MapStruct para mapeos type-safe en tiempo de compilación
- Auditoría automática con `@CreatedDate` y `@LastModifiedDate`
- Logging con `@Slf4j` en controllers y servicios

**Testing**
- Patrón BDD con `given/when/then`
- `ArgumentCaptor` para verificar persistencia exacta
- `@WebMvcTest` aislado para controllers
- `@ExtendWith(MockitoExtension.class)` sin contexto Spring para servicios

---

## Validaciones de campos

### ClienteRequest

| Campo | Validación |
|---|---|
| `clienteId` | `@NotBlank` |
| `nombre` | `@NotBlank` |
| `genero` | `@NotBlank` |
| `edad` | `@NotNull`, `@Min(0)`, `@Max(150)` |
| `identificacion` | `@NotBlank` |
| `direccion` | `@NotBlank` |
| `telefono` | `@Pattern(/^[0-9]{7,15}$/)` |
| `contrasena` | `@NotBlank`, `@Size(min=4)` |
| `estado` | `@NotNull` |

### CuentaRequest

| Campo | Validación |
|---|---|
| `numeroCuenta` | `@NotBlank` |
| `tipoCuenta` | `@NotNull` |
| `saldoInicial` | `@NotNull`, `@DecimalMin("0.00")` |
| `estado` | `@NotNull` |
| `clienteId` | `@NotBlank` |

### MovimientoRequest

| Campo | Validación |
|---|---|
| `tipoMovimiento` | `@NotNull` |
| `valor` | `@NotNull`, `@DecimalMin("0.01")` |
| `numeroCuenta` | `@NotBlank` |

---

## Autor Alexander Collado

Desarrollado como prueba técnica para posición **Senior Full Stack Developer**.