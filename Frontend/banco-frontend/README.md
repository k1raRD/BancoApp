# Banco App — Frontend

Aplicación web para la gestión bancaria desarrollada con **Angular 17** y arquitectura modular. Permite administrar clientes, cuentas, movimientos y generar reportes de estado de cuenta con exportación a PDF.

---

## Tecnologías

| Tecnología | Versión | Uso |
|---|---|---|
| Angular | 17.x | Framework principal |
| TypeScript | 5.x | Lenguaje de programación |
| RxJS | 7.x | Programación reactiva |
| Jest | 29.x | Testing unitario |
| jest-preset-angular | 13.x | Integración Jest + Angular |
| jsPDF + autoTable | 2.x | Generación de PDF |
| Angular Router | 17.x | Navegación y lazy loading |

> **Sin frameworks de estilos** — CSS puro siguiendo las indicaciones del enunciado.

---

## Requisitos previos

- Node.js `>= 20.19`
- npm `>= 10.8.2`
- Angular CLI `>= 17.x`
- Backend corriendo en `http://localhost:8080`

---

## Instalación

```bash
# Clonar el repositorio
git clone <url-del-repositorio>
cd banco-frontend

# Instalar dependencias
npm install
```

---

## Configuración

El archivo de entorno se encuentra en `src/environments/environment.ts`:

```typescript
export const environment = {
  production: false,
  apiUrl: 'http://localhost:8080/api'
};
```

Para producción, editar `src/environments/environment.prod.ts`:

```typescript
export const environment = {
  production: true,
  apiUrl: 'http://localhost:8080/api'
};
```

---

## Ejecución

```bash
# Desarrollo
npm start
# o
ng serve

# La aplicación estará disponible en:
# http://localhost:4200
```

```bash
# Build de producción
npm run build
# o
ng build --configuration production
```

---

## Testing

El proyecto usa **Jest** como framework de testing, reemplazando Karma/Jasmine.

```bash
# Ejecutar todos los tests
npm test

# Modo watch — re-ejecuta al detectar cambios
npm run test:watch

# Con reporte de cobertura
npm run test:coverage
```

### Reporte de cobertura

El reporte se genera en la carpeta `coverage/` y puede visualizarse abriendo `coverage/index.html` en el navegador.

---

## Estructura del proyecto

```
banco-frontend/
├── src/
│   ├── app/
│   │   ├── core/                        # Servicios, modelos e interceptores
│   │   │   ├── models/
│   │   │   │   ├── api-response.model.ts
│   │   │   │   ├── cliente.model.ts
│   │   │   │   ├── cuenta.model.ts
│   │   │   │   ├── movimiento.model.ts
│   │   │   │   └── reporte.model.ts
│   │   │   ├── services/
│   │   │   │   ├── cliente.service.ts
│   │   │   │   ├── cuenta.service.ts
│   │   │   │   ├── movimiento.service.ts
│   │   │   │   ├── reporte.service.ts
│   │   │   │   └── pdf-export.service.ts
│   │   │   ├── interceptors/
│   │   │   │   └── error.interceptor.ts
│   │   │   └── core.module.ts
│   │   ├── shared/                      # Componentes reutilizables
│   │   │   ├── components/
│   │   │   │   ├── notification/
│   │   │   │   │   ├── notification.component.ts
│   │   │   │   │   ├── notification.component.html
│   │   │   │   │   ├── notification.component.css
│   │   │   │   │   └── notification.service.ts
│   │   │   │   └── confirmation-dialog/
│   │   │   │       ├── confirmation-dialog.component.ts
│   │   │   │       ├── confirmation-dialog.component.html
│   │   │   │       └── confirmation-dialog.component.css
│   │   │   └── shared.module.ts
│   │   ├── modules/                     # Módulos de negocio (lazy loading)
│   │   │   ├── clientes/
│   │   │   │   ├── clientes-list/
│   │   │   │   ├── clientes-form/
│   │   │   │   ├── clientes-routing.module.ts
│   │   │   │   └── clientes.module.ts
│   │   │   ├── cuentas/
│   │   │   │   ├── cuentas-list/
│   │   │   │   ├── cuentas-form/
│   │   │   │   ├── cuentas-routing.module.ts
│   │   │   │   └── cuentas.module.ts
│   │   │   ├── movimientos/
│   │   │   │   ├── movimientos-list/
│   │   │   │   ├── movimientos-form/
│   │   │   │   ├── movimientos-routing.module.ts
│   │   │   │   └── movimientos.module.ts
│   │   │   └── reportes/
│   │   │       ├── reportes-list/
│   │   │       ├── reportes-routing.module.ts
│   │   │       └── reportes.module.ts
│   │   ├── app-routing.module.ts
│   │   ├── app.module.ts
│   │   ├── app.component.ts
│   │   ├── app.component.html
│   │   └── app.component.css
│   ├── environments/
│   │   ├── environment.ts
│   │   └── environment.prod.ts
│   └── styles.css                       # Estilos globales
├── jest.config.js
├── setup-jest.ts
├── tsconfig.json
├── tsconfig.spec.json
└── package.json
```

