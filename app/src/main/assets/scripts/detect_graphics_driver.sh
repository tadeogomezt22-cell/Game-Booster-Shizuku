#!/system/bin/sh
PKG="$1"
if [ -z "$PKG" ]; then echo "Uso: detect_graphics_driver.sh paquete"; exit 2; fi
settings get global game_driver_all_apps
settings get global game_driver_opt_in_apps
settings get global game_driver_prerelease_opt_in_apps
echo "Paquete consultado: $PKG"
