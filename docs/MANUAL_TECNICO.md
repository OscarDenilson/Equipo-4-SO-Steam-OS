# Manual Técnico — SOSteam OS

**Proyecto Integrador de Sistemas Operativos**  
**Nombre de la Aplicación:** SOSteam OS  
**Paquete:** `com.SOSteamos.androidapp`  
**Lenguaje:** Java 17 (Android SDK API 26 a 34)  
**Base de Datos y Nube:** Google Firebase (Firestore, Authentication, Storage)  

---

## 1. Arquitectura del Sistema

La aplicación está construida sobre una arquitectura modular nativa para Android, aprovechando los componentes de **Android Jetpack** y **Google Firebase Cloud Services**:

```mermaid
graph TD
    UI[Capa de Presentación / UI: Activities y ViewBinding]
    Adapter[Capa de Adaptadores: IntegrantesAdapter, FundamentalesAdapter, PortadasAdapter]
    Manager[Capa de Datos Centralizada: FirebaseManager Singleton]
    Auth[Firebase Authentication: Control RBAC de Usuarios]
    Firestore[(Cloud Firestore: Base de Datos NoSQL en Tiempo Real)]
    Storage[(Firebase Cloud Storage: Archivos Binarios PDF)]

    UI --> Adapter
    UI --> Manager
    Adapter --> UI
    Manager --> Auth
    Manager --> Firestore
    Manager --> Storage
```

### Principios y Patrones Implementados:
- **Singleton Pattern:** `FirebaseManager` gestiona todas las conexiones a Firestore, Storage y FirebaseAuth de forma centralizada.
- **Observer / Reactive Real-time:** Uso intensivo de `addSnapshotListener` para sincronizar cambios en tiempo real entre múltiples dispositivos sin requerir peticiones manuales.
- **ViewBinding:** Eliminación de `findViewById` en favor de enlaces de vistas tipados y seguros contra nulos en tiempo de compilación.
- **Role-Based Access Control (RBAC):** Restricciones de operaciones de modificación, subida y eliminación en base a listas de administradores autorizados.

---

## 2. Diccionario de Datos

El sistema utiliza **Cloud Firestore** como base de datos NoSQL documental y **Cloud Storage** para el almacenamiento de archivos binarios. A continuación se detalla la estructura formal de cada entidad.

### 2.1. Colección: `integrantes`
Almacena el registro de los miembros del equipo, sus credenciales estudiantiles y sus actividades individuales.

| Campo | Tipo de Dato | Nulable | Descripción | Ejemplo / Valores Permitidos |
| :--- | :--- | :--- | :--- | :--- |
| `id` | `String` (PK) | No | Identificador único del documento en Firestore. | `"member_1789602914_4512"` o `"seed_1"` |
| `nombre` | `String` | No | Nombre completo del integrante. Usado para orden alfabético. | `"Óscar García Treviño"` |
| `matricula` | `String` | No | Matrícula de estudiante de la facultad. | `"1948201"` |
| `participacion`| `int` | No | Porcentaje de participación (0 a 200%). | `100` (Base), `125` (Excedente) |
| `rolProyecto` | `String` | Sí | Rol o función asignada dentro del equipo. | `"Líder de Proyecto & Desarrollador"` |
| `fotoResId` | `int` | Sí | Recurso drawable asignado al avatar por defecto. | `2131165312` (`R.drawable.ic_avatar_default`) |
| `uid` | `String` | Sí | UID de FirebaseAuth del usuario que creó el apartado. | `"8f7D91aBcXe..."` |
| `fechaCreacion`| `String` | Sí | Estampa de tiempo legible de creación del registro. | `"2026-09-16 17:30:00"` |
| `actividadesIndividuales` | `Array<Map>` | Sí | Lista de actividades personales del miembro. | *Ver estructura secundaria abajo* |

#### Estructura Secundaria: `ActividadIndividual` (Sub-objeto dentro del Array)
| Sub-campo | Tipo | Descripción |
| :--- | :--- | :--- |
| `id` | `String` | Identificador de la actividad individual. |
| `titulo` | `String` | Nombre de la tarea asignada (ej. *"Módulo de Kernel"*). |
| `descripcion` | `String` | Detalle de la implementación técnica. |
| `ponderacion` | `String` | Ponderación porcentual (ej. *"25%"*). |
| `estado` | `String` | Estatus de cumplimiento (*"Entregada"*, *"En Progreso"*). |
| `fechaEntrega`| `String` | Fecha límite programada. |
| `documentosPdf`| `Array<Map>`| Lista de archivos PDF adjuntos (`id`, `nombre`, `downloadUrl`, `storagePath`). |

---

### 2.2. Colección: `fundamentales`
Almacena las Actividades Fundamentales de aprendizaje correspondientes al programa de la unidad de aprendizaje.

