package com.luzpaez.growplant.vista.actividades;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.contrato.RecordatoriosContrato;
import com.luzpaez.growplant.modelo.entidades.Task;
import com.luzpaez.growplant.presentador.recordatorios.RecordatoriosPresentador;
import com.luzpaez.growplant.vista.adaptadores.RecordatorioTabsAdapter;

import java.util.List;

public class RecordatoriosActivity extends AppCompatActivity implements RecordatoriosContrato.Vista {

    private RecordatoriosContrato.Presentador presentador;
    private TabLayout tabLayout;
    private ViewPager2 viewPager;
    private FloatingActionButton btnRegresar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recordatorios);

        presentador = new RecordatoriosPresentador(this);

        tabLayout = findViewById(R.id.tabLayout);
        viewPager = findViewById(R.id.viewPager);
        btnRegresar = findViewById(R.id.btnRegresar);

        // Adapter para los tabs
        RecordatorioTabsAdapter adapter = new RecordatorioTabsAdapter(this);
        viewPager.setAdapter(adapter);

        // ⚡ Desactivar desplazamiento por swipe
        viewPager.setUserInputEnabled(false);

        // Conectar TabLayout con ViewPager2
        new TabLayoutMediator(tabLayout, viewPager, (tab, position) -> {
            switch (position) {
                case 0:
                    tab.setText("Hacer Tareas");
                    break;
                case 1:
                    tab.setText("Tareas Pendientes");
                    break;
                case 2:
                    tab.setText("Tareas Completadas");
                    break;
            }
        }).attach();

        // Botón regresar
        btnRegresar.setOnClickListener(v -> finish());
    }

    @Override
    public void mostrarPlantas(List plantas) {
        // Implementar según necesidades
    }

    @Override
    public void mostrarTareasPendientes(List tasks) {
        // Implementar según necesidades
    }

    @Override
    public void mostrarTareasCompletadas(List tasks) {
        // Implementar según necesidades
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void limpiarCampos() {
        // Opcional
    }

    @Override
    public void actualizarTareaEnVista(Task task) {
        // Actualizar UI de la tarea
    }

    @Override
    public void actualizarPuntaje(int puntaje) {
        // Actualizar puntaje en UI
    }
}
