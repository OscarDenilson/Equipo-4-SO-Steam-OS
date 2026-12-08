package com.SOSteamos.androidapp.models;

import java.io.Serializable;

/**
 * ConclusionAMano: Representa una conclusion individual realizada a mano
 * y digitalizada/escaneada en un documento (PDF, imagen o archivo) subido por cada usuario.
 * Regla de negocio: Cada usuario puede subir como maximo 1 documento.
 */
public class ConclusionAMano implements Serializable {

    private String id;
    private String userId;
    private String nombre;
    private String matriculaORol;
    private String documentoUrl;
    private String documentoNombre;
    private String fecha;
    private String observaciones;

    public ConclusionAMano() {
        // Requerido para Firestore
    }

    public ConclusionAMano(String id, String userId, String nombre, String matriculaORol,
                           String documentoUrl, String documentoNombre, String fecha, String observaciones) {
        this.id = id;
        this.userId = userId;
        this.nombre = nombre;
        this.matriculaORol = matriculaORol;
        this.documentoUrl = documentoUrl;
        this.documentoNombre = documentoNombre;
        this.fecha = fecha;
        this.observaciones = observaciones;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getMatriculaORol() {
        return matriculaORol;
    }

    public void setMatriculaORol(String matriculaORol) {
        this.matriculaORol = matriculaORol;
    }

    public String getDocumentoUrl() {
        return documentoUrl;
    }

    public void setDocumentoUrl(String documentoUrl) {
        this.documentoUrl = documentoUrl;
    }

    public String getDocumentoNombre() {
        return documentoNombre;
    }

    public void setDocumentoNombre(String documentoNombre) {
        this.documentoNombre = documentoNombre;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}