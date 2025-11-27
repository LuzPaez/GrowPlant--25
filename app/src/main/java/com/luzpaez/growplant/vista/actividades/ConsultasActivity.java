package com.luzpaez.growplant.vista.actividades;

import android.animation.ObjectAnimator;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.contrato.ConsultasContrato;
import com.luzpaez.growplant.presentador.consultas.ConsultasPresentador;
import com.luzpaez.growplant.vista.adaptadores.ConsultasPagerAdapter;

import java.util.List;

public class ConsultasActivity extends AppCompatActivity implements ConsultasContrato.Vista {

    private FloatingActionButton btnRegresar;
    private ImageView icono;
    private TextView titulo;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private ConsultasPresentador presentador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_consultas);

        btnRegresar = findViewById(R.id.btnRegresar);
        titulo = findViewById(R.id.tituloConsultas);
        tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);
        FloatingActionButton btnRegresar= findViewById(R.id.btnRegresar);

        presentador = new ConsultasPresentador(this, this);
        presentador.cargarConsultas();

        fadeInButton(btnRegresar, 500);
        animateElement(icono, 700, 0f, 1f);
        animateElement(titulo, 900, 0f, 1f);

        btnRegresar.setOnClickListener(v ->
                startActivity(new Intent(this, PrincipalMenuActivity.class))
        );
    }

    @Override
    public void mostrarConsultas(List<String> titulos, List<String> archivosHtml) {
        ConsultasPagerAdapter adapter = new ConsultasPagerAdapter(this, archivosHtml);
        viewPager.setAdapter(adapter);
        viewPager.setUserInputEnabled(false); //bloqueo de deslizamiento horizontal

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) ->
                tab.setText(titulos.get(position))
        ).attach();
    }

    @Override
    public void mostrarError(String mensaje) {
        titulo.setText(mensaje);
    }

    private void fadeInButton(View view, long delay) {
        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(view, "alpha", 0f, 1f);
        fadeIn.setStartDelay(delay);
        fadeIn.setDuration(1000);
        fadeIn.start();
    }

    private void animateElement(View view, long delay, float startAlpha, float endAlpha) {
        ObjectAnimator fadeIn = ObjectAnimator.ofFloat(view, "alpha", startAlpha, endAlpha);
        fadeIn.setStartDelay(delay);
        fadeIn.setDuration(500);
        fadeIn.start();
    }
}
