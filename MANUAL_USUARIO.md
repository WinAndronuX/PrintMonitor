# Manual de Usuario - API PrintMonitor 📚

Este manual describe detalladamente cómo interactuar con la API de PrintMonitor para la gestión y supervisión de impresoras industriales.

---

## 🔐 Autenticación

Casi todos los recursos de la API están protegidos. Para acceder, primero debes obtener un token JWT.

### 1. Iniciar Sesión
Permite obtener el token de acceso necesario para las demás peticiones.

- **URL:** `/api/v1/auth/login`
- **Método:** `POST`
- **Cuerpo de la Petición (`LoginRequest`):**
  ```json
  {
    "username": "tu_usuario",
    "password": "tu_password"
  }
  ```
- **Respuesta Exitosa (200 OK):**
  ```json
  {
    "token": "eyJhbGciOiJIUzI1NiJ..."
  }
  ```
- **Nota:** Incluye este token en todas tus peticiones en el encabezado `Authorization: Bearer <token>`.

---

## 🖨️ Gestión de Impresoras

Módulo para registrar y supervisar el estado de los dispositivos.

### 1. Registrar Impresora
Añade una nueva impresora al sistema para comenzar su monitoreo.

- **URL:** `/api/v1/printers`
- **Método:** `POST`
- **Cuerpo de la Petición (`PrinterRequest`):**
  ```json
  {
    "name": "Impresora Planta 1",
    "ipAddress": "192.168.1.50",
    "brand": "HP",
    "snmpPort": 161,
    "readOnlyCommunity": "public"
  }
  ```
- **Respuesta:** Objeto `PrinterResponse` con el ID generado.

### 2. Listar Todas las Impresoras
Obtiene un resumen de todos los dispositivos registrados.

- **URL:** `/api/v1/printers`
- **Método:** `GET`
- **Respuesta:** Una lista de objetos `PrinterResponse`.

### 3. Consultar Detalles de Impresora
Obtiene la información técnica de una impresora por su ID único.

- **URL:** `/api/v1/printers/{id}`
- **Método:** `GET`

### 4. Actualizar Métricas (Escaneo SNMP)
Fuerza al sistema a conectarse a la impresora y obtener los niveles actuales de tinta/tóner y su estado de operación.

- **URL:** `/api/v1/printers/{id}/refresh`
- **Método:** `POST`
- **Respuesta (`PrinterMetricsResponse`):**
  ```json
  {
    "timestamp": "2026-04-29T12:00:00",
    "status": "OPERATIONAL",
    "consumables": [
      {
        "type": "TONER",
        "name": "Black Toner",
        "value": 45.0
      }
    ],
    "alerts": []
  }
  ```

---

## 👥 Gestión de Usuarios

Este módulo permite administrar los accesos al sistema. (Requiere rol **ADMIN** o **SUPERUSER** para la mayoría de operaciones).

### 1. Crear Usuario
Registra un nuevo usuario con un rol específico.

- **URL:** `/api/v1/users`
- **Método:** `POST`
- **Cuerpo de la Petición (`UserCreateRequest`):**
  ```json
  {
    "username": "operador_norte",
    "password": "password123",
    "role": "VIEWER"
  }
  ```

### 2. Cambiar Contraseña
Permite a un usuario (o administrador) actualizar la contraseña de una cuenta.

- **URL:** `/api/v1/users/{id}/password`
- **Método:** `PATCH`
- **Cuerpo de la Petición:**
  ```json
  {
    "newPassword": "nueva_contraseña_segura"
  }
  ```

---

## 📋 Anexos: Valores Permitidos

### Roles de Usuario
- `SUPERUSER`: Acceso total al sistema.
- `ADMIN`: Gestión de impresoras y usuarios.
- `VIEWER`: Solo consulta de estados.

### Marcas de Impresoras (Brands)
- `HP`
- `EPSON`
- `BROTHER`
- `GENERIC`

### Estados de Impresora
- `OPERATIONAL`: Funcionando correctamente.
- `WARNING`: Requiere atención (ej. poco tóner).
- `CRITICAL`: Error grave o fuera de línea.
- `UNKNOWN`: No se puede establecer comunicación.
