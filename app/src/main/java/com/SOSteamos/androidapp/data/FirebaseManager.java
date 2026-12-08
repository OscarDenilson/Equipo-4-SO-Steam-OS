package com.SOSteamos.androidapp.data;

import android.content.Context;
import android.net.Uri;
import com.SOSteamos.androidapp.R;
import com.SOSteamos.androidapp.models.ActividadIndividual;
import com.SOSteamos.androidapp.models.Fundamental;
import com.SOSteamos.androidapp.models.Integrante;
import com.SOSteamos.androidapp.models.PdfDocument;
import com.SOSteamos.androidapp.models.PortadaRevisada;
import com.SOSteamos.androidapp.models.ConclusionPersonal;
import com.SOSteamos.androidapp.models.ConclusionAMano;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Gestor centralizado de Firebase (Auth, Firestore y Storage) para la app Steam OS.
 */
public class FirebaseManager {

    private static final List<String> ADMIN_EMAILS = Arrays.asList(
            "oscar@gmail.com",
            "emiliano@gmail.com"
    );

    public interface OnIntegrantesChangedListener {
        void onIntegrantesChanged(List<Integrante> integrantes);
        void onError(Exception e);
    }

    public interface OnFundamentalesChangedListener {
        void onFundamentalesChanged(List<Fundamental> fundamentales);
        void onError(Exception e);
    }

    public interface OnPortadasChangedListener {
        void onPortadasChanged(List<PortadaRevisada> portadas);
        void onError(Exception e);
    }

    public interface OnConclusionesChangedListener {
        void onConclusionesChanged(List<ConclusionPersonal> conclusiones);
        void onError(Exception e);
    }

    public interface OnConclusionesAManoChangedListener {
        void onConclusionesAManoChanged(List<ConclusionAMano> conclusiones);
        void onError(Exception e);
    }

    public interface OnOperationCompleteListener {
        void onSuccess();
        void onError(Exception e);
    }

    public interface OnUploadCompleteListener {
        void onSuccess(String downloadUrl);
        void onError(Exception e);
    }

    private static FirebaseManager instance;
    private final FirebaseFirestore db;
    private final FirebaseStorage storage;
    private final FirebaseAuth auth;

    private FirebaseManager() {
        db = FirebaseFirestore.getInstance();
        storage = FirebaseStorage.getInstance();
        auth = FirebaseAuth.getInstance();
    }

    public static synchronized FirebaseManager getInstance() {
        if (instance == null) {
            instance = new FirebaseManager();
        }
        return instance;
    }

    // ─── Permisos y Roles ───────────────────────────────────────────────

    public boolean isAdmin() {
        FirebaseUser user = auth.getCurrentUser();
        if (user == null) return false;
        String email = user.getEmail();
        if (email == null) return false;
        for (String adminEmail : ADMIN_EMAILS) {
            if (adminEmail.equalsIgnoreCase(email.trim())) {
                return true;
            }
        }
        return false;
    }

    public String getCurrentUserUid() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    public String getCurrentUserEmail() {
        FirebaseUser user = auth.getCurrentUser();
        return user != null ? user.getEmail() : null;
    }

    public boolean isOwnerOrAdmin(Integrante integrante) {
        if (isAdmin()) return true;
        String currentUid = getCurrentUserUid();
        if (currentUid == null) return false;
        return currentUid.equals(integrante.getUid());
    }

    public boolean isOwner(String uid) {
        String currentUid = getCurrentUserUid();
        return currentUid != null && currentUid.equals(uid);
    }

    public boolean canManageFundamentales() {
        return isAdmin();
    }

    public boolean canEditParticipation() {
        return isAdmin();
    }

    public boolean canModifyApartados() {
        return isAdmin();
    }

