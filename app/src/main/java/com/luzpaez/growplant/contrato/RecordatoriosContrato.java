package com.luzpaez.growplant.contrato;

import com.luzpaez.growplant.modelo.entidades.Planta;
import com.luzpaez.growplant.modelo.entidades.Task;
import java.util.List;

public interface RecordatoriosContrato {
    interface Vista {
        void mostrarPlantas(List<Planta> plantas);
        void mostrarTareasPendientes(List<Task> tasks);
        void mostrarTareasCompletadas(List<Task> tasks);
        void mostrarMensaje(String mensaje);
        void limpiarCampos();
        void actualizarTareaEnVista(Task task);
        void actualizarPuntaje(int puntaje);

    }

    interface Presentador {
        void cargarPlantas();
        void cargarTareas();

        void eliminarTodasTareasCompletadas();

        void agregarTarea(Task task);
        void actualizarEstadoTarea(Task task, boolean isCompleted);

    }
}

