# TransTurkish

## Descripción

TransTurkish es una aplicación móvil educativa orientada al aprendizaje del idioma turco mediante actividades interactivas, vocabulario y traducción de textos.

## Integrantes

- Joaquín Hoces
- Alonso Payacán

## Tecnologías utilizadas

- Android Studio
- Kotlin
- Jetpack Compose
- Material 3
- MVVM
- ViewModel y StateFlow
- Navigation Compose
- Kotlin Coroutines
- DataStore Preferences
- Retrofit y Gson
- Spring Boot
- Spring Data JPA
- H2
- BCrypt
- MyMemory Translation API
- Kotest
- MockK
- JUnit
- JaCoCo
- Compose UI Test
- Git y GitHub

## Funcionalidades

### Inicio y navegación

- Identidad visual morada y blanca.
- Navegación entre las pantallas.
- Acceso a las funcionalidades principales.

### Minijuego

- Modalidad conectada al servidor.
- Modalidad sin conexión.
- Preguntas y alternativas aleatorias.
- Puntaje y porcentaje de aciertos.
- Animaciones y resultados de partida.

### Diccionario

- Consulta de vocabulario.
- Creación de palabras.
- Edición de palabras.
- Eliminación con confirmación.
- Validaciones y manejo de errores.

### Traductor

- Traducción del turco al español.
- Traducción del español al turco.
- Consumo de MyMemory Translation API.
- Validación de texto y manejo de errores.

### Registro y autenticación

- Formularios reactivos con validaciones.
- Registro mediante Spring Boot.
- Contraseñas protegidas mediante BCrypt.
- Autenticación mediante tokens.
- Recuperación y cierre de sesión.
- Persistencia de sesión mediante DataStore.

### Perfil

- Información del usuario autenticado.
- Captura de fotografías mediante cámara.
- Selección de imágenes desde galería.
- Persistencia de fotografías por usuario.
- Actualización y eliminación de fotografías.
- Uso de Activity Result API y FileProvider.

### Preferencias

- Modo claro y oscuro.
- Persistencia mediante DataStore.
- Animaciones de transición y confirmación.

## Arquitectura

La aplicación utiliza MVVM para separar la interfaz visual, la lógica y el acceso a datos.

Compose -> ViewModel -> Repository -> Retrofit -> API REST

StateFlow permite actualizar la interfaz de manera reactiva.

DataStore conserva las preferencias, las rutas de fotografías y los tokens de sesión.

Las fotografías se almacenan en el espacio privado de Android.

## Microservicio propio

El backend está desarrollado en Spring Boot y utiliza una base de datos H2.

Repositorio:

https://github.com/Alonso28-py/transturkish-backend

Rama de desarrollo:

feature/joaquin-finalizacion

### Endpoints

| Método | Endpoint | Descripción |
|---|---|---|
| GET | /api/palabras | Consultar vocabulario |
| POST | /api/palabras | Crear palabra |
| PUT | /api/palabras/{id} | Actualizar palabra |
| DELETE | /api/palabras/{id} | Eliminar palabra |
| POST | /api/usuarios/registro | Registrar usuario |
| POST | /api/auth/login | Iniciar sesión |
| GET | /api/usuarios/me | Consultar perfil |
| POST | /api/auth/logout | Cerrar sesión |

Los endpoints de perfil y cierre de sesión utilizan autorización Bearer.

## API externa

MyMemory Translation API:

https://api.mymemory.translated.net/

Endpoint: GET /get

Parámetros:

- q: texto que se desea traducir.
- langpair: idiomas de origen y destino.

El servicio requiere conexión a Internet.

## Ejecución local

### Backend Spring Boot

Clonar el repositorio del backend y seleccionar la rama de desarrollo indicada.

Ejecutar:

    .\mvnw.cmd spring-boot:run

Comprobar el servicio:

    http://localhost:8080/api/palabras

Para el minijuego conectado se recomienda disponer de diez palabras con traducciones diferentes.

### Android Debug

Abrir el proyecto en Android Studio y ejecutar desde el emulador.

Dirección del backend:

    http://10.0.2.2:8080/

### Android Release local

Mantener Spring Boot ejecutándose.

Conectar el dispositivo mediante ADB:

    adb reverse tcp:8080 tcp:8080

Instalar el APK firmado.

Dirección del backend:

    http://127.0.0.1:8080/

