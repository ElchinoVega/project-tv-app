"""Genera la familia de logos Yauyos 33 en docs/marca."""
import re, pathlib

OUT = pathlib.Path(__file__).resolve().parent
NAVY, DEEP, BLUE, TURQ, AQUA, ICE = '#091C34', '#1A4564', '#285F87', '#3296B5', '#4BACC5', '#A0CDDC'
GOLD, AMBER, LIME, WHITE, SKY = '#DEAA3F', '#D28930', '#ACB947', '#F8FAFC', '#E6F2F7'
FONT = "font-family=\"'Plus Jakarta Sans', 'Montserrat', sans-serif\""

emblema_src = (OUT / 'variantes/emblema.svg').read_text()
EMBLEMA = re.search(r'<svg[^>]*>(.*)</svg>', emblema_src, re.S).group(1)


def svg(w, h, body, label):
    return (f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {w} {h}" role="img" '
            f'aria-label="{label}">\n{body}\n</svg>\n')


def save(path, w, h, body, label):
    p = OUT / path
    p.parent.mkdir(parents=True, exist_ok=True)
    p.write_text(svg(w, h, body, label))


def wordmark(x, y, s, fg, num_fill, num_stroke, sub):
    """YAUYOS 33 / TELEVISIÓN. s = escala (1 -> YAUYOS de 100px)."""
    return f'''<g {FONT} font-weight="800">
  <text x="{x}" y="{y}" font-size="{100*s}" fill="{fg}" letter-spacing="{-2*s}">YAUYOS<tspan dx="{18*s}" fill="{num_fill}" stroke="{num_stroke}" stroke-width="{8*s}" paint-order="stroke" stroke-linejoin="round">33</tspan></text>
  <text x="{x+4*s}" y="{y+62*s}" font-size="{40*s}" font-weight="700" fill="{sub}" letter-spacing="{14*s}">TELEVISIÓN</text>
</g>'''


def mono_emblema(fg, bg):
    """Emblema a una sola tinta (fg sobre bg)."""
    return f'''<g fill="none" stroke="{fg}" stroke-linecap="round" stroke-width="5">
    <path d="M27 14 A 14 14 0 0 0 27 34"/><path d="M49 14 A 14 14 0 0 1 49 34"/>
    <path d="M151 14 A 14 14 0 0 0 151 34"/><path d="M173 14 A 14 14 0 0 1 173 34"/>
  </g>
  <circle cx="100" cy="100" r="88" fill="none" stroke="{fg}" stroke-width="8"/>
  <clipPath id="dm"><circle cx="100" cy="100" r="78"/></clipPath>
  <g clip-path="url(#dm)">
    <polygon points="22,128 100,40 178,128" fill="{fg}"/>
    <polygon points="100,52 88,66 96,63 100,70 104,63 112,66" fill="{bg}"/>
    <g fill="none" stroke="{fg}" stroke-width="7">
      <path d="M10 140 Q55 126 100 148"/><path d="M10 160 Q55 146 100 168"/><path d="M10 180 Q55 166 100 188"/>
      <path d="M190 140 Q145 126 100 148"/><path d="M190 160 Q145 146 100 168"/><path d="M190 180 Q145 166 100 188"/>
    </g>
    <path d="M100 134 C 88 146, 116 156, 100 170 S 96 192, 100 200" fill="none" stroke="{bg}" stroke-width="9"/>
  </g>
  <circle cx="38" cy="24" r="6" fill="{fg}"/><circle cx="162" cy="24" r="6" fill="{fg}"/>'''


# ---------- variantes del logo oficial ----------
# ícono de app: nevado + río + 33 (legible a 48 px)
icono = f'''<rect width="512" height="512" rx="112" fill="{NAVY}"/>
<clipPath id="ic"><rect width="512" height="512" rx="112"/></clipPath>
<g clip-path="url(#ic)">
  <polygon points="40,330 256,86 472,330" fill="{DEAA if False else DEEP}"/>
  <polygon points="256,86 472,330 290,330" fill="{TURQ}"/>
  <polygon points="256,86 206,142 232,132 256,156 280,132 306,142" fill="{WHITE}"/>
  <path d="M0 300 Q130 262 256 318 L256 512 L0 512Z" fill="{LIME}"/>
  <path d="M512 300 Q382 262 256 318 L256 512 L512 512Z" fill="{GOLD}"/>
  <path d="M0 336 Q130 298 256 354 Q382 298 512 336 L512 512 L0 512Z" fill="{NAVY}"/>
</g>
<text x="256" y="478" text-anchor="middle" {FONT} font-weight="800" font-size="188" fill="{WHITE}" letter-spacing="-6">33</text>
'''
icono = icono.replace('{DEAA if False else DEEP}', DEEP)
save('variantes/icono-app.svg', 512, 512, icono, 'Ícono de app Yauyos 33')

