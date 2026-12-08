package com.SOSteamos.androidapp.models;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Representa a un integrante del equipo de Sistemas Operativos.
 */
public class Integrante implements Serializable {
    private String id;
    private String uid;
    private String nombre;
    private String matricula;
    private int porcentajeParticipacion;
    private String rol;
    private int avatarResId;
    private String photoUrl;
    private List<PdfDocument> pdfDocuments;
    private List<ActividadIndividual> actividades;

    public Integrante() {
        // Constructor requerido por Firestore
        this.pdfDocuments = new ArrayList<>();
        this.actividades = new ArrayList<>();
    }

    public Integrante(String id, String nombre, String matricula, int porcentajeParticipacion, String rol, int avatarResId, List<ActividadIndividual> actividades) {
        this.id = id;
        this.uid = id;
        this.nombre = nombre;
        this.matricula = matricula;
        this.porcentajeParticipacion = porcentajeParticipacion;
        this.rol = rol;
        this.avatarResId = avatarResId;
        this.photoUrl = null;
        this.pdfDocuments = new ArrayList<>();
        this.actividades = actividades != null ? actividades : new ArrayList<>();
    }

    public Integrante(String id, String uid, String nombre, String matricula, int porcentajeParticipacion, String rol, String photoUrl, List<PdfDocument> pdfDocuments, List<ActividadIndividual> actividades) {
        this.id = id;
        this.uid = uid;
        this.nombre = nombre;
        this.matricula = matricula;
        this.porcentajeParticipacion = porcentajeParticipacion;
        this.rol = rol;
        this.avatarResId = 0;
        this.photoUrl = photoUrl;
        this.pdfDocuments = pdfDocuments != null ? pdfDocuments : new ArrayList<>();
        this.actividades = actividades != null ? actividades : new ArrayList<>();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public int getPorcentajeParticipacion() {
        return porcentajeParticipacion;
    }

    public void setPorcentajeParticipacion(int porcentajeParticipacion) {
        this.porcentajeParticipacion = porcentajeParticipacion;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
    }

    public int getAvatarResId() {
        return avatarResId;
    }

    public void setAvatarResId(int avatarResId) {
        this.avatarResId = avatarResId;
    }

    public String getPhotoUrl() {
        return photoUrl;
    }

    public void setPhotoUrl(String photoUrl) {
        this.photoUrl = photoUrl;
    }

    public List<PdfDocument> getPdfDocuments() {
        return pdfDocuments != null ? pdfDocuments : new ArrayList<>();
    }

    public void setPdfDocuments(List<PdfDocument> pdfDocuments) {
        this.pdfDocuments = pdfDocuments;
    }

    public List<ActividadIndividual> getActividades() {
        return actividades != null ? actividades : new ArrayList<>();
    }

    public void setActividades(List<ActividadIndividual> actividades) {
        this.actividades = actividades;
    }
}