---

## Arquitectura

### Patrón Modular con Lazy Loading

Cada módulo de negocio se carga bajo demanda para optimizar el tiempo de carga inicial:

```
AppModule
├── CoreModule          → Interceptores y servicios globales
├── SharedModule        → Componentes reutilizables
└── Lazy Modules
    ├── ClientesModule  → /clientes
    ├── CuentasModule   → /cuentas
    ├── MovimientosModule → /movimientos
    └── ReportesModule  → /reportes
```

### Flujo de datos

```
Component → Service → HttpClient → Backend API
              ↓
         Observable<T>
              ↓
         map(res => res.data)
              ↓
         Component (subscribe)
```

### Manejo de errores

El `ErrorInterceptor` intercepta todas las respuestas HTTP fallidas y:

1. Extrae el mensaje de error del backend
2. Muestra una notificación al usuario via `NotificationService`
3. Propaga el error para que el componente pueda reaccionar

```typescript
// Jerarquía de manejo de errores
HTTP Request
    → ErrorInterceptor (intercepta 4xx, 5xx)
        → NotificationService.error(message)
        → throwError({ status, message })
            → Component .error handler (oculta loading)
```

---

## Módulos de negocio

### Clientes (`/clientes`)

Gestión completa de clientes bancarios.

**Funcionalidades:**
- Listado con búsqueda en tiempo real por nombre, clienteId e identificación
- Crear nuevo cliente con validación de formulario reactivo
- Editar cliente existente (clienteId deshabilitado en edición)
- Eliminar cliente con diálogo de confirmación
- Encriptación de contraseña gestionada por el backend

**Campos:** clienteId, nombre, género, edad, identificación, dirección, teléfono, contraseña, estado

---

### Cuentas (`/cuentas`)

Gestión de cuentas bancarias asociadas a clientes.

**Funcionalidades:**
- Listado con búsqueda por número de cuenta, cliente y tipo
- Crear cuenta con selección dinámica de cliente
- Editar cuenta (número y saldo inicial deshabilitados en edición)
- Eliminar cuenta con diálogo de confirmación
- Visualización de saldo disponible con indicador de color (verde/rojo)

**Tipos de cuenta:** AHORRO, CORRIENTE

---

### Movimientos (`/movimientos`)

Registro y consulta de movimientos bancarios.

**Funcionalidades:**
- Listado con búsqueda por número de cuenta y tipo
- Registrar nuevo movimiento con visualización del saldo disponible
- Alerta visual cuando el saldo es cero e intenta realizar un débito
- Eliminar movimiento con diálogo de confirmación
- Créditos en verde, débitos en rojo