# ícono cuadrado sin esquinas redondeadas: Play Store aplica su propia máscara
save('variantes/icono-tienda.svg', 512, 512, icono.replace(' rx="112"', ''), 'Ícono de Play Store Yauyos 33')

# capas del ícono adaptativo: lienzo 768 = 108dp; todo lo importante queda en la zona segura (66dp)
save('variantes/icono-primer-plano.svg', 768, 768, f'''<g transform="translate(384 384) scale(.86) translate(-256 -270)">
  <polygon points="40,330 256,86 472,330" fill="{DEEP}"/>
  <polygon points="256,86 472,330 290,330" fill="{TURQ}"/>
  <polygon points="256,86 206,142 232,132 256,156 280,132 306,142" fill="{WHITE}"/>
  <path d="M-240 370 L0 300 Q130 262 256 318 L256 800 L-240 800Z" fill="{LIME}"/>
  <path d="M752 370 L512 300 Q382 262 256 318 L256 800 L752 800Z" fill="{GOLD}"/>
  <path d="M-240 406 L0 336 Q130 298 256 354 Q382 298 512 336 L752 406 L752 800 L-240 800Z" fill="{NAVY}"/>
  <text x="253" y="478" text-anchor="middle" {FONT} font-weight="800" font-size="170" fill="{WHITE}" letter-spacing="-6">33</text>
</g>''', 'Primer plano del ícono adaptativo Yauyos 33')

save('variantes/icono-monocromo.svg', 768, 768, f'''<g transform="translate(384 384) scale(1.2) translate(-256 -270)">
  <polygon points="96,300 256,120 416,300" fill="{WHITE}"/>
  <text x="256" y="420" text-anchor="middle" {FONT} font-weight="800" font-size="150" fill="{WHITE}">33</text>
</g>''', 'Ícono monocromo Yauyos 33')

save('variantes/horizontal-claro.svg', 1040, 300,
     f'<g transform="translate(10 10) scale(1.4)">{EMBLEMA}</g>\n'
     + wordmark(330, 160, 1.15, NAVY, TURQ, 'none', DEEP), 'Yauyos 33 Televisión, horizontal')

save('variantes/horizontal-oscuro.svg', 1040, 300,
     f'<rect width="1040" height="300" fill="{NAVY}"/>\n<g transform="translate(10 10) scale(1.4)">{EMBLEMA}</g>\n'
     + wordmark(330, 160, 1.15, WHITE, TURQ, NAVY, ICE).replace(f'stroke="{NAVY}" stroke-width', f'stroke="{NAVY}" stroke-width'),
     'Yauyos 33 Televisión, horizontal sobre fondo oscuro')

save('variantes/mono-blanco.svg', 1040, 300,
     f'<rect width="1040" height="300" fill="{NAVY}"/>\n<g transform="translate(10 10) scale(1.4)">{mono_emblema(WHITE, NAVY)}</g>\n'
     + wordmark(330, 160, 1.15, WHITE, WHITE, 'none', WHITE), 'Yauyos 33, versión blanca')

save('variantes/mono-azul.svg', 1040, 300,
     f'<g transform="translate(10 10) scale(1.4)">{mono_emblema(NAVY, "#FFFFFF")}</g>\n'
     + wordmark(330, 160, 1.15, NAVY, NAVY, 'none', NAVY), 'Yauyos 33, versión azul marino')

# banner Android TV (320x180)
save('variantes/banner-tv.svg', 320, 180,
     f'''<rect width="320" height="180" fill="{NAVY}"/>
<rect y="168" width="320" height="12" fill="{TURQ}"/><rect x="214" y="168" width="106" height="12" fill="{GOLD}"/>
<g transform="translate(14 28) scale(0.56)">{EMBLEMA}</g>
<g {FONT} font-weight="800">
  <text x="136" y="92" font-size="38" fill="{WHITE}" letter-spacing="-1">YAUYOS</text>
  <text x="136" y="132" font-size="38" fill="{TURQ}">33<tspan dx="8" font-size="15" font-weight="700" fill="{ICE}" letter-spacing="3">TV</tspan></text>
</g>''', 'Banner Android TV Yauyos 33')

# ---------- propuestas nuevas ----------
props = {}

# A · Cumbre: el Pariacaca en franjas (nieve, agua, andenes)
props['a-cumbre'] = ('Cumbre', f'''<clipPath id="ca"><polygon points="100,18 186,178 14,178"/></clipPath>
<g clip-path="url(#ca)">
  <rect width="200" height="200" fill="{DEEP}"/>
  <rect y="0" width="200" height="58" fill="{WHITE}"/>
  <path d="M0 58 L100 82 L200 58 L200 92 L100 116 L0 92Z" fill="{TURQ}"/>
  <path d="M0 106 L100 130 L200 106 L200 128 L100 152 L0 128Z" fill="{LIME}"/>
  <path d="M0 140 L100 164 L200 140 L200 162 L100 186 L0 162Z" fill="{GOLD}"/>
  <polygon points="100,18 186,178 100,178" fill="{NAVY}" opacity=".22"/>
</g>''')

