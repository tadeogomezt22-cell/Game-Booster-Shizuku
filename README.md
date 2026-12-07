# Game Booster Shizuku (Android)

Proyecto Android en Kotlin + Jetpack Compose con biblioteca básica de juegos, guía Shizuku, panel flotante y herramientas de pantalla/rendimiento.

## Compilar en GitHub Actions
1. Sube el contenido de este ZIP a un repositorio GitHub.
2. Abre **Actions** y ejecuta **Android Debug APK** (o haz push a `main`).
3. Descarga el artefacto `GameBooster-debug-apk`.

El workflow usa JDK 17, `gradle/actions/setup-gradle@v4`, Gradle 8.7 y `gradle assembleDebug`. No incluye Gradle Wrapper ni binarios.

## Requisitos
- Android Studio con SDK 35 para compilación local, o GitHub Actions.
- Android 6.0+ (minSdk 23).
- Shizuku instalado e iniciado para las operaciones privilegiadas.
- Permiso de superposición para mostrar el panel flotante.

## Alcance y compatibilidad
- La lista de juegos usa categoría de aplicación y heurística por nombre de paquete; Android limita la visibilidad de paquetes según versión y políticas de distribución.
- Las operaciones Shizuku requieren autorización explícita.
- Cambiar resolución usa `wm size`; restablecer usa `wm size reset` y `wm density reset`.
- Los ajustes de driver y compilación AOT dependen del fabricante/versión Android.
- Escala de render y filtros no tienen una API universal por aplicación; esos scripts informan que no aplican cambios.
- La optimización de memoria no fuerza el cierre de procesos de otras aplicaciones.
- El panel flotante es una versión funcional compacta; no pretende replicar todas las funciones propietarias de Red Magic.

## Seguridad
Los scripts se ejecutan como shell mediante Shizuku después de conceder permiso. Revisa cada acción antes de aplicarla. Los cambios de resolución pueden alterar temporalmente el tamaño de la interfaz; usa restaurar si no te gusta el resultado.
