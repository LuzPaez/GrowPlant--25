package com.luzpaez.growplant.vista.fragmentos;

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

import com.luzpaez.growplant.R;
import com.luzpaez.growplant.contrato.RecordatoriosContrato;
import com.luzpaez.growplant.modelo.entidades.Task;
import com.luzpaez.growplant.presentador.recordatorios.TareasPendientesPresentador;
import com.luzpaez.growplant.vista.adaptadores.TaskAdapter;

import java.util.ArrayList;
import java.util.List;

public class TareasPendientesFragment extends Fragment implements RecordatoriosContrato.Vista {

    private RecyclerView rvTareasPendientes;
    private TaskAdapter taskAdapter;
    private TareasPendientesPresentador presentador;
    private final List<Task> listaTareas = new ArrayList<>(); // Lista inicial vacía

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_tareas_pendientes, container, false);

        rvTareasPendientes = view.findViewById(R.id.rvTareasPendientes);
        rvTareasPendientes.setLayoutManager(new LinearLayoutManager(getContext()));

        // Inicializamos el adapter una sola vez con la lista vacía
        taskAdapter = new TaskAdapter(getContext(), listaTareas, (task, isChecked) ->
                presentador.actualizarEstadoTarea(task, isChecked)
        );
        rvTareasPendientes.setAdapter(taskAdapter);

        // Inicializamos el presentador
        presentador = new TareasPendientesPresentador(this);
        presentador.cargarTareas();

        return view;
    }

    /** MVP Vista Methods **/
    @Override
    public void mostrarPlantas(List<com.luzpaez.growplant.modelo.entidades.Planta> plantas) {
        // No se usan plantas en este fragment
    }

    @Override
    public void mostrarTareasPendientes(List<Task> tasks) {
        if (taskAdapter != null) {
            rvTareasPendientes.post(() -> {
                listaTareas.clear();
                listaTareas.addAll(tasks);
                taskAdapter.notifyDataSetChanged();
            });
        }
    }

    @Override
    public void mostrarTareasCompletadas(List<Task> tasks) {
        // No se muestran tareas completadas en este fragment
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        Toast.makeText(getContext(), mensaje, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void limpiarCampos() {
        // Nada que limpiar en esta vista
    }

    @Override
    public void actualizarTareaEnVista(Task task) {
        if (taskAdapter != null && rvTareasPendientes != null) {
            rvTareasPendientes.post(() -> {
                if (!task.isCompleted()) {
                    // Agregar nuevamente a pendientes si se desmarcó
                    taskAdapter.addTask(task);
                } else {
                    // Eliminar si se completó
                    taskAdapter.removeTask(task.getId());
                }
            });
        }
    }


    @Override
    public void actualizarPuntaje(int puntaje) {
        // No se implementa aquí
    }
}
