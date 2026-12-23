# ComposeMediaFeed

App Android de vídeos cortos hecha con Jetpack Compose. Funciona entera en el dispositivo: no hay servidor, y los likes, comentarios, guardados y vídeos grabados se conservan en local.

![Feed, perfil de creador, comentarios y publicación de un vídeo](docs/capturas.jpg)

## Qué incluye

- Feed vertical «Para ti» y «Siguiendo», con precarga de los vídeos vecinos, doble toque para dar me gusta y pausa.
- Comentarios, perfiles de creador, buscador y seguimiento.
- Grabación de clips de hasta un minuto con CameraX y publicación en el perfil propio.
- Perfil con vídeos publicados, guardados y marcados con me gusta.
- Tema claro, oscuro o del sistema, y ajustes de reproducción.

El inicio de sesión es simulado: valida los datos y crea un perfil local, sin enviar ni guardar la contraseña. Los avisos de la bandeja, los creadores y los comentarios iniciales son de demostración.

## Tecnología

Kotlin 2.5 · Compose y Material 3 · Navigation 3 · Media3 · CameraX · Room 3 · DataStore · Hilt · Coil 3 · Coroutines y Flow · Gradle con catálogo de versiones y convention plugins.

## Estructura

| Módulo | Contenido |
|---|---|
| `app` | Actividad, barra inferior y conexión entre pantallas |
| `build-logic` | Convention plugins de Gradle |
| `core:model` | Modelos y formato de cifras y fechas, sin dependencias de Android |
| `core:database` · `core:data` | Room, DataStore, repositorios y contenido de demostración |
| `core:player` | Pager de vídeo, reproductores reutilizables y cuadrícula de perfil |
| `core:navigation` | Destinos y una pila de navegación por pestaña |
| `core:designsystem` | Tema y componentes comunes |
| `core:testing` | Repositorios falsos y utilidades de test |
| `feature:*` | Una pantalla o flujo por módulo. No dependen entre sí |

Cada pantalla sigue un flujo unidireccional: el repositorio expone `Flow`, el `ViewModel` lo convierte en un `StateFlow` de estado y la interfaz devuelve eventos.

El reproductor reparte tres instancias de ExoPlayer entre la página visible y sus vecinas (`SlotPool`), de modo que avanzar un vídeo solo carga uno nuevo.

## Compilar

Hace falta JDK 17 o superior y el SDK 37 de Android. La app funciona desde Android 8 (API 26).

```bash
./gradlew :app:installDebug
```

## Tests

```bash
./gradlew testDebugUnitTest :core:model:test   # unitarios
./gradlew connectedDebugAndroidTest            # base de datos y recorridos completos, con emulador
./gradlew :app:lintDebug
```

## Ramas

El proyecto usa GitFlow: `main` contiene las versiones publicadas, `develop` la integración, y el trabajo se hace en ramas `feature/*` y `release/*`.
