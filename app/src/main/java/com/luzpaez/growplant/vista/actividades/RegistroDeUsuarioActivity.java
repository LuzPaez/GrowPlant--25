package com.luzpaez.growplant.vista.actividades;

import android.content.Intent;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.luzpaez.growplant.R;
import com.luzpaez.growplant.contrato.RegistroContrato;
import com.luzpaez.growplant.presentador.registro.RegistroPresentador;

public class RegistroDeUsuarioActivity extends AppCompatActivity implements RegistroContrato.Vista {

    private EditText nombreInput, emailInput, contrasenaInput, confirmarInput;
    private CheckBox checkboxTerminos;
    private TextView textViewTerminos;
    private RegistroPresentador presentador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro_usuario);

        // Referencias a los campos de la UI
        nombreInput = findViewById(R.id.nombreInput);
        emailInput = findViewById(R.id.emailInput);
        contrasenaInput = findViewById(R.id.contrasenaInput);
        confirmarInput = findViewById(R.id.confirmarInput);
        checkboxTerminos = findViewById(R.id.checkboxTerminos);
        textViewTerminos = findViewById(R.id.textViewTerminos);
        Button btnRegistrar = findViewById(R.id.btnRegistrar);
        Button btnIrLogin = findViewById(R.id.btnIrLogin);

        presentador = new RegistroPresentador(this);

        // Configurar texto de términos clickeable
        String texto = getString(R.string.acepto_los_t_rminos_y_condiciones_y_la_pol_tica_de_privacidad);
        SpannableString spannableString = new SpannableString(texto);

        ClickableSpan terminosSpan = new ClickableSpan() {
            @Override
            public void onClick(@NonNull View widget) {
                // Abrir actividad de política
                startActivity(new Intent(RegistroDeUsuarioActivity.this, Politica.class));
            }
        };

        // Aplica el span a la parte del texto que quieres que sea clickeable
        spannableString.setSpan(terminosSpan, 11, 33, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);

        textViewTerminos.setText(spannableString);
        textViewTerminos.setMovementMethod(LinkMovementMethod.getInstance());

        // Botón registrar
        btnRegistrar.setOnClickListener(v -> {
            if (!checkboxTerminos.isChecked()) {
                mostrarMensaje("Debes aceptar los términos y condiciones para registrarte");
                return;
            }
            presentador.registrarUsuario(
                    nombreInput.getText().toString().trim(),
                    emailInput.getText().toString().trim(),
                    contrasenaInput.getText().toString().trim(),
                    confirmarInput.getText().toString().trim(),
                    checkboxTerminos.isChecked()
            );
        });

        // Botón ir a login
        btnIrLogin.setOnClickListener(v -> navegarAlLogin());
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void navegarAlLogin() {
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }
}
