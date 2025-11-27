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

public class TareasCompletadasPresentador implements RecordatoriosContrato.Presentador {

    private final RecordatoriosContrato.Vista vista;
    private final DatabaseReference databaseTareas;
    private final DatabaseReference databaseUsuario;
    private final String userId;
    private ValueEventListener tareasListener;

    public TareasCompletadasPresentador(RecordatoriosContrato.Vista vista) {
        this.vista = vista;
        userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        databaseTareas = FirebaseDatabase.getInstance().getReference("tasks").child(userId);
        databaseUsuario = FirebaseDatabase.getInstance().getReference("users").child(userId);

        iniciarListenerTareasCompletadas();
    }

    /**
     * Listener para actualizar la lista de tareas completadas en tiempo real
     */
    private void iniciarListenerTareasCompletadas() {
        tareasListener = databaseTareas.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Task> completadas = new ArrayList<>();
                int totalCompletadas = 0;

                for (DataSnapshot ds : snapshot.getChildren()) {
                    Task task = ds.getValue(Task.class);
                    if (task != null) {
                        if (task.getId() == null) task.setId(ds.getKey());
                        if (task.isCompleted()) {
                            completadas.add(task);
                            totalCompletadas++;
                        }
                    }
                }

                // Guardar total real en Firebase
                databaseUsuario.child("tareasTotalesCompletadas").setValue(totalCompletadas);

                // Actualizar la vista
                if (vista instanceof Fragment) {
                    Fragment fragment = (Fragment) vista;
                    if (fragment.getActivity() != null) {
                        fragment.getActivity().runOnUiThread(() -> vista.mostrarTareasCompletadas(completadas));
                        return;
                    }
                }
                vista.mostrarTareasCompletadas(completadas);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                vista.mostrarMensaje("Error cargando tareas: " + error.getMessage());
            }
        });
    }


    @Override
    public void actualizarEstadoTarea(Task task, boolean isCompleted) {
        if (task.getId() == null) return;

        // Actualizar estado actual de la tarea
        task.setCompleted(isCompleted);
        databaseTareas.child(task.getId()).setValue(task);

        // Incrementar histórico solo la primera vez
        if (isCompleted && !task.isPuntajeOtorgado()) {
            // Incrementar nodo histórico
            databaseUsuario.child("tareasTotalesCompletadas")
                    .runTransaction(new Transaction.Handler() {
                        @NonNull
                        @Override
                        public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                            Integer total = currentData.getValue(Integer.class);
                            if (total == null) total = 0;
                            currentData.setValue(total + 1);
                            return Transaction.success(currentData);
                        }

                        @Override
                        public void onComplete(@Nullable DatabaseError error, boolean committed, @Nullable DataSnapshot snapshot) {}
                    });

            // Marcar que ya se otorgó el puntaje histórico
            task.setPuntajeOtorgado(true);
            databaseTareas.child(task.getId()).child("puntajeOtorgado").setValue(true);
        }
    }


    /**
     * Elimina todas las tareas completadas
     */
    @Override
    public void eliminarTodasTareasCompletadas() {
        databaseTareas.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Task task = ds.getValue(Task.class);
                    if (task != null && task.isCompleted()) {
                        ds.getRef().removeValue();
                    }
                }
                vista.mostrarMensaje("Todas las tareas completadas fueron eliminadas");
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
    }

    @Override
    public void agregarTarea(Task task) {}

    @Override
    public void cargarPlantas() {}

    @Override
    public void cargarTareas() {}

    public void limpiar() {
        if (tareasListener != null) databaseTareas.removeEventListener(tareasListener);
    }
}
