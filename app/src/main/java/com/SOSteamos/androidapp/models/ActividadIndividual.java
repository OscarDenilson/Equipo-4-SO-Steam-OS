package com.SOSteamos.androidapp.models;

import java.io.Serializable;

/**
 * Representa una actividad individual realizada o asignada a un integrante.
 */
public class ActividadIndividual implements Serializable {
    private String titulo;
    private String descripcion;
    private String fecha;
    private String estado;

    public ActividadIndividual() {
        // Constructor vacío requerido por Firestore
    }

    public ActividadIndividual(String titulo, String descripcion, String fecha, String estado) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fecha = fecha;
        this.estado = estado;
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

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}
