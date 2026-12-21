package com.example.misgastos;

import android.net.Uri;
import android.os.Bundle;
import android.content.Intent;
import android.util.TypedValue;
import android.view.View;
import android.widget.AdapterView;

import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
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

    // servicio que genera una imagen con las iniciales del nombre
    private static final String URL_AVATAR =
            "https://ui-avatars.com/api/?background=2E7D32&color=FFFFFF&size=128&name=";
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


    // abre la pantalla de detalle y espera su resultado
    ActivityResultLauncher<Intent> detalleLauncher;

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

        // cuando el detalle devuelve RESULT_OK (se editó o eliminó), recargar la lista
        detalleLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                resultado -> {
                    if (resultado.getResultCode() == RESULT_OK) {
                        recargarGastos();
                    }
                });
        // cargar el avatar del usuario desde una URL con Glide
        ImageView imgAvatar = findViewById(R.id.imgAvatar);
        String email = FirebaseAuth.getInstance().getCurrentUser().getEmail();
        String nombre = email.split("@")[0];
        Glide.with(this)
                .load(URL_AVATAR + Uri.encode(nombre))
                .circleCrop()
                .placeholder(R.drawable.baseline_account_balance_wallet_24)
                .into(imgAvatar);

        cargarGastos();


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            // sumar el margen propio de la pantalla al espacio de las barras del sistema
            int margen = getResources().getDimensionPixelSize(R.dimen.espacio_grande);
            v.setPadding(systemBars.left + margen, systemBars.top + margen,
                    systemBars.right + margen, systemBars.bottom + margen);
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

        // guardar el gasto en Firestore, en la carpeta del usuario
        db.collection("usuarios").document(uid).collection("gastos")
                .add(gasto)
                .addOnSuccessListener(ref -> {
                    // Firestore creó el documento: guardar su id y mostrar el gasto
                    gasto.setId(ref.getId());
                    mostrarGasto(gasto);
                    Toast.makeText(this, getString(R.string.msg_gasto_guardado), Toast.LENGTH_SHORT).show();
                })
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

        // al tocar el gasto, abrir la pantalla de detalle
        movimiento.setOnClickListener(v -> {
            Intent intent = new Intent(this, DetalleActivity.class);
            intent.putExtra(DetalleActivity.EXTRA_GASTO, gasto);
            detalleLauncher.launch(intent);
        });

        listaCategorias.add(gasto.getCategoria());
        listaMontos.add(gasto.getMonto());
        total = total + gasto.getMonto();
        txtTotal.setText(formatear(total));
    }

    private void recargarGastos() {
        // vaciar la lista en pantalla y los totales, y volver a leer de Firestore
        layoutMovimientos.removeAllViews();
        listaCategorias.clear();
        listaMontos.clear();
        total = 0;
        txtTotal.setText(formatear(total));
        cargarGastos();
    }

    private String formatear(double valor) {
        return getString(R.string.formato_monto, String.format(Locale.forLanguageTag("es-AR"), "%,.2f", valor));
    }
}