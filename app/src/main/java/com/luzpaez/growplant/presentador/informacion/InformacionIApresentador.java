package com.luzpaez.growplant.presentador.informacion;

import androidx.annotation.NonNull;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;
import com.luzpaez.growplant.contrato.InfoIAContrato;
import com.luzpaez.growplant.modelo.entidades.Planta;
import com.luzpaez.growplant.modelo.servicios.GeminiService;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class InformacionIApresentador implements InfoIAContrato.Presenter {

    private final InfoIAContrato.View vista;
    private final DatabaseReference databasePlantas;

    private final Map<String, String> nombreAIdMap = new HashMap<>();

    // Clima recibido desde el fragment
    private String climaActual = null;

    public InformacionIApresentador(InfoIAContrato.View vista) {
        this.vista = vista;

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        databasePlantas = FirebaseDatabase.getInstance()
                .getReference("plants")
                .child(userId);

        cargarPlantas();
    }

    // Método llamado desde el fragment cuando llega el clima
    public void setClima(String clima) {
        this.climaActual = clima;
    }

    @Override
    public void cargarPlantas() {
        vista.mostrarProgreso(true);

        databasePlantas.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Planta> lista = new ArrayList<>();
                nombreAIdMap.clear();

                for (DataSnapshot ds : snapshot.getChildren()) {
                    Planta planta = ds.getValue(Planta.class);
                    if (planta != null) {
                        planta.setId(ds.getKey());
                        lista.add(planta);
                        nombreAIdMap.put(planta.getDescription(), ds.getKey());
                    }
                }

                vista.mostrarProgreso(false);
                vista.mostrarPlantas(lista);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                vista.mostrarProgreso(false);
                vista.mostrarError("Error al cargar plantas: " + error.getMessage());
            }
        });
    }

    @Override
    public void generarInformacionIA(String plantName, String promptExtra) {

        if (plantName == null || plantName.isEmpty()) {
            vista.mostrarError("Selecciona una planta primero.");
            return;
        }

        String plantaId = nombreAIdMap.get(plantName);
        if (plantaId == null) {
            vista.mostrarError("La planta aún no ha sido cargada.");
            return;
        }

        vista.mostrarProgreso(true);


        StringBuilder prompt = new StringBuilder();

        prompt.append("Eres un experto botánico y agrónomo. ");
        prompt.append("Genera una explicación detallada, clara y útil sobre el cuidado de la planta **")
                .append(plantName)
                .append("**.\n\n");

        prompt.append("Incluye la siguiente información organizada en secciones:\n");
        prompt.append("1.  Descripción general de la planta.\n");
        prompt.append("2. Recomendaciones de riego.\n");
        prompt.append("3.  Necesidad de luz.\n");
        prompt.append("4.  Temperatura ideal.\n");
        prompt.append("5. Suelo y nutrientes recomendados.\n");
        prompt.append("6.  Problemas comunes y cómo prevenirlos.\n");

        if (climaActual != null && !climaActual.isEmpty()) {
            prompt.append("\n\n **CONDICIONES ACTUALES DEL CLIMA:** ").append(climaActual).append("\n");
            prompt.append("Basándote específicamente en estas condiciones ambientales (temperatura, humedad y estado del cielo), ");
            prompt.append("realiza las siguientes instrucciones adicionales:\n");
            prompt.append("• Explica cómo el clima actual afecta al riego (más, menos o mantener igual).\n");
            prompt.append("• Indica si la planta deberá recibir menos o más luz solar directa.\n");
            prompt.append("• Da recomendaciones claras sobre si es mejor mantener la planta en interior o exterior.\n");
            prompt.append("• Si hay humedad alta o lluvia, menciona riesgo de hongos y qué hacer.\n");
            prompt.append("• Si hay calor o sol intenso, recomienda sombreo, hidratación o ajustes de sustrato.\n");
            prompt.append("• Propón ajustes prácticos que el usuario pueda aplicar hoy mismo.\n");
        }

        if (promptExtra != null && !promptExtra.isEmpty()) {
            prompt.append("\n\n El usuario también pidió: ").append(promptExtra).append(".\n");
        }

        prompt.append("\nEscribe tu respuesta en un formato claro, amigable y entendible para cualquier persona.");

        // -----------------------------------

        GeminiService.generarInfoComplementaria(
                prompt.toString(),
                new GeminiService.GeminiCallback() {

                    @Override
                    public void onSuccess(String textoGenerado) {
                        vista.mostrarProgreso(false);
                        vista.mostrarResultado(textoGenerado);
                        guardarInformacionIA(plantaId, textoGenerado);
                    }

                    @Override
                    public void onError(String errorMessage) {
                        vista.mostrarProgreso(false);
                        vista.mostrarError("Error al generar información: " + errorMessage);
                    }
                }
        );
    }

    private void guardarInformacionIA(String plantaId, String infoIA) {
        databasePlantas.child(plantaId).child("infoIA")
                .setValue(infoIA)
                .addOnSuccessListener(aVoid ->
                        vista.mostrarMensaje("Información generada y guardada correctamente")
                )
                .addOnFailureListener(e ->
                        vista.mostrarError("Error al guardar información: " + e.getMessage())
                );
    }

    @Override
    public void onBackPressed() {
        vista.mostrarMensaje("Regresando al menú principal...");
        vista.regresarAlMenuPrincipal();
    }
}
