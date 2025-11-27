package com.luzpaez.growplant.presentador.plantas;

import androidx.annotation.NonNull;

import com.luzpaez.growplant.contrato.DetallesPlantaContrato;
import com.luzpaez.growplant.modelo.entidades.Planta;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class DetallesPlantaPresentador implements DetallesPlantaContrato.Presentador {

    private final DetallesPlantaContrato.Vista vista;
    private final DatabaseReference databaseReference;
    private final String userId;

    public DetallesPlantaPresentador(DetallesPlantaContrato.Vista vista) {
        this.vista = vista;
        this.userId = FirebaseAuth.getInstance().getCurrentUser() != null
                ? FirebaseAuth.getInstance().getCurrentUser().getUid() : null;
        this.databaseReference = FirebaseDatabase.getInstance().getReference("plants");
    }

    @Override
    public void obtenerDetallesPlanta(String plantaId) {
        if (userId == null) {
            vista.mostrarMensaje("Error: usuario no autenticado");
            vista.cerrarVista();
            return;
        }

        databaseReference.child(userId).child(plantaId)
                .addListenerForSingleValueEvent(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        Planta planta = snapshot.getValue(Planta.class);
                        if (planta != null) {
                            planta.setId(plantaId);
                            vista.mostrarDetalles(planta);
                        } else {
                            vista.mostrarMensaje("No se encontraron detalles de la planta");
                            vista.cerrarVista();
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        vista.mostrarMensaje("Error al obtener detalles: " + error.getMessage());
                        vista.cerrarVista();
                    }
                });
    }

    @Override
    public void actualizarCantidad(String plantaId, int nuevaCantidad) {
        if (userId == null) return;

        databaseReference.child(userId).child(plantaId).child("quantity").setValue(nuevaCantidad)
                .addOnSuccessListener(aVoid ->
                        vista.mostrarMensaje("Cantidad actualizada correctamente"))
                .addOnFailureListener(e ->
                        vista.mostrarMensaje("Error al actualizar: " + e.getMessage()));
    }

    @Override
    public void eliminarPlanta(String plantaId) {
        if (userId == null) return;

        databaseReference.child(userId).child(plantaId).removeValue()
                .addOnSuccessListener(aVoid -> {
                    vista.mostrarMensaje("Planta eliminada correctamente");
                    vista.cerrarVista();
                })
                .addOnFailureListener(e ->
                        vista.mostrarMensaje("Error al eliminar: " + e.getMessage()));
    }
}
