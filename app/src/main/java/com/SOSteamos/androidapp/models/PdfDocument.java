package com.SOSteamos.androidapp.models;

import java.io.Serializable;

/**
 * Representa un documento PDF subido por un integrante o en fundamentales.
 */
public class PdfDocument implements Serializable {
    private String name;
    private String url;
    private String uploadDate;

    public PdfDocument() {
        // Constructor vacío requerido por Firestore
    }

    public PdfDocument(String name, String url, String uploadDate) {
        this.name = name;
        this.url = url;
        this.uploadDate = uploadDate;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getUploadDate() {
        return uploadDate;
    }

    public void setUploadDate(String uploadDate) {
        this.uploadDate = uploadDate;
    }
}
