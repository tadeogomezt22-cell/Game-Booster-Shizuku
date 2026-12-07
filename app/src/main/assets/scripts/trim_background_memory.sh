#!/system/bin/sh
# Ask Android to reclaim cached processes; does not kill foreground apps.
am send-trim-memory "$(cmd activity get-uid-state 2>/dev/null)" RUNNING_LOW 2>/dev/null || true
echo "Solicitud de limpieza enviada; Android administra la memoria."