| Campo | Tipo de Dato | Nulable | Descripción | Ejemplo / Restricciones |
| :--- | :--- | :--- | :--- | :--- |
| `id` | `String` (PK) | No | Identificador único del documento en Firestore. | `"fundamental_1789603001"` |
| `numero` | `String` | No | Etiqueta secuencial para ordenamiento canónico. | `"Fundamental 1"`, `"Fundamental 2"` |
| `titulo` | `String` | No | Título descriptivo de la actividad fundamental. | `"Introducción y Arquitectura de SteamOS"` |
| `descripcion`| `String` | Sí | Objetivos, temario e instrucciones de entrega. | `"Investigación documental sobre la evolución..."` |
| `ponderacion`| `String` | No | Porcentaje de la calificación final del semestre. | `"20%"` |
| `fechaEntrega`| `String` | No | Fecha oficial programada para la revisión. | `"25 de Agosto, 2026"` |
| `estado` | `String` | No | Estatus de evaluación docente. | `"Entregada y Aprobada"`, `"En Desarrollo"` |
| `pdfUrl` | `String` | Sí | URL pública de descarga desde Firebase Storage. | `"https://firebasestorage.googleapis.com/..."` |
| `pdfName` | `String` | Sí | Nombre original del archivo PDF subido. | `"AF1_Equipo4_SteamOS.pdf"` |

---

### 2.3. Colección: `portadas_revisadas`
Gestiona el expediente de carátulas institucionales y documentos aprobados y firmados por el profesor de la asignatura.

| Campo | Tipo de Dato | Nulable | Descripción | Ejemplo / Restricciones |
| :--- | :--- | :--- | :--- | :--- |
| `id` | `String` (PK) | No | Identificador único del documento. | `"portada_1789603881_9912"` |
| `titulo` | `String` | No | Título de la portada o acta de entrega. | `"Portada Oficial FIME - Sistemas Operativos"` |
| `actividadAsociada` | `String` | Sí | Referencia a la actividad correspondiente. | `"Fundamental 1"`, `"General"`, `"Proyecto"` |
| `fechaRevision` | `String` | No | Fecha en que el docente validó la entrega. | `"28 de Agosto, 2026"` |
| `calificacion` | `String` | No | Calificación numérica o estatus cualitativo. | `"100 / 100"`, `"REVISADA Y APROBADA"` |
| `revisor` | `String` | No | Nombre o cargo del evaluador académico. | `"Docente Titular"` |
| `observaciones` | `String` | Sí | Comentarios, correcciones o rúbrica de revisión. | `"Formato institucional conforme a los lineamientos."` |
| `pdfUrl` | `String` | Sí | Enlace al archivo digital en Firebase Storage. | `"https://firebasestorage.googleapis.com/..."` |
| `pdfNombre` | `String` | Sí | Nombre del archivo guardado. | `"portada_revisada.pdf"` |

---

### 2.4. Estructura de Almacenamiento en Firebase Storage

```text
gs://<bucket-name>/
├── integrantes/
│   └── {uid}/
│       └── {timestamp}_{nombre_archivo}.pdf
├── fundamentales/
│   └── {id_fundamental}/
│       └── {timestamp}_{nombre_archivo}.pdf
└── portadas_revisadas/
    └── {id_portada}/
        └── portada_{timestamp}.pdf
```

---

## 3. Partes Vitales del Código Fuente

### 3.1. Gestión Centralizada y Control de Acceso RBAC (`FirebaseManager.java`)
Define la verificación de correos con privilegios administrativos y la escucha en tiempo real sin re-siembra forzada al borrar:

```java
// Archivo: app/src/main/java/com/SOSteamos/androidapp/data/FirebaseManager.java

public class FirebaseManager {

    // Lista blanca de correos con facultades administrativas
    private static final List<String> ADMIN_EMAILS = Arrays.asList(
            "oscar@gmail.com",
            "emiliano@gmail.com"
    );

    public boolean isAdmin() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return false;
        String email = user.getEmail();
        if (email == null) return false;
        return ADMIN_EMAILS.contains(email.trim().toLowerCase(Locale.ROOT));
    }

    // Escucha en tiempo real de Fundamentales respetando la eliminación permanente
    public ListenerRegistration listenFundamentales(OnFundamentalesChangedListener listener) {
        return db.collection("fundamentales")
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null) {
                        if (listener != null) listener.onError(e);
                        return;
                    }

                    // Si el usuario eliminó todas, entregar lista vacía y no regenerar
                    if (snapshots == null || snapshots.isEmpty()) {
                        if (listener != null) listener.onFundamentalesChanged(new ArrayList<>());
                        return;
                    }

                    List<Fundamental> lista = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        Fundamental item = doc.toObject(Fundamental.class);
                        item.setId(doc.getId());
                        lista.add(item);
                    }
                    lista.sort((a, b) -> {
                        String numA = a.getNumero() != null ? a.getNumero() : "";
                        String numB = b.getNumero() != null ? b.getNumero() : "";
                        return numA.compareTo(numB);
                    });
                    if (listener != null) listener.onFundamentalesChanged(lista);
                });
    }
}
```

