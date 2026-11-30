# TransTurkish

Aplicación móvil educativa para aprender turco mediante vocabulario, traducción y actividades interactivas. Proyecto académico de Desarrollo de Aplicaciones Móviles (DSY1105), Duoc UC.

**Integrantes:** Joaquín Hoces y Alonso Payacán.

## Funcionalidades

- Registro validado, inicio de sesión obligatorio, recuperación y cierre de sesión.
- Diccionario conectado al microservicio: consulta, creación, edición y eliminación de palabras.
- Minijuego con vocabulario remoto o local, puntaje y resultados.
- Traducción español–turco y turco–español mediante MyMemory.
- Perfil personalizado con cámara y galería, almacenamiento privado de fotografías por usuario.
- Preferencias persistentes, modo claro/oscuro y navegación con Jetpack Compose.

El minijuego local puede utilizarse sin conexión después de autenticar al usuario. Al abrir nuevamente la aplicación, la recuperación de sesión requiere validar el token contra el servidor.

## Arquitectura y tecnologías

Kotlin, Jetpack Compose, Material 3, Navigation Compose, MVVM, ViewModel, StateFlow, corrutinas, DataStore, Retrofit, Gson, Activity Result API y FileProvider.

Flujo: Compose → ViewModel → Repository → Retrofit → Spring Boot → Spring Data JPA → H2.

- `ui`: pantallas, componentes, tema y navegación.
- `viewmodel`: estado y lógica de presentación.
- `model`: modelos y reglas de negocio.
- `repository`: acceso a servicios remotos.
- `data`: modelos de API, Retrofit y persistencia local.

La API externa MyMemory (`https://api.mymemory.translated.net/`, `GET /get`) es independiente del microservicio propio.

## Microservicio y despliegue

Repositorio: https://github.com/Alonso28-py/transturkish-backend

Servidor Railway: https://transturkish-backend-production.up.railway.app

| Método | Ruta | Función |
|---|---|---|
| GET | `/api/palabras` | Consultar vocabulario |
| POST | `/api/palabras` | Crear palabra |
| PUT | `/api/palabras/{id}` | Actualizar palabra |
| DELETE | `/api/palabras/{id}` | Eliminar palabra |
| POST | `/api/usuarios/registro` | Registrar cuenta |
| POST | `/api/auth/login` | Autenticar |
| GET | `/api/usuarios/me` | Consultar perfil |
| POST | `/api/auth/logout` | Cerrar sesión |

El entorno remoto usa HTTPS, H2 persistente y cuentas ficticias autorizadas para la demostración. Las escrituras del diccionario requieren token Bearer válido; el endpoint de lectura permanece público. El acceso a las pantallas de la aplicación requiere autenticación. No constituye una publicación comercial abierta.

## Ejecución

Clonar ambos repositorios y abrir Android en Android Studio. Usar el JDK y SDK compatibles con el proyecto. Para el backend local, ejecutar `./mvnw.cmd spring-boot:run` desde su repositorio. En Debug, el emulador utiliza `http://10.0.2.2:8080/`. Registrar una cuenta de prueba en el backend local y disponer de vocabulario suficiente para el minijuego.

El Release local utiliza `http://127.0.0.1:8080/` y requiere `adb reverse tcp:8080 tcp:8080` en un teléfono conectado por USB. El Release remoto se genera con la propiedad Gradle `ttBackendUrl`, usando la dirección HTTPS con barra final. Las instalaciones local y cloud tienen identificadores de aplicación distintos.

## Pruebas y cobertura

Resultados finales verificados el 29 de noviembre de 2026:

| Componente | Aprobadas | Fallos | Errores | Omitidas |
|---|---:|---:|---:|---:|
| Android (unitarias) | 112 | 0 | 0 | 0 |
| Spring Boot | 31 | 0 | 0 | 0 |
| Total | 143 | 0 | 0 | 0 |

Ejecutar `./gradlew.bat :app:testDebugUnitTest` y `./gradlew.bat :app:createDebugUnitTestCoverageReport`. Herramientas: Kotest, MockK, JUnit y JaCoCo. El informe se encuentra en `app/build/reports/coverage/test/debug/index.html`.

| Paquete | Cobertura de instrucciones | Líneas cubiertas / totales |
|---|---:|---:|
| ViewModel | 91% | 617/683 |
| Repository | 88% | 35/40 |
| Model | 99% | 83/83 |
| Data Model | 82% | 31/31 |
| Data Remote | 52% | 12/24 |
| Data | 0% | 0/70 |

Cobertura ponderada de líneas: 766/837 = **91,52%** para ViewModel, Repository, Model y Data Model; incluyendo Data y Data Remote: 778/931 = **83,57%**. Cobertura global de instrucciones: **18%**; cobertura global de líneas: 788/3053 = 25,81%. Las pruebas unitarias no cubren toda la interfaz ni reemplazan las pruebas en un dispositivo. Las pruebas instrumentadas requieren una cuenta de demostración y el backend local; no se incluyen en el total de 112.

Las pruebas verifican validaciones, generación de preguntas, repositorios, sesiones, traducción, estados y lógica de gestión de fotografías mediante dependencias simuladas. Se comprobó manualmente el APK remoto en un teléfono físico con datos móviles, según las pruebas de los integrantes.

## APK firmado

KeyStore privado con alias `transturkish`, clave RSA de 2048 bits. Credenciales mediante `TT_STORE_FILE`, `TT_STORE_PASSWORD` y `TT_KEY_PASSWORD` (no se versionan).

Con las variables de firma configuradas, ejecutar en PowerShell:

```powershell
.\gradlew.bat :app:assembleRelease "-PttBackendUrl=https://transturkish-backend-production.up.railway.app/" --no-configuration-cache
```

APK: `app/build/outputs/apk/release/app-release.apk`. Verificar con `apksigner verify --verbose --print-certs app-release.apk`. La evidencia final confirma firma válida APK Signature Scheme v2. El KeyStore y sus contraseñas se mantienen fuera de GitHub.

## Evidencias

- [Pruebas Android](docs/evidencias/pruebas-android.txt)
- [Pruebas backend](docs/evidencias/pruebas-backend.txt)
- [Cobertura JaCoCo](docs/evidencias/cobertura.txt)
- [Verificación de firma](docs/evidencias/verificacion-firma.txt)

## Colaboración y próximas mejoras

Joaquín: interfaz, navegación, integración móvil, autenticación, finalización del backend, pruebas, firma y documentación. Alonso: desarrollo inicial del microservicio y vocabulario, cámara, galería y gestión de fotografías. El historial de ramas y commits conserva las contribuciones realizadas; no se atribuyen commits inexistentes.

Posibles mejoras para el EFT: niveles, pronunciación, progreso individual, categorías de vocabulario y seguridad de cuentas reforzada.
