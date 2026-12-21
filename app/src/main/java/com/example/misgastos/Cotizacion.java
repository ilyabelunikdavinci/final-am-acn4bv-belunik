package com.example.misgastos;

// datos de la cotización del dólar que devuelve dolarapi.com
public class Cotizacion {

    // los nombres coinciden con las claves del JSON
    private String nombre;
    private double compra;
    private double venta;
    private String fechaActualizacion;

    public String getNombre() {
        return nombre;
    }

    public double getCompra() {
        return compra;
    }

    public double getVenta() {
        return venta;
    }

    public String getFechaActualizacion() {
        return fechaActualizacion;
    }
}