---

### 3.2. Barra de Participación Dinámica Bicolor (`IntegrantesActivity.java`)
Lógica que garantiza una barra base al 100% en verde y activa una segunda barra azul para aportaciones extraordinarias:

```java
// Archivo: app/src/main/java/com/SOSteamos/androidapp/IntegrantesActivity.java

private void configurarBarraParticipacion(ActivityDetalleIntegranteBinding binding, int porcentaje) {
    if (porcentaje <= 100) {
        // Participación normal: Barra base verde llena según porcentaje
        binding.progressParticipacionBase.setProgress(Math.max(0, porcentaje));
        binding.progressParticipacionExtra.setVisibility(View.GONE);
        binding.tvBadgeBase.setVisibility(View.GONE);
        binding.tvBadgeExtra.setVisibility(View.GONE);
    } else {
        // Participación superior al 100%:
        // 1. Barra base permanece al 100% en Verde Steam
        binding.progressParticipacionBase.setProgress(100);

        // 2. Se activa la barra secundaria para el excedente en Azul Steam
        int extra = porcentaje - 100;
        binding.progressParticipacionExtra.setMax(100);
        binding.progressParticipacionExtra.setProgress(Math.min(extra, 100));
        binding.progressParticipacionExtra.setVisibility(View.VISIBLE);

        // 3. Mostrar indicadores numéricos
        binding.tvBadgeBase.setText("● Base: 100%");
        binding.tvBadgeBase.setVisibility(View.VISIBLE);
        binding.tvBadgeExtra.setText("● Adicional: +" + extra + "%");
        binding.tvBadgeExtra.setVisibility(View.VISIBLE);
    }
}
```

---

### 3.3. Creación Múltiple con IDs Únicos para Administradores
Permite a los administradores registrar tantos integrantes como deseen sin riesgo de colisión ni sobrescritura de documentos:

```java
// Generación de identificador único independiente del UID del administrador:
String memberId = "member_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 9000 + 1000);
nuevo.setId(memberId);
nuevo.setUid(memberId);

FirebaseManager.getInstance().saveIntegrante(nuevo, new FirebaseManager.OnOperationCompleteListener() {
    @Override
    public void onSuccess() {
        Toast.makeText(IntegrantesActivity.this, "Integrante creado exitosamente", Toast.LENGTH_SHORT).show();
    }
    @Override
    public void onError(Exception e) {
        Toast.makeText(IntegrantesActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
    }
});
```

---

### 3.4. Apertura Multi-Nivel de Archivos PDF (`FundamentalesActivity.java`)
Garantiza que cualquier archivo PDF pueda ser abierto en el dispositivo móvil sin fallar por falta de aplicaciones instaladas:

```java
// Archivo: app/src/main/java/com/SOSteamos/androidapp/FundamentalesActivity.java

private void abrirPdf(String pdfUrl) {
    if (pdfUrl == null || pdfUrl.trim().isEmpty()) {
        Toast.makeText(this, "No hay documento PDF disponible.", Toast.LENGTH_SHORT).show();
        return;
    }

    Uri uri = Uri.parse(pdfUrl.trim());
    Intent intent = new Intent(Intent.ACTION_VIEW);
    intent.setDataAndType(uri, "application/pdf");
    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_GRANT_READ_URI_PERMISSION);

    try {
        // Nivel 1: Intent nativo con lector PDF local (Adobe Reader, Drive, etc.)
        startActivity(intent);
    } catch (Exception e1) {
        try {
            // Nivel 2: Visor en la nube de Google Docs
            String webUrl = pdfUrl;
            if (pdfUrl.startsWith("http://") || pdfUrl.startsWith("https://")) {
                webUrl = "https://docs.google.com/viewer?url=" + Uri.encode(pdfUrl);
            }
            Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(webUrl));
            webIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(webIntent);
        } catch (Exception e2) {
            // Nivel 3: Navegador web predeterminado
            Intent directIntent = new Intent(Intent.ACTION_VIEW, uri);
            directIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(directIntent);
        }
    }
}
```

---

## 4. Requisitos del Entorno y Compilación

- **Gradle Version:** Gradle Wrapper 8.9
- **Android Gradle Plugin (AGP):** 8.8.0
- **Compile SDK:** 34 (Android 14)
- **Min SDK:** 26 (Android 8.0 Oreo)
- **Target SDK:** 34

### Comando de Compilación:
```powershell
# Compilación limpia y generación del APK de depuración:
cmd.exe /c "gradlew.bat assembleDebug"
```
**Ruta del APK resultante:**
```text
app/build/outputs/apk/debug/app-debug.apk
```
