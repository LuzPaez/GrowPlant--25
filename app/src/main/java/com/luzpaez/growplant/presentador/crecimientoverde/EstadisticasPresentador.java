package com.luzpaez.growplant.presentador.crecimientoverde;

import androidx.annotation.NonNull;

import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieEntry;
import com.google.firebase.database.*;
import com.luzpaez.growplant.contrato.EstadisticasContrato;

import java.util.*;

public class EstadisticasPresentador implements EstadisticasContrato.Presentador {

    private final EstadisticasContrato.Vista vista;
    private final DatabaseReference dbRef;
    private int cargasCompletas = 0;

    public EstadisticasPresentador(EstadisticasContrato.Vista vista) {
        this.vista = vista;
        this.dbRef = FirebaseDatabase.getInstance().getReference();
    }

    @Override
    public void obtenerEstadisticas(String userId) {
        vista.mostrarCargando();
        obtenerPlantasPorFamilia(userId);
        obtenerPlantasPorFecha(userId);
        obtenerTareas(userId);
        obtenerPuntaje(userId);
    }

    private void verificarCargaCompleta() {
        cargasCompletas++;
        if (cargasCompletas >= 4) vista.ocultarCargando();
    }

    // ---------------------- PLANTAS POR FAMILIA ----------------------
    private void obtenerPlantasPorFamilia(String userId) {
        dbRef.child("plants").child(userId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Map<String, Integer> familias = new HashMap<>();
                        for (DataSnapshot plantaSnap : snapshot.getChildren()) {
                            String familia = plantaSnap.child("family").getValue(String.class);
                            if (familia != null)
                                familias.put(familia, familias.getOrDefault(familia, 0) + 1);
                        }

                        List<PieEntry> entries = new ArrayList<>();
                        familias.forEach((k, v) -> entries.add(new PieEntry(v, k)));
                        vista.mostrarPlantasPorFamilia(entries);
                        verificarCargaCompleta();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        vista.mostrarError(error.getMessage());
                    }
                });
    }

    // ---------------------- PLANTAS POR FECHA ----------------------
    private void obtenerPlantasPorFecha(String userId) {
        dbRef.child("plants").child(userId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Map<String, Integer> fechas = new TreeMap<>();
                        for (DataSnapshot plantaSnap : snapshot.getChildren()) {
                            String fecha = plantaSnap.child("date").getValue(String.class);
                            if (fecha != null)
                                fechas.put(fecha, fechas.getOrDefault(fecha, 0) + 1);
                        }

                        List<BarEntry> entries = new ArrayList<>();
                        List<String> labels = new ArrayList<>();
                        int i = 0;
                        for (Map.Entry<String, Integer> e : fechas.entrySet()) {
                            entries.add(new BarEntry(i, e.getValue()));
                            labels.add(e.getKey());
                            i++;
                        }

                        vista.mostrarPlantasPorFecha(entries, labels);
                        verificarCargaCompleta();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        vista.mostrarError(error.getMessage());
                    }
                });
    }

// ---------------------- TAREAS (Completadas, Pendientes, Históricas) ----------------------
private void obtenerTareas(String userId) {
    DatabaseReference tasksRef = dbRef.child("tasks").child(userId);
    DatabaseReference historicoRef = dbRef.child("users").child(userId).child("tareasTotalesCompletadas");

    // Listener para tareas actuales en tiempo real
    tasksRef.addValueEventListener(new ValueEventListener() {
        @Override
        public void onDataChange(@NonNull DataSnapshot snapshot) {
            int completadasActuales = 0;
            int pendientes = 0;
            Map<String, Integer> fechas = new TreeMap<>();

            for (DataSnapshot tareaSnap : snapshot.getChildren()) {
                Boolean done = tareaSnap.child("completed").getValue(Boolean.class);
                String fecha = tareaSnap.child("dueDate").getValue(String.class);

                if (done != null && done) completadasActuales++;
                else pendientes++;

                if (fecha != null)
                    fechas.put(fecha, fechas.getOrDefault(fecha, 0) + 1);
            }

            final int completadasFinal = completadasActuales;
            final int pendientesFinal = pendientes;
            final Map<String, Integer> fechasFinal = new TreeMap<>(fechas);

            // Listener para tareas históricas en tiempo real
            historicoRef.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapHist) {
                    Integer historico = snapHist.getValue(Integer.class);
                    int totalHistorico = historico != null ? historico : 0;

                    // Total de completadas para porcentaje
                    int totalCompletadasConHistorico = completadasFinal + totalHistorico;
                    int totalTareas = totalCompletadasConHistorico + pendientesFinal;
                    float porcentaje = totalTareas > 0 ? ((float) totalCompletadasConHistorico / totalTareas) * 100 : 0f;

                    // Mostrar PieChart de estado de tareas
                    vista.mostrarTareasCompletadasHistorico(
                            completadasFinal,   // solo actuales
                            pendientesFinal,
                            porcentaje,         // porcentaje considerando histórico
                            totalHistorico      // histórico separado
                    );

                    // Graficar tareas por fecha (solo actuales)
                    List<BarEntry> entries = new ArrayList<>();
                    List<String> labels = new ArrayList<>();
                    int i = 0;
                    for (Map.Entry<String, Integer> e : fechasFinal.entrySet()) {
                        entries.add(new BarEntry(i, e.getValue()));
                        labels.add(e.getKey());
                        i++;
                    }
                    vista.mostrarTareasPorFecha(entries, labels);
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    vista.mostrarError(error.getMessage());
                }
            });
        }

        @Override
        public void onCancelled(@NonNull DatabaseError error) {
            vista.mostrarError(error.getMessage());
        }
    });
}





    // ---------------------- PUNTAJE ACUMULADO ----------------------
    private void obtenerPuntaje(String userId) {
        dbRef.child("users").child(userId).child("puntajeAcumulado")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Integer puntaje = snapshot.getValue(Integer.class);
                        vista.mostrarPuntajeAcumulado(puntaje != null ? puntaje : 0);
                        verificarCargaCompleta();
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        vista.mostrarError(error.getMessage());
                    }
                });
    }

    @Override
    public void onDestroy() {
        // Limpieza de recursos si es necesario
    }
}
