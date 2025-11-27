package com.luzpaez.growplant.modelo.utilidades;

import android.content.Context;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class FrasesCSVHelper {

    public static class Frase {
        public String frase;
        public String recomendacion;
        public Frase(String frase, String recomendacion) {
            this.frase = frase;
            this.recomendacion = recomendacion;
        }
    }

    public static Frase obtenerFraseAleatoriaPorObjetivo(Context context, String objetivo) {
        List<Frase> frases = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(context.getAssets().open("frases.csv")))) {

            String linea;
            boolean primera = true;

            while ((linea = reader.readLine()) != null) {
                if (primera) { // Saltar encabezado
                    primera = false;
                    continue;
                }

                String[] partes = linea.split(",", 3);
                if (partes.length == 3) {
                    String obj = partes[0].trim();
                    String frase = partes[1].trim();
                    String recomendacion = partes[2].trim();

                    if (obj.equalsIgnoreCase(objetivo)) {
                        frases.add(new Frase(frase, recomendacion));
                    }
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        if (frases.isEmpty()) {
            return new Frase("¡Sigue cultivando tus sueños verdes!",
                    "Elige un objetivo para recibir una guía personalizada.");
        }

        Random random = new Random();
        return frases.get(random.nextInt(frases.size()));
    }
}

