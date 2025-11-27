package com.luzpaez.growplant.vista.fragmentos;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.contrato.InfoIAContrato;
import com.luzpaez.growplant.contrato.ClimaContrato;
import com.luzpaez.growplant.modelo.entidades.Planta;
import com.luzpaez.growplant.presentador.informacion.InformacionIApresentador;
import com.luzpaez.growplant.presentador.informacion.ClimaPresentador;
import com.luzpaez.growplant.vista.actividades.AgregarPlantaActivity;
import com.luzpaez.growplant.vista.adaptadores.PlantAdapter2;

import java.util.List;

import io.noties.markwon.Markwon;

public class InfoIAFragment extends Fragment implements InfoIAContrato.View, ClimaContrato.View {

    private InfoIAContrato.Presenter presentador;
    private ClimaContrato.Presenter climaPresenter;

    private RecyclerView recyclerPlantas;
    private TextView respuestaIA;
    private EditText editTextPregunta;
    private ProgressBar progressBar;
    private TextView txtClima;

    private String plantaSeleccionada;
    private String plantaSeleccionadaId;

    // Coordenadas Bogotá
    private static final double LAT = 4.60971;
    private static final double LON = -74.08175;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View vista = inflater.inflate(R.layout.fragment_info_ia, container, false);

        // Referencias UI
        recyclerPlantas = vista.findViewById(R.id.recycler_plantas_horizontal);
        respuestaIA = vista.findViewById(R.id.respuesta_IA);
        editTextPregunta = vista.findViewById(R.id.editTextPregunta);
        progressBar = vista.findViewById(R.id.progressBarIA);
        txtClima = vista.findViewById(R.id.txtClima);
        Button btnEnviar = vista.findViewById(R.id.btn_enviar_pregunta);
        FloatingActionButton fabAdd = vista.findViewById(R.id.fab_add_plant);


        // Presentador IA
        presentador = new InformacionIApresentador(this);
        presentador.cargarPlantas();

        // Presentador de clima
        climaPresenter = new ClimaPresentador(this);
        climaPresenter.obtenerClima(LAT, LON);

        // Listeners
        btnEnviar.setOnClickListener(v -> {
            String pregunta = editTextPregunta.getText().toString().trim();
            presentador.generarInformacionIA(plantaSeleccionada, pregunta);
        });

        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AgregarPlantaActivity.class);
            startActivity(intent);
        });


        return vista;
    }

    @Override
    public void mostrarPlantas(List<Planta> plantas) {
        if (getContext() == null) return;

        recyclerPlantas.setLayoutManager(
                new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false)
        );

        PlantAdapter2 adapter = new PlantAdapter2(getContext(), plantas, planta -> {
            plantaSeleccionada = planta.getDescription();
            plantaSeleccionadaId = planta.getId();
            Toast.makeText(getContext(), "Seleccionaste: " + plantaSeleccionada, Toast.LENGTH_SHORT).show();
        });

        recyclerPlantas.setAdapter(adapter);
    }

    @Override
    public void mostrarProgreso(boolean mostrar) {
        if (progressBar != null) {
            progressBar.setVisibility(mostrar ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    public void mostrarResultado(String textoGenerado) {
        Markwon markwon = Markwon.create(requireContext());
        markwon.setMarkdown(respuestaIA, textoGenerado);
    }

    @Override
    public void mostrarError(String mensaje) {
        Toast.makeText(getContext(), "Error: " + mensaje, Toast.LENGTH_LONG).show();
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        Toast.makeText(getContext(), mensaje, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void regresarAlMenuPrincipal() {
        requireActivity().onBackPressed();
    }

    @Override
    public void mostrarClima(String clima) {
        if (txtClima != null) {
            txtClima.setText("Clima actual: " + clima);
        }
    }

    @Override
    public void mostrarErrorClima(String mensaje) {
        if (txtClima != null) {
            txtClima.setText("Clima no disponible");
        }
    }

    @Override
    public void recibirClima(String clima) {

    }
}
