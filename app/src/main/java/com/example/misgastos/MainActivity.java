package com.example.misgastos;

import android.os.Bundle;
import android.content.Intent;
import android.util.TypedValue;
import android.view.View;
import android.widget.AdapterView;

import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Locale;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {
    // posición de "Otros" en R.array.categorias (empieza en 0)
    private static final int POSICION_OTROS = 6;
    Spinner spCategoria;
    Button btnAdd;
    Button btnResumen;
    Button btnCerrarSesion;
    EditText edDescription;
    EditText edAmount;
    EditText edComentario;
    TextView txtTotal;
    LinearLayout layoutMovimientos;

    FirebaseFirestore db;
    String uid;

    double total = 0;

    ArrayList<String> listaCategorias = new ArrayList<>();
    ArrayList<Double> listaMontos = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);


        db = FirebaseFirestore.getInstance();
        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();


        spCategoria = findViewById(R.id.spCategoria);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.categorias, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategoria.setAdapter(adapter);

        btnAdd = findViewById(R.id.btnAdd);
        edDescription = findViewById(R.id.edDescription);
        edAmount = findViewById(R.id.edAmount);
        txtTotal = findViewById(R.id.txtTotal);
        layoutMovimientos = findViewById(R.id.layoutMovimientos);
        edComentario = findViewById(R.id.edComentario);

        spCategoria.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position == POSICION_OTROS) {
                    edComentario.setVisibility(View.VISIBLE);
                } else {
                    edComentario.setVisibility(View.GONE);
                    edComentario.setText("");
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        btnAdd.setOnClickListener(v -> agregarGasto());

        btnResumen = findViewById(R.id.btnResumen);
        btnResumen.setOnClickListener(v -> {
            double[] montos = new double[listaMontos.size()];
            for (int i = 0; i < listaMontos.size(); i++) {
                montos[i] = listaMontos.get(i);
            }

            Intent intent = new Intent(this, ResumenActivity.class);
            intent.putStringArrayListExtra(ResumenActivity.EXTRA_CATEGORIAS, listaCategorias);
            intent.putExtra(ResumenActivity.EXTRA_MONTOS, montos);
            intent.putExtra(ResumenActivity.EXTRA_TOTAL, total);
            startActivity(intent);
        });


        btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        btnCerrarSesion.setOnClickListener(v -> {
            // cerrar la sesión y volver a la pantalla de login
            FirebaseAuth.getInstance().signOut();
            Intent intent = new Intent(this, LoginActivity.class);
            startActivity(intent);
            finish();
        });

        cargarGastos();


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void agregarGasto() {
        String description = edDescription.getText().toString().trim();
        String texto = edAmount.getText().toString().trim();

        if (description.isEmpty()) {
            edDescription.setError(getString(R.string.error_descripcion_vacia));
            return;
        }
        if (texto.isEmpty()) {
            edAmount.setError(getString(R.string.error_monto_vacio));
            return;
        }

        double amount;
        try {
            // leer el monto con el formato argentino, por ejemplo 1.000,50
            NumberFormat formato = NumberFormat.getInstance(Locale.forLanguageTag("es-AR"));
            amount = formato.parse(texto).doubleValue();
        } catch (ParseException e) {
            edAmount.setError(getString(R.string.error_monto_invalido));
            return;
        }
        if (amount <= 0) {
            edAmount.setError(getString(R.string.error_monto_cero));
            return;
        }

        String categoria = spCategoria.getSelectedItem().toString();

        String comentario = edComentario.getText().toString().trim();
        Gasto gasto = new Gasto(categoria, description, comentario, amount, System.currentTimeMillis());
        mostrarGasto(gasto);

        // guardar el gasto en Firestore, en la carpeta del usuario
        db.collection("usuarios").document(uid).collection("gastos")
                .add(gasto)
                .addOnSuccessListener(ref ->
                        Toast.makeText(this, getString(R.string.msg_gasto_guardado), Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this, getString(R.string.msg_error_guardar, e.getMessage()) + e.getMessage(), Toast.LENGTH_LONG).show());

        edDescription.setText("");
        edAmount.setText("");
        edComentario.setText("");
        spCategoria.setSelection(0);
    }

    private void cargarGastos() {
        // traer todos los gastos del usuario desde Firestore, ordenados por fecha
        db.collection("usuarios").document(uid).collection("gastos")
                .orderBy("fecha")
                .get()
                .addOnSuccessListener(resultado -> {
                    for (QueryDocumentSnapshot doc : resultado) {
                        Gasto gasto = doc.toObject(Gasto.class);
                        mostrarGasto(gasto);
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, getString(R.string.msg_error_cargar, e.getMessage()) + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void mostrarGasto(Gasto gasto) {
        String linea = gasto.getCategoria() + " · " + gasto.getDescripcion();
        if (gasto.getComentario() != null && !gasto.getComentario().isEmpty()) {
            linea = linea + " (" + gasto.getComentario() + ")";
        }

        TextView movimiento = new TextView(this);
        movimiento.setText(linea + "    " + formatear(gasto.getMonto()));
        movimiento.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.texto_normal));
        int espacio = getResources().getDimensionPixelSize(R.dimen.espacio_chico);
        movimiento.setPadding(0, espacio, 0, espacio);
        layoutMovimientos.addView(movimiento);

        listaCategorias.add(gasto.getCategoria());
        listaMontos.add(gasto.getMonto());
        total = total + gasto.getMonto();
        txtTotal.setText(formatear(total));
    }

    private String formatear(double valor) {
        return getString(R.string.formato_monto, String.format(Locale.forLanguageTag("es-AR"), "%,.2f", valor));
    }
}