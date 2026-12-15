<div align="center">

<img src="docs/banner.png" alt="AURA Music" width="100%">

<br>

**Un reproductor de música para Android, rápido, cuidado y hecho con la comunidad.**

[![Versión](https://img.shields.io/github/v/release/respaldoperez348-rgb/AURA-MUSIC-ANDROID?label=versión&color=E8B14E&style=flat-square)](https://github.com/respaldoperez348-rgb/AURA-MUSIC-ANDROID/releases/latest)
[![Android](https://img.shields.io/badge/Android-8.0%2B-3B3530?style=flat-square)](#descarga)
[![Licencia](https://img.shields.io/badge/licencia-GPL--3.0-3B3530?style=flat-square)](LICENSE)
[![Reddit](https://img.shields.io/badge/r%2FAuraMusicApp-3B3530?style=flat-square&logo=reddit&logoColor=white)](https://www.reddit.com/r/AuraMusicApp/)

### [Descargar](https://github.com/respaldoperez348-rgb/AURA-MUSIC-ANDROID/releases/latest) · [Comunidad](https://www.reddit.com/r/AuraMusicApp/) · [Colaborar](CONTRIBUTING.md)

</div>

<br>

<img src="docs/capturas.png" alt="Capturas de AURA Music: inicio, búsqueda, reproductor y letra traducida" width="100%">

## Qué puedes hacer

- **Buscar y escuchar** cualquier canción, artista o álbum.
- **Leer la letra** sincronizada con la música y **traducirla al español** con un toque. La traducción se hace en el propio teléfono.
- **Seguir escuchando con la app cerrada**, con los controles en las notificaciones y en la pantalla de bloqueo.
- **Descargar canciones** para escucharlas sin conexión.
- **Escuchar tu propia música** en MP3, FLAC o M4A.
- **Importar tus listas** desde Spotify, Apple Music, YouTube o un archivo CSV.
- **Ajustar el sonido** con el ecualizador AudioLab y las transiciones suaves entre canciones.
- **Descubrir música nueva** en Explorar, que se adapta a lo que estás escuchando.
- **Hacerla tuya**: 7 temas, 12 colores, 5 estilos de reproductor y 6 iconos para la pantalla de inicio.

Puedes elegir el idioma de la app entre español, inglés, portugués y francés. La traducción aún no está completa: si quieres ayudar, [mira cómo colaborar](CONTRIBUTING.md).

## Descarga

1. Entra en la [última versión](https://github.com/respaldoperez348-rgb/AURA-MUSIC-ANDROID/releases/latest).
2. Descarga el archivo que termina en **`-Release.apk`**.
3. Ábrelo en tu teléfono. Si Android lo pide, permite instalar apps de esta fuente.

Si ya tienes AURA Music, la nueva versión se instala encima sin perder tu biblioteca.

> Descarga AURA Music **solo desde esta página**. Las versiones de otros sitios pueden estar modificadas.

## Comunidad

Novedades, ayuda, ideas y gente con quien colaborar en **[r/AuraMusicApp](https://www.reddit.com/r/AuraMusicApp/)**.

¿Algo no funciona? [Reporta un fallo](https://github.com/respaldoperez348-rgb/AURA-MUSIC-ANDROID/issues/new/choose) o cuéntalo en la comunidad.

## Colaborar

AURA Music se construye entre todos y no hace falta ser experto. Buscamos gente para:

- **Programar** en Kotlin y Jetpack Compose
- **Diseñar** pantallas e iconos
- **Traducir** la interfaz
- **Probar** cada versión en distintos teléfonos

Lee la [guía para colaboradores](CONTRIBUTING.md) para empezar.

<details>
<summary><b>Compilar desde el código</b></summary>

<br>

Necesitas JDK 21 y el Android SDK.

```bash
git clone https://github.com/respaldoperez348-rgb/AURA-MUSIC-ANDROID.git
cd AURA-MUSIC-ANDROID
./gradlew assembleDebug
```

El APK queda en `app/build/outputs/apk/debug/`. Para instalarlo directamente en un teléfono conectado, usa `./gradlew installDebug`.

Estructura del proyecto:

```
app/          La aplicación: pantallas, reproducción y datos
innertube/    Cliente de YouTube Music
docs/         Imágenes del README
releases/     APK oficiales de cada versión
```

</details>

## Licencia y créditos

AURA Music es software libre bajo la licencia [GPL-3.0](LICENSE): puedes usarla, estudiarla, modificarla y compartirla. Si distribuyes una versión modificada, debe seguir siendo GPL-3.0 y publicar su código.

El cliente de YouTube Music proviene del proyecto [Metrolist](https://github.com/MetrolistGroup/Metrolist) y de su librería [InnerTubeX](https://github.com/MetrolistGroup/innertubex), también GPL-3.0. Gracias a sus autores.

<div align="center">
<br>
Creado por <b>David Tineo</b> y la comunidad de AURA Music.
</div>
