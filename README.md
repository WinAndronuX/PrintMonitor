# PrintMonitor 🖨️

PrintMonitor es una API para el monitoreo de impresoras por red. Utiliza el protocolo **SNMP** y **CUPS** para extraer métricas críticas como niveles de consumibles, estados de error y alertas en tiempo real.

## 🏗️ Arquitectura y Tecnologías

El proyecto está construido bajo los principios de la **Arquitectura Hexagonal**, lo que permite un desacoplamiento total entre la lógica de negocio y la infraestructura técnica.

- **Lenguaje:** Java 21.
- **Framework:** Spring Boot 4.0.6.
- **Protocolo:** SNMP (v1/v2c) vía SNMP4J.
- **Base de Datos:** SQLite para persistencia ligera y portable.
- **Seguridad:** Spring Security con Autenticación JWT.

---

## 🚀 Configuración y Ejecución

### Requisitos Previos
- **Java 21** o superior.
- **Docker** y **Docker Compose** (para el simulador de impresoras).
- **Gradle** (incluido en el proyecto vía `gradlew`).

### 1. Clonar y Preparar el Simulador
Para realizar pruebas sin hardware físico, el proyecto incluye un simulador SNMP:
```bash
cd simulation/snmpsim
docker-compose up -d
```
Esto iniciará un agente SNMP en el puerto `161/udp` que emite datos basados en archivos `.snmprec`.

### 2. Ejecutar la Aplicación
Regresa a la raíz del proyecto e inicia el servidor de Spring Boot:
```bash
./gradlew bootRun
```
El servidor estará disponible en `http://localhost:8080`.

### 3. Credenciales por Defecto
Al iniciar por primera vez, se crea un usuario administrador:
- **Usuario:** `admin`
- **Contraseña:** `admin123`

---

## 📡 API REST Endpoints

Todos los endpoints (excepto `/login`) requieren el encabezado `Authorization: Bearer <token>`.

### Autenticación
| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| `POST` | `/api/v1/auth/login` | Inicia sesión y retorna un token JWT. |

**Request Body (`LoginRequest`):**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

### Gestión de Impresoras
| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/v1/printers` | Lista todas las impresoras registradas. |
| `POST` | `/api/v1/printers` | Registra una nueva impresora en el sistema. |
| `GET` | `/api/v1/printers/{id}` | Obtiene detalles de una impresora específica. |
| `POST` | `/api/v1/printers/{id}/refresh` | Fuerza la actualización de métricas vía SNMP. |

**Request Body para Registro (`PrinterRequest`):**
```json
{
  "name": "Oficina Central",
  "ipAddress": "127.0.0.1",
  "brand": "HP",
  "snmpPort": 161,
  "readOnlyCommunity": "public"
}
```

**Response Body (`PrinterMetricsResponse`):**
```json
{
  "timestamp": "2026-04-29T10:00:00",
  "status": "OPERATIONAL",
  "consumables": [
    { "type": "TONER", "name": "Black Toner Cartridge", "value": 85.5 }
  ],
  "alerts": ["LOW_PAPER_WARNING"]
}
```

### Gestión de Usuarios
| Método | Endpoint | Descripción |
| :--- | :--- | :--- |
| `GET` | `/api/v1/users` | Lista todos los usuarios (Requiere ADMIN/SUPERUSER). |
| `POST` | `/api/v1/users` | Crea un nuevo usuario. |
| `DELETE` | `/api/v1/users/{id}` | Elimina un usuario. |
| `PATCH` | `/api/v1/users/{id}/password` | Cambia la contraseña de un usuario. |

**Request Body para Creación (`UserCreateRequest`):**
```json
{
  "username": "operador1",
  "password": "secure_password",
  "role": "VIEWER"
}
```

---

## 📝 Notas de Implementación
- **Marcas Soportadas:** `HP`, `EPSON`, `BROTHER`, `GENERIC`.
- **Roles de Usuario:** `VIEWER`, `ADMIN`, `SUPERUSER`.
- **Base de Datos:** El archivo `print_monitor.db` se generará automáticamente en la raíz del proyecto al iniciar.
