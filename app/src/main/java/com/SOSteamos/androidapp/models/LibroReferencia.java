package com.SOSteamos.androidapp.models;

import java.io.Serializable;

/**
 * Modelo para las Referencias Bibliográficas de libros de texto
 * utilizados en la creación de la aplicación y la fundamentación
 * conceptual de sistemas operativos y SteamOS en formato APA.
 */
public class LibroReferencia implements Serializable {

    private String id;
    private String titulo;
    private String autores;
    private String anio;
    private String edicion;
    private String editorial;
    private String isbn;
    private String citaApa;
    private String areaAplicacion;
    private String categoria;

    public LibroReferencia() {
    }

    public LibroReferencia(String id, String titulo, String autores, String anio, String edicion,
                           String editorial, String isbn, String citaApa, String areaAplicacion, String categoria) {
        this.id = id;
        this.titulo = titulo;
        this.autores = autores;
        this.anio = anio;
        this.edicion = edicion;
        this.editorial = editorial;
        this.isbn = isbn;
        this.citaApa = citaApa;
        this.areaAplicacion = areaAplicacion;
        this.categoria = categoria;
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

    public String getAutores() {
        return autores;
    }

    public void setAutores(String autores) {
        this.autores = autores;
    }

    public String getAnio() {
        return anio;
    }

    public void setAnio(String anio) {
        this.anio = anio;
    }

    public String getEdicion() {
        return edicion;
    }

    public void setEdicion(String edicion) {
        this.edicion = edicion;
    }

    public String getEditorial() {
        return editorial;
    }

    public void setEditorial(String editorial) {
        this.editorial = editorial;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getCitaApa() {
        return citaApa;
    }

    public void setCitaApa(String citaApa) {
        this.citaApa = citaApa;
    }

    public String getAreaAplicacion() {
        return areaAplicacion;
    }

    public void setAreaAplicacion(String areaAplicacion) {
        this.areaAplicacion = areaAplicacion;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }
}