**Validaciones de negocio (ejecutadas en backend):**
- Saldo insuficiente → mensaje "Saldo no disponible"
- Cupo diario excedido ($1000) → mensaje "Cupo diario Excedido"

---

### Reportes (`/reportes`)

Generación de estado de cuenta por cliente y rango de fechas.

**Funcionalidades:**
- Filtro por cliente y rango de fechas con validación de rango
- Resumen visual de totales: créditos, débitos y saldo final
- Tabla detallada de movimientos del período
- Descarga del reporte en formato **PDF** (generado en el backend y recibido en base64)

**Formato del endpoint:**
```
GET /api/reportes?fecha=2022-01-01,2022-12-31&cliente=jose123
```

---

## Componentes compartidos

### `NotificationComponent`

Muestra notificaciones flotantes en la esquina superior derecha.

```typescript
// Uso desde cualquier componente
constructor(private notificationService: NotificationService) {}

this.notificationService.success('Operación exitosa');
this.notificationService.error('Algo salió mal');
```

Las notificaciones se auto-eliminan después de **3.5 segundos**.

---

### `ConfirmationDialogComponent`

Diálogo de confirmación reutilizable para acciones destructivas.

```html
<app-confirmation-dialog
  [visible]="showDialog"
  [title]="'Eliminar cliente'"
  [message]="'¿Estás seguro? Esta acción no se puede deshacer.'"
  confirmText="Sí, eliminar"
  cancelText="Cancelar"
  (confirmed)="onConfirmed()"
  (cancelled)="onCancelled()">
</app-confirmation-dialog>
```

| Input | Tipo | Descripción |
|---|---|---|
| `visible` | `boolean` | Controla la visibilidad |
| `title` | `string` | Título del diálogo |
| `message` | `string` | Mensaje de confirmación |
| `confirmText` | `string` | Texto del botón confirmar |
| `cancelText` | `string` | Texto del botón cancelar |

| Output | Descripción |
|---|---|
| `confirmed` | Emite cuando el usuario confirma |
| `cancelled` | Emite cuando el usuario cancela |

---

## Servicios

### `ClienteService`

| Método | HTTP | Endpoint | Descripción |
|---|---|---|---|
| `getAll()` | GET | `/clientes` | Lista todos los clientes |
| `getById(id)` | GET | `/clientes/:id` | Obtiene un cliente |
| `create(req)` | POST | `/clientes` | Crea un cliente |
| `update(id, req)` | PUT | `/clientes/:id` | Actualiza un cliente |
| `patch(id, req)` | PATCH | `/clientes/:id` | Actualización parcial |
| `delete(id)` | DELETE | `/clientes/:id` | Elimina un cliente |

### `CuentaService`

| Método | HTTP | Endpoint | Descripción |
|---|---|---|---|
| `getAll()` | GET | `/cuentas` | Lista todas las cuentas |
| `getByNumero(num)` | GET | `/cuentas/:num` | Obtiene una cuenta |
| `create(req)` | POST | `/cuentas` | Crea una cuenta |
| `update(num, req)` | PUT | `/cuentas/:num` | Actualiza una cuenta |
| `delete(num)` | DELETE | `/cuentas/:num` | Elimina una cuenta |

### `MovimientoService`

| Método | HTTP | Endpoint | Descripción |
|---|---|---|---|
| `getAll()` | GET | `/movimientos` | Lista todos los movimientos |
| `create(req)` | POST | `/movimientos` | Registra un movimiento |
| `delete(id)` | DELETE | `/movimientos/:id` | Elimina un movimiento |

### `ReporteService`

| Método | HTTP | Endpoint | Descripción |
|---|---|---|---|
| `generarReporte(clienteId, inicio, fin)` | GET | `/reportes?fecha=...&cliente=...` | Genera estado de cuenta |

---

## Tests unitarios

### Cobertura

