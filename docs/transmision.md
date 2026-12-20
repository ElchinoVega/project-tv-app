# Transmisión en vivo y publicación

Qué se sabe de cómo transmite el canal, qué falta para conectar la app y qué sigue.
Última actualización: 2026-12-19.

## Estado

- Las apps de celular y Android TV funcionan con la paleta oficial, pero reproducen un **video de prueba**.
- **Bloqueo actual:** falta la dirección de reproducción de la señal real.
- El operador del canal puede seguir transmitiendo igual: la app no transmite, solo reproduce una URL.

## Recorrido de la señal

```
Insta Playout → NDI → OBS Studio → servidor de streaming → app
```

> **Por confirmar en la computadora del canal.** El orden es una deducción a partir de los programas que se usan;
> podría ser Insta Playout el que transmite en lugar de OBS.

| Parte | Función | Si falla |
|---|---|---|
| Insta Playout | Ordena videos, comerciales y logos para emitir de corrido (función por confirmar) | OBS sigue al aire con lo que tenga |
| NDI Tools | Pasa video y audio entre programas o equipos de la misma red | La imagen de Insta Playout no llega a OBS |
| OBS Studio | Mezcla y, normalmente, envía la señal a internet | La app se queda reintentando |
| Servidor | Reparte la señal al público | La app se queda reintentando; lo resuelve el proveedor |

Utilidades de NDI Tools: **Webcam** (señal NDI como cámara web), **Studio Monitor** (ver señales), **Test Patterns**
(imagen y sonido de prueba), **Router** (cambiar entre señales), **Discovery** (encontrar señales en la red),
**Screen Capture** (enviar la pantalla), **Bridge** (unir lugares distintos) y **Plugins** (conexión con otros programas).

## Datos que faltan

- [ ] **URL de reproducción de la señal**, normalmente `.m3u8`. Está en el panel de AppCreator24 (TV o video en vivo) o la da el
      proveedor. No está dentro del APK original: ya se revisó.
- [ ] **Servicio y servidor de emisión:** OBS → Ajustes → Emisión, o la salida de Insta Playout.
- [ ] **URL de la radio**, si existe.
- [ ] **Si la app anterior está en Play Store.** Su paquete es `yauyos.n33tv` y el nuevo es `pe.yauyos33.tv`. Para actualizar la
      anterior harían falta el mismo paquete, acceso a su cuenta y su clave de firma; si no, se publica como app nueva.

> ⚠️ **La clave de transmisión (*stream key*) no se comparte ni se guarda en este repositorio, que es público.**
> La app no la necesita. Hay que taparla en cualquier captura.

## Conectar la señal

1. Cambiar `streamUrl` en `core/data/src/main/assets/config.json` (`channels` para video, `radios` para audio).
2. Probar en los emuladores mientras el canal transmite (comandos en el [README](../README.md#compilar-y-probar)).
3. Revisar video, reconexión al cortar la emisión, radio con pantalla apagada y ventana flotante. Repetir en un celular real.

| Si la URL es | Trabajo necesario |
|---|---|
| `https://….m3u8` | Solo configurarla |
| `http://…` | Android la bloquea. Pedir la versión `https`; si no existe, permitir ese dominio en `networkSecurityConfig` |
| YouTube o Facebook | El reproductor actual (Media3) no las abre; hay que integrar el reproductor de la plataforma |

Antes de publicar conviene alojar el JSON en una URL propia (`-Pyauyos.configUrl=…`), para cambiar la señal sin sacar otra versión.

## Publicar en Play Store

- [ ] Señal real funcionando en celular y TV.
- [ ] Cuenta de desarrollador: pago único de 25 USD y verificación de identidad.
- [ ] Derechos de emisión de la música, películas y programas, confirmados por el canal.
- [ ] Clave de firma propia, guardada fuera del repositorio, y `signingConfig` de release (todavía no existe).
- [ ] Política de privacidad, Data Safety, textos y capturas.
- [ ] Prueba cerrada. En cuentas personales nuevas Google suele pedir 12 personas durante 14 días; **verificar el requisito vigente**.
