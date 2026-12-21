package com.example.misgastos;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.IntentCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.NumberFormat;
import java.text.ParseException;
import java.util.Arrays;
import java.util.Locale;

public class DetalleActivity extends AppCompatActivity {

    // clave para recibir el gasto desde la pantalla principal
    public static final String EXTRA_GASTO = "gasto";

    EditText edDescripcion;
    EditText edMonto;
    EditText edComentario;
    Spinner spCategoria;
    Button btnGuardar;
    Button btnEliminar;
    Button btnVolver;

    FirebaseFirestore db;
    String uid;
    Gasto gasto;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalle);

        db = FirebaseFirestore.getInstance();
        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        edDescripcion = findViewById(R.id.edDescripcionDetalle);
        edMonto = findViewById(R.id.edMontoDetalle);
        edComentario = findViewById(R.id.edComentarioDetalle);
        spCategoria = findViewById(R.id.spCategoriaDetalle);
        btnGuardar = findViewById(R.id.btnGuardarCambios);
        btnEliminar = findViewById(R.id.btnEliminar);
        btnVolver = findViewById(R.id.btnVolverDetalle);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.categorias, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCategoria.setAdapter(adapter);

        // recibir el gasto enviado desde la pantalla principal
        gasto = getIntent().getParcelableExtra(EXTRA_GASTO);
        if (gasto == null) {
            finish();
            return;
        }
        mostrarDatos();

        btnGuardar.setOnClickListener(v -> guardarCambios());
        btnEliminar.setOnClickListener(v -> confirmarEliminar());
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

    // completar los campos con los datos del gasto
    private void mostrarDatos() {
        edDescripcion.setText(gasto.getDescripcion());
        edMonto.setText(String.format(Locale.forLanguageTag("es-AR"), "%,.2f", gasto.getMonto()));
        edComentario.setText(gasto.getComentario());

        // seleccionar la categoría por su posición en la lista
        String[] categorias = getResources().getStringArray(R.array.categorias);
        int posicion = Arrays.asList(categorias).indexOf(gasto.getCategoria());
        if (posicion >= 0) {
            spCategoria.setSelection(posicion);
        }
    }

    private void guardarCambios() {
        String descripcion = edDescripcion.getText().toString().trim();
        String texto = edMonto.getText().toString().trim();

        if (descripcion.isEmpty()) {
            edDescripcion.setError(getString(R.string.error_descripcion_vacia));
            return;
        }
        if (texto.isEmpty()) {
            edMonto.setError(getString(R.string.error_monto_vacio));
            return;
        }

        double monto;
        try {
            NumberFormat formato = NumberFormat.getInstance(Locale.forLanguageTag("es-AR"));
            monto = formato.parse(texto).doubleValue();
        } catch (ParseException e) {
            edMonto.setError(getString(R.string.error_monto_invalido));
            return;
        }
        if (monto <= 0) {
            edMonto.setError(getString(R.string.error_monto_cero));
            return;
        }

        // actualizar el objeto con los nuevos valores
        gasto.setDescripcion(descripcion);
        gasto.setMonto(monto);
        gasto.setCategoria(spCategoria.getSelectedItem().toString());
        gasto.setComentario(edComentario.getText().toString().trim());

        // reemplazar el documento en Firestore (mismo id)
        db.collection("usuarios").document(uid).collection("gastos")
                .document(gasto.getId())
                .set(gasto)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, getString(R.string.msg_gasto_actualizado), Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, getString(R.string.msg_error_actualizar, e.getMessage()), Toast.LENGTH_LONG).show());
    }

    // pedir confirmación antes de borrar
    private void confirmarEliminar() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirmar_eliminar_titulo)
                .setMessage(R.string.confirmar_eliminar_mensaje)
                .setPositiveButton(R.string.btn_eliminar, (dialog, which) -> eliminarGasto())
                .setNegativeButton(R.string.btn_cancelar, null)
                .show();
    }

    private void eliminarGasto() {
        db.collection("usuarios").document(uid).collection("gastos")
                .document(gasto.getId())
                .delete()
                .addOnSuccessListener(unused -> {
                    Toast.makeText(this, getString(R.string.msg_gasto_eliminado), Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, getString(R.string.msg_error_eliminar, e.getMessage()), Toast.LENGTH_LONG).show());
    }
}