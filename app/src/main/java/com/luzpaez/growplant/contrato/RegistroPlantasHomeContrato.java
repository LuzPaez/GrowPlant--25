package com.luzpaez.growplant.contrato;

import com.luzpaez.growplant.modelo.entidades.Planta;
import java.util.List;

public interface RegistroPlantasHomeContrato {

    interface Vista {
        void mostrarPlantas(List<Planta> listaPlantas);
        void mostrarMensaje(String mensaje);
        void navegarAlMenuPrincipal();
        void navegarAAgregarPlanta();
    }

    interface Presentador {
        void cargarPlantas();
        void filtrarPlantas(String texto);
        void onAgregarPlantaClicked();
        void onRegresarClicked();
    }
}
