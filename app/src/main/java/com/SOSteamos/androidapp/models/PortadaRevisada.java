package com.SOSteamos.androidapp.models;

import java.io.Serializable;

/**
 * PortadaRevisada: Modelo que representa una carátula o portada institucional
 * oficial revisada y aprobada por el docente para el curso.
 */
public class PortadaRevisada implements Serializable {

    private String id;
    private String titulo;
    private String actividadAsociada;
    private String fechaRevision;
    private String calificacion;
    private String revisor;
    private String observaciones;
    private String pdfUrl;
    private String pdfNombre;

    public PortadaRevisada() {
        // Requerido para deserialización en Firestore
    }

    public PortadaRevisada(String id, String titulo, String actividadAsociada,
                           String fechaRevision, String calificacion, String revisor,
                           String observaciones, String pdfUrl, String pdfNombre) {
        this.id = id;
        this.titulo = titulo;
        this.actividadAsociada = actividadAsociada;
        this.fechaRevision = fechaRevision;
        this.calificacion = calificacion;
        this.revisor = revisor;
        this.observaciones = observaciones;
        this.pdfUrl = pdfUrl;
        this.pdfNombre = pdfNombre;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getActividadAsociada() {
        return actividadAsociada;
    }

    public void setActividadAsociada(String actividadAsociada) {
        this.actividadAsociada = actividadAsociada;
    }

    public String getFechaRevision() {
        return fechaRevision;
    }

    public void setFechaRevision(String fechaRevision) {
        this.fechaRevision = fechaRevision;
    }

    public String getCalificacion() {
        return calificacion;
    }

    public void setCalificacion(String calificacion) {
        this.calificacion = calificacion;
    }

    public String getRevisor() {
        return revisor;
    }

    public void setRevisor(String revisor) {
        this.revisor = revisor;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public String getPdfUrl() {
        return pdfUrl;
    }

    public void setPdfUrl(String pdfUrl) {
        this.pdfUrl = pdfUrl;
    }

    public String getPdfNombre() {
        return pdfNombre;
    }

    public void setPdfNombre(String pdfNombre) {
        this.pdfNombre = pdfNombre;
    }
}
