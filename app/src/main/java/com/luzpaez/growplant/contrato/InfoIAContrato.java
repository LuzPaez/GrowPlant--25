package com.luzpaez.growplant.contrato;

import com.luzpaez.growplant.modelo.entidades.Planta;
import java.util.List;

public interface InfoIAContrato {

    interface View {
        void mostrarPlantas(List<Planta> plantas);
        void mostrarProgreso(boolean mostrar);
        void mostrarResultado(String textoGenerado);
        void mostrarError(String mensaje);
        void mostrarMensaje(String mensaje);
        void regresarAlMenuPrincipal();

        // MÉTODOS PARA EL CLIMA
        void mostrarClima(String clima);
        void mostrarErrorClima(String mensaje);

        // Si tu arquitectura lo usa, lo dejamos
        void recibirClima(String clima);
    }

    interface Presenter {
        void cargarPlantas();
        void generarInformacionIA(String plantName, String prompt);
        void onBackPressed();
    }
}
