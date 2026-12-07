#!/system/bin/sh
# Compile a selected package's profile where Android permits it.
PKG="$1"
[ -n "$PKG" ] || { echo "Uso: compile_game_aot.sh paquete"; exit 2; }
cmd package compile -m speed-profile -f "$PKG" 2>&1 || cmd package compile -m speed "$PKG"
