# Manual de Usuario — SOSteam OS

**Aplicación Móvil para Sistemas Operativos (Equipo 4)**  
*Universidad Autónoma de Nuevo León • FIME*  
**Versión de la Aplicación:** 1.0 (Build Debug)  
**Sistema Operativo Objetivo:** Android 8.0 (API 26) o superior  

---

## 1. Introducción y Bienvenida

Bienvenido a **SOSteam OS**, la aplicación móvil oficial diseñada para la materia de **Sistemas Operativos**. Esta herramienta centraliza toda la gestión académica del equipo, el seguimiento de entregas y una exhaustiva investigación técnica sobre el sistema operativo **SteamOS** de Valve Corporation.

### Características Principales:
- **Autenticación en la Nube:** Inicio de sesión seguro con Firebase Authentication y Modo Invitado para evaluación ágil.
- **Gestión Integral de Integrantes:** Control de participación porcentual con visualización gráfica diferenciada, roles de brigada y ordenamiento alfabético automático.
- **Actividades Fundamentales y Portadas Revisadas:** Plataforma de doble pestaña para consultar tareas, calificaciones, observaciones del docente y lectura de archivos PDF en visor integrado.
- **Módulo Educativo SteamOS:** Compendio completo sobre arquitectura de software libre, sistema de archivos inmutable, micro-compositor Wayland Gamescope y capa de compatibilidad Proton.

---

## 2. Acceso y Autenticación

Al iniciar la aplicación tras la pantalla de portada interactiva, se presenta el portal de acceso al sistema.

### Opciones de Ingreso:
1. **Iniciar Sesión con Correo y Contraseña:**
   - Introduce tu correo electrónico y contraseña registrados.
   - Si tu cuenta posee privilegios de administrador (`oscar@gmail.com` o `emiliano@gmail.com`), el sistema desbloqueará automáticamente herramientas de edición, subida de documentos y eliminación.
2. **Registro de Nueva Cuenta:**
   - Si eres un nuevo integrante o alumno, presiona **"Crear Cuenta"**, completa tu nombre, correo y contraseña. Tu cuenta quedará vinculada en Firebase.
3. **Modo Invitado (Demo):**
   - Diseñado para revisiones rápidas por parte de docentes o evaluadores externos. Permite explorar todos los módulos y documentos en modo de solo lectura sin necesidad de ingresar credenciales.

---

## 3. Menú Principal y Navegación

El Menú Principal es el centro neurálgico de **SOSteam OS**. Su diseño optimizado estilo Steam Dark facilita el acceso a los tres módulos principales de la aplicación:

### Componentes de la Pantalla:
- **Barra Superior:** Muestra el logotipo de Steam, el nombre oficial **SOSteam OS** y el estado de sincronización.
- **Banner de Estado:** Indica el usuario conectado y su estado de conexión en línea (Online).
- **Módulo 1: Introducción del Proyecto:** Resumen de fundamentos, objetivos y arquitectura (primera opción del menú).
- **Módulo 2: Integrantes del Equipo:** Acceso a la tabla de miembros, roles y porcentajes.
- **Módulo 3: Fundamentales del Equipo:** Acceso a actividades académicas y portadas revisadas con previsualización visual de archivos.
- **Módulo 4: Proyecto Integrador:** Módulo temático de investigación con distintivo **STEAM OS**.
- **Módulo 5: Conclusiones:** Conclusión general del proyecto y conclusiones personales individuales donde cada quien puede cargar la suya.
- **Panel de Sesión:** Permite consultar los datos del usuario activo y el botón para cerrar sesión de manera segura.

---

## 4. Módulo de Integrantes del Equipo

Esta sección presenta el directorio oficial de los miembros de la brigada y su contribución al proyecto.

### 4.1. Visualización de la Tabla de Integrantes
La tabla organiza a los miembros en 4 columnas esenciales:
1. **Foto / Avatar:** Representación gráfica institucional.
2. **Nombre Completo:** Ordenado de forma automática en estricto orden alfabético (A-Z).
3. **Matrícula:** Identificador estudiantil de FIME / UANL.
4. **Participación (%):** Indicador visual de contribución al proyecto.

### 4.2. Funcionamiento de la Barra de Participación Dinámica
La barra de progreso implementa un algoritmo visual de alto impacto:
- **Participación hasta el 100%:** La barra base se rellena proporcionalmente en color **Verde Steam** (`#A4D007`). Al llegar al 100%, se muestra completamente llena.
- **Participación superior al 100% (Aportación Extraordinaria):**
  - La barra base permanece al 100% en color verde.
  - Se activa inmediatamente una **segunda barra en color Azul Steam** (`#1A9FFF`) que representa el excedente (por ejemplo, +20%).
  - Se visualizan badges claros: `● Base: 100%` en verde y `● Adicional: +X%` en azul.

### 4.3. Creación y Edición de Apartados
- **Usuarios Regulares (No Administradores):**
  - Cuentan con el botón flotante **"Crear mi apartado"**.
  - Cada usuario puede crear **exactamente 1 apartado personal**.
  - Una vez creado su apartado, el botón desaparece automáticamente de la interfaz para evitar duplicados.
- **Administradores:**
  - Tienen la facultad de crear múltiples integrantes con identificadores únicos ilimitados.
  - Pueden modificar la participación porcentual (de 0 a 200%) mediante el diálogo de ajuste rápido.
  - Tienen permisos para editar o eliminar cualquier ficha de integrante.

---

## 5. Módulo de Fundamentales y Portadas Revisadas

