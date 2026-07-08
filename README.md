# Bodega CRUD

Aplicacion Android de administracion de bodegas, productos, proveedores, movimientos y sesiones de usuario. El proyecto usa una arquitectura modular por capas y esta orientado a inventario operativo.

## Caracteristicas

- Autenticacion y registro de usuarios.
- Dashboard principal para gestion de inventario.
- Entidades Room para empresas, bodegas, productos, proveedores, usuarios, sesiones y movimientos.
- DAOs y repositorios separados por dominio.
- Navegacion de flujos autenticados y no autenticados.
- Preparacion para sincronizacion remota con Supabase.

## Stack

- Kotlin
- Jetpack Compose y Material 3
- Hilt
- Room
- Navigation Compose
- Supabase Kotlin
- Ktor Client

## Ejecutar

1. Abrir en Android Studio.
2. Verificar `local.properties` con la ruta del SDK Android.
3. Configurar credenciales remotas antes de usar sincronizacion.
4. Compilar con:

```powershell
.\gradlew :app:assembleDebug
```

## Estado

Proyecto avanzado en desarrollo, con estructura de datos local, UI Compose, navegacion y base de sincronizacion.