    public boolean userHasOwnSection(List<Integrante> lista) {
        String currentUid = getCurrentUserUid();
        if (currentUid == null || lista == null) return false;
        for (Integrante i : lista) {
            if (currentUid.equals(i.getUid()) || currentUid.equals(i.getId())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Regla de negocio de Conclusiones:
     * - Administradores pueden modificar y eliminar todas las conclusiones (personales y a mano) de todos los integrantes.
     * - Cada usuario únicamente puede modificar y eliminar su propia conclusión personal y conclusión a mano.
     */
    public boolean canModifyConclusionPersonal(ConclusionPersonal conclusion) {
        if (conclusion == null) return false;
        if (isAdmin()) return true;

        String currentUid = getCurrentUserUid();
        String currentEmail = getCurrentUserEmail();
        FirebaseUser user = auth.getCurrentUser();
        String currentDisplayName = user != null ? user.getDisplayName() : null;

        String concUid = conclusion.getUid();
        if (concUid == null || concUid.isEmpty() || "usuario_app".equals(concUid)) return true;

        if (currentUid != null && currentUid.equals(concUid)) return true;
        if (currentEmail != null && currentEmail.equalsIgnoreCase(concUid)) return true;

        if (conclusion.getNombre() != null) {
            String concNombre = conclusion.getNombre().trim();
            if (currentDisplayName != null && !currentDisplayName.trim().isEmpty() && concNombre.equalsIgnoreCase(currentDisplayName.trim())) {
                return true;
            }
            if (currentEmail != null && currentEmail.contains("@")) {
                String emailPrefix = currentEmail.split("@")[0];
                if (concNombre.equalsIgnoreCase(emailPrefix)) return true;
            }
        }

        return false;
    }

    public boolean canModifyConclusionAMano(ConclusionAMano conclusion) {
        if (conclusion == null) return false;
        if (isAdmin()) return true;

        String currentUid = getCurrentUserUid();
        String currentEmail = getCurrentUserEmail();
        FirebaseUser user = auth.getCurrentUser();
        String currentDisplayName = user != null ? user.getDisplayName() : null;

        String concUserId = conclusion.getUserId();
        if (concUserId == null || concUserId.isEmpty() || "usuario_app".equals(concUserId)) return true;

        if (currentUid != null && currentUid.equals(concUserId)) return true;
        if (currentEmail != null && currentEmail.equalsIgnoreCase(concUserId)) return true;

        if (conclusion.getNombre() != null) {
            String concNombre = conclusion.getNombre().trim();
            if (currentDisplayName != null && !currentDisplayName.trim().isEmpty() && concNombre.equalsIgnoreCase(currentDisplayName.trim())) {
                return true;
            }
            if (currentEmail != null && currentEmail.contains("@")) {
                String emailPrefix = currentEmail.split("@")[0];
                if (concNombre.equalsIgnoreCase(emailPrefix)) return true;
            }
        }

        return false;
    }

    // ─── Integrantes en Firestore ───────────────────────────────────────

    public ListenerRegistration listenIntegrantes(OnIntegrantesChangedListener listener) {
        return db.collection("integrantes")
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null) {
                        // Fallback en caso de error para que la UI siempre muestre datos
                        List<Integrante> defaultList = new ArrayList<>(getDefaultIntegrantes());
                        defaultList.sort((a, b) -> {
                            String nomA = a.getNombre() != null ? a.getNombre().trim() : "";
                            String nomB = b.getNombre() != null ? b.getNombre().trim() : "";
                            return nomA.compareToIgnoreCase(nomB);
                        });
                        listener.onIntegrantesChanged(defaultList);
                        return;
                    }

                    if (snapshots == null || snapshots.isEmpty()) {
                        seedInitialIntegrantes();
                        List<Integrante> defaultList = new ArrayList<>(getDefaultIntegrantes());
                        defaultList.sort((a, b) -> {
                            String nomA = a.getNombre() != null ? a.getNombre().trim() : "";
                            String nomB = b.getNombre() != null ? b.getNombre().trim() : "";
                            return nomA.compareToIgnoreCase(nomB);
                        });
                        listener.onIntegrantesChanged(defaultList);
                        return;
                    }

                    List<Integrante> lista = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        Integrante item = doc.toObject(Integrante.class);
                        item.setId(doc.getId());
                        lista.add(item);
                    }
                    lista.sort((a, b) -> {
                        String nomA = a.getNombre() != null ? a.getNombre().trim() : "";
                        String nomB = b.getNombre() != null ? b.getNombre().trim() : "";
                        return nomA.compareToIgnoreCase(nomB);
                    });
                    listener.onIntegrantesChanged(lista);
                });
    }

    public static List<Integrante> getDefaultIntegrantes() {
        List<ActividadIndividual> act1 = Arrays.asList(
                new ActividadIndividual("Investigación del Kernel de SteamOS", "Análisis detallado de la arquitectura monolítica de Linux en SteamOS y optimizaciones para gaming.", "15/Ago/2026", "Completada"),
                new ActividadIndividual("Configuración de Módulos y Drivers", "Documentación del soporte de drivers AMD/Vulkan en modo inmutable de SteamOS 3.x.", "28/Ago/2026", "Completada"),
                new ActividadIndividual("Desarrollo de Interfaz Base en Android", "Implementación de layouts de autenticación y vinculación con Firebase Authentication.", "05/Sep/2026", "Completada")
        );
        Integrante int1 = new Integrante("seed_1", "Óscar García Treviño", "1948201", 100, "Líder de Proyecto & Desarrollador", R.drawable.ic_avatar_default, act1);
        int1.setUid("seed_oscar");

        List<ActividadIndividual> act2 = Arrays.asList(
                new ActividadIndividual("Gestión de Procesos y Gamescope", "Estudio del compositor Wayland Gamescope para gestión prioritaria de cuadros por segundo.", "18/Ago/2026", "Completada"),
                new ActividadIndividual("Pruebas de Rendimiento de Memoria", "Medición del uso de memoria RAM y SWAP bajo cargas de videojuegos en segundo plano.", "01/Sep/2026", "Completada"),
                new ActividadIndividual("Estructuración de Tablas y Componentes", "Diseño visual de las tablas de datos y componentes Material Design 3.", "07/Sep/2026", "Completada")
        );
        Integrante int2 = new Integrante("seed_2", "Alejandro Morales Silva", "1895632", 100, "Arquitectura de Software", R.drawable.ic_avatar_default, act2);
        int2.setUid("seed_alejandro");

        List<ActividadIndividual> act3 = Arrays.asList(
                new ActividadIndividual("Sistema de Archivos Btrfs y A/B Partitioning", "Investigación sobre la estructura de particiones dual A/B inmutables para actualizaciones seguras.", "20/Ago/2026", "Completada"),
                new ActividadIndividual("Reporte de Seguridad y Permisos Flatpak", "Análisis del aislamiento de sandbox mediante Flatpak y control de privilegios de usuario.", "02/Sep/2026", "Completada"),
                new ActividadIndividual("Pruebas de Navegación e Integración", "Validación de flujo entre actividades, persistencia de sesión y manejo de intents.", "08/Sep/2026", "Completada")
        );
        Integrante int3 = new Integrante("seed_3", "Valeria Castillo Méndez", "2014785", 100, "Seguridad & Documentación", R.drawable.ic_avatar_default, act3);
        int3.setUid("seed_valeria");

        List<ActividadIndividual> act4 = Arrays.asList(
                new ActividadIndividual("Capa de Compatibilidad Proton / Wine", "Documentación del funcionamiento de llamadas directas a APIs de Windows traducidas a POSIX/Vulkan.", "22/Ago/2026", "Completada"),
                new ActividadIndividual("Controladores de Dispositivos e Input", "Configuración de mapeo de periféricos y respuesta háptica en entornos embebidos.", "03/Sep/2026", "Completada"),
                new ActividadIndividual("Diseño de la Guía y Casos de Uso", "Elaboración del manual de usuario y especificaciones técnicas del proyecto.", "09/Sep/2026", "Completada")
        );
        Integrante int4 = new Integrante("seed_4", "Carlos Eduardo Garza", "1978412", 100, "Compatibilidad & Testing", R.drawable.ic_avatar_default, act4);
        int4.setUid("seed_carlos");

        return Arrays.asList(int1, int2, int3, int4);
    }

    public void seedInitialIntegrantes() {
        List<Integrante> semillas = getDefaultIntegrantes();
        for (Integrante item : semillas) {
            db.collection("integrantes").document(item.getId()).set(item);
        }
    }

    public void saveIntegrante(Integrante integrante, OnOperationCompleteListener listener) {
        String currentUid = getCurrentUserUid();
        if (currentUid == null) {
            if (listener != null) listener.onError(new SecurityException("Debes iniciar sesión para realizar esta acción."));
            return;
        }
        // El usuario solo puede guardar su propia sección (uid == currentUid), o el admin puede guardar cualquiera.
        boolean isSelf = currentUid.equals(integrante.getUid());
        if (!isAdmin() && !isSelf) {
            if (listener != null) listener.onError(new SecurityException("Solo puedes modificar tu propia sección."));
            return;
        }

        String docId = (integrante.getId() != null && !integrante.getId().isEmpty())
                ? integrante.getId()
                : (integrante.getUid() != null ? integrante.getUid() : db.collection("integrantes").document().getId());
        integrante.setId(docId);

        db.collection("integrantes").document(docId)
                .set(integrante)
                .addOnSuccessListener(aVoid -> {
                    if (listener != null) listener.onSuccess();
                })
                .addOnFailureListener(e -> {
                    if (listener != null) listener.onError(e);
                });
    }

    public void deleteIntegrante(String id, String ownerUid, OnOperationCompleteListener listener) {
        String currentUid = getCurrentUserUid();
        if (currentUid == null) {
            if (listener != null) listener.onError(new SecurityException("Debes iniciar sesión."));
            return;
        }
        boolean isSelf = currentUid.equals(ownerUid);
        if (!isAdmin() && !isSelf) {
            if (listener != null) listener.onError(new SecurityException("Solo puedes eliminar tu propia sección."));
            return;
        }

        db.collection("integrantes").document(id)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    if (listener != null) listener.onSuccess();
                })
                .addOnFailureListener(e -> {
                    if (listener != null) listener.onError(e);
                });
    }

    public void updateParticipacion(String id, int porcentaje, OnOperationCompleteListener listener) {
        if (!isAdmin()) {
            if (listener != null) listener.onError(new SecurityException("Solo administradores pueden modificar el porcentaje de participación."));
            return;
        }

        db.collection("integrantes").document(id)
                .update("porcentajeParticipacion", porcentaje)
                .addOnSuccessListener(aVoid -> {
                    if (listener != null) listener.onSuccess();
                })
                .addOnFailureListener(e -> {
                    if (listener != null) listener.onError(e);
                });
    }

    // ─── Subida de Archivos a Firebase Storage ──────────────────────────

    public void uploadProfilePhoto(String integranteId, String ownerUid, Uri imageUri, OnUploadCompleteListener listener) {
        String currentUid = getCurrentUserUid();
        boolean isSelf = currentUid != null && currentUid.equals(ownerUid);
        if (!isAdmin() && !isSelf) {
            if (listener != null) listener.onError(new SecurityException("Solo puedes cambiar la foto de tu propia sección."));
            return;
        }

        StorageReference photoRef = storage.getReference()
                .child("profilePics")
                .child(integranteId)
                .child("profile_" + System.currentTimeMillis() + ".jpg");

        photoRef.putFile(imageUri)
                .continueWithTask(task -> {
                    if (!task.isSuccessful() && task.getException() != null) {
                        throw task.getException();
                    }
                    return photoRef.getDownloadUrl();
                })
                .addOnSuccessListener(uri -> {
                    String downloadUrl = uri.toString();
                    db.collection("integrantes").document(integranteId)
                            .update("photoUrl", downloadUrl)
                            .addOnSuccessListener(v -> {
                                if (listener != null) listener.onSuccess(downloadUrl);
                            })
                            .addOnFailureListener(e -> {
                                if (listener != null) listener.onError(e);
                            });
                })
                .addOnFailureListener(e -> {
                    if (listener != null) listener.onError(e);
                });
    }

    public void uploadIntegrantePdf(Integrante integrante, Uri fileUri, String fileName, OnUploadCompleteListener listener) {
        String currentUid = getCurrentUserUid();
        boolean isSelf = currentUid != null && currentUid.equals(integrante.getUid());
        if (!isAdmin() && !isSelf) {
            if (listener != null) listener.onError(new SecurityException("Solo puedes subir documentos a tu propia sección."));
            return;
        }

        String cleanName = fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
        StorageReference pdfRef = storage.getReference()
                .child("pdfs")
                .child(integrante.getId())
                .child(System.currentTimeMillis() + "_" + cleanName);

        pdfRef.putFile(fileUri)
                .continueWithTask(task -> {
                    if (!task.isSuccessful() && task.getException() != null) {
                        throw task.getException();
                    }
                    return pdfRef.getDownloadUrl();
                })
                .addOnSuccessListener(uri -> {
                    String downloadUrl = uri.toString();
                    String today = new SimpleDateFormat("dd/MMM/yyyy", Locale.getDefault()).format(new Date());
                    PdfDocument newDoc = new PdfDocument(fileName, downloadUrl, today);

                    List<PdfDocument> docs = integrante.getPdfDocuments();
                    if (docs == null) docs = new ArrayList<>();
                    docs.add(newDoc);
                    integrante.setPdfDocuments(docs);

                    db.collection("integrantes").document(integrante.getId())
                            .update("pdfDocuments", docs)
                            .addOnSuccessListener(v -> {
                                if (listener != null) listener.onSuccess(downloadUrl);
                            })
                            .addOnFailureListener(e -> {
                                if (listener != null) listener.onError(e);
                            });
                })
                .addOnFailureListener(e -> {
                    if (listener != null) listener.onError(e);
                });
    }

    public void deleteIntegrantePdf(Integrante integrante, PdfDocument pdfDoc, OnOperationCompleteListener listener) {
        String currentUid = getCurrentUserUid();
        boolean isSelf = currentUid != null && currentUid.equals(integrante.getUid());
        if (!isAdmin() && !isSelf) {
            if (listener != null) listener.onError(new SecurityException("Solo puedes eliminar documentos de tu propia sección."));
            return;
        }

        List<PdfDocument> docs = integrante.getPdfDocuments();
        if (docs != null) {
            docs.removeIf(d -> d.getUrl() != null && d.getUrl().equals(pdfDoc.getUrl()));
            integrante.setPdfDocuments(docs);
            db.collection("integrantes").document(integrante.getId())
                    .update("pdfDocuments", docs)
                    .addOnSuccessListener(v -> {
                        if (listener != null) listener.onSuccess();
                    })
                    .addOnFailureListener(e -> {
                        if (listener != null) listener.onError(e);
                    });
        }
    }

    // ─── Fundamentales en Firestore ─────────────────────────────────────

    public ListenerRegistration listenFundamentales(OnFundamentalesChangedListener listener) {
        return db.collection("fundamentales")
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null) {
                        if (listener != null) listener.onError(e);
                        return;
                    }

                    if (snapshots == null || snapshots.isEmpty()) {
                        // Respetar eliminación: si está vacía la colección, entregar lista vacía y no regenerar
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
                    listener.onFundamentalesChanged(lista);
                });
    }

    public static List<Fundamental> getDefaultFundamentales() {
        return Arrays.asList(
                new Fundamental("seed_fundamental_1", "Fundamental 1", "Introducción y Arquitectura de SteamOS",
                        "Investigación documental sobre la evolución de SteamOS, su transición de Debian a Arch Linux y características del sistema inmutable.",
                        "20%", "25 de Agosto, 2026", "Entregada y Aprobada", null, null),
                new Fundamental("seed_fundamental_2", "Fundamental 2", "Administración de Procesos y Concurrencia",
                        "Análisis del planificador CFS (Completely Fair Scheduler), manejo de hilos en CPU multinúcleo y ejecución de micro-servicios.",
                        "20%", "08 de Septiembre, 2026", "Entregada y Aprobada", null, null),
                new Fundamental("seed_fundamental_3", "Fundamental 3", "Gestión de Memoria y Paginación",
                        "Estudio de la memoria virtual, paginación por demanda, compresión zRAM y administración de VRAM compartida.",
                        "20%", "22 de Septiembre, 2026", "En Desarrollo", null, null),
                new Fundamental("seed_fundamental_4", "Fundamental 4", "Sistemas de Archivos e Inmutabilidad",
                        "Estructuración de subvolúmenes Btrfs, snapshots instantáneos, particionado dual A/B y permisos POSIX.",
                        "20%", "06 de Octubre, 2026", "Programada", null, null),
                new Fundamental("seed_fundamental_5", "Fundamental 5", "Seguridad, Aislamiento y Virtualización",
                        "Implementación de namespaces, cgroups, sandbox con Flatpak y traducción de llamadas de sistema con Proton.",
                        "20%", "20 de Octubre, 2026", "Programada", null, null)
        );
    }

    public void seedInitialFundamentales() {
        List<Fundamental> items = getDefaultFundamentales();
        for (Fundamental f : items) {
            db.collection("fundamentales").document(f.getId()).set(f);
        }
    }

    public void saveFundamental(Fundamental fundamental, OnOperationCompleteListener listener) {
        if (!isAdmin()) {
            if (listener != null) listener.onError(new SecurityException("Solo administradores pueden modificar apartados de fundamentales."));
            return;
        }

        String docId = (fundamental.getId() != null && !fundamental.getId().isEmpty())
                ? fundamental.getId()
                : db.collection("fundamentales").document().getId();
        fundamental.setId(docId);

        db.collection("fundamentales").document(docId)
                .set(fundamental)
                .addOnSuccessListener(aVoid -> {
                    if (listener != null) listener.onSuccess();
                })
                .addOnFailureListener(e -> {
                    if (listener != null) listener.onError(e);
                });
    }

    public void uploadFundamentalPdf(Fundamental fundamental, Uri fileUri, String fileName, OnUploadCompleteListener listener) {
        if (!isAdmin()) {
            if (listener != null) listener.onError(new SecurityException("Solo administradores pueden adjuntar documentos a fundamentales."));
            return;
        }

        String cleanName = fileName.replaceAll("[^a-zA-Z0-9._-]", "_");
        StorageReference pdfRef = storage.getReference()
                .child("fundamentales")
                .child(System.currentTimeMillis() + "_" + cleanName);

        pdfRef.putFile(fileUri)
                .continueWithTask(task -> {
                    if (!task.isSuccessful() && task.getException() != null) {
                        throw task.getException();
                    }
                    return pdfRef.getDownloadUrl();
                })
                .addOnSuccessListener(uri -> {
                    String downloadUrl = uri.toString();
                    fundamental.setPdfUrl(downloadUrl);
                    fundamental.setPdfName(fileName);

                    saveFundamental(fundamental, new OnOperationCompleteListener() {
                        @Override
                        public void onSuccess() {
                            if (listener != null) listener.onSuccess(downloadUrl);
                        }

                        @Override
                        public void onError(Exception e) {
                            if (listener != null) listener.onError(e);
                        }
                    });
                })
                .addOnFailureListener(e -> {
                    if (listener != null) listener.onError(e);
                });
    }

    public void deleteFundamental(String id, OnOperationCompleteListener listener) {
        if (!isAdmin()) {
            if (listener != null) listener.onError(new SecurityException("Solo administradores pueden eliminar apartados de fundamentales."));
            return;
        }

        db.collection("fundamentales").document(id)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    if (listener != null) listener.onSuccess();
                })
                .addOnFailureListener(e -> {
                    if (listener != null) listener.onError(e);
                });
    }

    // ─── Portadas Revisadas en Firestore ─────────────────────────────────

    private final Set<String> deletedPortadaIds = new HashSet<>();
    private final List<PortadaRevisada> cachedPortadas = new ArrayList<>();

    public static List<PortadaRevisada> getDefaultPortadas() {
        return Collections.emptyList();
    }

    public void cleanupSeedPortadasRevisadas() {
        for (int i = 1; i <= 20; i++) {
            db.collection("portadas_revisadas").document("seed_portada_" + i).delete();
            db.collection("portadas_revisadas").document("seed_" + i).delete();
        }
    }

    public ListenerRegistration listenPortadasRevisadas(OnPortadasChangedListener listener) {
        cleanupSeedPortadasRevisadas();
        return db.collection("portadas_revisadas")
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null) {
                        List<PortadaRevisada> fallbackList = new ArrayList<>(cachedPortadas);
                        fallbackList.removeIf(item -> item.getId() != null && (item.getId().startsWith("seed_portada_") || item.getId().startsWith("seed_")));
                        if (listener != null) listener.onPortadasChanged(fallbackList);
                        return;
                    }

                    if (snapshots == null || snapshots.isEmpty()) {
                        cachedPortadas.clear();
                        if (listener != null) listener.onPortadasChanged(Collections.emptyList());
                        return;
                    }

                    List<PortadaRevisada> lista = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        if (doc.getId() != null && (doc.getId().startsWith("seed_portada_") || doc.getId().startsWith("seed_"))) {
                            doc.getReference().delete();
                            continue;
                        }
                        if (deletedPortadaIds.contains(doc.getId())) {
                            continue;
                        }
                        PortadaRevisada item = doc.toObject(PortadaRevisada.class);
                        item.setId(doc.getId());
                        lista.add(item);
                    }
                    lista.sort((a, b) -> {
                        String titA = a.getTitulo() != null ? a.getTitulo() : "";
                        String titB = b.getTitulo() != null ? b.getTitulo() : "";
                        return titA.compareToIgnoreCase(titB);
                    });
                    cachedPortadas.clear();
                    cachedPortadas.addAll(lista);
                    if (listener != null) listener.onPortadasChanged(lista);
                });
    }

    public void savePortadaRevisada(PortadaRevisada portada, OnOperationCompleteListener listener) {
        if (!isAdmin()) {
            if (listener != null) listener.onError(new SecurityException("Solo administradores pueden registrar o modificar portadas revisadas."));
            return;
        }

        String docId = (portada.getId() != null && !portada.getId().isEmpty())
                ? portada.getId()
                : "portada_" + System.currentTimeMillis();
        portada.setId(docId);
        deletedPortadaIds.remove(docId);

        db.collection("portadas_revisadas").document(docId).set(portada)
                .addOnSuccessListener(aVoid -> {
                    if (listener != null) listener.onSuccess();
                })
                .addOnFailureListener(e -> {
                    if (listener != null) listener.onError(e);
                });
    }

    public void deletePortadaRevisada(String id, OnOperationCompleteListener listener) {
        if (!isAdmin()) {
            if (listener != null) listener.onError(new SecurityException("Solo administradores pueden eliminar portadas revisadas."));
            return;
        }

        if (id != null && !id.trim().isEmpty()) {
            deletedPortadaIds.add(id);
            cachedPortadas.removeIf(p -> p.getId() != null && p.getId().equals(id));
            db.collection("portadas_revisadas").document(id).delete()
                    .addOnSuccessListener(aVoid -> {
                        if (listener != null) listener.onSuccess();
                    })
                    .addOnFailureListener(e -> {
                        if (listener != null) listener.onError(e);
                    });
        } else {
            if (listener != null) listener.onSuccess();
        }
    }

    public void uploadPdfPortada(String portadaId, Uri fileUri, String fileName, OnOperationCompleteListener listener) {
        if (!isAdmin()) {
            if (listener != null) listener.onError(new SecurityException("Solo administradores pueden subir documentos a portadas revisadas."));
            return;
        }

        String cleanName = (fileName != null && !fileName.trim().isEmpty())
                ? fileName.replaceAll("[^a-zA-Z0-9._-]", "_")
                : ("portada_" + System.currentTimeMillis() + ".pdf");
        String storagePath = "portadas_revisadas/" + portadaId + "/" + System.currentTimeMillis() + "_" + cleanName;
        StorageReference ref = storage.getReference().child(storagePath);

        ref.putFile(fileUri)
                .addOnSuccessListener(taskSnapshot -> ref.getDownloadUrl()
                        .addOnSuccessListener(downloadUri -> {
                            db.collection("portadas_revisadas").document(portadaId)
                                    .update("pdfUrl", downloadUri.toString(), "pdfNombre", fileName != null ? fileName : cleanName)
                                    .addOnSuccessListener(aVoid -> {
                                        if (listener != null) listener.onSuccess();
                                    })
                                    .addOnFailureListener(e -> {
                                        if (listener != null) listener.onError(e);
                                    });
                        })
                        .addOnFailureListener(e -> {
                            if (listener != null) listener.onError(e);
                        }))
                .addOnFailureListener(e -> {
                    if (listener != null) listener.onError(e);
                });
    }

    public void uploadPdfPortada(String portadaId, Uri fileUri, OnOperationCompleteListener listener) {
        uploadPdfPortada(portadaId, fileUri, "portada_revisada.pdf", listener);
    }

    // ─── Conclusiones Personales en Firestore ─────────────────────────

    private final Set<String> deletedConclusionIds = new HashSet<>();
    private final List<ConclusionPersonal> cachedConclusionesPersonales = new ArrayList<>();

    public static List<ConclusionPersonal> getDefaultConclusionesPersonales() {
        return Collections.emptyList();
    }

    public void cleanupSeedConclusionesPersonales() {
        for (int i = 1; i <= 10; i++) {
            db.collection("conclusiones_personales").document("seed_conc_" + i).delete();
        }
    }

    public void seedInitialConclusiones() {
        // No generar conclusiones personales por defecto.
    }

    public ListenerRegistration listenConclusionesPersonales(OnConclusionesChangedListener listener) {
        cleanupSeedConclusionesPersonales();
        return db.collection("conclusiones_personales")
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null) {
                        List<ConclusionPersonal> fallback = new ArrayList<>(cachedConclusionesPersonales);
                        fallback.removeIf(item -> item.getId() != null && item.getId().startsWith("seed_conc_"));
                        if (listener != null) listener.onConclusionesChanged(fallback);
                        return;
                    }

                    if (snapshots == null || snapshots.isEmpty()) {
                        cachedConclusionesPersonales.clear();
                        if (listener != null) listener.onConclusionesChanged(Collections.emptyList());
                        return;
                    }

                    List<ConclusionPersonal> lista = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        if (doc.getId() != null && (doc.getId().startsWith("seed_conc_") || doc.getId().startsWith("seed_"))) {
                            doc.getReference().delete();
                            continue;
                        }
                        if (deletedConclusionIds.contains(doc.getId())) {
                            continue;
                        }
                        ConclusionPersonal item = doc.toObject(ConclusionPersonal.class);
                        item.setId(doc.getId());
                        lista.add(item);
                    }
                    lista.sort((a, b) -> {
                        String nomA = a.getNombre() != null ? a.getNombre() : "";
                        String nomB = b.getNombre() != null ? b.getNombre() : "";
                        return nomA.compareToIgnoreCase(nomB);
                    });
                    cachedConclusionesPersonales.clear();
                    cachedConclusionesPersonales.addAll(lista);
                    if (listener != null) listener.onConclusionesChanged(lista);
                });
    }

    public void saveConclusionPersonal(ConclusionPersonal conclusion, OnOperationCompleteListener listener) {
        String currentUid = getCurrentUserUid() != null ? getCurrentUserUid() : "usuario_app";

        // Si ya tiene autor asignado, verificar permisos de modificación
        if (conclusion.getUid() != null && !conclusion.getUid().isEmpty()) {
            if (!canModifyConclusionPersonal(conclusion)) {
                if (listener != null) listener.onError(new SecurityException("Solo puedes modificar tu propia conclusión personal. Los administradores pueden modificar cualquiera."));
                return;
            }
        } else {
            conclusion.setUid(currentUid);
        }

        String docId = (conclusion.getId() != null && !conclusion.getId().trim().isEmpty())
                ? conclusion.getId()
                : "conc_" + System.currentTimeMillis();
        conclusion.setId(docId);

        deletedConclusionIds.remove(docId);
        cachedConclusionesPersonales.removeIf(c -> c.getId() != null && c.getId().equals(docId));
        cachedConclusionesPersonales.add(conclusion);

        db.collection("conclusiones_personales").document(docId).set(conclusion)
                .addOnSuccessListener(aVoid -> {
                    if (listener != null) listener.onSuccess();
                })
                .addOnFailureListener(e -> {
                    if (listener != null) listener.onError(e);
                });
    }

    public void deleteConclusionPersonal(ConclusionPersonal conclusion, OnOperationCompleteListener listener) {
        if (conclusion == null) {
            if (listener != null) listener.onSuccess();
            return;
        }

        if (!canModifyConclusionPersonal(conclusion)) {
            if (listener != null) listener.onError(new SecurityException("Solo puedes eliminar tu propia conclusión personal. Los administradores pueden eliminar cualquiera."));
            return;
        }

        deleteConclusionPersonal(conclusion.getId(), listener);
    }

    public void deleteConclusionPersonal(String id, OnOperationCompleteListener listener) {
        if (id != null && !id.trim().isEmpty()) {
            if (!isAdmin()) {
                // Verificar si tenemos el objeto en caché para validar permisos
                for (ConclusionPersonal cp : cachedConclusionesPersonales) {
                    if (id.equals(cp.getId()) && !canModifyConclusionPersonal(cp)) {
                        if (listener != null) listener.onError(new SecurityException("Solo puedes eliminar tu propia conclusión personal."));
                        return;
                    }
                }
            }

            deletedConclusionIds.add(id);
            cachedConclusionesPersonales.removeIf(c -> c.getId() != null && c.getId().equals(id));
            db.collection("conclusiones_personales").document(id).delete()
                    .addOnSuccessListener(aVoid -> {
                        if (listener != null) listener.onSuccess();
                    })
                    .addOnFailureListener(e -> {
                        if (listener != null) listener.onError(e);
                    });
        } else {
            if (listener != null) listener.onSuccess();
        }
    }

    // ─── Conclusiones a Mano en Firestore (1 documento por usuario) ────

    private final Set<String> deletedConclusionAManoIds = new HashSet<>();
    private final List<ConclusionAMano> cachedConclusionesAMano = new ArrayList<>();

    public static List<ConclusionAMano> getDefaultConclusionesAMano() {
        return Collections.emptyList();
    }

    public void cleanupSeedConclusionesAMano() {
        for (int i = 1; i <= 20; i++) {
            db.collection("conclusiones_a_mano").document("seed_mano_" + i).delete();
            db.collection("conclusiones_a_mano").document("seed_" + i).delete();
        }
    }

    public void seedInitialConclusionesAMano() {
        // No generar conclusiones a mano por defecto.
    }

    public ListenerRegistration listenConclusionesAMano(OnConclusionesAManoChangedListener listener) {
        cleanupSeedConclusionesAMano();
        return db.collection("conclusiones_a_mano")
                .addSnapshotListener((snapshots, e) -> {
                    if (e != null) {
                        List<ConclusionAMano> fallback = new ArrayList<>(cachedConclusionesAMano);
                        fallback.removeIf(item -> item.getId() != null && (item.getId().startsWith("seed_mano_") || item.getId().startsWith("seed_")));
                        if (listener != null) listener.onConclusionesAManoChanged(fallback);
                        return;
                    }

                    if (snapshots == null || snapshots.isEmpty()) {
                        cachedConclusionesAMano.clear();
                        if (listener != null) listener.onConclusionesAManoChanged(Collections.emptyList());
                        return;
                    }

                    List<ConclusionAMano> lista = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : snapshots) {
                        if (doc.getId() != null && (doc.getId().startsWith("seed_mano_") || doc.getId().startsWith("seed_"))) {
                            doc.getReference().delete();
                            continue;
                        }
                        if (deletedConclusionAManoIds.contains(doc.getId())) {
                            continue;
                        }
                        ConclusionAMano item = doc.toObject(ConclusionAMano.class);
                        item.setId(doc.getId());
                        lista.add(item);
                    }
                    lista.sort((a, b) -> {
                        String nomA = a.getNombre() != null ? a.getNombre() : "";
                        String nomB = b.getNombre() != null ? b.getNombre() : "";
                        return nomA.compareToIgnoreCase(nomB);
                    });
                    cachedConclusionesAMano.clear();
                    cachedConclusionesAMano.addAll(lista);
                    if (listener != null) listener.onConclusionesAManoChanged(lista);
                });
    }

    public void saveConclusionAMano(ConclusionAMano conclusion, OnOperationCompleteListener listener) {
        String currentUid = getCurrentUserUid() != null ? getCurrentUserUid() : "usuario_app";

        // Si ya tiene userId asignado, verificar permisos de modificación
        if (conclusion.getUserId() != null && !conclusion.getUserId().isEmpty()) {
            if (!canModifyConclusionAMano(conclusion)) {
                if (listener != null) listener.onError(new SecurityException("Solo puedes modificar tu propia conclusión a mano. Los administradores pueden modificar cualquiera."));
                return;
            }
        } else {
            conclusion.setUserId(currentUid);
        }

        String docId = (conclusion.getId() != null && !conclusion.getId().trim().isEmpty())
                ? conclusion.getId()
                : "mano_" + System.currentTimeMillis();
        conclusion.setId(docId);
        deletedConclusionAManoIds.remove(docId);

        db.collection("conclusiones_a_mano").document(docId).set(conclusion)
                .addOnSuccessListener(aVoid -> {
                    if (listener != null) listener.onSuccess();
                })
                .addOnFailureListener(e -> {
                    if (listener != null) listener.onError(e);
                });
    }

    public void uploadDocumentoConclusionAMano(String conclusionId, Uri fileUri, String fileName, OnOperationCompleteListener listener) {
        // Verificar permisos antes de subir
        if (!isAdmin()) {
            for (ConclusionAMano item : cachedConclusionesAMano) {
                if (conclusionId.equals(item.getId()) && !canModifyConclusionAMano(item)) {
                    if (listener != null) listener.onError(new SecurityException("Solo puedes modificar tu propio documento de conclusión a mano."));
                    return;
                }
            }
        }

        String cleanName = (fileName != null && !fileName.trim().isEmpty())
                ? fileName.replaceAll("[^a-zA-Z0-9._-]", "_")
                : ("conclusion_mano_" + System.currentTimeMillis() + ".pdf");
        String storagePath = "conclusiones_a_mano/" + conclusionId + "/" + System.currentTimeMillis() + "_" + cleanName;
        StorageReference ref = storage.getReference().child(storagePath);

        ref.putFile(fileUri)
                .addOnSuccessListener(taskSnapshot -> ref.getDownloadUrl()
                        .addOnSuccessListener(downloadUri -> {
                            db.collection("conclusiones_a_mano").document(conclusionId)
                                     .update("documentoUrl", downloadUri.toString(), "documentoNombre", fileName != null ? fileName : cleanName)
                                    .addOnSuccessListener(aVoid -> {
                                        if (listener != null) listener.onSuccess();
                                    })
                                    .addOnFailureListener(e -> {
                                        if (listener != null) listener.onError(e);
                                    });
                        })
                        .addOnFailureListener(e -> {
                            if (listener != null) listener.onError(e);
                        }))
                .addOnFailureListener(e -> {
                    if (listener != null) listener.onError(e);
                });
    }

    public void deleteConclusionAMano(ConclusionAMano conclusion, OnOperationCompleteListener listener) {
        if (conclusion == null) {
            if (listener != null) listener.onSuccess();
            return;
        }

        if (!canModifyConclusionAMano(conclusion)) {
            if (listener != null) listener.onError(new SecurityException("Solo puedes eliminar tu propia conclusión a mano. Los administradores pueden eliminar cualquiera."));
            return;
        }

        deleteConclusionAMano(conclusion.getId(), listener);
    }

    public void deleteConclusionAMano(String id, OnOperationCompleteListener listener) {
        if (id != null && !id.trim().isEmpty()) {
            if (!isAdmin()) {
                for (ConclusionAMano item : cachedConclusionesAMano) {
                    if (id.equals(item.getId()) && !canModifyConclusionAMano(item)) {
                        if (listener != null) listener.onError(new SecurityException("Solo puedes eliminar tu propia conclusión a mano."));
                        return;
                    }
                }
            }

            deletedConclusionAManoIds.add(id);
            cachedConclusionesAMano.removeIf(c -> c.getId() != null && c.getId().equals(id));
            db.collection("conclusiones_a_mano").document(id).delete()
                    .addOnSuccessListener(aVoid -> {
                        if (listener != null) listener.onSuccess();
                    })
                    .addOnFailureListener(e -> {
                        if (listener != null) listener.onError(e);
                    });
        } else {
            if (listener != null) listener.onSuccess();
        }
    }
}