# B · Cochas: la señal se refleja en las lagunas turquesa de Nor Yauyos-Cochas
props['b-cochas'] = ('Cochas', f'''<g fill="none" stroke-linecap="round">
  <path d="M60 96 A 40 40 0 0 1 140 96" stroke="{AQUA}" stroke-width="14"/>
  <path d="M30 96 A 70 70 0 0 1 170 96" stroke="{TURQ}" stroke-width="14"/>
  <path d="M4 96 A 96 96 0 0 1 196 96" stroke="{BLUE}" stroke-width="12"/>
</g>
<circle cx="100" cy="96" r="18" fill="{GOLD}"/>
<g fill="none" stroke-linecap="round" stroke-width="12">
  <path d="M14 128 Q35 116 57 128 T100 128 T143 128 T186 128" stroke="{TURQ}"/>
  <path d="M34 156 Q50 146 67 156 T100 156 T133 156 T166 156" stroke="{AQUA}"/>
  <path d="M60 182 Q70 174 80 182 T100 182 T120 182 T140 182" stroke="{ICE}"/>
</g>''')

# C · Antena andina: la torre corona el nevado y emite en dorado
props['c-antena'] = ('Antena andina', f'''<g transform="translate(10 16) scale(0.9)"><polygon points="8,190 100,58 192,190" fill="{DEEP}"/>
<polygon points="100,58 192,190 116,190" fill="{TURQ}"/>
<polygon points="100,58 80,88 92,82 100,94 108,82 120,88" fill="{WHITE}"/>
<path d="M8 190 L40 144 Q70 160 100 150 Q130 140 160 154 L192 190Z" fill="{LIME}"/>
<path d="M8 190 L24 168 Q62 184 100 172 Q140 160 176 176 L192 190Z" fill="{GOLD}"/>
<g stroke="{GOLD}" stroke-width="5" stroke-linecap="round" fill="none">
  <path d="M100 60 L100 14"/><path d="M92 60 L100 22 L108 60"/><path d="M94 46 L106 34 M94 34 L106 46"/>
</g>
<g fill="none" stroke="{GOLD}" stroke-width="7" stroke-linecap="round">
  <path d="M76 6 A 30 30 0 0 0 76 34"/><path d="M124 6 A 30 30 0 0 1 124 34"/>
  <path d="M60 -4 A 48 48 0 0 0 60 44" stroke="{AMBER}"/><path d="M140 -4 A 48 48 0 0 1 140 44" stroke="{AMBER}"/>
</g>
<circle cx="100" cy="14" r="7" fill="{GOLD}"/></g>''')

# D · Tocapu: escalonado textil andino que enmarca el 33
step = 'M20 4 H180 V20 H196 V180 H180 V196 H20 V180 H4 V20 H20Z'
inner = 'M34 18 H166 V34 H182 V166 H166 V182 H34 V166 H18 V34 H34Z'
props['d-tocapu'] = ('Tocapu', f'''<path d="{step}" fill="{GOLD}"/>
<path d="{inner}" fill="{NAVY}"/>
<g fill="{TURQ}"><rect x="40" y="40" width="12" height="12"/><rect x="148" y="40" width="12" height="12"/><rect x="40" y="148" width="12" height="12"/><rect x="148" y="148" width="12" height="12"/></g>
<g fill="{LIME}"><rect x="94" y="26" width="12" height="8"/><rect x="94" y="166" width="12" height="8"/></g>
<text x="100" y="134" text-anchor="middle" {FONT} font-weight="800" font-size="92" fill="{WHITE}" letter-spacing="-4">33</text>''')

for slug, (name, sym) in props.items():
    save(f'propuestas/{slug}-simbolo.svg', 200, 200, sym, f'Propuesta {name}: símbolo')
    save(f'propuestas/{slug}-horizontal.svg', 1000, 260,
         f'<g transform="translate(20 20) scale(1.1)">{sym}</g>\n' + wordmark(290, 140, 1.05, NAVY, TURQ, 'none', DEEP),
         f'Propuesta {name}: logo horizontal')
    save(f'propuestas/{slug}-oscuro.svg', 1000, 260,
         f'<rect width="1000" height="260" fill="{NAVY}"/>\n<g transform="translate(20 20) scale(1.1)">{sym}</g>\n'
         + wordmark(290, 140, 1.05, WHITE, AQUA, 'none', ICE),
         f'Propuesta {name}: logo horizontal sobre fondo oscuro')
print('ok')
