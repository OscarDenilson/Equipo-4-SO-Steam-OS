package com.SOSteamos.androidapp.models;

import java.io.Serializable;

/**
 * Representa una Actividad Fundamental del equipo para la materia de Sistemas Operativos.
 */
public class Fundamental implements Serializable {
    private String id;
    private String numero;
    private String titulo;
    private String descripcion;
    private String ponderacion;
    private String fechaEntrega;
    private String estado;
    private String pdfUrl;
    private String pdfName;

    public Fundamental() {
        // Constructor vacío para Firestore
    }

    public Fundamental(String numero, String titulo, String descripcion, String ponderacion, String fechaEntrega, String estado) {
        this.numero = numero;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.ponderacion = ponderacion;
        this.fechaEntrega = fechaEntrega;
        this.estado = estado;
    }

    public Fundamental(String id, String numero, String titulo, String descripcion, String ponderacion, String fechaEntrega, String estado, String pdfUrl, String pdfName) {
        this.id = id;
        this.numero = numero;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.ponderacion = ponderacion;
        this.fechaEntrega = fechaEntrega;
        this.estado = estado;
        this.pdfUrl = pdfUrl;
        this.pdfName = pdfName;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getPonderacion() {
        return ponderacion;
    }

    public void setPonderacion(String ponderacion) {
        this.ponderacion = ponderacion;
    }

    public String getFechaEntrega() {
        return fechaEntrega;
    }

    public void setFechaEntrega(String fechaEntrega) {
        this.fechaEntrega = fechaEntrega;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getPdfUrl() {
        return pdfUrl;
    }

    public void setPdfUrl(String pdfUrl) {
        this.pdfUrl = pdfUrl;
    }

    public String getPdfName() {
        return pdfName;
    }

    public void setPdfName(String pdfName) {
        this.pdfName = pdfName;
    }
}
