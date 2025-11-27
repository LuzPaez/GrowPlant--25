package com.luzpaez.growplant.vista.actividades;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputLayout;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.contrato.LoginContrato;
import com.luzpaez.growplant.presentador.inicioSesion.LoginPresentador;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity implements LoginContrato.Vista {
    private FirebaseAuth auth;
    private TextInputLayout emailLayout, contrasenaLayout;
    private LoginPresentador presentador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        auth = FirebaseAuth.getInstance();

        // Verificación si el usuario ya está autenticado
        if (auth.getCurrentUser() != null) {
            navegarAlMenuPrincipal();
            finish(); // evita que regrese al login al presionar atrás
            return;
        }

        // Inicializar variables de clase
        emailLayout = findViewById(R.id.emailLayout);
        contrasenaLayout = findViewById(R.id.contrasenaLayout);
        Button btnLogin = findViewById(R.id.btn_buttonLogin);
        TextView linkToRegister = findViewById(R.id.txt_enlace_registro);
        ImageView imgLogo = findViewById(R.id.imgLogo);
        TextView textView1 = findViewById(R.id.textView1);
        TextView textView2 = findViewById(R.id.textView2);
        MaterialCardView loginCard = findViewById(R.id.loginCard);

        // Instancia del presentador
        presentador = new LoginPresentador(this);

        // Acción de login
        btnLogin.setOnClickListener(v -> {
            String email = emailLayout.getEditText().getText().toString().trim();
            String contrasena = contrasenaLayout.getEditText().getText().toString().trim();
            presentador.validarCredenciales(email, contrasena);
        });

        // Acción de registro
        linkToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegistroDeUsuarioActivity.class);
            startActivity(intent);
        });

        // Animaciones
        animarElementos(imgLogo, textView1, textView2, btnLogin);
        animarLoginCard(loginCard);
    }

    private void animarElementos(ImageView logo, TextView titulo, TextView subtitulo, Button boton) {
        ObjectAnimator logoAnim = ObjectAnimator.ofFloat(logo, "translationY", -300f, 0f);
        ObjectAnimator tituloAnim = ObjectAnimator.ofFloat(titulo, "alpha", 0f, 1f);
        ObjectAnimator subtituloAnim = ObjectAnimator.ofFloat(subtitulo, "translationY", 300f, 0f);
        ObjectAnimator botonAnim = ObjectAnimator.ofFloat(boton, "alpha", 0f, 1f);

        logoAnim.setDuration(1000);
        tituloAnim.setDuration(1000);
        subtituloAnim.setDuration(1000);
        botonAnim.setDuration(1000);

        AnimatorSet set = new AnimatorSet();
        set.playTogether(logoAnim, tituloAnim, subtituloAnim, botonAnim);
        set.start();
    }

    private void animarLoginCard(MaterialCardView card) {
        ObjectAnimator slideUp = ObjectAnimator.ofFloat(card, "translationY", 500f, 0f);
        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(card, "alpha", 0f, 1f);

        slideUp.setDuration(800);
        fadeIn.setDuration(800);

        AnimatorSet set = new AnimatorSet();
        set.playTogether(slideUp, fadeIn);
        set.start();
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void navegarAlMenuPrincipal() {
        Intent intent = new Intent(LoginActivity.this, PrincipalMenuActivity.class);
        startActivity(intent);
        finish();
    }
}
