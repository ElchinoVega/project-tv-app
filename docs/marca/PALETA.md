# Paleta oficial de Yauyos 33 TV

Colores medidos sobre el logo animado «Yauyos 33 Televisión» (video `VID-20261215-WA0000.mp4`, no versionado).
Los hex son aproximados porque el video está comprimido.

| Color | Hex | Token (`YBrand`) | Uso en la app |
|---|---|---|---|
| Azul marino | `#091C34` | `Navy` | Fondo; texto e íconos sobre turquesa |
| Azul profundo | `#1A4564` | `DeepBlue` | Superficies seleccionadas o con foco |
| Azul andino | `#285F87` | `AndeanBlue` | Bordes y contenedores |
| Turquesa | `#3296B5` | `Turquoise` | Color principal: botones, pestaña activa, resplandor |
| Turquesa claro | `#4BACC5` | `Aqua` | Logos (ondas, río) |
| Celeste claro | `#A0CDDC` | `Ice` | Logos (brillos del agua) |
| Dorado | `#DEAA3F` | `Gold` | Horarios y destacados |
| Naranja quemado | `#D28930` | `Amber` | Logos (sombra del dorado) |
| Verde lima | `#ACB947` | `Lime` | Acento menor: fuente y fecha de las noticias |
| Blanco | `#F8FAFC` | `White` | Texto principal |

**Excepción:** el rojo `#E11D48` no es del logo. Se usa solo en el sello «EN VIVO».

## Reglas

- Sobre turquesa el texto va en azul marino; el blanco no llega al contraste AA.
- Las pantallas usan `YColors` (colores por función), que parte de `YBrand`. Ambos están en
  `core/designsystem/src/main/java/pe/yauyos33/tv/designsystem/Tokens.kt`.
- Si cambia un color, hay que actualizar este documento, `Tokens.kt`, `generar.py`, `y_background` en los dos `themes.xml`
  e `ic_launcher_background` en `core/designsystem`, y luego ejecutar `docs/marca/exportar.sh`.
