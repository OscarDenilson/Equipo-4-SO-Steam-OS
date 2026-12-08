# Proyecto Base Android en Java

Este repositorio contiene una estructura base completa, moderna y optimizada para desarrollar aplicaciones móviles nativas de **Android** utilizando el lenguaje de programación **Java**.

---

## Tecnologias y Herramientas Integradas

- **Lenguaje**: Java (compatible con Java 8, 11 y 17).
- **SDK Objetivo**: Android 14 (API 34) con compatibilidad mínima desde Android 7.0 (API 24).
- **Sistema de Compilación**: Gradle 8.2 con Android Gradle Plugin (AGP) 8.2.2.
- **Diseño de Interfaz**: **Material Design 3 (Material You)** con soporte para tema claro y oscuro automático.
- **Librerías de Soporte**: **AndroidX** (AppCompat, ConstraintLayout, Material Components).
- **Enlace de Vistas**: **ViewBinding** activado de forma nativa para evitar `findViewById` y prevenir errores en tiempo de ejecución.

---

## Estructura del Proyecto

```text
├── .gitignore                             <- Archivos y carpetas ignorados por Git
├── build.gradle                           <- Configuración de plugins raíz
├── settings.gradle                        <- Definición de repositorios y módulos
├── gradle.properties                      <- Configuración de memoria JVM y AndroidX
├── gradlew / gradlew.bat                  <- Gradle Wrapper (Linux/Mac y Windows)
├── gradle/wrapper/
│   └── gradle-wrapper.properties          <- Versión de Gradle (8.2)
├── app/
│   ├── build.gradle                       <- Dependencias y SDKs del módulo principal
│   ├── proguard-rules.pro                 <- Reglas de optimización ProGuard/R8
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml        <- Manifiesto oficial de la aplicación
│           ├── java/com/SOSteamos/androidapp/
│           │   ├── AuthMenuActivity.java  <- Menú de autenticación
│           │   ├── LoginActivity.java     <- Inicio de sesión con Firebase
│           │   ├── MainActivity.java      <- Actividad principal en Java
│           │   ├── RegisterActivity.java  <- Registro de usuario con Firebase
│           │   └── SplashActivity.java    <- Pantalla de portada
│           └── res/
│               ├── drawable/              <- Iconos y vectores gráficos (XML)
│               ├── layout/                <- Diseños visuales de las pantallas
│               ├── mipmap-anydpi-v26/     <- Iconos adaptativos de lanzamiento
│               ├── values/
│               │   ├── colors.xml         <- Paleta de colores Steam OS
│               │   ├── strings.xml        <- Cadenas de texto
│               │   └── themes.xml         <- Tema Material 3
│               └── values-night/
│                   └── themes.xml         <- Tema Material 3 (Modo Oscuro)
```

---

## Como Abrir el Proyecto en Android Studio

1. Abre **Android Studio**.
2. En la pantalla de bienvenida o en el menú superior, selecciona **File > Open...** (o **Open Project**).
3. Navega hasta la carpeta raíz donde se encuentra este proyecto (`Sistemas Operativo Steam OS`) y selecciónala.
4. Presiona **OK**.
5. Android Studio comenzará automáticamente la sincronización de Gradle (*Gradle Sync*), descargando las librerías necesarias.

---

## Como Compilar y Ejecutar

### Opción 1: Desde Android Studio
- Conecta un dispositivo físico con depuración USB o inicia un emulador Android (AVD).
- Haz clic en el botón verde de **Run** en la barra de herramientas superior (o presiona `Shift + F10`).

### Opción 2: Desde la Terminal (Línea de Comandos)

En **Windows**:
```cmd
gradlew.bat assembleDebug
```

En **Linux / macOS**:
```bash
./gradlew assembleDebug
```

El archivo `.apk` de prueba resultante se generará en:
`app/build/outputs/apk/debug/app-debug.apk`

---

## Como Extender este Proyecto

### 1. Agregar una Nueva Pantalla (Activity)
1. En Android Studio, haz clic derecho sobre el paquete `com.SOSteamos.androidapp` > **New > Activity > Empty Views Activity**.
2. Asígnale un nombre (ej. `DetalleActivity`).
3. Para navegar desde `MainActivity` hacia tu nueva actividad, puedes usar un `Intent` en Java:
   ```java
   Intent intent = new Intent(MainActivity.this, DetalleActivity.class);
   startActivity(intent);
   ```

### 2. Cambiar el Nombre o Textos de la App
Edita el archivo [`app/src/main/res/values/strings.xml`](file:///app/src/main/res/values/strings.xml) para modificar el nombre visible o los mensajes de la interfaz.

### 3. Paleta de Colores Steam / SteamOS
El proyecto cuenta con la paleta de colores oficial de Steam definida en [`app/src/main/res/values/colors.xml`](file:///app/src/main/res/values/colors.xml):
- **Steam Dark Background** (`#171A21`): Fondo base en negro obsidiana y barras del sistema.
- **Steam Canvas Navy** (`#1B2838`): Fondo profundo para vistas principales y secciones.
- **Steam Card Surface** (`#212D3D`): Superficie elevada para tarjetas y contenedores.
- **Steam Card Stroke** (`#324860`): Borde sutil y elegante de tarjetas.
- **Steam Cyan Accent** (`#66C0F4`): Cyan icónico de Steam para números, badges y enlaces.
- **Steam Action Blue** (`#1A9FFF`): Azul vibrante de interacción para botones principales.
- **Steam Slate Variant** (`#2A475E`): Pizarra intermedia para botones tonales y badges.
- **Steam Online Green** (`#A4D007`): Verde característico de estado en línea / jugando.
