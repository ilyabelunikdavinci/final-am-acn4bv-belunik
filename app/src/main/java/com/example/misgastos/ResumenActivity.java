package com.example.misgastos;

import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.ImageView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ResumenActivity extends AppCompatActivity {

    // claves para pasar datos a esta pantalla
    public static final String EXTRA_CATEGORIAS = "categorias";
    public static final String EXTRA_MONTOS = "montos";
    public static final String EXTRA_TOTAL = "total";

    // dirección base de la API de cotizaciones
    private static final String URL_DOLAR_API = "https://dolarapi.com/";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_resumen);

        TextView txtTotalResumen = findViewById(R.id.txtTotalResumen);
        LinearLayout layoutResumen = findViewById(R.id.layoutResumen);
        Button btnVolver = findViewById(R.id.btnVolver);

        // tamaños tomados de dimens.xml
        float textoNormal = getResources().getDimension(R.dimen.texto_normal);
        int espacioChico = getResources().getDimensionPixelSize(R.dimen.espacio_chico);
        int espacioExtra = getResources().getDimensionPixelSize(R.dimen.espacio_extra);

        // 1. Obtener los datos enviados desde la pantalla principal
        ArrayList<String> categorias = getIntent().getStringArrayListExtra(EXTRA_CATEGORIAS);
        double[] montos = getIntent().getDoubleArrayExtra(EXTRA_MONTOS);
        double total = getIntent().getDoubleExtra(EXTRA_TOTAL, 0);

        txtTotalResumen.setText(formatear(total));

        // mostrar el total también en dólares
        TextView txtTotalUsd = findViewById(R.id.txtTotalUsd);
        cargarCotizacion(total, txtTotalUsd);

        // 2. Si todavía no hay gastos, mostrar un mensaje
        if (categorias == null || categorias.isEmpty()) {
            TextView vacio = new TextView(this);
            vacio.setText(getString(R.string.msg_sin_gastos));;
            vacio.setTextSize(TypedValue.COMPLEX_UNIT_PX, textoNormal);
            layoutResumen.addView(vacio);
        } else {
            // 3. Sumar los montos por categoría
            LinkedHashMap<String, Double> sumas = new LinkedHashMap<>();
            for (int i = 0; i < categorias.size(); i++) {
                String cat = categorias.get(i);
                double anterior = sumas.getOrDefault(cat, 0.0);
                sumas.put(cat, anterior + montos[i]);
            }

            // 4. Para cada categoría: una fila y una barra
            for (Map.Entry<String, Double> fila : sumas.entrySet()) {
                String cat = fila.getKey();
                double suma = fila.getValue();
                int porcentaje = (int) Math.round(suma * 100 / total);

                // Fila: «Comida (40%)  ........  $ 1.200,00»
                LinearLayout filaLayout = new LinearLayout(this);
                filaLayout.setOrientation(LinearLayout.HORIZONTAL);
                filaLayout.setPadding(0, espacioExtra, 0, espacioChico);
                filaLayout.setGravity(Gravity.CENTER_VERTICAL);

                ImageView icono = new ImageView(this);
                icono.setImageResource(obtenerIcono(cat));
                int tam = getResources().getDimensionPixelSize(R.dimen.icono_chico);
                LinearLayout.LayoutParams paramsIcono = new LinearLayout.LayoutParams(tam, tam);
                paramsIcono.setMarginEnd(tam / 2);
                icono.setLayoutParams(paramsIcono);
                filaLayout.addView(icono);

                TextView txtCat = new TextView(this);
                txtCat.setText(getString(R.string.formato_categoria_porcentaje, cat, porcentaje));
                txtCat.setTextSize(TypedValue.COMPLEX_UNIT_PX, textoNormal);
                txtCat.setLayoutParams(new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

                TextView txtSuma = new TextView(this);
                txtSuma.setText(formatear(suma));
                txtSuma.setTextSize(TypedValue.COMPLEX_UNIT_PX, textoNormal);

                filaLayout.addView(txtCat);
                filaLayout.addView(txtSuma);

                // Barra: se llena según el porcentaje
                ProgressBar barra = new ProgressBar(this, null,
                        android.R.attr.progressBarStyleHorizontal);
                barra.setMax(100);
                barra.setProgress(porcentaje);

                layoutResumen.addView(filaLayout);
                layoutResumen.addView(barra);
            }
        }

        // 5. Botón «Volver»
        btnVolver.setOnClickListener(v -> finish());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            // sumar el margen propio de la pantalla al espacio de las barras del sistema
            int margen = getResources().getDimensionPixelSize(R.dimen.espacio_grande);
            v.setPadding(systemBars.left + margen, systemBars.top + margen,
                    systemBars.right + margen, systemBars.bottom + margen);
            return insets;
        });
    }
    // traer la cotización del dólar desde dolarapi.com con Retrofit
    private void cargarCotizacion(double total, TextView txtTotalUsd) {
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(URL_DOLAR_API)
                .addConverterFactory(GsonConverterFactory.create())
                .build();
        DolarApi api = retrofit.create(DolarApi.class);

        // enqueue: el pedido se hace en segundo plano y la respuesta llega después
        api.obtenerDolarOficial().enqueue(new Callback<Cotizacion>() {
            @Override
            public void onResponse(Call<Cotizacion> call, Response<Cotizacion> response) {
                Cotizacion cotizacion = response.body();
                if (response.isSuccessful() && cotizacion != null && cotizacion.getVenta() > 0) {
                    double totalUsd = total / cotizacion.getVenta();
                    String usd = String.format(Locale.forLanguageTag("es-AR"), "%,.2f", totalUsd);
                    txtTotalUsd.setText(getString(R.string.formato_total_usd,
                            usd, cotizacion.getNombre(), formatear(cotizacion.getVenta())));
                } else {
                    txtTotalUsd.setText(R.string.msg_error_cotizacion);
                }
            }

            @Override
            public void onFailure(Call<Cotizacion> call, Throwable t) {
                // sin internet o el servidor no respondió
                txtTotalUsd.setText(R.string.msg_error_cotizacion);
            }
        });
    }

    private String formatear(double valor) {
        return getString(R.string.formato_monto, String.format(Locale.forLanguageTag("es-AR"), "%,.2f", valor));
    }

    // íconos en el mismo orden que R.array.categorias
    private static final int[] ICONOS = {
            R.drawable.ic_comida,
            R.drawable.ic_transporte,
            R.drawable.ic_servicios,
            R.drawable.ic_salud,
            R.drawable.ic_educacion,
            R.drawable.ic_ocio,
            R.drawable.ic_otros
    };

    private int obtenerIcono(String categoria) {
        // buscar la posición de la categoría en la lista de strings.xml
        String[] categorias = getResources().getStringArray(R.array.categorias);
        int posicion = Arrays.asList(categorias).indexOf(categoria);
        if (posicion >= 0 && posicion < ICONOS.length) {
            return ICONOS[posicion];
        }
        return R.drawable.ic_otros;
    }
}