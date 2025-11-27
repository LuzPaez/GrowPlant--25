package com.luzpaez.growplant.vista.fragmentos;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.contrato.ProgresosContrato;
import com.luzpaez.growplant.modelo.entidades.Insignia;
import com.luzpaez.growplant.presentador.crecimientoverde.ProgresosPresentador;
import com.luzpaez.growplant.vista.adaptadores.InsigniasAdapter;

import java.util.ArrayList;
import java.util.List;

public class ProgresosFragment extends Fragment implements ProgresosContrato.Vista {

    private ProgressBar progressPuntaje;
    private TextView tvPuntajeValor;
    private RecyclerView recyclerInsignias;
    private InsigniasAdapter adapter;
    private ProgresosPresentador presentador;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_progresos, container, false);

        progressPuntaje = view.findViewById(R.id.progressPuntaje);
        tvPuntajeValor = view.findViewById(R.id.tvPuntajeValor);
        recyclerInsignias = view.findViewById(R.id.recyclerInsignias);

        recyclerInsignias.setLayoutManager(new GridLayoutManager(getContext(), 2));
        adapter = new InsigniasAdapter(new ArrayList<>());
        recyclerInsignias.setAdapter(adapter);


        presentador = new ProgresosPresentador(this);
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        presentador.cargarDatosUsuario(userId);

        return view;
    }

    @Override
    public void mostrarPuntaje(int puntaje, int maxPuntaje) {
        progressPuntaje.setMax(maxPuntaje);
        progressPuntaje.setProgress(puntaje);
        tvPuntajeValor.setText("Puntaje acumulado: " + puntaje + " / " + maxPuntaje);
    }

    @Override
    public void mostrarInsignias(List<Insignia> insignias) {
        adapter.actualizarLista(insignias);
    }

    @Override
    public void mostrarInsigniaDesbloqueada(Insignia insignia) {
        Toast.makeText(getContext(), "¡Insignia desbloqueada: " + insignia.getNombre() + "!", Toast.LENGTH_LONG).show();
        adapter.agregarInsignia(insignia);
    }

    @Override
    public void mostrarError(String mensaje) {
        Toast.makeText(getContext(), "Error: " + mensaje, Toast.LENGTH_SHORT).show();
    }
}
