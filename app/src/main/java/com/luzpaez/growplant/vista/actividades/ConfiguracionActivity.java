package com.luzpaez.growplant.vista.actividades;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.contrato.ConfiguracionContrato;
import com.luzpaez.growplant.presentador.configuracion.ConfiguracionPresentador;
import com.luzpaez.growplant.vista.actividades.PrincipalMenuActivity;
import com.luzpaez.growplant.vista.adaptadores.ConfigTabsAdapter;
import com.luzpaez.growplant.vista.fragmentos.PerfilFragment;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class ConfiguracionActivity extends AppCompatActivity implements ConfiguracionContrato.Vista , PerfilFragment.OnPerfilFragmentInteractionListener {

    private ConfiguracionContrato.Presentador presentador;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_configuracion);

        presentador = new ConfiguracionPresentador(this);

        tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);
        FloatingActionButton btnRegresar= findViewById(R.id.btnRegresar);

        // Adapter para tabs
        ConfigTabsAdapter adapter = new ConfigTabsAdapter(this);
        viewPager.setAdapter(adapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText("Perfil");
                    break;
                case 1:
                    tab.setText("Objetivo");
                    break;
                case 2:
                    tab.setText("Cuenta");
                    break;
            }
        }).attach();

        btnRegresar.setOnClickListener(v -> presentador.onRegresarPresionado());
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void regresarAlMenu() {
        startActivity(new Intent(this, PrincipalMenuActivity.class));
        finish();
    }

    @Override
    public void irACuentaTab() {
        viewPager.setCurrentItem(2, true);
    }




}
