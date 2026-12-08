package com.SOSteamos.androidapp.models;

import java.io.Serializable;

/**
 * ConclusionPersonal: Representa la conclusión individual de un integrante
 * del equipo o usuario respecto al proyecto SteamOS.
 */
public class ConclusionPersonal implements Serializable {

    private String id;
    private String nombre;
    private String rolOMatricula;
    private String texto;
    private String fecha;
    private String uid;

    public ConclusionPersonal() {
        // Requerido por Firestore
    }

    public ConclusionPersonal(String id, String nombre, String rolOMatricula, String texto, String fecha, String uid) {
        this.id = id;
        this.nombre = nombre;
        this.rolOMatricula = rolOMatricula;
        this.texto = texto;
        this.fecha = fecha;
        this.uid = uid;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getRolOMatricula() {
        return rolOMatricula;
    }

    public void setRolOMatricula(String rolOMatricula) {
        this.rolOMatricula = rolOMatricula;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }
}
