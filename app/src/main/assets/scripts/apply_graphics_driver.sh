#!/system/bin/sh
PKG="$1"
MODE="${2:-system}"
[ -n "$PKG" ] || { echo "Uso: apply_graphics_driver.sh paquete [system|game|prerelease]"; exit 2; }
case "$MODE" in
  system) settings delete global game_driver_opt_in_apps; settings delete global game_driver_prerelease_opt_in_apps ;;
  game) settings put global game_driver_opt_in_apps "$PKG"; settings delete global game_driver_prerelease_opt_in_apps ;;
  prerelease) settings put global game_driver_prerelease_opt_in_apps "$PKG"; settings delete global game_driver_opt_in_apps ;;
  *) echo "Modo no válido"; exit 2 ;;
esac
echo "Preferencia de driver guardada. El soporte depende del fabricante."
