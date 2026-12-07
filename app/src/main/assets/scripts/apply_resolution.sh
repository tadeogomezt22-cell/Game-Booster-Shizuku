#!/system/bin/sh
W="$1"; H="$2"
case "$W:$H" in *[!0-9:]*|:*|*:) echo "Uso: apply_resolution.sh ancho alto"; exit 2;; esac
[ "$W" -ge 320 ] && [ "$H" -ge 320 ] || { echo "Resolución demasiado baja"; exit 2; }
wm size "${W}x${H}"
echo "Resolución temporal aplicada."
