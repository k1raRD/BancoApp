# 🏦 Banco App — Sistema de Gestión Bancaria

Sistema completo de gestión bancaria con API REST y aplicación web. Permite administrar clientes, cuentas y movimientos con validaciones de negocio, reportes en PDF y despliegue completo en Docker.

---

## 📋 Tabla de contenidos

- [Vista general](#vista-general)
- [Tecnologías](#tecnologías)
- [Estructura del proyecto](#estructura-del-proyecto)
- [Inicio rápido](#inicio-rápido)
- [Documentación detallada](#documentación-detallada)
- [API Reference](#api-reference)
- [Reglas de negocio](#reglas-de-negocio)
- [Testing](#testing)
- [Arquitectura](#arquitectura)
- [Autor](#autor)

---

## Vista general

| Componente | Tecnología | Puerto |
|---|---|---|
| Frontend | Angular 17 + Nginx | `4200` |
| Backend | Spring Boot 3 + Java 21 | `8080` |
| Base de datos | PostgreSQL 15 | `5432` |

### Funcionalidades principales

- **Clientes** — CRUD completo con búsqueda en tiempo real
- **Cuentas** — Gestión de cuentas de ahorro y corriente
- **Movimientos** — Registro de créditos y débitos con validaciones de negocio
- **Reportes** — Estado de cuenta por cliente y rango de fechas con exportación a PDF
- **Diálogos de confirmación** — Para acciones destructivas
- **Notificaciones** — Feedback visual de operaciones

---

## Tecnologías

### Backend
| Tecnología | Versión |
|---|---|
| Java | 21 |
| Spring Boot | 3.2.x |
| Spring Data JPA | 3.2.x |
| PostgreSQL | 15 |
| MapStruct | 1.5.5 |
| Lombok | 1.18.34 |
| iTextPDF | 5.5.13 |
| JUnit 5 + Mockito + AssertJ | — |

### Frontend
| Tecnología | Versión |
|---|---|
| Angular | 17 |
| TypeScript | 5.x |
| RxJS | 7.x |
| Jest | 29.x |
| jsPDF + autoTable | 2.x |

### DevOps
| Tecnología | Uso |
|---|---|
| Docker | Contenedorización |
| Docker Compose | Orquestación local |
| Nginx | Servidor web + proxy reverso |

---

## Estructura del proyecto

```
banco-proyecto/
├── docker-compose.yml          ← Orquestación completa
├── .env                        ← Variables de entorno
├── deploy.sh                   ← Script de despliegue
├── README.md                   ← Este archivo
│
├── Backend/
│   └── banco-app/
│       ├── Dockerfile
│       ├── BaseDatos.sql       ← Schema + datos de ejemplo
│       ├── pom.xml
│       ├── README.md           ← Documentación del backend
│       └── src/
│           ├── main/java/com/banco/bancoapp/
│           │   ├── domain/             ← Modelos, excepciones, ports
│           │   ├── application/        ← Servicios (casos de uso)
│           │   └── infrastructure/     ← Controllers, JPA, DTOs, config
│           └── test/
│               └── java/com/banco/bancoapp/
│                   ├── domain/         ← Tests de Value Objects
│                   ├── application/    ← Tests de servicios
│                   └── infrastructure/ ← Tests de controllers
│
└── Frontend/
    └── banco-frontend/
        ├── Dockerfile
        ├── nginx.conf
        ├── jest.config.js
        ├── README.md           ← Documentación del frontend
        └── src/app/
            ├── core/           ← Servicios, modelos, interceptores
            ├── shared/         ← Componentes reutilizables
            └── modules/        ← Clientes, Cuentas, Movimientos, Reportes
```

---

## Inicio rápido

### Requisitos previos

- [Docker Desktop](https://www.docker.com/products/docker-desktop) instalado y corriendo
- [Java 21](https://adoptium.net/) (para compilar el backend)
- [Maven 3.9+](https://maven.apache.org/) (para compilar el backend)
- [Node.js 18+](https://nodejs.org/) (para compilar el frontend, opcional si usas multi-stage)

### Opción 1 — Script automático (recomendado)

```bash
# Clonar el repositorio
git clone <url-del-repositorio>
cd banco-proyecto

# Dar permisos al script
chmod +x deploy.sh

# Desplegar todo
./deploy.sh
```

### Opción 2 — Paso a paso

```bash
# 1. Compilar el backend
cd Backend/banco-app
mvn clean package -DskipTests
cd ../..

# 2. Levantar todos los servicios
DOCKER_BUILDKIT=0 docker-compose up --build -d

# 3. Verificar que estén corriendo
docker-compose ps
```

### Verificar el despliegue

```bash
# Ver logs en tiempo real
docker-compose logs -f

# Ver solo el backend
docker-compose logs -f banco-app

# Ver solo el frontend
docker-compose logs -f banco-frontend
```

### Acceder a la aplicación

| Servicio | URL |
|---|---|
| 🌐 Aplicación web | http://localhost:4200 |
| 🚀 API REST | http://localhost:8080/api |
| 🗄 PostgreSQL | localhost:5432 |

---

## Documentación detallada

- 📖 [Documentación del Backend](./Backend/banco-app/README.md)
- 📖 [Documentación del Frontend](./Frontend/banco-frontend/README.md)

---

## API Reference

Base URL: `http://localhost:8080/api`

Todas las respuestas siguen el formato:

```json
{
  "success": true,
  "message": "Mensaje opcional",
  "data": {},
  "timestamp": "2022-10-02T00:00:00"
}
```

### Endpoints disponibles

#### Clientes
```
GET    /api/clientes                  → Lista todos los clientes
GET    /api/clientes/{clienteId}      → Obtiene un cliente
POST   /api/clientes                  → Crea un cliente
PUT    /api/clientes/{clienteId}      → Actualiza un cliente
PATCH  /api/clientes/{clienteId}      → Actualización parcial
DELETE /api/clientes/{clienteId}      → Elimina un cliente
```

#### Cuentas
```
GET    /api/cuentas                   → Lista todas las cuentas
GET    /api/cuentas/{numeroCuenta}    → Obtiene una cuenta
POST   /api/cuentas                   → Crea una cuenta
PUT    /api/cuentas/{numeroCuenta}    → Actualiza una cuenta
PATCH  /api/cuentas/{numeroCuenta}    → Actualización parcial
DELETE /api/cuentas/{numeroCuenta}    → Elimina una cuenta
```

#### Movimientos
```
GET    /api/movimientos               → Lista todos los movimientos
GET    /api/movimientos/{id}          → Obtiene un movimiento
POST   /api/movimientos               → Registra un movimiento
DELETE /api/movimientos/{id}          → Elimina un movimiento
```

#### Reportes
```
GET /api/reportes?fecha=2022-01-01,2022-12-31&cliente=jose123
    → Estado de cuenta en JSON + PDF en base64

GET /api/reportes/pdf?fecha=2022-01-01,2022-12-31&cliente=jose123
    → Descarga directa del PDF
```

### Ejemplos de uso

**Crear un cliente:**
```bash
curl -X POST http://localhost:8080/api/clientes \
  -H "Content-Type: application/json" \
  -d '{
    "clienteId": "jose123",
    "nombre": "Jose Lema",
    "genero": "Masculino",
    "edad": 30,
    "identificacion": "1234567890",
    "direccion": "Otavalo sn y principal",
    "telefono": "098254785",
    "contrasena": "1234",
    "estado": true
  }'
```

**Crear una cuenta:**
```bash
curl -X POST http://localhost:8080/api/cuentas \
  -H "Content-Type: application/json" \
  -d '{
    "numeroCuenta": "478758",
    "tipoCuenta": "AHORRO",
    "saldoInicial": 2000.00,
    "estado": true,
    "clienteId": "jose123"
  }'
```

**Registrar un movimiento:**
```bash
curl -X POST http://localhost:8080/api/movimientos \
  -H "Content-Type: application/json" \
  -d '{
    "tipoMovimiento": "DEBITO",
    "valor": 575.00,
    "numeroCuenta": "478758"
  }'
```

**Generar reporte:**
```bash
curl "http://localhost:8080/api/reportes?fecha=2022-01-01,2022-12-31&cliente=jose123"
```

---

## Reglas de negocio

### Movimientos

| Regla | Comportamiento |
|---|---|
| Débito con saldo cero | ❌ `400` — `"Saldo no disponible"` |
| Débito con saldo insuficiente | ❌ `400` — `"Saldo no disponible"` |
| Cupo diario excedido ($1000) | ❌ `400` — `"Cupo diario Excedido"` |
| Crédito | ✅ Valor positivo, suma al saldo |
| Débito | ✅ Valor negativo, resta al saldo |

### Cuentas

| Regla | Comportamiento |
|---|---|
| Saldo disponible inicial | Se asigna igual al `saldoInicial` |
| Número de cuenta duplicado | ❌ `409` — Conflicto |
| Cliente inexistente | ❌ `404` — No encontrado |

---

## Testing

### Backend

```bash
cd Backend/banco-app

# Todos los tests
mvn test

# Con reporte de cobertura
mvn verify
```

### Frontend

```bash
cd Frontend/banco-frontend

# Todos los tests
npm test

# Con cobertura
npm run test:coverage

# Modo watch
npm run test:watch
```

### Cobertura total

| Capa | Tests |
|---|---|
| Value Objects | 9 |
| Servicios backend | 69 |
| Controllers backend | 41 |
| Servicios frontend | 53 |
| Componentes frontend | 62 |
| **Total** | **234** |

---

## Arquitectura

### Backend — Arquitectura Hexagonal

```
┌─────────────────────────────────┐
│           DOMINIO               │  ← Sin dependencias externas
│  Modelos · Excepciones · Ports  │
└────────────┬────────────────────┘
             │
┌────────────▼────────────────────┐
│         APPLICATION             │  ← Lógica de negocio
│  ClienteService · CuentaService │
│  MovimientoService · Reporte    │
└────────────┬────────────────────┘
             │
┌────────────▼────────────────────┐
│       INFRASTRUCTURE            │  ← Detalles técnicos
│  Controllers · JPA · Config     │
└─────────────────────────────────┘
```

### Frontend — Arquitectura Modular

```
AppModule
├── CoreModule       → Servicios globales + interceptores
├── SharedModule     → Componentes reutilizables
└── Lazy Modules
    ├── ClientesModule    → /clientes
    ├── CuentasModule     → /cuentas
    ├── MovimientosModule → /movimientos
    └── ReportesModule    → /reportes
```

### Infraestructura Docker

```
Browser :4200
    ↓
Nginx (banco-frontend)
    ↓ proxy /api/*
Spring Boot (banco-app) :8080
    ↓ JDBC
PostgreSQL (postgres) :5432
    ↓
postgres_data (volumen persistente)
```

---

## Variables de entorno

| Variable | Default | Descripción |
|---|---|---|
| `DB_NAME` | `bancodb` | Nombre de la base de datos |
| `DB_USER` | `postgres` | Usuario de PostgreSQL |
| `DB_PASSWORD` | `postgres` | Contraseña de PostgreSQL |
| `DB_PORT` | `5432` | Puerto de PostgreSQL |
| `SERVER_PORT` | `8080` | Puerto del backend |
| `FRONTEND_PORT` | `4200` | Puerto del frontend |
| `JPA_DDL_AUTO` | `update` | Estrategia DDL de Hibernate |
| `JPA_SHOW_SQL` | `false` | Mostrar SQL en logs |

---

## Comandos de gestión

```bash
# Levantar todos los servicios
DOCKER_BUILDKIT=0 docker-compose up --build -d

# Detener todos los servicios
docker-compose down

# Detener y eliminar datos (BD desde cero)
docker-compose down -v

# Ver estado de contenedores
docker-compose ps

# Reiniciar un servicio específico
docker-compose restart banco-app
docker-compose restart banco-frontend

# Ver logs de todos los servicios
docker-compose logs -f

# Acceder al contenedor del backend
docker exec -it banco-app bash

# Acceder a PostgreSQL
docker exec -it banco-postgres psql -U postgres -d bancodb
```

---

## Datos de ejemplo

El archivo `BaseDatos.sql` carga automáticamente los datos del enunciado al iniciar:

**Clientes:**
| ClienteId | Nombre | Teléfono | Estado |
|---|---|---|---|
| `jose123` | Jose Lema | 098254785 | Activo |
| `mariana456` | Marianela Montalvo | 097548965 | Activo |
| `juan789` | Juan Osorio | 098874587 | Activo |

**Cuentas:**
| Número | Tipo | Saldo Inicial | Cliente |
|---|---|---|---|
| 478758 | Ahorro | $2,000.00 | Jose Lema |
| 225487 | Corriente | $100.00 | Marianela Montalvo |
| 495878 | Ahorro | $0.00 | Juan Osorio |
| 496825 | Ahorro | $540.00 | Marianela Montalvo |

---

## Solución de problemas

### El backend no conecta con la BD

```bash
# Verificar que postgres esté healthy
docker-compose ps

# Ver logs de postgres
docker-compose logs postgres

# Esperar más tiempo si la BD aún está iniciando
docker-compose logs -f banco-app
```

### Error de BuildKit en Docker

```bash
# Desactivar BuildKit
DOCKER_BUILDKIT=0 docker-compose up --build -d

# O agregar al .env
echo "DOCKER_BUILDKIT=0" >> .env
echo "COMPOSE_DOCKER_CLI_BUILD=0" >> .env
```

### El frontend no carga

```bash
# Verificar que nginx esté corriendo
docker-compose logs banco-frontend

# Verificar que el build de Angular fue exitoso
docker-compose up --build banco-frontend
```

### Limpiar todo y empezar desde cero

```bash
docker-compose down -v
docker system prune -f
./deploy.sh
```

---

## Autor: Alexander Collado

Desarrollado como prueba técnica para posición **Senior Full Stack Developer**.

**Stack:** Java 21 · Spring Boot 3 · Angular 17 · PostgreSQL · Docker · Arquitectura Hexagonal