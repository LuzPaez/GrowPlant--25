package com.luzpaez.growplant.vista.fragmentos;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.contrato.ObjetivoContrato;
import com.luzpaez.growplant.presentador.configuracion.ObjetivoPresentador;
import com.google.android.material.button.MaterialButton;

public class ObjetivoFragment extends Fragment implements ObjetivoContrato.Vista {

    private AutoCompleteTextView autoCompleteObjetivo;
    private TextView fraseMotivacional;
    private TextView logrosUsuario;
    private MaterialButton btnGuardar;
    private ObjetivoContrato.Presentador presentador;
    private TextView textoPuntaje;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_objetivo, container, false);

        autoCompleteObjetivo = view.findViewById(R.id.autoCompleteObjetivo);
        fraseMotivacional = view.findViewById(R.id.fraseMotivacional);
        logrosUsuario = view.findViewById(R.id.logrosUsuario);
        btnGuardar = view.findViewById(R.id.btn_buttonGuardarObjetivo);
        textoPuntaje = view.findViewById(R.id.textoPuntaje);


        presentador = new ObjetivoPresentador(this, getContext());


        configurarMenuObjetivos();
        presentador.obtenerObjetivoActual();
        presentador.obtenerLogrosUsuario();


        btnGuardar.setOnClickListener(v -> {
            String objetivoSeleccionado = autoCompleteObjetivo.getText().toString().trim();
            presentador.guardarObjetivo(objetivoSeleccionado);
        });

        return view;
    }

    private void configurarMenuObjetivos() {
        String[] objetivos = new String[]{
                "Aumentar producción",
                "Mejorar salud de las plantas",
                "Cultivar nuevas especies",
                "Mantener un jardín sostenible",
                "Fomentar la educación ambiental"
        };

        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, objetivos);
        autoCompleteObjetivo.setAdapter(adapter);
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        Toast.makeText(getContext(), mensaje, Toast.LENGTH_SHORT).show();
    }

    @SuppressLint("SetTextI18n")
    @Override
    public void mostrarFraseMotivacional(String frase, String recomendacion) {
        fraseMotivacional.setText(frase + "\n\nRecomendación: " + recomendacion);
    }

    @Override
    public void mostrarObjetivoActual(String objetivo) {
        autoCompleteObjetivo.setText(objetivo, false);
    }

    @Override
    public void mostrarLogrosUsuario(int tareasCompletadas, int puntajeAcumulado) {

        // Cambiar texto del TextView
        logrosUsuario.setText("Has completado " + tareasCompletadas + " actividades");

        // Actualizar progreso del puntaje
        LinearProgressIndicator progress = getView().findViewById(R.id.progressPuntaje);
        progress.setProgress(puntajeAcumulado);

        //puntaje del usuario
        textoPuntaje.setText("Puntaje: " + puntajeAcumulado + " / " + progress.getMax());
    }



}
