package com.luzpaez.growplant.vista.actividades;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.contrato.NovedadesContrato;
import com.luzpaez.growplant.modelo.entidades.Novedad;
import com.luzpaez.growplant.presentador.novedades.NovedadesPresentador;
import com.google.firebase.auth.FirebaseAuth;
import com.luzpaez.growplant.vista.adaptadores.NovedadAdapter;
import java.util.List;

public class NovedadesActivity extends AppCompatActivity implements NovedadesContrato.Vista {

    private RecyclerView rvNovedades;
    private ProgressBar progressBar;
    private NovedadAdapter adapter;
    private NovedadesPresentador presentador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_novedades);

        rvNovedades = findViewById(R.id.rvNovedades);
        progressBar = findViewById(R.id.progressBar);
        FloatingActionButton btnRegresar= findViewById(R.id.btnRegresar);

        rvNovedades.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NovedadAdapter();
        rvNovedades.setAdapter(adapter);

        presentador = new NovedadesPresentador(this);
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        presentador.obtenerNovedades(userId);

        btnRegresar.setOnClickListener(v -> {
            Intent intent = new Intent(NovedadesActivity.this, PrincipalMenuActivity.class);
            startActivity(intent);
            finish(); // opcional, si quieres que NovedadesActivity se cierre
        });
    }

    @Override
    public void mostrarCargando() { progressBar.setVisibility(View.VISIBLE); }

    @Override
    public void ocultarCargando() { progressBar.setVisibility(View.GONE); }

    @Override
    public void mostrarNovedades(List<Novedad> novedades) { adapter.setNovedades(novedades); }

    @Override
    public void mostrarError(String mensaje) { Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show(); }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        presentador.onDestroy();
    }
}