Las funcionalidades conectadas requieren que el microservicio esté disponible.

## Pruebas automatizadas

| Componente | Aprobadas | Fallos | Errores |
|---|---:|---:|---:|
| Android | 111 | 0 | 0 |
| Spring Boot | 25 | 0 | 0 |
| Total | 136 | 0 | 0 |

### Pruebas Android

    .\gradlew.bat :app:testDebugUnitTest

### Pruebas instrumentadas

    .\gradlew.bat :app:connectedDebugAndroidTest

### Pruebas Spring Boot

    .\mvnw.cmd test

Las pruebas comprueban validaciones, autenticación, navegación, repositorios, minijuego, sesiones, preferencias y gestión de fotografías.

Las pruebas del backend utilizan una base de datos temporal independiente de los datos de ejecución.

## Cobertura JaCoCo

| Paquete | Cobertura de instrucciones |
|---|---:|
| ViewModel | 91% |
| Repository | 86% |
| Model | 99% |
| Data Model | 82% |
| Data Remote | 43% |
| Data | 0% |

Cobertura ponderada de líneas:

- ViewModel, Repository, Model y Data Model: 91,68%.
- Incluyendo Data y Data Remote: 84,08%.

La cobertura global de instrucciones es 18%, incluyendo las pantallas y componentes visuales.

Las pruebas de persistencia con MockK verifican la lógica del ViewModel mediante dependencias simuladas.

Generar informe:

    .\gradlew.bat :app:createDebugUnitTestCoverageReport

Ubicación:

    app/build/reports/coverage/test/debug/index.html

## Firma digital

El APK Release utiliza una firma digital generada mediante un KeyStore.

- Archivo: transturkish-release.jks
- Alias: transturkish
- Algoritmo de clave: RSA
- Tamaño de clave: 2048 bits
- Esquema de firma verificado: APK Signature Scheme v2

La configuración se encuentra en app/build.gradle.kts.

Las credenciales de firma se reciben mediante variables de entorno:

- TT_STORE_FILE
- TT_STORE_PASSWORD
- TT_KEY_PASSWORD

Generar el APK con las variables de firma configuradas:

    .\gradlew.bat :app:assembleRelease --no-configuration-cache

Verificar la firma:

    apksigner verify --verbose --print-certs app-release.apk

El APK fue verificado correctamente.

Las contraseñas y las claves privadas no se publican en GitHub.

## Evidencias técnicas

- [Cobertura JaCoCo](docs/evidencias/cobertura.txt)
- [Pruebas Android](docs/evidencias/pruebas-android.txt)
- [Pruebas Spring Boot](docs/evidencias/pruebas-backend.txt)
- [Verificación criptográfica del APK](docs/evidencias/verificacion-firma.txt)

## Contenidos aplicados de la asignatura

| Guía | Contenido |
|---|---|
| 7 | MVVM y colaboración |
| 8 | Construcción visual con Compose |
| 9 | Adaptabilidad |
| 10 | Navegación |
| 11 | Formularios y validaciones |
| 12 | Animaciones y DataStore |
| 13 | Recursos nativos |
| 14 | Retrofit y API REST |
| 15 | Pruebas automatizadas |
| 3.3.1 | Generación de APK firmado |

## Distribución del trabajo

### Joaquín Hoces

- Diseño visual y navegación.
- Formularios y validaciones.
- Minijuego.
- Integración móvil de las API.
- Traductor externo.
- Autenticación y persistencia de sesión.
- Finalización del backend.
- Integración de funcionalidades.
- Pruebas y cobertura.
- Documentación técnica.
- Firma digital.

### Alonso Payacán

- Desarrollo inicial del microservicio Spring Boot.
- Base de datos H2.
- Endpoints iniciales de vocabulario.
- Cámara y galería.
- Persistencia y eliminación de fotografías.

## Control de versiones

Repositorio Android:

https://github.com/johoces-lgtm/transturkish

Ramas de desarrollo:

- main
- feature/joaquin-entrega3
- feature/alonso-entrega3

Las contribuciones de ambos integrantes se encuentran registradas mediante commits.

## Despliegue remoto

Se contempla Railway como mejora adicional para permitir la conexión al microservicio mediante HTTPS desde cualquier dispositivo con acceso a Internet.

El despliegue remoto se encuentra pendiente de implementación y verificación.