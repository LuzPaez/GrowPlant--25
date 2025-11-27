package com.luzpaez.growplant.vista.actividades;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.vista.adaptadores.CrecimientoVerdePagerAdapter;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

public class CrecimientoVerdeActivity extends AppCompatActivity {

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_crecimiento_verde);

        // Inicialización de vistas
        FloatingActionButton btnRegresar = findViewById(R.id.btnRegresar);
        TabLayout tabLayout = findViewById(R.id.tabLayout);
        ViewPager2 viewPager = findViewById(R.id.viewPager);

        CrecimientoVerdePagerAdapter adapter = new CrecimientoVerdePagerAdapter(this);
        viewPager.setAdapter(adapter);

        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            if (position == 0) tab.setText("Estadísticas");
            else tab.setText("Progresos");
        }).attach();

        btnRegresar.setOnClickListener(v -> {
            // Si quieres volver al PrincipalMenu explicitamente:
            Intent intent = new Intent(CrecimientoVerdeActivity.this, PrincipalMenuActivity.class);
            startActivity(intent);
            finish();
        });
    }
}
