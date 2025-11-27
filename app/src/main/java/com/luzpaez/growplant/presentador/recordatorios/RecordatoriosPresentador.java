package com.luzpaez.growplant.presentador.recordatorios;

import com.luzpaez.growplant.contrato.RecordatoriosContrato;
import com.luzpaez.growplant.modelo.entidades.Planta;
import com.luzpaez.growplant.modelo.entidades.Task;

import java.util.List;

public class RecordatoriosPresentador implements RecordatoriosContrato.Presentador {

    private final RecordatoriosContrato.Vista vista;

    public RecordatoriosPresentador(RecordatoriosContrato.Vista vista) {
        this.vista = vista;
    }

    @Override
    public void cargarPlantas() {

    }

    @Override
    public void cargarTareas() {

    }

    @Override
    public void agregarTarea(Task task) {

    }

    @Override
    public void actualizarEstadoTarea(Task task, boolean isCompleted) {

    }

    @Override
    public void eliminarTodasTareasCompletadas() {
        // No aplica aquí
    }


}
