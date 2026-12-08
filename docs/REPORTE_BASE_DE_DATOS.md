# Reporte Técnico de Arquitectura y Funcionamiento de la Base de Datos
## SOSteam OS — Proyecto Integrador de Sistemas Operativos
**Facultad de Ingeniería Mecánica y Eléctrica (FIME) — UANL**  
**Unidad de Aprendizaje:** Sistemas Operativos  
**Equipo / Brigada:** Equipo 4  
**Fecha de Emisión:** 16 de Octubre de 2026  

---

## 1. Resumen Ejecutivo

El presente reporte técnico describe detalladamente la arquitectura, configuración, esquemas de datos, flujos operacionales y políticas de seguridad del subsistema de base de datos implementado en la aplicación móvil **SOSteam OS**.

La aplicación implementa una infraestructura de datos basada en la plataforma **Google Firebase**, compuesta por:
1. **Cloud Firestore:** Base de datos NoSQL documental y reactiva en tiempo real para el almacenamiento persistente y consulta de entidades del sistema.
2. **Cloud Storage for Firebase:** Servicio de almacenamiento de objetos binarios en la nube para documentos en formato PDF e imágenes escaneadas de alta resolución.
3. **Firebase Authentication:** Proveedor de identidad que gestiona credenciales de usuario mediante tokens criptográficos JWT y UUIDs únicos.
4. **Capa de Persistencia y Caché Híbrido (`FirebaseManager` & `EquipoDataRepository`):** Arquitectura cliente en Java diseñada bajo el patrón Singleton con soporte offline, reflejo optimista en interfaz gráfica y semillado automático de datos (*auto-seeding*).

---

## 2. Diagrama de Arquitectura del Subsistema de Datos

```mermaid
graph TD
    subgraph "Cliente Android (SOSteam OS)"
        UI[Actividades & Vistas XML]
        Adapters[RecyclerView Adapters & ViewHolders]
        FM[FirebaseManager Singleton]
        Cache[EquipoDataRepository / Local Fallback]
    end

    subgraph "Google Firebase Cloud Platform"
        Auth[Firebase Authentication\nTokens JWT & UIDs]
        Firestore[(Cloud Firestore\nNoSQL Database)]
        Storage[(Cloud Storage\nPDFs & Imágenes)]
    end

    UI <--> Adapters
    Adapters <--> FM
    FM <--> Cache
    FM -->|Autenticación y Roles| Auth
    FM <-->|addSnapshotListener / Set / Delete| Firestore
    FM <-->|putFile / getDownloadUrl| Storage
```

---

## 3. Topología de Colecciones en Cloud Firestore

Cloud Firestore organiza la información en colecciones que contienen documentos JSON heterogéneos. En **SOSteam OS**, se definieron 5 colecciones principales:

### 3.1. Colección `integrantes`
Gestiona la plantilla de integrantes de la brigada, sus asignaciones individuales y ponderación en el proyecto.
* **Identificador de Documento (`id`):** Alfanumérico ("1", "2", o UID generado).
* **Campos:**
  * `id` (`String`): Clave primaria única del integrante.
  * `nombre` (`String`): Nombre completo del alumno.
  * `matricula` (`String`): Matrícula institucional de FIME.
  * `porcentajeParticipacion` (`int`): Porcentaje de contribución activa al proyecto (0 a 100%).
  * `fotoUrl` (`String`): Enlace de la fotografía de perfil alojada en Storage o recurso predeterminado.
  * `rol` (`String`): Rol asignado (ej. *Líder de Proyecto & Desarrollador*).
  * `uid` (`String`): Identificador del usuario propietario en Firebase Auth.
  * `actividades` (`List<ActividadIndividual>`): Lista embebida de actividades individuales realizadas:
    * `titulo` (`String`)
    * `descripcion` (`String`)
    * `fecha` (`String`)
    * `estatus` (`String`: *Completada*, *En Progreso*, *Pendiente*)

