package com.luzpaez.growplant.presentador.informacion;

import androidx.annotation.NonNull;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import com.luzpaez.growplant.contrato.InfoGuardadoContrato;
import com.luzpaez.growplant.modelo.entidades.Planta;

import java.util.ArrayList;
import java.util.List;

public class InfoGuardadoPresentador implements InfoGuardadoContrato.Presenter {

    private final InfoGuardadoContrato.View vista;
    private final DatabaseReference databasePlantas;
    private ValueEventListener listener;

    public InfoGuardadoPresentador(InfoGuardadoContrato.View vista) {
        this.vista = vista;
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        databasePlantas = FirebaseDatabase.getInstance().getReference("plants").child(userId);
    }

    @Override
    public void cargarPlantasGuardadas() {
        vista.mostrarProgreso(true);

        // Listener en tiempo real
        listener = databasePlantas.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Planta> lista = new ArrayList<>();
                for (DataSnapshot ds : snapshot.getChildren()) {
                    Planta planta = ds.getValue(Planta.class);
                    if (planta != null && planta.getInfoIA() != null) {
                        planta.setId(ds.getKey());
                        lista.add(planta);
                    }
                }
                vista.mostrarProgreso(false);
                vista.mostrarPlantasGuardadas(lista);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                vista.mostrarProgreso(false);
                vista.mostrarError("Error al cargar plantas guardadas: " + error.getMessage());
            }
        });
    }

    @Override
    public void guardarInformacionIA(Planta planta, String infoIA) {
        if (planta == null || planta.getId() == null) {
            vista.mostrarError("No se pudo guardar la información, planta inválida");
            return;
        }
        planta.setInfoIA(infoIA);
        databasePlantas.child(planta.getId()).setValue(planta)
                .addOnSuccessListener(aVoid -> vista.mostrarMensaje("Información guardada correctamente"))
                .addOnFailureListener(e -> vista.mostrarError("Error al guardar: " + e.getMessage()));
    }

    // Llamar en onDestroy del Fragment para evitar leaks
    public void removerListener() {
        if (listener != null) {
            databasePlantas.removeEventListener(listener);
        }
    }
}
