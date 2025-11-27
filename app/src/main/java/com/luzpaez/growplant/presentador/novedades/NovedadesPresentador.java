package com.luzpaez.growplant.presentador.novedades;

import android.util.Log;

import androidx.annotation.NonNull;
import com.google.firebase.database.*;
import com.luzpaez.growplant.contrato.NovedadesContrato;
import com.luzpaez.growplant.modelo.entidades.Novedad;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class NovedadesPresentador implements NovedadesContrato.Presentador {

    private NovedadesContrato.Vista vista;
    private DatabaseReference dbNovedades;

    public NovedadesPresentador(NovedadesContrato.Vista vista) {
        this.vista = vista;
        dbNovedades = FirebaseDatabase.getInstance().getReference("novedades");
    }

    @Override
    public void obtenerNovedades(String userId) {
        if (vista != null) vista.mostrarCargando();

        dbNovedades.child(userId)
                .orderByChild("fecha")
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<Novedad> novedades = new ArrayList<>();
                        for (DataSnapshot ds : snapshot.getChildren()) {
                            Novedad novedad = ds.getValue(Novedad.class);
                            if (novedad != null) {
                                novedades.add(novedad);
                                // Marcar como visto si no lo estaba
                                if (!novedad.isVisto()) {
                                    marcarComoVisto(userId, novedad.getId());
                                }
                            }
                        }
                        // Mostrar recientes primero
                        Collections.reverse(novedades);
                        if (vista != null) {
                            vista.ocultarCargando();
                            vista.mostrarNovedades(novedades);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        if (vista != null) {
                            vista.ocultarCargando();
                            vista.mostrarError("Error al cargar novedades: " + error.getMessage());
                        }
                    }
                });
    }

    @Override
    public void marcarComoVisto(String userId, String novedadId) {
        if (userId == null || novedadId == null) {
            // Evitar NullPointerException
            Log.e("NovedadesPresentador", "No se puede marcar como visto: userId o novedadId es null");
            return;
        }

        dbNovedades.child(userId)
                .child(novedadId)
                .child("visto")
                .setValue(true)
                .addOnSuccessListener(aVoid -> Log.d("NovedadesPresentador", "Novedad marcada como vista"))
                .addOnFailureListener(e -> Log.e("NovedadesPresentador", "Error al marcar como vista", e));
    }


    @Override
    public void onDestroy() {
        vista = null;
    }
}
