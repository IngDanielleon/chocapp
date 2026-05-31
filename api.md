# ChocApp API & Backend Specification (Laravel)

Este documento detalla los requerimientos técnicos para la construcción de la API de ChocApp utilizando Laravel, incluyendo el modelo de datos y los endpoints necesarios.

## 1. Modelo de Base de Datos (ER)

### `users`
- `id`: UUID (Primary Key)
- `name`: String
- `email`: String (Unique)
- `password`: String (Hashed)
- `id_type`: Enum ('CC', 'CE', 'PPT', 'Pasaporte')
- `id_number`: String (Unique)
- `phone_number`: String
- `profile_pic_url`: String (Nullable)
- `terms_accepted`: Boolean
- `social_provider`: String (Nullable - 'google', 'apple')
- `social_id`: String (Nullable)
- `timestamps`

### `vehicles`
- `id`: UUID (Primary Key)
- `user_id`: Foreign Key (`users.id`)
- `plate`: String (Unique)
- `brand`: String
- `model`: String
- `year`: Integer
- `color`: String
- `timestamps`

### `documents`
- `id`: UUID (Primary Key)
- `vehicle_id`: Foreign Key (`vehicles.id`)
- `type`: Enum ('SOAT', 'TECNOMECANICA', 'LICENCIA')
- `expiry_date`: Date
- `document_number`: String
- `pdf_url`: String (Nullable)
- `status`: Virtual Field (Calculado: 'VIGENTE', 'VENCE_PRONTO', 'VENCIDO')
- `timestamps`

### `incidents`
- `id`: UUID (Primary Key)
- `user_id`: Foreign Key (`users.id`)
- `vehicle_id`: Foreign Key (`vehicles.id`)
- `title`: String
- `description`: Text
- `date`: Date
- `time`: Time
- `location_address`: String
- `latitude`: Decimal (10, 8)
- `longitude`: Decimal (11, 8)
- `weather_condition`: String ('Soleado', 'Lluvioso', etc.)
- `road_condition`: String ('Buen estado', 'Húmedo', 'Huecos/Daños')
- `status`: Enum ('REPORTADO', 'EN_REVISION', 'FINALIZADO')
- `timestamps`

### `incident_photos`
- `id`: UUID (Primary Key)
- `incident_id`: Foreign Key (`incidents.id`)
- `angle`: String (e.g., 'front', 'rear', 'left', 'right')
- `image_url`: String
- `timestamps`

### `maintenance_records`
- `id`: UUID (Primary Key)
- `vehicle_id`: Foreign Key (`vehicles.id`)
- `date`: Date
- `type`: String (e.g., 'Aceite', 'Frenos')
- `cost`: Decimal (12, 2)
- `workshop_name`: String
- `current_mileage`: Integer
- `timestamps`

### `notifications`
- `id`: UUID (Primary Key)
- `user_id`: Foreign Key (`users.id`)
- `title`: String
- `body`: Text
- `type`: String ('ALERT', 'INFO', 'DOCUMENT_EXPIRING')
- `is_read`: Boolean (Default: false)
- `timestamps`

---

## 2. API Endpoints

### Autenticación (`Auth`)
- `POST /api/auth/register`: Registro con `multipart/form-data` (incluye `profile_pic`).
- `POST /api/auth/login`: Login tradicional.
- `POST /api/auth/social`: Login con Google/Apple (envía ID Token).
- `POST /api/auth/logout`: Revocar token (Sanctum).
- `GET /api/auth/me`: Retorna el perfil completo del usuario.

### Vehículos y Documentos
- `GET /api/vehicles`: Lista vehículos del usuario autenticado.
- `GET /api/vehicles/{id}/documents`: Retorna SOAT, Tecno y Licencia vinculados.
- `GET /api/vehicles/{id}/maintenance`: Historial de mantenimientos.

### Incidentes (Reportes)
- `GET /api/incidents`: Historial de choques del usuario.
- `GET /api/incidents/{id}`: Detalle completo de un choque + fotos.
- `POST /api/incidents`: Crear reporte. Recibe JSON para datos y archivos `multipart` para las 8 fotos obligatorias.
- `GET /api/incidents/{id}/export-pdf`: Genera y retorna el PDF oficial del reporte.

### Notificaciones
- `GET /api/notifications`: Lista notificaciones (paginado).
- `PATCH /api/notifications/{id}/read`: Marcar como leída.

### Soporte
- `GET /api/support/emergency-contacts`: Lista de números (123, Grúa, Abogados).
- `GET /api/support/workshops`: Lista de talleres geolocalizados.

---

## 3. Requerimientos Técnicos Laravel
- **Auth**: Laravel Sanctum para autenticación vía Token (Mobile).
- **Storage**: Amazon S3 o Local Storage para fotos de incidentes y perfil.
- **Validación**: FormRequests para validar que las 8 fotos del incidente estén presentes.
- **Notificaciones**: Integración con Firebase Cloud Messaging (FCM) para alertas push.
- **PDF**: Librería `dompdf` o `snappy` para generar el reporte de incidente.
