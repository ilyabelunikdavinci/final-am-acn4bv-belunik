package com.example.misgastos;

import android.os.Parcel;
import android.os.Parcelable;

import com.google.firebase.firestore.DocumentId;

public class Gasto implements Parcelable {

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


    // ----- Parcelable: para pasar un Gasto entre pantallas -----

    // reconstruir el gasto leyendo los valores en el mismo orden en que se escribieron
    protected Gasto(Parcel in) {
        id = in.readString();
        categoria = in.readString();
        descripcion = in.readString();
        comentario = in.readString();
        monto = in.readDouble();
        fecha = in.readLong();
    }

    // escribir los valores del gasto en el paquete
    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeString(id);
        dest.writeString(categoria);
        dest.writeString(descripcion);
        dest.writeString(comentario);
        dest.writeDouble(monto);
        dest.writeLong(fecha);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    // "fábrica" que Android usa para crear el Gasto en la otra pantalla
    public static final Creator<Gasto> CREATOR = new Creator<Gasto>() {
        @Override
        public Gasto createFromParcel(Parcel in) {
            return new Gasto(in);
        }

        @Override
        public Gasto[] newArray(int size) {
            return new Gasto[size];
        }
    };
}
