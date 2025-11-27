package com.luzpaez.growplant.vista.actividades;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.contrato.RegistroPlantasHomeContrato;
import com.luzpaez.growplant.modelo.entidades.Planta;
import com.luzpaez.growplant.presentador.plantas.RegistroPlantasHomePresentador;
import com.luzpaez.growplant.vista.adaptadores.PlantAdapter;

import java.util.ArrayList;
import java.util.List;

public class RegistroPlantasHomeActivity extends AppCompatActivity implements RegistroPlantasHomeContrato.Vista {

    private RegistroPlantasHomeContrato.Presentador presentador;
    private RecyclerView recyclerView;
    private PlantAdapter adapter;
    private final List<Planta> listaPlantas = new ArrayList<>();
    private FloatingActionButton fabAgregar , btnRegresar;
    private EditText barraBusqueda;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_registro_plantas_home);

        // Inicializar vistas
        btnRegresar = findViewById(R.id.btnRegresar);
        fabAgregar = findViewById(R.id.fab_add_plant);
        recyclerView = findViewById(R.id.recycler_view);
        barraBusqueda = findViewById(R.id.BarraBusqueda);

        // Configurar RecyclerView
        adapter = new PlantAdapter(this, listaPlantas);
        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        recyclerView.setAdapter(adapter);

        // Inicializar presentador
        presentador = new RegistroPlantasHomePresentador(this);
        presentador.cargarPlantas();

        // Listeners
        btnRegresar.setOnClickListener(v -> presentador.onRegresarClicked());
        fabAgregar.setOnClickListener(v -> presentador.onAgregarPlantaClicked());

        // Filtro de búsqueda
        barraBusqueda.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filtrar(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    // Implementación del contrato de la Vista
    @Override
    public void mostrarPlantas(List<Planta> listaPlantas) {
        this.listaPlantas.clear();
        this.listaPlantas.addAll(listaPlantas);
        adapter.actualizarLista(listaPlantas);
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void navegarAlMenuPrincipal() {
        startActivity(new Intent(this, PrincipalMenuActivity.class));
        finish();
    }

    @Override
    public void navegarAAgregarPlanta() {
        startActivity(new Intent(this, AgregarPlantaActivity.class));
    }
}
