#!/system/bin/sh
echo "Tamaño:"
wm size
echo "Densidad:"
wm density
echo "Pantalla:"
dumpsys display | grep -m 4 -E "mDisplayInfo|DisplayDeviceInfo" 2>/dev/null
