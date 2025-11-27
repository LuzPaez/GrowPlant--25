package com.luzpaez.growplant.vista.actividades;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.contrato.InformacionContrato;
import com.luzpaez.growplant.presentador.informacion.InformacionPresentador;
import com.luzpaez.growplant.vista.adaptadores.InformacionTabsAdapter;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class InformacionActivity extends AppCompatActivity implements InformacionContrato.Vista {

    private InformacionPresentador presentador;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_informacion);

        presentador = new InformacionPresentador(this);

        tabLayout = findViewById(R.id.tabLayoutInformacion);
        viewPager = findViewById(R.id.viewPagerInformacion);
        FloatingActionButton btnRegresar= findViewById(R.id.btnRegresar);

        viewPager.setAdapter(new InformacionTabsAdapter(this));
        viewPager.setUserInputEnabled(false);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText("Info IA");
                    break;
                case 1:
                    tab.setText("Info General");
                    break;
                case 2:
                    tab.setText("Guardado");
                    break;
            }
        }).attach();

        // Evento del botón de regreso
        btnRegresar.setOnClickListener(v -> presentador.onBackPressed());
    }

    // Metodo que el presentador usa para mostrar mensajes
    @Override
    public void mostrarMensaje(String mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
    }

    // Metodo que el presentador llama para regresar al menú principal
    @Override
    public void regresarAlMenuPrincipal() {
        Intent intent = new Intent(this, PrincipalMenuActivity.class);
        startActivity(intent);
        finish();
    }
}
