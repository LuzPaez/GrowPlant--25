package com.luzpaez.growplant.presentador.configuracion;

import android.content.Context;

import androidx.annotation.NonNull;

import com.luzpaez.growplant.contrato.ObjetivoContrato;
import com.luzpaez.growplant.modelo.utilidades.FrasesCSVHelper;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

public class ObjetivoPresentador implements ObjetivoContrato.Presentador {

    private final ObjetivoContrato.Vista vista;
    private final DatabaseReference mDatabase;
    private final FirebaseAuth mAuth;
    private final Context context;

    public ObjetivoPresentador(ObjetivoContrato.Vista vista, Context context) {
        this.vista = vista;
        this.context = context;
        this.mAuth = FirebaseAuth.getInstance();
        this.mDatabase = FirebaseDatabase.getInstance().getReference("users");
    }

    @Override
    public void guardarObjetivo(String objetivoSeleccionado) {
        if (objetivoSeleccionado == null || objetivoSeleccionado.isEmpty()) {
            vista.mostrarMensaje("Por favor, selecciona un objetivo.");
            return;
        }

        String uid = mAuth.getCurrentUser().getUid();
        mDatabase.child(uid).child("objetivoCultivo").setValue(objetivoSeleccionado)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        vista.mostrarMensaje("Objetivo guardado correctamente");
                        generarFraseMotivacional(objetivoSeleccionado);
                    } else {
                        vista.mostrarMensaje("Error al guardar el objetivo.");
                    }
                });
    }

    @Override
    public void obtenerObjetivoActual() {
        String uid = mAuth.getCurrentUser().getUid();
        mDatabase.child(uid).child("objetivoCultivo").addListenerForSingleValueEvent(
                new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        if (snapshot.exists()) {
                            String objetivo = snapshot.getValue(String.class);
                            vista.mostrarObjetivoActual(objetivo);
                            generarFraseMotivacional(objetivo);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        vista.mostrarMensaje("Error al obtener el objetivo: " + error.getMessage());
                    }
                });
    }

    private void generarFraseMotivacional(String objetivo) {
        FrasesCSVHelper.Frase frase = FrasesCSVHelper.obtenerFraseAleatoriaPorObjetivo(context, objetivo);
        vista.mostrarFraseMotivacional(frase.frase, frase.recomendacion);
    }

    @Override
    public void obtenerLogrosUsuario() {
        String uid = mAuth.getCurrentUser().getUid();

        mDatabase.child(uid).addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {

                    Integer tareasCompletadas = snapshot.child("tareasTotalesCompletadas").getValue(Integer.class);
                    Integer puntajeAcumulado = snapshot.child("puntajeAcumulado").getValue(Integer.class);

                    if (tareasCompletadas == null) tareasCompletadas = 0;
                    if (puntajeAcumulado == null) puntajeAcumulado = 0;

                    vista.mostrarLogrosUsuario(tareasCompletadas, puntajeAcumulado);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                vista.mostrarMensaje("Error cargando logros: " + error.getMessage());
            }
        });
    }


}
