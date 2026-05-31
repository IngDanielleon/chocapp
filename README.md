# ChocApp — Android Client

> Aplicación móvil Android para gestión inteligente de accidentes de tráfico en Colombia.  
> Registro de incidentes con GPS, captura de evidencia fotográfica, generación de reportes PDF y gestión documental vehicular.

---

## Índice

1. [Descripción](#descripción)
2. [Tecnologías](#tecnologías)
3. [Arquitectura](#arquitectura)
4. [Estructura del Proyecto](#estructura-del-proyecto)
5. [Configuración y Build](#configuración-y-build)
6. [Navegación y Pantallas](#navegación-y-pantallas)
7. [ViewModels y Estado](#viewmodels-y-estado)
8. [Modelos de Dominio](#modelos-de-dominio)
9. [API REST — 35 Endpoints](#api-rest--35-endpoints)
10. [Permisos](#permisos)
11. [Persistencia y Sesión](#persistencia-y-sesión)
12. [Inyección de Dependencias](#inyección-de-dependencias)

---

## Descripción

ChocApp permite a conductores colombianos:

- **Registrar accidentes** con ubicación GPS automática, fotos de 11 ángulos del vehículo y contexto (clima, estado de vía, descripción).
- **Generar reportes PDF** oficiales listos para enviar a aseguradoras.
- **Gestionar documentos** vehiculares (SOAT, Tecnomecánica, Licencia) con alertas de vencimiento.
- **Historial de mantenimientos** por vehículo.
- **Acceder a soporte de emergencia** con contactos y talleres cercanos georreferenciados.
- **Recibir notificaciones push** sobre actualizaciones de incidentes y vencimiento de documentos.

| | |
|---|---|
| **Plataforma** | Android 12+ (minSdk 31) |
| **Target** | Android 15 (targetSdk 36) |
| **Lenguaje** | Kotlin 2.2.10 |
| **UI** | Jetpack Compose + Material 3 |
| **Versión** | 1.0 (versionCode 1) |
| **applicationId** | `com.unab.chocapp` |

---

## Tecnologías

| Categoría | Librería | Versión |
|---|---|---|
| **UI** | Jetpack Compose BOM | 2026.02.01 |
| **UI** | Material 3 | (BOM) |
| **UI** | Material Icons Extended | (BOM) |
| **Navegación** | Navigation Compose | 2.8.7 |
| **ViewModel** | Lifecycle ViewModel Compose | 2.10.0 |
| **Red** | Retrofit 2 | 2.11.0 |
| **Red** | OkHttp 3 | 4.12.0 |
| **Serialización** | Gson Converter | 2.11.0 |
| **Imágenes** | Coil Compose | 2.7.0 |
| **Persistencia** | DataStore Preferences | 1.1.1 |
| **Concurrencia** | Coroutines Android | 1.8.1 |
| **Cámara** | CameraX (core/camera2/lifecycle/view/extensions) | 1.4.1 |
| **Ubicación GPS** | Play Services Location | 21.3.0 |
| **DI** | Manual (AppModule singleton) | — |
| **Build** | Android Gradle Plugin | 9.2.1 |

---

## Arquitectura

El proyecto implementa **Clean Architecture** con **MVVM** en la capa de presentación y **Repository Pattern** en la capa de datos.

```
┌──────────────────────────────────────────────────────────┐
│                 CAPA DE PRESENTACIÓN                     │
│          Screens (Compose) ◄──► ViewModels               │
│              UiState (StateFlow) + Events                 │
└────────────────────────┬─────────────────────────────────┘
                         │  Use Cases
┌────────────────────────▼─────────────────────────────────┐
│                   CAPA DE DOMINIO                        │
│     Use Cases  ◄──  Repository Interfaces  ──►  Models   │
└────────────────────────┬─────────────────────────────────┘
                         │  Repository Impls
┌────────────────────────▼─────────────────────────────────┐
│                   CAPA DE DATOS                          │
│   ChocAppApi (Retrofit)  +  TokenStore (DataStore)       │
│          RetrofitClient  +  AuthInterceptor              │
└────────────────────────┬─────────────────────────────────┘
                         │  HTTPS
┌────────────────────────▼─────────────────────────────────┐
│         chocapp.reddantechnology.com/api/v1/             │
└──────────────────────────────────────────────────────────┘
```

### Principios aplicados

- **SOLID** — Interfaces de repositorio en dominio, implementaciones en datos.
- **Unidirectional Data Flow** — ViewModels exponen `StateFlow<UiState>` de solo lectura + `SharedFlow<Event>` para eventos puntuales.
- **Sealed classes** — `Resource<T>` (Success / Error / Loading) para resultados de API.
- **Single source of truth** — Estado centralizado en ViewModels, pantallas reactivas.

---

## Estructura del Proyecto

```
app/src/main/java/com/unab/chocapp/
│
├── ChocApp.kt                          # Application class — inicializa AppModule
├── MainActivity.kt                     # Entry point — NavHost con animaciones de slide
│
├── di/
│   └── AppModule.kt                    # Inyección de dependencias manual (singleton)
│
├── data/
│   ├── local/
│   │   └── TokenStore.kt               # Persistencia del token JWT con DataStore
│   ├── remote/
│   │   ├── ChocAppApi.kt               # Interfaz Retrofit con 35 endpoints
│   │   ├── RetrofitClient.kt           # Fábrica Retrofit + OkHttp + Gson
│   │   ├── interceptor/
│   │   │   └── AuthInterceptor.kt      # Inyecta Bearer token en cada request
│   │   └── dto/
│   │       ├── ApiResponse.kt          # Wrapper genérico + safeApiCall + Resource<T>
│   │       └── request/
│   │           ├── AuthRequests.kt
│   │           ├── IncidentRequests.kt
│   │           ├── MaintenanceRequests.kt
│   │           └── DocumentRequests.kt
│   └── repository/
│       ├── AuthRepositoryImpl.kt
│       ├── VehicleRepositoryImpl.kt
│       ├── IncidentRepositoryImpl.kt
│       ├── DocumentRepositoryImpl.kt
│       ├── MaintenanceRepositoryImpl.kt
│       ├── NotificationRepositoryImpl.kt
│       └── SupportRepositoryImpl.kt
│
├── domain/
│   ├── model/                          # Data classes inmutables — entidades de negocio
│   │   ├── User.kt                     # User, AuthData, IdType
│   │   ├── Vehicle.kt                  # Vehicle, VehicleType, insuranceStatus (ext.)
│   │   ├── Incident.kt                 # Incident, IncidentDraft, enums clima/vía
│   │   ├── IncidentPhoto.kt            # IncidentPhoto, PhotoAngle, PhotoSelection, PhotoHotspot, PHOTO_HOTSPOTS
│   │   ├── Document.kt                 # Document, DocumentType, DocumentStatus
│   │   ├── MaintenanceRecord.kt        # MaintenanceRecord, MaintenanceType
│   │   ├── Notification.kt             # AppNotification, NotificationType
│   │   ├── ThirdParty.kt               # ThirdParty, PartyType
│   │   └── Support.kt                  # EmergencyContact, Workshop
│   ├── repository/                     # Interfaces (contratos)
│   │   ├── AuthRepository.kt
│   │   ├── VehicleRepository.kt
│   │   ├── IncidentRepository.kt
│   │   ├── DocumentRepository.kt
│   │   ├── MaintenanceRepository.kt
│   │   ├── NotificationRepository.kt
│   │   └── SupportRepository.kt
│   └── usecase/
│       ├── GetVehiclesUseCase.kt
│       ├── auth/
│       │   ├── LoginUseCase.kt
│       │   ├── RegisterUseCase.kt
│       │   └── LogoutUseCase.kt
│       └── incident/
│           ├── CreateIncidentUseCase.kt
│           └── GetIncidentsUseCase.kt
│
├── ui/
│   ├── screens/                        # 17 pantallas Compose
│   │   ├── SplashScreen.kt
│   │   ├── LoginScreen.kt
│   │   ├── CreateAccountScreen.kt
│   │   ├── OnboardingScreen.kt
│   │   ├── MainScreen.kt               # Shell con BottomNavBar
│   │   ├── DashboardScreen.kt
│   │   ├── MyCrashesScreen.kt
│   │   ├── RegisterAccidentContextScreen.kt
│   │   ├── RegisterAccidentPhotosScreen.kt
│   │   ├── ReportPreviewScreen.kt
│   │   ├── DocumentsScreen.kt
│   │   ├── DocumentDetailScreen.kt
│   │   ├── MaintenanceHistoryScreen.kt
│   │   ├── ProfileScreen.kt
│   │   ├── NotificationsScreen.kt
│   │   ├── IncidentDetailScreen.kt
│   │   └── EmergencySupportScreen.kt
│   ├── viewmodel/
│   │   ├── AuthViewModel.kt
│   │   ├── DashboardViewModel.kt
│   │   └── IncidentViewModel.kt
│   ├── theme/
│   │   ├── Color.kt
│   │   ├── Type.kt
│   │   ├── Shape.kt
│   │   └── Theme.kt
│   └── components/
│       └── ChocComponents.kt           # Componentes reutilizables (ChocButton, StatusBadge, etc.)
│
└── util/
    ├── Screen.kt                       # Rutas de navegación (sealed class)
    └── MultipartExtensions.kt          # Extensiones toRequestBody / toMultipartPart
```

---

## Configuración y Build

### Requisitos

- Android Studio Meerkat (2024.3) o superior
- JDK 11
- Android SDK 36
- Kotlin 2.2.10

### Clonar y compilar

```bash
git clone https://github.com/reddantechnology/chocapp-android.git
cd chocapp-android
./gradlew assembleDebug
```

### Variantes de build

| Variante | URL API | Logs HTTP | Minificación |
|---|---|---|---|
| `debug` | `https://chocapp.reddantechnology.com/api/v1/` | `BODY` completo | No |
| `release` | `https://chocapp.reddantechnology.com/api/v1/` | `NONE` | Sí (R8 + ProGuard) |

### Acceder a la URL en código

```kotlin
// build.gradle.kts genera BuildConfig automáticamente
RetrofitClient.create(baseUrl = BuildConfig.API_BASE_URL)
```

### Configuración Retrofit

| Parámetro | Valor |
|---|---|
| Serialización | Gson — `LOWER_CASE_WITH_UNDERSCORES` (camelCase ↔ snake_case) |
| Timeout conexión | 30 s |
| Timeout lectura | 60 s |
| Timeout escritura | 120 s (subida de fotos) |
| Autenticación | `Authorization: Bearer {token}` vía `AuthInterceptor` |

---

## Navegación y Pantallas

El grafo de navegación usa **Jetpack Navigation Compose** con animaciones de slide horizontal y fade.

```
Splash
  └── (token inválido) ──► Login ──► CreateAccount
  └── (token válido)   ──► MainShell
                              ├── Dashboard (tab Inicio)
                              │     └── FAB (+) ──► RegisterAccidentContext
                              │                        └── RegisterAccidentPhotos
                              │                                └── ReportPreview
                              ├── MyCrashes (tab Mis Choques)
                              │     └── IncidentDetail
                              ├── Documents (tab Documentos)
                              │     └── DocumentDetail
                              └── Profile (tab Perfil)

Dashboard también navega a:
  ├── EmergencySupport
  ├── MaintenanceHistory
  └── Notifications
```

### Rutas (`util/Screen.kt`)

| Constante | Ruta | Pantalla |
|---|---|---|
| `Screen.Splash` | `splash` | Branding + verificación de sesión |
| `Screen.Login` | `login` | Autenticación email/contraseña |
| `Screen.CreateAccount` | `create_account` | Registro con datos personales |
| `Screen.Onboarding` | `onboarding` | Tutorial introductorio |
| `Screen.Dashboard` | `dashboard` | Inicio — vehículos e incidentes recientes |
| `Screen.MyCrashes` | `my_crashes` | Listado de mis incidentes |
| `Screen.RegisterAccidentContext` | `register_accident_context` | Paso 1/4 — ubicación GPS + contexto |
| `Screen.RegisterAccidentPhotos` | `register_accident_photos` | Paso 2/4 — diagrama de auto + fotos |
| `Screen.ReportPreview` | `report_preview` | Paso 3/4 — previsualización + envío |
| `Screen.Documents` | `documents` | Documentos vehiculares |
| `Screen.DocumentDetail` | `document_detail` | Detalle de documento |
| `Screen.MaintenanceHistory` | `maintenance_history` | Historial de mantenimientos |
| `Screen.Profile` | `profile` | Perfil y cierre de sesión |
| `Screen.Notifications` | `notifications` | Centro de notificaciones |
| `Screen.IncidentDetail` | `incident_detail` | Detalle completo de incidente |
| `Screen.EmergencySupport` | `emergency_support` | Emergencias y talleres cercanos |

---

## ViewModels y Estado

### AuthViewModel

```kotlin
data class AuthUiState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val isLoggedIn: Boolean = false,
    val error: String? = null,
    val fieldErrors: Map<String, String> = emptyMap(),  // errores por campo (API 422)
    val successMessage: String? = null
)
```

| Función | Descripción |
|---|---|
| `login(email, password)` | Autentica y persiste token |
| `register(name, email, password, idType, idNumber, phoneNumber, profilePicUri?)` | Registro con foto opcional |
| `logout()` | Llama `POST auth/logout`, limpia DataStore, resetea estado |
| `clearError()` | Limpia mensaje de error |

---

### DashboardViewModel

```kotlin
data class DashboardUiState(
    val vehicles: List<Vehicle> = emptyList(),
    val recentIncidents: List<Incident> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
```

| Función | Descripción |
|---|---|
| `loadAll()` | Carga vehículos e incidentes recientes en paralelo |

---

### IncidentViewModel

```kotlin
data class IncidentUiState(
    val draft: IncidentDraft = IncidentDraft(),   // borrador en memoria
    val incidents: List<Incident> = emptyList(),
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val isLoadingPdf: Boolean = false,
    val error: String? = null,
    val submitSuccess: Boolean = false
)

sealed class IncidentEvent {
    data class OpenPdf(val uri: Uri) : IncidentEvent()
    data class ShowError(val message: String) : IncidentEvent()
    data object SubmitSuccess : IncidentEvent()
}
```

| Función | Descripción |
|---|---|
| `selectVehicle(vehicleId)` | Asigna vehículo al borrador |
| `updateContext(...)` | Actualiza ubicación GPS, fecha/hora, clima y estado de vía |
| `addPhoto(uri, angle)` | Agrega foto (reemplaza si el ángulo ya existe) |
| `removePhoto(angle)` | Elimina foto de un ángulo |
| `createCameraImageUri()` | Crea Uri en MediaStore para la cámara nativa |
| `submitIncident()` | Valida (mínimo 4 fotos) y envía a API |
| `loadIncidents(status?)` | Carga listado con filtro opcional de estado |
| `exportPdf(incidentId, body)` | Guarda PDF en `Downloads/` y emite `OpenPdf` |
| `clearError()` | Limpia error |

Los eventos se consumen con `LaunchedEffect`:

```kotlin
LaunchedEffect(Unit) {
    incidentViewModel.events.collect { event ->
        when (event) {
            is IncidentEvent.SubmitSuccess -> onSubmitSuccess()
            is IncidentEvent.ShowError     -> snackbarState.showSnackbar(event.message)
            is IncidentEvent.OpenPdf       -> openPdfIntent(event.uri)
        }
    }
}
```

---

## Modelos de Dominio

### User

```kotlin
data class User(
    val id: String,
    val name: String,
    val email: String,
    val phoneNumber: String,
    val idType: IdType,           // CC | CE | PPT | PASAPORTE
    val idNumber: String,
    val profilePicUrl: String? = null,
    val termsAccepted: Boolean = false
)
data class AuthData(val user: User, val token: String)
```

### Vehicle

```kotlin
data class Vehicle(
    val id: String,
    val plate: String,
    val brand: String,
    val model: String,
    val year: Int,
    val color: String,
    val type: VehicleType,        // AUTOMOVIL | MOTOCICLETA
    val photoUrl: String? = null,
    val documents: List<Document> = emptyList()
)

// Propiedad de extensión calculada
val Vehicle.insuranceStatus: DocumentStatus   // derivada del SOAT más reciente
```

### Incident / IncidentDraft

```kotlin
data class IncidentDraft(
    val vehicleId: String,
    val description: String,
    val incidentDate: String,       // "YYYY-MM-DD"
    val incidentTime: String,       // "HH:mm"
    val locationAddress: String,
    val latitude: Double?,
    val longitude: Double?,
    val weatherCondition: WeatherCondition,   // SOLEADO | LLUVIOSO | NUBLADO | NOCHE
    val roadCondition: RoadCondition,         // BUEN_ESTADO | HUMEDO | HUECOS | DERRUMBE
    val policeReportNumber: String?,
    val photoSelections: List<PhotoSelection>
)
```

### PhotoAngle (11 ángulos aceptados por API)

```kotlin
enum class PhotoAngle {
    FRONT, FRONT_LEFT, FRONT_RIGHT,   // Obligatorios
    LEFT, RIGHT,                       // Laterales (opcionales)
    REAR_LEFT, REAR_RIGHT,             // Esquinas traseras (opcionales)
    REAR,                              // Obligatorio
    INTERIOR, ODOMETER, EXTRA          // Adicionales (opcionales)
}
```

**Requeridos para envío:** `FRONT`, `FRONT_LEFT`, `FRONT_RIGHT`, `REAR` + 1 adicional (mínimo 4 fotos totales).

### Document

```kotlin
data class Document(
    val type: DocumentType,     // SOAT | TECNOMECANICA | LICENCIA
    val documentNumber: String,
    val expiryDate: String,     // "YYYY-MM-DD"
    val status: DocumentStatus, // VIGENTE | VENCE_PRONTO | VENCIDO
    val daysRemaining: Int,
    val pdfUrl: String?
)
```

### Enums de estado

```kotlin
enum class IncidentStatus  { BORRADOR, REPORTADO, EN_REVISION, FINALIZADO }
enum class NotificationType { INCIDENT_UPDATE, DOCUMENT_EXPIRING, MAINTENANCE_REMINDER, ALERT, INFO }
enum class MaintenanceType  { ACEITE, FRENOS, LLANTAS, BATERIA, FILTROS, SUSPENSION, REVISION_GENERAL, OTRO }
enum class PartyType        { VEHICULO, PEATON, CICLISTA }
```

---

## API REST — 35 Endpoints

**Base URL:** `https://chocapp.reddantechnology.com/api/v1/`

**Autenticación:** `Authorization: Bearer {jwt_token}` (todos excepto login/register/forgot-password)

**Respuesta estándar:**
```json
{
  "success": true,
  "message": "OK",
  "data": { ... },
  "errors": null,
  "meta": { "currentPage": 1, "lastPage": 3, "perPage": 15, "total": 42 }
}
```

---

### Auth

| # | Método | Endpoint | Body / Params | Respuesta |
|---|--------|----------|---------------|-----------|
| 1 | `POST` | `auth/register` | Multipart: `name`, `email`, `password`, `password_confirmation`, `id_type`, `id_number`, `phone_number`, `terms_accepted`, `profile_pic?` | `AuthData` |
| 2 | `POST` | `auth/login` | JSON: `{ email, password }` | `AuthData` |
| 3 | `POST` | `auth/social` | JSON: `{ provider, token }` | `AuthData` |
| 4 | `POST` | `auth/logout` | — | `Unit` |
| 5 | `GET` | `auth/me` | — | `User` |
| 6 | `PUT` | `auth/profile` | Multipart: campos editables + `profile_pic?` | `User` |
| 7 | `POST` | `auth/password/forgot` | JSON: `{ email }` | `Unit` |
| 8 | `POST` | `auth/password/reset` | JSON: `{ token, email, password, password_confirmation }` | `Unit` |

---

### Vehículos

| # | Método | Endpoint | Body / Params | Respuesta |
|---|--------|----------|---------------|-----------|
| 9 | `GET` | `vehicles` | — | `List<Vehicle>` |
| 10 | `POST` | `vehicles` | Multipart: `plate`, `brand`, `model`, `year`, `color`, `type`, `photo?` | `Vehicle` |
| 11 | `GET` | `vehicles/{id}` | — | `Vehicle` |
| 12 | `PUT` | `vehicles/{id}` | Multipart: campos actualizables + `photo?` | `Vehicle` |
| 13 | `DELETE` | `vehicles/{id}` | — | `Unit` |

---

### Documentos

| # | Método | Endpoint | Body / Params | Respuesta |
|---|--------|----------|---------------|-----------|
| 14 | `GET` | `vehicles/{vehicleId}/documents` | — | `List<Document>` |
| 15 | `POST` | `vehicles/{vehicleId}/documents` | Multipart: `type`, `document_number`, `expiry_date`, `issue_date?`, `notes?`, `pdf_file?` | `Document` |
| 16 | `DELETE` | `vehicles/{vehicleId}/documents/{docId}` | — | `Unit` |

---

### Incidentes

| # | Método | Endpoint | Body / Params | Respuesta |
|---|--------|----------|---------------|-----------|
| 17 | `GET` | `incidents` | Query: `status?`, `from?`, `to?`, `page`, `per_page` | `List<Incident>` |
| 18 | `POST` | `incidents` | Multipart: campos del incidente + `photos[N][file]` + `photos[N][angle]` | `Incident` |
| 19 | `GET` | `incidents/{id}` | — | `Incident` |
| 20 | `PUT` | `incidents/{id}` | JSON: campos actualizables | `Incident` |
| 21 | `DELETE` | `incidents/{id}` | — | `Unit` |
| 22 | `GET` | `incidents/{id}/export-pdf` | — | `ResponseBody` (stream binario, no envuelto en ApiResponse) |
| 23 | `POST` | `incidents/{id}/photos` | Multipart: lista de fotos con ángulo | `Unit` |
| 24 | `DELETE` | `incidents/{id}/photos/{photoId}` | — | `Unit` |
| 25 | `POST` | `incidents/{id}/third-parties` | JSON: datos del tercero involucrado | `ThirdParty` |

> **Nota:** El endpoint `export-pdf` usa `@Streaming` y retorna `ResponseBody` directamente. Se guarda en `Downloads/` via MediaStore.

---

### Mantenimiento

| # | Método | Endpoint | Body / Params | Respuesta |
|---|--------|----------|---------------|-----------|
| 26 | `GET` | `vehicles/{vehicleId}/maintenance` | — | `List<MaintenanceRecord>` |
| 27 | `POST` | `vehicles/{vehicleId}/maintenance` | JSON: `type`, `maintenance_date`, `cost?`, `workshop_name?`, `current_mileage?`, `notes?`, `next_date?`, `next_mileage?` | `MaintenanceRecord` |
| 28 | `PUT` | `vehicles/{vehicleId}/maintenance/{recordId}` | JSON: mismos campos | `MaintenanceRecord` |
| 29 | `DELETE` | `vehicles/{vehicleId}/maintenance/{recordId}` | — | `Unit` |

---

### Notificaciones

| # | Método | Endpoint | Body / Params | Respuesta |
|---|--------|----------|---------------|-----------|
| 30 | `GET` | `notifications` | Query: `unread_only?`, `page`, `per_page` | `List<AppNotification>` |
| 31 | `PATCH` | `notifications/read-all` | — | `Unit` |
| 32 | `PATCH` | `notifications/{id}/read` | — | `Unit` |
| 33 | `DELETE` | `notifications/{id}` | — | `Unit` |

---

### Soporte

| # | Método | Endpoint | Body / Params | Respuesta |
|---|--------|----------|---------------|-----------|
| 34 | `GET` | `support/emergency-contacts` | — | `List<EmergencyContact>` |
| 35 | `GET` | `support/workshops` | Query: `latitude`, `longitude`, `radius_km` (default 10) | `List<Workshop>` |

---

## Permisos

Declarados en `AndroidManifest.xml`:

| Permiso | Propósito | Restricción de SDK |
|---|---|---|
| `INTERNET` | Comunicación con API REST | — |
| `CAMERA` | Captura de fotos del incidente | — |
| `READ_MEDIA_IMAGES` | Selección de fotos desde galería (API 33+) | — |
| `READ_EXTERNAL_STORAGE` | Lectura de almacenamiento (API ≤ 32) | `maxSdkVersion="32"` |
| `WRITE_EXTERNAL_STORAGE` | Escritura de archivos (API ≤ 28) | `maxSdkVersion="28"` |
| `ACCESS_FINE_LOCATION` | Coordenadas GPS precisas del accidente | — |
| `ACCESS_COARSE_LOCATION` | GPS aproximado (fallback) | — |
| `POST_NOTIFICATIONS` | Notificaciones push (API 33+) | — |

Los permisos en tiempo de ejecución se solicitan en el momento de uso:
- **Cámara** — al tocar un hotspot de foto.
- **Ubicación** — al abrir `RegisterAccidentContextScreen` (usa `FusedLocationProviderClient`).

---

## Persistencia y Sesión

### TokenStore (DataStore Preferences)

```kotlin
interface TokenStore {
    suspend fun save(token: String)
    suspend fun getToken(): String?
    suspend fun clear()
    suspend fun saveUserId(userId: String)
    suspend fun getUserId(): String?
}
```

Almacena el JWT y el user ID en `DataStore` bajo el nombre de preferencias `chocapp_prefs`.

### Flujo de sesión

```
App start
  └── SplashScreen
        ├── tokenStore.getToken() != null  ──► main_shell (Dashboard)
        └── tokenStore.getToken() == null  ──► login
```

La verificación del token corre **en paralelo** con la animación del splash (`launch { }.join()`), sin agregar latencia visible.

### Autenticación de requests

`AuthInterceptor` inyecta el token en cada llamada:

```
Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...
```

---

## Inyección de Dependencias

El proyecto usa **DI manual** sin Hilt. `AppModule` es un singleton inicializado en `ChocApp.onCreate()`.

```kotlin
class AppModule(context: Context) {
    // Persistencia
    val tokenStore: TokenStore = TokenStoreImpl(context.applicationContext)

    // Red
    val api: ChocAppApi = RetrofitClient.create { tokenStore.getToken() }

    // Repositorios
    val authRepository: AuthRepository = AuthRepositoryImpl(api, tokenStore, context)
    val vehicleRepository: VehicleRepository = VehicleRepositoryImpl(api, context)
    val incidentRepository: IncidentRepository = IncidentRepositoryImpl(api, context)
    val documentRepository: DocumentRepository = DocumentRepositoryImpl(api, context)
    val maintenanceRepository: MaintenanceRepository = MaintenanceRepositoryImpl(api)
    val notificationRepository: NotificationRepository = NotificationRepositoryImpl(api)
    val supportRepository: SupportRepository = SupportRepositoryImpl(api)

    // Use Cases
    val loginUseCase          = LoginUseCase(authRepository)
    val registerUseCase       = RegisterUseCase(authRepository)
    val logoutUseCase         = LogoutUseCase(authRepository)
    val getVehiclesUseCase    = GetVehiclesUseCase(vehicleRepository)
    val getIncidentsUseCase   = GetIncidentsUseCase(incidentRepository)
    val createIncidentUseCase = CreateIncidentUseCase(incidentRepository)
}
```

Los ViewModels reciben sus dependencias a través de `ViewModelProvider.Factory` internos:

```kotlin
// En ChocAppNavHost (MainActivity.kt)
val authViewModel = viewModel(factory = AuthViewModel.Factory(
    module.loginUseCase, module.registerUseCase, module.logoutUseCase
))
val dashboardViewModel = viewModel(factory = DashboardViewModel.Factory(
    module.getVehiclesUseCase, module.getIncidentsUseCase
))
val incidentViewModel = viewModel(factory = IncidentViewModel.Factory(
    module.createIncidentUseCase, module.getIncidentsUseCase, context
))
```

---

## Flujo de Registro de Incidente

```
Paso 1 — RegisterAccidentContextScreen
  ├── GPS automático (FusedLocationProviderClient → lastLocation → getCurrentLocation)
  ├── Selector de vehículo (si hay vehículos cargados)
  ├── Clima predominante (chip selector)
  ├── Estado de la vía (chip selector)
  └── Descripción (mínimo 10 caracteres)

Paso 2 — RegisterAccidentPhotosScreen
  ├── Diagrama top-down del auto (Canvas Compose)
  ├── 8 hotspots de cámara en bordes del diagrama
  │     ├── Requeridos (rojo): Frente, Frontal Izq, Frontal Der, Trasero
  │     └── Opcionales (gris): Lateral Izq/Der, Trasero Izq/Der
  ├── 3 fotos adicionales: Interior, Odómetro, Extra
  └── Progreso — mínimo 4 fotos para avanzar

Paso 3 — ReportPreviewScreen
  ├── Previsualización del reporte PDF
  ├── Botón "Enviar a aseguradora" → incidentViewModel.submitIncident()
  │     ├── isSubmitting = true → CircularProgressIndicator
  │     ├── SubmitSuccess → Snackbar + navegar a Dashboard
  │     └── ShowError → Snackbar con mensaje de error
  └── Botones secundarios: Descargar, WhatsApp, Editar
```

---

*Desarrollado por UNAB — Universidad Autónoma de Bucaramanga*  
*Versión 1.0 — Mayo 2026*