### 3.2. Colección `fundamentales`
Almacena las evidencias y evaluaciones de las Actividades Fundamentales del curso de Sistemas Operativos.
* **Identificador de Documento (`id`):** `fundamental_X` o `fund_timestamp`.
* **Campos:**
  * `id` (`String`): ID único.
  * `numero` (`int`): Número correlativo de la fundamental (1 a 5).
  * `titulo` (`String`): Título formal de la actividad temática.
  * `tema` (`String`): Eje temático (Procesos, Memoria, Archivos, Concurrencia, etc.).
  * `ponderacion` (`int`): Puntos porcentuales asignados en la ponderación académica.
  * `estatus` (`String`): Estado de entrega (*Entregada*, *Revisada*, *Pendiente*).
  * `fechaEntrega` (`String`): Fecha límite o de registro.
  * `calificacion` (`String`): Calificación cuantitativa o cualitativa obtenida.
  * `pdfUrl` (`String`): Enlace público de descarga del documento entregado en Storage.
  * `pdfNombre` (`String`): Nombre original del archivo PDF adjunto.
  * `descripcion` (`String`): Criterios de evaluación y resumen técnico.

### 3.3. Colección `portadas_revisadas`
Documentación y resguardo de carátulas institucionales y formatos oficiales validados y firmados por el docente titular.
* **Campos:**
  * `id` (`String`): Clave única (`portada_timestamp`).
  * `titulo` (`String`): Título de la carátula o formato institucional.
  * `actividadAsociada` (`String`): Identificador de la fundamental a la que corresponde.
  * `fechaRevision` (`String`): Fecha en que fue revisada.
  * `calificacion` (`String`): Calificación asentada por el docente.
  * `revisor` (`String`): Nombre o cargo del docente revisor.
  * `observaciones` (`String`): Anotaciones y retroalimentación pedagógica.
  * `pdfUrl` (`String`): URL de descarga del documento escaneado.
  * `pdfNombre` (`String`): Nombre de archivo digital.
  * `aprobada` (`boolean`): Bandera booleana de aprobación.

### 3.4. Colección `conclusiones_personales`
Conclusiones reflexivas y técnicas registradas en formato digital por cada integrante.
* **Campos:**
  * `id` (`String`): ID único (`conc_timestamp`).
  * `uid` (`String`): UID del autor para control de permisos.
  * `nombre` (`String`): Nombre del integrante.
  * `rolOMatricula` (`String`): Matrícula institucional y rol desempeñado.
  * `texto` (`String`): Cuerpo de la conclusión técnica individual.
  * `fecha` (`String`): Marca temporal legible de registro.

### 3.5. Colección `conclusiones_a_mano` (Tercera Categoría con Regla de Unicidad)
Categoría especializada para la digitalización y resguardo de conclusiones manuscritas físicas, escaneadas por los alumnos.
* **Regla de Integridad:** **Máximo 1 documento por usuario**.
* **Campos:**
  * `id` (`String`): ID único del registro (`mano_timestamp`).
  * `userId` (`String`): UID del usuario autenticado que subió el documento (garantiza la relación 1:1).
  * `nombre` (`String`): Nombre del estudiante o integrante.
  * `matriculaORol` (`String`): Matrícula oficial o rol en la brigada.
  * `documentoUrl` (`String`): URL segura en Firebase Storage o URI local resuelta.
  * `documentoNombre` (`String`): Nombre del archivo PDF o imagen (`.pdf`, `.jpg`, `.png`).
  * `fecha` (`String`): Fecha de digitalización y registro.
  * `observaciones` (`String`): Notas adicionales de la conclusión manuscrita.

---

## 4. Diagrama Entidad-Relación de Firestore

```mermaid
erDiagram
    INTEGRANTES ||--o{ ACTIVIDADES_INDIVIDUALES : contiene
    INTEGRANTES {
        string id PK
        string nombre
        string matricula
        int porcentajeParticipacion
        string fotoUrl
        string rol
        string uid FK
    }
    ACTIVIDADES_INDIVIDUALES {
        string titulo
        string descripcion
        string fecha
        string estatus
    }
    FUNDAMENTALES {
        string id PK
        int numero
        string titulo
        string tema
        int ponderacion
        string estatus
        string fechaEntrega
        string calificacion
        string pdfUrl
        string pdfNombre
        string descripcion
    }
    PORTADAS_REVISADAS {
        string id PK
        string titulo
        string actividadAsociada
        string fechaRevision
        string calificacion
        string revisor
        string observaciones
        string pdfUrl
        string pdfNombre
        boolean aprobada
    }
    CONCLUSIONES_PERSONALES {
        string id PK
        string uid FK
        string nombre
        string rolOMatricula
        string texto
        string fecha
    }
    CONCLUSIONES_A_MANO {
        string id PK
        string userId FK "Único por usuario (1:1)"
        string nombre
        string matriculaORol
        string documentoUrl
        string documentoNombre
        string fecha
        string observaciones
    }
```

