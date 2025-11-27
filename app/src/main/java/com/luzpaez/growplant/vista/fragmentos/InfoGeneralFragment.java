package com.luzpaez.growplant.vista.fragmentos;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.vista.adaptadores.InfoGeneralAdapter;
import com.luzpaez.growplant.modelo.entidades.PlantaGeneral;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class InfoGeneralFragment extends Fragment {

    private RecyclerView rvInfoGeneral;
    private InfoGeneralAdapter adapter;
    private List<PlantaGeneral> listaPlantas;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_info_general, container, false);
        rvInfoGeneral = view.findViewById(R.id.rv_info_general);

        listaPlantas = new ArrayList<>();
        cargarDatosDesdeJSON();

        adapter = new InfoGeneralAdapter(getContext(), listaPlantas);
        rvInfoGeneral.setLayoutManager(new LinearLayoutManager(getContext()));
        rvInfoGeneral.setAdapter(adapter);

        return view;
    }

    private void cargarDatosDesdeJSON() {
        try {
            // Abrir archivo JSON desde assets
            InputStream is = requireContext().getAssets().open("plantas_generales.json");
            int size = is.available();
            byte[] buffer = new byte[size];
            is.read(buffer);
            is.close();
            String json = new String(buffer, "UTF-8");

            // Parsear JSON a lista de PlantaGeneral
            Gson gson = new Gson();
            Type listaTipo = new TypeToken<List<PlantaGeneral>>() {}.getType();
            listaPlantas = gson.fromJson(json, listaTipo);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
