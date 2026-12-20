#!/usr/bin/env bash
# Regenera los SVG de marca y exporta los PNG que usan las apps y Play Store.
# Requiere python3 y rsvg-convert (librsvg).
set -euo pipefail
cd "$(dirname "$0")/../.."
V=docs/marca/variantes
DS=core/designsystem/src/main/res

python3 docs/marca/generar.py

# Plus Jakarta Sans no está instalada en el sistema: se toma la del proyecto.
FC="$(mktemp -d)"; trap 'rm -rf "$FC"' EXIT
cat > "$FC/fonts.conf" <<XML
<?xml version="1.0"?><!DOCTYPE fontconfig SYSTEM "fonts.dtd">
<fontconfig><dir>$PWD/$DS/font</dir><cachedir>$FC/cache</cachedir></fontconfig>
XML
export FONTCONFIG_FILE="$FC/fonts.conf"

png() { rsvg-convert -w "$2" -h "$3" "$V/$1.svg" -o "$4"; }
for d in mdpi:108 hdpi:162 xhdpi:216 xxhdpi:324 xxxhdpi:432; do
  px="${d#*:}"; dir="$DS/mipmap-${d%%:*}"
  png icono-primer-plano "$px" "$px" "$dir/ic_launcher_foreground.png"
  png icono-monocromo "$px" "$px" "$dir/ic_launcher_monochrome.png"
done
png icono-tienda 512 512 store/icon-512.png
png banner-tv 640 360 store/tv-banner-640x360.png
cp store/tv-banner-640x360.png app-tv/src/main/res/drawable-xhdpi/tv_banner.png
