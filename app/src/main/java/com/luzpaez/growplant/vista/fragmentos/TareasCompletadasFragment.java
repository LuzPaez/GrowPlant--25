package com.luzpaez.growplant.vista.fragmentos;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.contrato.RecordatoriosContrato;
import com.luzpaez.growplant.modelo.entidades.Task;
import com.luzpaez.growplant.presentador.recordatorios.TareasCompletadasPresentador;
import com.luzpaez.growplant.vista.adaptadores.TaskAdapter;

import java.util.ArrayList;
import java.util.List;


public class TareasCompletadasFragment extends Fragment implements RecordatoriosContrato.Vista {

    private RecyclerView rvTareasCompletadas;
    private FloatingActionButton fabEliminar;
    private TaskAdapter taskAdapter;
    private TareasCompletadasPresentador presentador;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tareas_completadas, container, false);

        rvTareasCompletadas = view.findViewById(R.id.rvTareasCompletadas);
        fabEliminar = view.findViewById(R.id.fabDelete);

        rvTareasCompletadas.setLayoutManager(new LinearLayoutManager(getContext()));

        taskAdapter = new TaskAdapter(getContext(), new ArrayList<>(), (task, isChecked) -> {
            presentador.actualizarEstadoTarea(task, isChecked);
        });
        rvTareasCompletadas.setAdapter(taskAdapter);

        presentador = new TareasCompletadasPresentador(this);
        presentador.cargarTareas();

        fabEliminar.setOnClickListener(v -> presentador.eliminarTodasTareasCompletadas());

        return view;
    }

    /** MVP Vista Methods **/
    @Override
    public void mostrarPlantas(List<com.luzpaez.growplant.modelo.entidades.Planta> plantas) {
        // No se usan plantas aquí
    }

    @Override
    public void mostrarTareasPendientes(List<Task> tasks) {
        // No se muestran pendientes aquí
    }

    @SuppressLint("NotifyDataSetChanged")
    @Override
    public void mostrarTareasCompletadas(List<Task> tasks) {
        rvTareasCompletadas.post(() -> {
            taskAdapter.getTasks().clear();
            taskAdapter.getTasks().addAll(tasks);
            taskAdapter.notifyDataSetChanged();
        });

    }

    @Override
    public void mostrarMensaje(String mensaje) {
        Toast.makeText(getContext(), mensaje, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void limpiarCampos() {
        // No hay campos a limpiar
    }

    @Override
    public void actualizarTareaEnVista(Task task) {
        if (taskAdapter != null && rvTareasCompletadas != null) {
            rvTareasCompletadas.post(() -> {
                taskAdapter.removeTask(task.getId());
            });
        }
    }


    @Override
    public void actualizarPuntaje(int puntaje) {
        // No se usa aquí
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (presentador != null) presentador.limpiar();
    }
}