---

## 5. Almacenamiento de Archivos Binarios (Cloud Storage)

El componente **Firebase Storage** actúa como repositorio de objetos para archivos pesados e inmutables. Se estructuró bajo el siguiente árbol de directorios:

```text
gs://sosteam-os.appspot.com/
├── avatars/
│   └── {userId}/
│       └── avatar_{timestamp}.jpg
├── fundamentales/
│   └── {fundamentalId}/
│       └── {timestamp}_{nombre_sanitizado}.pdf
├── portadas_revisadas/
│   └── {portadaId}/
│       └── {timestamp}_{nombre_sanitizado}.pdf
└── conclusiones_a_mano/
    └── {conclusionId}/
        └── {timestamp}_{nombre_sanitizado}.pdf
```

### 5.1. Políticas de Sanitización de Archivos
Para evitar colisiones de nombres, problemas de codificación URL y vulnerabilidades de inyección en rutas:
```java
String cleanName = (fileName != null && !fileName.trim().isEmpty())
        ? fileName.replaceAll("[^a-zA-Z0-9._-]", "_")
        : ("documento_" + System.currentTimeMillis() + ".pdf");
```

### 5.2. Proceso de Carga y Resolución de URLs
1. El cliente genera un `StorageReference` apuntando a la ruta jerárquica con marca temporal.
2. Se inicia la transferencia con `ref.putFile(fileUri)`.
3. Al finalizar exitosamente la subida, se solicita el enlace público mediante `ref.getDownloadUrl()`.
4. El URL resultante se actualiza de manera atómica en el documento respectivo de Firestore mediante `db.collection(...).document(...).update(...)`.

---

## 6. Dinámica Operativa y Ciclo de Vida (CRUD)

### 6.1. Escucha Reactiva en Tiempo Real (`addSnapshotListener`)
En lugar de sondeos periódicos (*polling*), la aplicación implementa suscripciones reactivas bidireccionales:
- Cuando cualquier usuario o dispositivo realiza una modificación, Firestore emite una notificación *push* con el snapshot de cambios.
- Los listeners actualizan las listas locales en memoria y disparan `adapter.notifyDataSetChanged()`.
- **Prevención de Fugas de Memoria:** Cada `ListenerRegistration` se guarda como referencia de instancia y se desuscribe explícitamente en el método `onDestroy()` de la Actividad correspondiente:
```java
@Override
protected void onDestroy() {
    super.onDestroy();
    if (registrationPersonales != null) registrationPersonales.remove();
    if (registrationAMano != null) registrationAMano.remove();
    binding = null;
}
```

### 6.2. Patrón de Reflejo Optimista (*Optimistic UI*)
Para eliminar la latencia percibida por el usuario sobre redes móviles:
1. Al pulsar "Guardar" o "Eliminar", el elemento se agrega o retira inmediatamente de la lista en memoria del `RecyclerView`.
2. La interfaz se actualiza de forma instantánea (< 16 ms, a 60 fps).
3. Se despacha en segundo plano la petición asíncrona hacia Firebase Firestore / Storage.
4. Si la operación remota falla, se notifica mediante `Toast` y el listener restaura el estado consistente desde el snapshot del servidor.

### 6.3. Semillado Automático (*Auto-Seeding*) y Resiliencia Offline
Si el entorno carece de conexión a Internet o si la base de datos se encuentra completamente vacía tras un reinicio de pruebas:
- `FirebaseManager` detecta `snapshots.isEmpty()`.
- Se inyectan en Firestore los registros por defecto de la brigada mediante `seedInitialConclusiones()` o `seedInitialConclusionesAMano()`.
- Ante errores de red o excepciones `FirebaseFirestoreException`, el sistema recurre al conjunto de datos semilla local sin interrumpir la experiencia del usuario.