| Suite | Archivo | Tests |
|---|---|---|
| ClienteService | `cliente.service.spec.ts` | 22 |
| CuentaService | `cuenta.service.spec.ts` | 15 |
| MovimientoService | `movimiento.service.spec.ts` | 3 |
| ReporteService | `reporte.service.spec.ts` | 13 |
| NotificationService | `notification.service.spec.ts` | 5 |
| PdfExportService | `pdf-export.service.spec.ts` | 3 |
| ClientesListComponent | `clientes-list.component.spec.ts` | 12 |
| ClientesFormComponent | `clientes-form.component.spec.ts` | 10 |
| CuentasListComponent | `cuentas-list.component.spec.ts` | 11 |
| CuentasFormComponent | `cuentas-form.component.spec.ts` | 9 |
| MovimientosListComponent | `movimientos-list.component.spec.ts` | 12 |
| MovimientosFormComponent | `movimientos-form.component.spec.ts` | 8 |
| ReportesListComponent | `reportes-list.component.spec.ts` | 11 |
| AppComponent | `app.component.spec.ts` | 2 |

### Herramientas y patrones

```typescript
// Mocks con Jest
const serviceMock = {
  getAll: jest.fn().mockReturnValue(of(mockData))
} as any;

// Spies
const spy = jest.spyOn(component.saved, 'emit');

// HTTP Testing
const req = httpMock.expectOne(url);
expect(req.request.method).toBe('GET');
req.flush({ success: true, data: mockData });

// Async con fakeAsync
fakeAsync(() => {
  component.searchControl.setValue('jose');
  tick(300); // debounceTime
  expect(component.filteredClientes.length).toBe(1);
});
```

---

## Buenas prácticas implementadas

**Clean Code y SOLID**

- Responsabilidad única — cada componente/servicio tiene un único propósito
- Servicios inyectables con `providedIn: 'root'`
- Separación de concerns: lógica en servicios, presentación en componentes
- `readonly` en dependencias inyectadas

**Gestión de memoria**

```typescript
// Patrón takeUntil para evitar memory leaks
private readonly destroy$ = new Subject<void>();

ngOnDestroy(): void {
  this.destroy$.next();
  this.destroy$.complete();
}

this.service.getAll()
  .pipe(takeUntil(this.destroy$))
  .subscribe(...);
```

**Formularios reactivos**

```typescript
// Validaciones declarativas
this.form = this.fb.group({
  nombre: ['', [Validators.required, Validators.minLength(3)]],
  telefono: ['', [Validators.pattern(/^[0-9]{7,15}$/)]],
  edad: ['', [Validators.min(0), Validators.max(150)]]
});
```

**Búsqueda con debounce**

```typescript
// Evita llamadas excesivas mientras el usuario escribe
this.searchControl.valueChanges.pipe(
  debounceTime(300),
  distinctUntilChanged(),
  takeUntil(this.destroy$)
).subscribe(term => this.filter(term ?? ''));
```

---

## Scripts disponibles

| Script | Descripción |
|---|---|
| `npm start` | Servidor de desarrollo en `localhost:4200` |
| `npm run build` | Build de producción en `dist/` |
| `npm test` | Ejecuta todos los tests con Jest |
| `npm run test:watch` | Tests en modo watch |
| `npm run test:coverage` | Tests con reporte de cobertura |

---

## Variables de entorno

| Variable | Default | Descripción |
|---|---|---|
| `apiUrl` | `http://localhost:8080/api` | URL base del backend |
| `production` | `false` | Modo de producción |

---

## Conexión con el Backend

El frontend se conecta al backend Spring Boot mediante la URL configurada en `environment.ts`. Asegúrate de que el backend esté corriendo antes de iniciar el frontend.

El backend debe tener CORS habilitado para `http://localhost:4200`:

```java
// CorsConfig.java — Backend
config.setAllowedOrigins(List.of("http://localhost:4200"));
config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
```

---

## Autor: Alexander Collado

Desarrollado como prueba técnica para posición **Senior Full Stack Developer**.