El módulo de entregas académicas está organizado en dos secciones temáticas accesibles mediante pestañas (**TabLayout**):

### 5.1. Pestaña 1: Actividades Fundamentales
Despliega las tareas y prácticas de laboratorio del curso:
- **Tarjetas de Actividad:** Muestran número de fundamental, título, ponderación (ej. 20%), fecha límite y estatus (*Entregada y Aprobada*, *En Desarrollo*, *Programada*).
- **Acciones Disponibles:**
  - **Ver Detalle:** Abre un modal con la descripción completa, objetivos y requerimientos de la actividad.
  - **Ver PDF:** Si la actividad cuenta con documento digital cargado, abre el archivo en el visor integrado del dispositivo, Google Docs Viewer o navegador.
  - **Adjuntar PDF (Solo Administradores):** Permite subir archivos PDF locales hacia Firebase Storage.
  - **Eliminar (Solo Administradores):** Elimina la actividad de forma permanente.
  - **Eliminación Permanente:** Al eliminar todas las actividades, estas **permanecen eliminadas** y no se regeneran automáticamente.

### 5.2. Pestaña 2: Portadas Revisadas
Dedicada exclusivamente a las carátulas institucionales y actas de revisión aprobadas por el docente:
- **Datos Registrados:** Título de la portada, actividad asociada, fecha de revisión docente, revisor (ej. *Docente Titular*), calificación (ej. *100/100* o distintivo *REVISADA Y APROBADA* en verde) y observaciones.
- **Visualización de Documento:** Botón directo **"Ver Portada"** para consultar el PDF con la firma y rúbrica correspondiente.
- **Gestión Administrativa:** Botón flotante **"Subir Portada"** para capturar nuevas carátulas con su archivo adjunto.

---

## 6. Módulo del Proyecto Integrador: SteamOS

Este módulo constituye el núcleo de investigación del equipo respecto al sistema operativo **SteamOS** de Valve Corporation.

### 6.1. Cabecera Hero y Portal Oficial
- Contiene el logotipo de Steam, insignia `SISTEMA OPERATIVO DE VALVE`, resumen y badges tecnológicos (`Linux Kernel`, `Proton`, `Gamescope`, `KDE Plasma`).
- **Botón Interactivo:** *"Visitar Portal Oficial de SteamOS"* que enlaza de manera directa a la tienda oficial de Valve:  
  `https://store.steampowered.com/steamos/?l=spanish`.

### 6.2. Navegación por Chips Temáticos
Permite filtrar o saltar fluidamente entre los capítulos del proyecto:
1. **1. Visión General y Filosofía:** Definición oficial de Valve, plataforma abierta de Linux con control total del usuario y transición tecnológica de Debian a Arch Linux.
2. **2. Características Clave del Sistema:** Integración total con Steam Cloud, Chat de voz, grabación de partidas nativa (*Steam Game Recording*), suspensión instantánea (*Quick Suspend/Resume*) y remapeo universal *Steam Input*.
3. **3. Compatibilidad y Capa Proton:** Explicación técnica de Proton (Wine + DXVK + VKD3D a Vulkan) con más de 18,000 títulos compatibles de Windows en Linux y categorías del programa **Steam Deck Verified** (*Verificado*, *Jugable*, *No Compatible*, *Desconocido*).
4. **4. Arquitectura Interna de SO:** Análisis académico del sistema de archivos inmutable (particionado dual A/B de solo lectura), almacenamiento persistente en `/home`, micro-compositor Wayland Gamescope y sandbox con Flatpak.
5. **5. Modo Escritorio (KDE Plasma):** Transformación de la consola en PC de trabajo, tienda de software Discover, navegadores, suites ofimáticas y emulación retro.
6. **6. Hardware y Expansión:** Consolas oficiales Steam Deck (LCD/OLED), alianza con **Lenovo Legion Go S** y apertura universal a PCs.

---

## 7. Módulo de Conclusiones

Este módulo reúne la síntesis global del proyecto integrador organizado en dos pestañas:

### 7.1. Pestaña 1: Conclusión General
Exposición académica y técnica de cómo los conceptos de sistemas operativos convergen en SteamOS:
- **Gestión de Procesos:** Eficiencia del Completely Fair Scheduler (CFS).
- **Sistemas de Archivos:** Particionado inmutable A/B y subvolúmenes Btrfs.
- **Compatibilidad Gráfica:** Traducción DirectX a Vulkan con Proton.
- **Seguridad:** Aislamiento de aplicaciones con Flatpak y cgroups.

### 7.2. Pestaña 2: Conclusiones Personales
- Directorio de reflexiones individuales cargadas por cada integrante de la brigada (Óscar, Alejandro, Valeria, Carlos Eduardo).
- **Cargar Conclusión:** Botón interactivo donde cualquier alumno o integrante puede escribir su nombre, rol y conclusión personal para guardarla en tiempo real en la nube.

---

## 8. Preguntas Frecuentes (FAQ)

### ¿Por qué no veo los botones para eliminar o subir PDFs?
Las acciones de modificación profunda están reservadas para usuarios con rol de **Administrador**. Si estás en Modo Invitado o como usuario regular, la aplicación funciona en modo de solo lectura.

### ¿Qué ocurre si no tengo un lector de PDF instalado en mi teléfono?
El sistema incluye un mecanismo de apertura en tres niveles: intenta primero con visores instalados en el sistema; si no encuentra ninguno, enlaza automáticamente con Google Docs Viewer, y si no hay conexión, abre el enlace en tu navegador web predeterminado.
