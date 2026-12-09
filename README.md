# Gestión de Solicitudes TI

Aplicación móvil Android (Kotlin + Jetpack Compose + Material 3) para registrar, asignar y hacer seguimiento de las solicitudes de clientes de una pequeña empresa de servicios informáticos (caso *"Gestión móvil y seguimiento de solicitudes de clientes"*).
Asignatura **DSY1105 – Desarrollo de Aplicaciones Móviles** · Evaluación Final Transversal.

## 1. Integrantes
| Nombre | GitHub | Aporte principal |
|---|---|---|
| Igor Rojas | `igorojas` | Gestión de solicitudes, panel de administración y técnico, WhatsApp simulado, API externa, pruebas |
| Benatha Louime Louime | `belouime-blip` | Perfiles, solicitudes con fotos y QR, catálogo Retrofit, avisos, galería, biometría |

## 2. Funcionalidades

**4 perfiles con privilegios diferenciados** (cada uno llega a su propio inicio tras el login):
- **Cliente:** crea solicitudes (título, descripción, categoría, servicio y foto/imagen), guarda borradores, ve solo las suyas, comparte la referencia por WhatsApp (simulado), responde información pedida, confirma la resolución o pide reapertura.
- **Administrador:** ve todas las solicitudes, clasifica (categoría y prioridad), asigna o reasigna técnico, cambia el estado y cancela con motivo. Los cambios se preparan y se aplican con **Guardar cambios + confirmación**. Tiene un resumen por estado, prioridad, responsable y atrasadas.
- **Técnico:** ve solo sus solicitudes asignadas y registra avances, fotos de evidencia y la solución (Asignada → En proceso → Resuelta).
- **Supervisor:** perfil de **solo lectura**: ve todas las solicitudes, indicadores e historial completo (incluidos los comentarios internos), sin poder modificar.

**Generales**
- Inicio de sesión (correo + clave o biometría), **registro**, **recuperación de contraseña** (código de 6 dígitos enviado como notificación local, simulado) y **modificación de perfil**.
- Formularios validados **por campo** desde el ViewModel, con borde rojo, ícono de error y mensaje.
- Historial con trazabilidad: fecha, usuario, perfil, acción y estado anterior → nuevo.
- Filtros por estado, prioridad, categoría, cliente, responsable y "atrasadas" (según el plazo de la prioridad).
- Animaciones: transiciones entre pantallas, mensajes y campos que aparecen con animación, loader animado, reordenamiento animado de la lista y color de estado animado.
- Persistencia local con **Room** (solicitudes, historial, usuarios, escaneos QR): la app funciona sin internet.
- Recursos nativos: **cámara** (FileProvider), **lector QR** (CameraX + ML Kit), **notificaciones locales**, **biometría** y galería con validación de formato y tamaño (JPG/PNG/WEBP ≤ 5 MB).
- Consumo de API externa con **Retrofit**.

## 3. Endpoints

### 3.1 API externa (Retrofit) – DummyJSON
- Base URL: `https://dummyjson.com/`
- `GET products/category/{categoria}?select=title,brand,category,price,description,thumbnail`, con `categoria` = `laptops`, `smartphones` y `tablets`.
- Se muestra en la pantalla **"Equipos con soporte"** (perfil cliente): los activos tecnológicos que atiende la empresa.
- Código: `data/remote/ApiService.kt`, `data/remote/RetrofitInstance.kt`, `data/repository/EquipoRepository.kt`, `viewmodel/CatalogoViewModel.kt`.

### 3.2 Microservicio propio
Por indicación del docente, esta entrega no incluye un microservicio Spring Boot. Toda la información propia se guarda en Room, y la capa `Repository` permite agregar un backend sin cambiar las pantallas.

## 4. Arquitectura (MVVM)
```
app/src/main/java/com/example/dsy1105_005d_2026/
├── data/local        Entidades, DAO y AppDatabase (Room)
├── data/remote       Retrofit: ApiService + RetrofitInstance
├── data/repository   AuthRepository, SolicitudRepository, EquipoRepository, QrRepository
├── data/model        Rol, Equipo, ...
├── viewmodel         Estado de cada pantalla (StateFlow / mutableStateOf) y validaciones
├── ui/...            Pantallas Compose, componentes y navegación (AppNavigation)
└── util              Reglas de negocio puras: SolicitudFlujo, Validaciones, WhatsAppSimulado, Notificador
```

## 5. Pasos para ejecutar
1. Clonar: `git clone https://github.com/belouime-blip/Caso_DSY1105_005D.git`
2. Abrir la carpeta raíz en **Android Studio** y esperar la sincronización de Gradle (JDK 17 o superior).
3. Ejecutar en un emulador o dispositivo Android con **Run ▶**.
4. Cuentas de prueba (datos ficticios, clave `123456`):
   - Cliente: `cliente@duoc.cl`
   - Administrador: `admin@duoc.cl`
   - Técnico: `tecnico@duoc.cl` · `tecnico2@duoc.cl`
   - Supervisor: `supervisor@duoc.cl`

### Pruebas
- Unitarias (Kotest + MockK): `./gradlew testDebugUnitTest`, en `app/src/test` (reglas de negocio, login, registro y usuarios, recuperación de contraseña, catálogo).
- Instrumentadas: `./gradlew connectedDebugAndroidTest` (requiere emulador), en `app/src/androidTest` (UI del catálogo, WhatsApp simulado, Room en memoria).

## 6. APK firmado y .jks
- **APK firmado:** [`apk/app-release.apk`](apk/app-release.apk)
- **Keystore:** [`keystore/app-release.jks`](keystore/app-release.jks) (alias `app`)
- **Configuración:** `keystore.properties` (raíz) + bloque `signingConfigs { release }` en `app/build.gradle.kts`, asignado a `buildTypes.release`.
- **Regenerar:** `./gradlew assembleRelease` → `app/build/outputs/apk/release/app-release.apk`. También desde Android Studio: *Build → Generate Signed App Bundle/APK → APK*.
- Keystore de prueba creado solo para este proyecto académico.

## 7. Planificación y trabajo en equipo
- Tablero Trello: <[AGREGAR ENLACE AL TABLERO](https://trello.com/invite/b/6b184b9186c501ef4703b53d/ATTI482490342cde611799b4e4723643821e6A96AA4C/dsy1105-gestion-de-solicitudes-ti-eft-2026)>
- Commits por integrante: <https://github.com/belouime-blip/Caso_DSY1105_005D/graphs/contributors>
