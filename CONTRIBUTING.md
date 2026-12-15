# Cómo colaborar con AURA Music

¡Gracias por querer ayudar! 💛 AURA Music es un reproductor de música para Android hecho con la comunidad. No hace falta ser experto: si tienes ganas de aprender, hay sitio para ti.

## Formas de ayudar

| Si te gusta… | Puedes… |
|---|---|
| 🧪 Probar cosas | Instalar cada versión nueva y [reportar fallos](#reportar-un-fallo) |
| 💡 Proponer ideas | Abrir un *issue* con la plantilla **Idea o mejora** |
| 🌍 Los idiomas | Traducir la interfaz: la app aún mezcla inglés y español |
| 🎨 El diseño | Proponer pantallas, iconos o imágenes para la comunidad |
| 💻 Programar | Arreglar fallos o crear funciones (sigue leyendo) |

Si no sabes por dónde empezar, busca los *issues* con la etiqueta **good first issue**.

¿Dudas o quieres presentarte? Pásate por nuestra comunidad en Reddit, [r/AuraMusicApp](https://www.reddit.com/r/AuraMusicApp/), y publica con el flair **Quiero colaborar**.

## Reportar un fallo

Abre un [*issue*](https://github.com/respaldoperez348-rgb/AURA-MUSIC-ANDROID/issues/new/choose) con la plantilla **Reportar un fallo** e incluye:

1. Modelo de teléfono y versión de Android
2. Versión de AURA Music (la del APK que instalaste, por ejemplo v3.2.0)
3. Los pasos para que vuelva a pasar
4. Qué esperabas y qué pasó en realidad
5. Una captura o vídeo, si puedes

Antes de abrirlo, busca si ya existe uno igual. Si existe, comenta allí.

## Programar

### Lo que necesitas

- **Android Studio** (versión reciente) o solo el **Android SDK**
- **JDK 21**
- Un teléfono Android 8.0 o superior, o un emulador

### Preparar el proyecto

```bash
git clone https://github.com/respaldoperez348-rgb/AURA-MUSIC-ANDROID.git
cd AURA-MUSIC-ANDROID
./gradlew assembleDebug
```

Para instalarlo en un teléfono o emulador conectado:

```bash
./gradlew installDebug
```

La versión de desarrollo usa el identificador `com.auramusic.app.debug`, así que puede convivir en el mismo teléfono con la versión normal.

### Cómo está organizado

| Carpeta | Qué hay |
|---|---|
| `app/src/main/kotlin/com/auramusic/app/ui/` | Pantallas (Jetpack Compose, Material 3) |
| `app/src/main/kotlin/com/auramusic/app/playback/` | Reproducción: `PlayerManager` y el servicio de Media3 |
| `app/src/main/kotlin/com/auramusic/app/data/` | Búsqueda, artistas, álbumes, biblioteca y ajustes |
| `app/src/main/kotlin/com/auramusic/app/utils/` | Utilidades, como el traductor de letras |
| `innertube/` | Cliente de YouTube Music (proviene de Metrolist) |

### Flujo de trabajo

1. Si vas a hacer algo grande, abre primero un *issue* para comentarlo y no duplicar trabajo.
2. Haz un *fork* del repositorio y crea una rama con un nombre claro, por ejemplo `arreglo-busqueda-vacia`.
3. Haz tus cambios en commits pequeños y con mensajes claros, en español.
4. Antes de enviar, comprueba que todo compila y que pasan las pruebas:

   ```bash
   ./gradlew :innertube:test :app:testDebugUnitTest assembleDebug
   ```

5. Prueba tu cambio en un teléfono o emulador.
6. Abre un *pull request* hacia `main` explicando qué cambia, por qué y cómo lo probaste. Si cambia algo visible, añade capturas.

### Estilo

- Kotlin idiomático y Jetpack Compose para la interfaz.
- Comentarios en español: explica el **porqué**, no lo que ya dice el código.
- Los textos que ve el usuario, en español.
- No muestres datos inventados: si no hay un dato real, mejor no mostrar nada.

## Versiones

Las versiones oficiales las publica el mantenedor del proyecto. Cada una se firma con la misma clave para que la app pueda actualizarse encima de la anterior. No hace falta que incluyas APK en tus *pull requests*.

## Licencia

AURA Music se distribuye bajo la licencia [GPL-3.0](LICENSE). Al enviar una contribución, aceptas que se publique bajo esa misma licencia.

## Normas de convivencia

Trata a todo el mundo con respeto. Las críticas son bienvenidas si son constructivas. No se aceptan insultos, acoso ni discriminación.

¡Gracias por ayudar a que AURA Music sea mejor! 🎧
