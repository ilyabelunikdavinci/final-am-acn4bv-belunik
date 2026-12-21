package com.example.misgastos;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {
    EditText edEmail;
    EditText edPassword;
    Button btnIngresar;
    Button btnRegistrarse;

    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        edEmail = findViewById(R.id.edEmail);
        edPassword = findViewById(R.id.edPassword);
        btnIngresar = findViewById(R.id.btnIngresar);
        btnRegistrarse = findViewById(R.id.btnRegistrarse);
        auth = FirebaseAuth.getInstance();
        btnRegistrarse.setOnClickListener(v -> registrarUsuario());
        btnIngresar.setOnClickListener(v -> ingresarUsuario());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        // si el usuario ya inició sesión, ir directo a la pantalla principal
        if (auth.getCurrentUser() != null) {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
        }
    }

    private void registrarUsuario() {
        String email = edEmail.getText().toString().trim();
        String password = edPassword.getText().toString();

        if (email.isEmpty()) {
            edEmail.setError(getString(R.string.error_email_vacio));
            return;
        }
        if (password.isEmpty()) {
            edPassword.setError(getString(R.string.error_password_vacia));
            return;
        }
        if (password.length()<6) {
            edPassword.setError(getString(R.string.error_password_corta));
            return;
        }
        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // registro exitoso
                        Toast.makeText(this, getString(R.string.msg_cuenta_creada), Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        // hubo un error al registrar
                        String mensaje = task.getException().getMessage();
                        Toast.makeText(this, getString(R.string.msg_error, mensaje), Toast.LENGTH_LONG).show();
                    }
                });
    }
    private void ingresarUsuario() {
        String email = edEmail.getText().toString().trim();
        String password = edPassword.getText().toString();

        if (email.isEmpty()) {
            edEmail.setError(getString(R.string.error_email_vacio));
            return;
        }
        if (password.isEmpty()) {
            edPassword.setError(getString(R.string.error_password_vacia));
            return;
        }
        auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        // inicio de sesión exitoso
                        Toast.makeText(this, getString(R.string.msg_bienvenido), Toast.LENGTH_SHORT).show();
                        Intent intent = new Intent(this, MainActivity.class);
                        startActivity(intent);
                        finish();
                    } else {
                        // error al iniciar sesión
                        String mensaje = task.getException().getMessage();
                        Toast.makeText(this, getString(R.string.msg_error, mensaje), Toast.LENGTH_LONG).show();
                    }
                });
}   }