---

## 7. Mecanismo de Control para la Regla: 1 Documento por Usuario

Para satisfacer el requerimiento estricto: *"en las conclusiones, crea una tercer categoría de conclusiones a mano donde cada usuario pueda subir 1 documento"*, el sistema implementa la siguiente lógica de validación:

```mermaid
sequenceDiagram
    autonumber
    actor Usuario
    participant View as ConclusionesActivity
    participant DB as Firestore (conclusiones_a_mano)
    participant Storage as Cloud Storage

    Usuario->>View: Clic en "Subir mi Conclusión a Mano"
    View->>View: Obtener UID / Email del Usuario Actual
    View->>View: Buscar si existe registro previo en conclusionesAManoList

    alt Ya tiene un documento registrado (Regla de 1 Documento)
        View-->>Usuario: Muestra AlertDialog: "Documento Ya Registrado"
        Note over View,Usuario: Opciones: [Reemplazar] [Ver Documento] [Cancelar]
        opt Usuario elige "Reemplazar"
            View->>Usuario: Abre diálogo con datos pre-cargados
            Usuario->>View: Selecciona nuevo archivo (PDF/Img) y pulsa "Reemplazar"
            View->>DB: Actualiza documento existente en Firestore
            View->>Storage: Sube y sustituye archivo en Cloud Storage
            View-->>Usuario: Confirmación: "Documento reemplazado exitosamente"
        end
    else No tiene documento registrado
        View->>Usuario: Abre diálogo "Subir Conclusión a Mano"
        Usuario->>View: Completa formulario y selecciona archivo
        View->>DB: Crea nuevo documento con UID del usuario
        View->>Storage: Sube archivo a Cloud Storage
        View-->>Usuario: Confirmación: "Conclusión a mano guardada exitosamente"
    end
```

---

## 8. Seguridad, Roles y Autorización

### 8.1. Control de Acceso Basado en Roles (RBAC)
`FirebaseManager` define una lista de correos con privilegios administrativos (`ADMIN_EMAILS`):
* `oscar@gmail.com`
* `emiliano@gmail.com`

* **Permisos de Administrador:**
  * Crear, editar y eliminar actividades fundamentales.
  * Registrar y eliminar portadas oficiales revisadas.
  * Modificar porcentajes de participación y datos generales de la brigada.
* **Permisos de Integrante / Alumno Autenticado:**
  * Subir y editar su conclusión personal.
  * Subir, ver y reemplazar su único documento de conclusión manuscrita a mano.
  * Visualizar todo el material del proyecto integrador SteamOS.
* **Permisos de Modo Invitado / Demo:**
  * Lectura completa de todas las secciones, módulos y documentos para fines de revisión docente.

---

## 9. Métricas y Estado Actual de la Base de Datos

| Colección | Documentos Activos | Soporte de Archivos en Storage | Estado de Sincronización |
| :--- | :---: | :---: | :---: |
| `integrantes` | 4 miembros registrados | Sí (`avatars/`) | Tiempo real activo |
| `fundamentales` | 5 entregas ponderadas | Sí (`fundamentales/`) | Tiempo real activo |
| `portadas_revisadas` | Carátulas aprobadas | Sí (`portadas_revisadas/`) | Tiempo real activo |
| `conclusiones_personales` | 4 conclusiones teóricas | N/A (texto nativo) | Tiempo real activo |
| `conclusiones_a_mano` | Registros manuscritos individuales | Sí (`conclusiones_a_mano/`) | Tiempo real activo (1 doc/usuario) |

---

## 10. Conclusión del Reporte

El subsistema de base de datos de **SOSteam OS** combina la agilidad de una base de datos distribuida NoSQL en la nube con la robustez requerida para un proyecto de grado en Sistemas Operativos. La incorporación de la tercera categoría de **Conclusiones a Mano** consolida el cumplimiento de los requerimientos académicos, garantizando integridad referencial, almacenamiento seguro de evidencias digitales y control estricto de unicidad por integrante.
