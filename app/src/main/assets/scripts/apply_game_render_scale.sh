#!/system/bin/sh
# Android does not expose a universal per-game render scale command.
PKG="$1"; SCALE="$2"
[ -n "$PKG" ] && [ -n "$SCALE" ] || { echo "Uso: apply_game_render_scale.sh paquete escala"; exit 2; }
echo "Escala solicitada: $SCALE para $PKG"
echo "No aplicada: Android/OEM no ofrece una API universal y segura de escala por app."
exit 0
