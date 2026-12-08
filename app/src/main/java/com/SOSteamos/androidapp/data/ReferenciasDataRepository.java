package com.SOSteamos.androidapp.data;

import com.SOSteamos.androidapp.models.LibroReferencia;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Proveedor de datos para las Referencias Bibliográficas en formato APA 7.ª edición.
 * Contiene únicamente libros de texto académicos utilizados como fundamento
 * conceptual para sistemas operativos, SteamOS y el desarrollo de la aplicación Android.
 */
public class ReferenciasDataRepository {

    private static List<LibroReferencia> libros;

    public static synchronized List<LibroReferencia> getLibrosTexto() {
        if (libros == null) {
            libros = new ArrayList<>();

            libros.add(new LibroReferencia(
                    "ref_1",
                    "Operating System Concepts",
                    "Silberschatz, A., Galvin, P. B., & Gagne, G.",
                    "2018",
                    "10.ª edición",
                    "John Wiley & Sons",
                    "ISBN: 978-1-119-32091-3",
                    "Silberschatz, A., Galvin, P. B., & Gagne, G. (2018). Operating system concepts (10th ed.). John Wiley & Sons.",
                    "Fundamento conceptual general de sistemas operativos: planificación de CPU, concurrencia, gestión de memoria virtual, paginación y estructura de sistemas de archivos aplicados a la arquitectura de SteamOS.",
                    "Sistemas Operativos"
            ));

            libros.add(new LibroReferencia(
                    "ref_2",
                    "Modern Operating Systems",
                    "Tanenbaum, A. S., & Bos, H.",
                    "2015",
                    "4.ª edición",
                    "Pearson Education",
                    "ISBN: 978-0-13-359162-0",
                    "Tanenbaum, A. S., & Bos, H. (2015). Modern operating systems (4th ed.). Pearson.",
                    "Análisis de núcleos monolíticos vs. micronúcleos, administración de procesos, memoria virtual, sistemas multiprocesador y diseño de seguridad del sistema operativo.",
                    "Sistemas Operativos"
            ));

            libros.add(new LibroReferencia(
                    "ref_3",
                    "Operating Systems: Internals and Design Principles",
                    "Stallings, W.",
                    "2018",
                    "9.ª edición",
                    "Pearson Education",
                    "ISBN: 978-0-13-467095-9",
                    "Stallings, W. (2018). Operating systems: Internals and design principles (9th ed.). Pearson.",
                    "Principios de diseño interno de sistemas operativos: hilos a nivel de kernel y de usuario, exclusión mutua, sincronización y gestión de entrada/salida.",
                    "Sistemas Operativos"
            ));

            libros.add(new LibroReferencia(
                    "ref_4",
                    "Linux Kernel Development",
                    "Love, R.",
                    "2010",
                    "3.ª edición",
                    "Addison-Wesley Professional",
                    "ISBN: 978-0-672-32946-3",
                    "Love, R. (2010). Linux kernel development (3rd ed.). Addison-Wesley Professional.",
                    "Estructura del núcleo de Linux base de SteamOS (Arch Linux): planificador Completely Fair Scheduler (CFS), administración de páginas de memoria, interrupciones y módulos de controladores gráficos.",
                    "Kernel y Entorno Linux"
            ));

            libros.add(new LibroReferencia(
                    "ref_5",
                    "The Linux Programming Interface: A Linux and UNIX System Programming Handbook",
                    "Kerrisk, M.",
                    "2010",
                    "1.ª edición",
                    "No Starch Press",
                    "ISBN: 978-1-59327-220-3",
                    "Kerrisk, M. (2010). The Linux programming interface: A Linux and UNIX system programming handbook. No Starch Press.",
                    "Llamadas al sistema (syscalls) en Linux, control de privilegios, manipulación del sistema de archivos inmutable Btrfs y mecanismos de aislamiento mediante contenedores (Flatpak/sandboxing) en SteamOS.",
                    "Kernel y Entorno Linux"
            ));

            libros.add(new LibroReferencia(
                    "ref_6",
                    "Android How to Program",
                    "Deitel, P., Deitel, H., & Deitel, A.",
                    "2016",
                    "3.ª edición",
                    "Pearson Education",
                    "ISBN: 978-0-13-444430-7",
                    "Deitel, P., Deitel, H., & Deitel, A. (2016). Android how to program (3rd ed.). Pearson.",
                    "Desarrollo de la aplicación nativa en Java para Android: ciclo de vida de actividades (Activity lifecycle), layouts en XML, manejo de eventos y diseño de interfaz de usuario adaptable.",
                    "Desarrollo Android y Java"
            ));

            libros.add(new LibroReferencia(
                    "ref_7",
                    "Java: The Complete Reference",
                    "Schildt, H.",
                    "2018",
                    "11.ª edición",
                    "McGraw-Hill Education",
                    "ISBN: 978-1-260-44023-2",
                    "Schildt, H. (2018). Java: The complete reference (11th ed.). McGraw-Hill Education.",
                    "Programación orientada a objetos (POO), manejo estructurado de excepciones, colecciones de datos, concurrencia y buenas prácticas de desarrollo en Java aplicadas en toda la aplicación.",
                    "Desarrollo Android y Java"
            ));

            libros.add(new LibroReferencia(
                    "ref_8",
                    "Android Studio 4.0 Development Essentials: Java Edition",
                    "Smyth, N.",
                    "2020",
                    "1.ª edición",
                    "Payload Media",
                    "ISBN: 978-1-951442-20-0",
                    "Smyth, N. (2020). Android Studio 4.0 development essentials: Java edition. Payload Media.",
                    "Construcción de interfaces con Material Design 3, vinculación de vistas con ViewBinding, navegación entre actividades con Intents e integración de servicios en la nube con Firebase SDK.",
                    "Desarrollo Android y Java"
            ));
        }
        return Collections.unmodifiableList(libros);
    }
}
