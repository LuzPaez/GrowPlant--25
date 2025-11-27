package com.luzpaez.growplant.vista.fragmentos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.contrato.InfoGuardadoContrato;
import com.luzpaez.growplant.modelo.entidades.Planta;
import com.luzpaez.growplant.presentador.informacion.InfoGuardadoPresentador;
import com.luzpaez.growplant.vista.adaptadores.PlantGuardadoAdapter;

import java.util.List;

public class InfoGuardadoFragment extends Fragment implements InfoGuardadoContrato.View {

    private InfoGuardadoPresentador presentador;
    private RecyclerView recyclerPlantas;
    private ProgressBar progressBar;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View vista = inflater.inflate(R.layout.fragment_info_guardado, container, false);

        recyclerPlantas = vista.findViewById(R.id.recycler_plants_guardadas);
        progressBar = vista.findViewById(R.id.progressBarGuardado);

        presentador = new InfoGuardadoPresentador(this);
        presentador.cargarPlantasGuardadas(); // Observa cambios en tiempo real

        return vista;
    }

    @Override
    public void mostrarPlantasGuardadas(List<Planta> plantas) {
        if (getContext() == null) return;

        recyclerPlantas.setLayoutManager(new LinearLayoutManager(getContext()));
        PlantGuardadoAdapter adapter = new PlantGuardadoAdapter(getContext(), plantas);
        recyclerPlantas.setAdapter(adapter);
    }

    @Override
    public void mostrarProgreso(boolean mostrar) {
        progressBar.setVisibility(mostrar ? View.VISIBLE : View.GONE);
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        Toast.makeText(getContext(), mensaje, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void mostrarError(String error) {
        Toast.makeText(getContext(), "Error: " + error, Toast.LENGTH_LONG).show();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        // Remover listener para evitar memory leaks
        if (presentador != null) {
            presentador.removerListener();
        }
    }
}
