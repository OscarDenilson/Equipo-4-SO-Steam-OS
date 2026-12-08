package com.SOSteamos.androidapp.data;

import com.SOSteamos.androidapp.R;
import com.SOSteamos.androidapp.models.ActividadIndividual;
import com.SOSteamos.androidapp.models.Fundamental;
import com.SOSteamos.androidapp.models.Integrante;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Repositorio de datos en memoria para el equipo y sus actividades en Steam OS.
 */
public class EquipoDataRepository {

    private static EquipoDataRepository instance;
    private final List<Integrante> integrantes;
    private final List<Fundamental> fundamentales;

    private EquipoDataRepository() {
        integrantes = new ArrayList<>();
        fundamentales = new ArrayList<>();
        inicializarDatos();
    }

    public static synchronized EquipoDataRepository getInstance() {
        if (instance == null) {
            instance = new EquipoDataRepository();
        }
        return instance;
    }

    private void inicializarDatos() {
        // --- Integrante 1 ---
        List<ActividadIndividual> act1 = Arrays.asList(
                new ActividadIndividual(
                        "Investigación del Kernel de SteamOS",
                        "Análisis detallado de la arquitectura monolítica de Linux en SteamOS y optimizaciones para gaming.",
                        "15/Ago/2026",
                        "Completada"
                ),
                new ActividadIndividual(
                        "Configuración de Módulos y Drivers",
                        "Documentación del soporte de drivers AMD/Vulkan en modo inmutable de SteamOS 3.x.",
                        "28/Ago/2026",
                        "Completada"
                ),
                new ActividadIndividual(
                        "Desarrollo de Interfaz Base en Android",
                        "Implementación de layouts de autenticación y vinculación con Firebase Authentication.",
                        "05/Sep/2026",
                        "Completada"
                )
        );
        integrantes.add(new Integrante(
                "1",
                "Óscar García Treviño",
                "1948201",
                100,
                "Líder de Proyecto & Desarrollador",
                R.drawable.ic_avatar_default,
                act1
        ));

        // --- Integrante 2 ---
        List<ActividadIndividual> act2 = Arrays.asList(
                new ActividadIndividual(
                        "Gestión de Procesos y Gamescope",
                        "Estudio del compositor Wayland Gamescope para gestión prioritaria de cuadros por segundo.",
                        "18/Ago/2026",
                        "Completada"
                ),
                new ActividadIndividual(
                        "Pruebas de Rendimiento de Memoria",
                        "Medición del uso de memoria RAM y SWAP bajo cargas de videojuegos en segundo plano.",
                        "01/Sep/2026",
                        "Completada"
                ),
                new ActividadIndividual(
                        "Estructuración de Tablas y Componentes",
                        "Diseño visual de las tablas de datos y componentes Material Design 3.",
                        "07/Sep/2026",
                        "Completada"
                )
        );
        integrantes.add(new Integrante(
                "2",
                "Alejandro Morales Silva",
                "1895632",
                100,
                "Arquitectura de Software",
                R.drawable.ic_avatar_default,
                act2
        ));

        // --- Integrante 3 ---
        List<ActividadIndividual> act3 = Arrays.asList(
                new ActividadIndividual(
                        "Sistema de Archivos Btrfs y A/B Partitioning",
                        "Investigación sobre la estructura de particiones dual A/B inmutables para actualizaciones seguras.",
                        "20/Ago/2026",
                        "Completada"
                ),
                new ActividadIndividual(
                        "Reporte de Seguridad y Permisos Flatpak",
                        "Análisis del aislamiento de sandbox mediante Flatpak y control de privilegios de usuario.",
                        "02/Sep/2026",
                        "Completada"
                ),
                new ActividadIndividual(
                        "Pruebas de Navegación e Integración",
                        "Validación de flujo entre actividades, persistencia de sesión y manejo de intents.",
                        "08/Sep/2026",
                        "Completada"
                )
        );
        integrantes.add(new Integrante(
                "3",
                "Valeria Castillo Méndez",
                "2014785",
                100,
                "Seguridad & Documentación",
                R.drawable.ic_avatar_default,
                act3
        ));

        // --- Integrante 4 ---
        List<ActividadIndividual> act4 = Arrays.asList(
                new ActividadIndividual(
                        "Capa de Compatibilidad Proton / Wine",
                        "Documentación del funcionamiento de llamadas directas a APIs de Windows traducidas a POSIX/Vulkan.",
                        "22/Ago/2026",
                        "Completada"
                ),
                new ActividadIndividual(
                        "Controladores de Dispositivos e Input",
                        "Configuración de mapeo de periféricos y respuesta háptica en entornos embebidos.",
                        "03/Sep/2026",
                        "Completada"
                ),
                new ActividadIndividual(
                        "Diseño de la Guía y Casos de Uso",
                        "Elaboración del manual de usuario y especificaciones técnicas del proyecto.",
                        "09/Sep/2026",
                        "Completada"
                )
        );
        integrantes.add(new Integrante(
                "4",
                "Carlos Eduardo Garza",
                "1978412",
                100,
                "Compatibilidad & Testing",
                R.drawable.ic_avatar_default,
                act4
        ));

        // --- Fundamentales del Equipo ---
        fundamentales.add(new Fundamental(
                "Fundamental 1",
                "Introducción y Arquitectura de SteamOS",
                "Investigación documental sobre la evolución de SteamOS, su transición de Debian a Arch Linux y características del sistema inmutable.",
                "20%",
                "25 de Agosto, 2026",
                "Entregada y Aprobada"
        ));

        fundamentales.add(new Fundamental(
                "Fundamental 2",
                "Administración de Procesos y Concurrencia",
                "Análisis del planificador CFS (Completely Fair Scheduler), manejo de hilos en CPU multinúcleo y ejecución de micro-servicios.",
                "20%",
                "08 de Septiembre, 2026",
                "Entregada y Aprobada"
        ));

        fundamentales.add(new Fundamental(
                "Fundamental 3",
                "Gestión de Memoria y Paginación",
                "Estudio de la memoria virtual, paginación por demanda, compresión zRAM y administración de VRAM compartida.",
                "20%",
                "22 de Septiembre, 2026",
                "En Desarrollo"
        ));

        fundamentales.add(new Fundamental(
                "Fundamental 4",
                "Sistemas de Archivos e Inmutabilidad",
                "Estructuración de subvolúmenes Btrfs, snapshots instantáneos, particionado dual A/B y permisos POSIX.",
                "20%",
                "06 de Octubre, 2026",
                "Programada"
        ));

        fundamentales.add(new Fundamental(
                "Fundamental 5",
                "Seguridad, Aislamiento y Virtualización",
                "Implementación de namespaces, cgroups, sandbox con Flatpak y traducción de llamadas de sistema con Proton.",
                "20%",
                "20 de Octubre, 2026",
                "Programada"
        ));
    }

    public List<Integrante> getIntegrantes() {
        return integrantes;
    }

    public Integrante getIntegrantePorId(String id) {
        for (Integrante integrante : integrantes) {
            if (integrante.getId().equals(id)) {
                return integrante;
            }
        }
        return null;
    }

    public List<Fundamental> getFundamentales() {
        return fundamentales;
    }
}
