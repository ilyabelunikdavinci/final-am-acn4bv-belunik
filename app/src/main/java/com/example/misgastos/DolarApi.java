package com.example.misgastos;

import retrofit2.Call;
import retrofit2.http.GET;

// direcciones de dolarapi.com que usa la app
public interface DolarApi {

    // GET https://dolarapi.com/v1/dolares/oficial
    @GET("v1/dolares/oficial")
    Call<Cotizacion> obtenerDolarOficial();
}