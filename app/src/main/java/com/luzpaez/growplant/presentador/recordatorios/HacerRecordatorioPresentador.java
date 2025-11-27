package com.luzpaez.growplant.presentador.recordatorios;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import com.luzpaez.growplant.contrato.RecordatoriosContrato;
import com.luzpaez.growplant.modelo.entidades.Planta;
import com.luzpaez.growplant.modelo.entidades.Task;
import com.luzpaez.growplant.vista.fragmentos.HacerRecordatorioFragment;

import java.util.ArrayList;
import java.util.List;

public class HacerRecordatorioPresentador implements RecordatoriosContrato.Presentador {

    private final RecordatoriosContrato.Vista vista;
    private final DatabaseReference databasePlantas;
    private final DatabaseReference databaseTareas;
    private final DatabaseReference databaseUsuario;
    private final String userId;

    public HacerRecordatorioPresentador(RecordatoriosContrato.Vista vista) {
        this.vista = vista;
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        databasePlantas = FirebaseDatabase.getInstance().getReference("plants").child(userId);
        databaseTareas = FirebaseDatabase.getInstance().getReference("tasks").child(userId);
        databaseUsuario = FirebaseDatabase.getInstance().getReference("users").child(userId);
    }

    @Override
    public void cargarPlantas() {
        databasePlantas.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Planta> plantas = new ArrayList<>();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Planta planta = ds.getValue(Planta.class);
                    plantas.add(planta);
                }
                vista.mostrarPlantas(plantas);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    @Override
    public void cargarTareas() {
        databaseTareas.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Task> pendientes = new ArrayList<>();
                List<Task> completadas = new ArrayList<>();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Task task = ds.getValue(Task.class);
                    if (task != null) {
                        if (task.isCompleted()) completadas.add(task);
                        else pendientes.add(task);
                    }
                }
                vista.mostrarTareasPendientes(pendientes);
                vista.mostrarTareasCompletadas(completadas);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    @Override
    public void agregarTarea(Task task) {
        String id = databaseTareas.push().getKey();
        task.setId(id);
        databaseTareas.child(id).setValue(task)
                .addOnSuccessListener(aVoid -> {
                    vista.mostrarMensaje("Tarea agregada");
                    vista.limpiarCampos();
                    cargarTareas();
                    actualizarPuntajeFragment();
                });
    }

    @Override
    public void actualizarEstadoTarea(Task task, boolean isCompleted) {
        task.setCompleted(isCompleted);
        databaseTareas.child(task.getId()).setValue(task)
                .addOnSuccessListener(aVoid -> {
                    vista.actualizarTareaEnVista(task);
                    actualizarPuntajeFragment();
                });
    }
    public void actualizarPuntajeFragment() {
        // Listener en tiempo real
        databaseUsuario.child("puntajeAcumulado")
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        int puntaje = snapshot.exists() ? snapshot.getValue(Integer.class) : 0;
                        vista.actualizarPuntaje(puntaje);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        // Opcional: mostrar mensaje de error o log
                    }
                });
    }

    @Override
    public void eliminarTodasTareasCompletadas() {
        // No aplica aquí
    }



}
