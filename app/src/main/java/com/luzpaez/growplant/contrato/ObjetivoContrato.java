package com.luzpaez.growplant.contrato;

public interface ObjetivoContrato {

    interface Vista {
        void mostrarMensaje(String mensaje);
        void mostrarFraseMotivacional(String frase, String recomendacion);
        void mostrarObjetivoActual(String objetivo);
        void mostrarLogrosUsuario(int tareasCompletadas, int puntajeAcumulado);

    }

    interface Presentador {
        void guardarObjetivo(String objetivoSeleccionado);
        void obtenerObjetivoActual();
        void obtenerLogrosUsuario();
    }
}
