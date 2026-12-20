package com.example.misgastos;

import com.google.firebase.firestore.DocumentId;

public class Gasto {

    private String categoria;
    private String descripcion;
    private String comentario;
    private double monto;
    private long fecha;
    public Gasto() {
    }

    public Gasto(String categoria, String descripcion, String comentario, double monto, long fecha) {
        this.categoria = categoria;
        this.descripcion = descripcion;
        this.comentario = comentario;
        this.monto = monto;
        this.fecha = fecha;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public void setFecha(long fecha) {
        this.fecha = fecha;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getComentario() {
        return comentario;
    }

    public double getMonto() {
        return monto;
    }

    public long getFecha() {
        return fecha;
    }

    @DocumentId
    private String id;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }
}
