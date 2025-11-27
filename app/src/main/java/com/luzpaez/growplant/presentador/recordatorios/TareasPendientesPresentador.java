package com.luzpaez.growplant.presentador.recordatorios;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import com.luzpaez.growplant.contrato.RecordatoriosContrato;
import com.luzpaez.growplant.modelo.entidades.Task;

import java.util.ArrayList;
import java.util.List;

public class TareasPendientesPresentador implements RecordatoriosContrato.Presentador {

    private final RecordatoriosContrato.Vista vista;
    private final DatabaseReference databaseTareas;
    private final DatabaseReference databaseCompletedTasks;
    private final DatabaseReference databaseUsuario;
    private final String userId;
    private ValueEventListener tareasListener;
    private ValueEventListener puntajeListener;

    public TareasPendientesPresentador(RecordatoriosContrato.Vista vista) {
        this.vista = vista;
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        databaseTareas = FirebaseDatabase.getInstance().getReference("tasks").child(userId);
        databaseCompletedTasks = FirebaseDatabase.getInstance().getReference("completedTasks").child(userId);
        databaseUsuario = FirebaseDatabase.getInstance().getReference("users").child(userId);

        iniciarListenerTareasPendientes();
        iniciarListenerPuntaje();
    }

    private void iniciarListenerTareasPendientes() {
        tareasListener = databaseTareas.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Task> pendientes = new ArrayList<>();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Task task = ds.getValue(Task.class);
                    if (task != null) {
                        if (task.getId() == null) task.setId(ds.getKey());
                        if (!task.isCompleted()) pendientes.add(task);
                    }
                }

                if (vista instanceof Fragment) {
                    Fragment fragment = (Fragment) vista;
                    if (fragment.getActivity() != null) {
                        fragment.getActivity().runOnUiThread(() -> vista.mostrarTareasPendientes(pendientes));
                    }
                } else {
                    vista.mostrarTareasPendientes(pendientes);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    @Override
    public void actualizarEstadoTarea(Task task, boolean isCompleted) {
        if (task.getId() == null) return;

        task.setCompleted(isCompleted);
        databaseTareas.child(task.getId()).setValue(task);

        if (isCompleted) {
            databaseCompletedTasks.child(task.getId()).setValue(task);

            if (!task.isPuntajeOtorgado()) {
                int puntos = 100;
                databaseUsuario.runTransaction(new Transaction.Handler() {
                    @NonNull
                    @Override
                    public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                        Long puntajeActual = currentData.child("puntajeAcumulado").getValue(Long.class);
                        if (puntajeActual == null) puntajeActual = 0L;

                        currentData.child("puntajeAcumulado").setValue(puntajeActual + puntos);
                        task.setPuntajeOtorgado(true);
                        databaseTareas.child(task.getId()).child("puntajeOtorgado").setValue(true);
                        return Transaction.success(currentData);
                    }

                    @Override
                    public void onComplete(@Nullable DatabaseError error, boolean committed, @Nullable DataSnapshot snapshot) {
                        if (committed && snapshot != null) {
                            Long puntajeLong = snapshot.child("puntajeAcumulado").getValue(Long.class);
                            vista.actualizarPuntaje(puntajeLong != null ? puntajeLong.intValue() : 0);
                        }
                    }
                });
            }

        } else {
            // Al desmarcar, solo eliminar de completedTasks, puntaje no se toca aquí
            databaseCompletedTasks.child(task.getId()).removeValue();
        }
    }

    private void iniciarListenerPuntaje() {
        puntajeListener = databaseUsuario.child("puntajeAcumulado").addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Long puntaje = snapshot.exists() ? snapshot.getValue(Long.class) : 0L;
                vista.actualizarPuntaje(puntaje != null ? puntaje.intValue() : 0);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    @Override
    public void agregarTarea(Task task) { /* igual que antes */ }

    public void eliminarTarea(Task task) {
        if (task.getId() == null) return;
        databaseTareas.child(task.getId()).removeValue();
        databaseCompletedTasks.child(task.getId()).removeValue();
        vista.mostrarMensaje("Tarea eliminada");
    }

    @Override
    public void cargarPlantas() {}
    @Override
    public void cargarTareas() {}

    public void limpiar() {
        if (tareasListener != null) databaseTareas.removeEventListener(tareasListener);
        if (puntajeListener != null) databaseUsuario.child("puntajeAcumulado").removeEventListener(puntajeListener);
    }

    @Override
    public void eliminarTodasTareasCompletadas() {
        // No aplica aquí
    }

}
