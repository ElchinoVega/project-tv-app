# Yauyos 33 TV

App nativa de TV en vivo y radio para **celular** y **Android TV**, hecha en Kotlin y Jetpack Compose.
Reemplaza a la versión generada con AppCreator24 (`Yauyos33tv.apk`, que se conserva solo como referencia y no se versiona).

| Celular | Android TV |
|---|---|
| ![celular](docs/capturas/celular.png) | ![tv](docs/capturas/tv.png) |

## Módulos

| Módulo | Qué contiene |
|---|---|
| `app-mobile` | App de celular: En vivo, Radio, Noticias y Programación. Incluye PiP y pantalla completa al girar. |
| `app-tv` | App de Android TV (Compose for TV): inicio con estantes, video a pantalla completa y radio. Se navega con el control remoto. |
| `core/player` | `PlaybackService` (Media3): HLS, audio en segundo plano, controles en la notificación y reconexión automática. |
| `core/data` | Configuración (canales, radios, grilla, feeds), RSS y `HomeViewModel` compartido. |
| `core/designsystem` | Tokens de color, tipografía Plus Jakarta Sans (OFL), `LiveBadge`, tema e íconos. Paleta oficial en [docs/marca/PALETA.md](docs/marca/PALETA.md). |

## Cambiar la señal, la radio y la programación

Todo vive en un JSON con la forma de `core/data/src/main/assets/config.json`:

- **Sin servidor:** edita ese archivo y vuelve a compilar.
- **Sin publicar una versión nueva:** sube el JSON a una URL pública (Firebase Hosting, GitHub Pages…) y compila con
  `./gradlew assembleRelease -Pyauyos.configUrl=https://tu-dominio/config.json`.
  La app descarga esa URL al abrirse, guarda la última copia y, si no hay internet, usa la copia guardada o el JSON incluido.

La grilla usa `dayOfWeek` 1 = lunes … 7 = domingo, con horas `HH:mm` en la zona `timeZone` (por defecto `America/Lima`).

> ⚠️ Las URLs actuales son **streams de prueba** (Big Buck Bunny). Reemplázalas por las señales reales antes de publicar.

## Compilar y probar

```bash
./gradlew test lintDebug assembleDebug                         # verificación
./gradlew :app-mobile:installDebug                             # en un celular o emulador conectado
./gradlew :app-tv:installDebug                                 # en Android TV / Google TV
~/Android/Sdk/emulator/emulator -avd yauyos_phone              # emuladores creados: yauyos_phone, yauyos_tv
```

Requisitos: JDK 17 y Android SDK con la plataforma `android-37.2` (compileSdk). `targetSdk` es 36.

## Pendiente (según el plan)

1. Señales reales y feeds RSS. Qué falta y cómo conectarla: [docs/transmision.md](docs/transmision.md).
2. Firebase: notificaciones push («¡Estamos en vivo!») y chat con moderación. Necesita `google-services.json`.
3. Chromecast.
4. Publicación: clave de firma propia, política de privacidad, Data Safety, capturas y prueba cerrada en Play Console.
