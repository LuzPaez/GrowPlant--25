package com.luzpaez.growplant.presentador.plantas;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;
import com.luzpaez.growplant.contrato.RegistroPlantasHomeContrato;
import com.luzpaez.growplant.modelo.entidades.Planta;

import java.util.ArrayList;
import java.util.List;

public class RegistroPlantasHomePresentador implements RegistroPlantasHomeContrato.Presentador {

    private final RegistroPlantasHomeContrato.Vista vista;
    private DatabaseReference databaseReference;
    private final List<Planta> listaPlantasOriginal = new ArrayList<>();

    public RegistroPlantasHomePresentador(RegistroPlantasHomeContrato.Vista vista) {
        this.vista = vista;
        inicializarFirebase();
    }

    private void inicializarFirebase() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user != null) {
            // Cada usuario tiene su propio nodo en "plants/{uid}"
            databaseReference = FirebaseDatabase.getInstance()
                    .getReference("plants")
                    .child(user.getUid());
        } else {
            vista.mostrarMensaje("Error: usuario no autenticado");
        }
    }

    @Override
    public void cargarPlantas() {
        if (databaseReference == null) {
            vista.mostrarMensaje("Referencia a Firebase no inicializada");
            return;
        }

        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                listaPlantasOriginal.clear();

                FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
                String currentUserId = currentUser != null ? currentUser.getUid() : "";

                for (DataSnapshot plantaSnapshot : snapshot.getChildren()) {
                    Planta planta = plantaSnapshot.getValue(Planta.class);
                    if (planta != null) {
                        // Seguridad: asegura que ningún campo sea null
                        if (planta.getName() == null) planta.setName("Sin nombre");
                        if (planta.getDescription() == null) planta.setDescription("");
                        if (planta.getFamily() == null) planta.setFamily("");
                        if (planta.getDate() == null) planta.setDate("");
                        if (planta.getImage_url() == null) planta.setImage_url("");

                        planta.setId(plantaSnapshot.getKey()); // ID de la planta
                        planta.setUserId(currentUserId);        // UID correcto

                        listaPlantasOriginal.add(planta);
                    }
                }

                vista.mostrarPlantas(listaPlantasOriginal);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                vista.mostrarMensaje("Error al cargar las plantas: " + error.getMessage());
            }
        });
    }


    @Override
    public void filtrarPlantas(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            vista.mostrarPlantas(listaPlantasOriginal);
            return;
        }

        List<Planta> filtradas = new ArrayList<>();
        for (Planta planta : listaPlantasOriginal) {
            String nombre = planta.getName() != null ? planta.getName() : "";
            String descripcion = planta.getDescription() != null ? planta.getDescription() : "";

            if (nombre.toLowerCase().contains(texto.toLowerCase()) ||
                    descripcion.toLowerCase().contains(texto.toLowerCase())) {
                filtradas.add(planta);
            }
        }

        vista.mostrarPlantas(filtradas);
    }

    @Override
    public void onAgregarPlantaClicked() {
        vista.navegarAAgregarPlanta();
    }

    @Override
    public void onRegresarClicked() {
        vista.navegarAlMenuPrincipal();
    }
}
