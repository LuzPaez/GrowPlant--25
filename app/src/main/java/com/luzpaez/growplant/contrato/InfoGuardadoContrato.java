package com.luzpaez.growplant.contrato;

import com.luzpaez.growplant.modelo.entidades.Planta;
import java.util.List;

public interface InfoGuardadoContrato {

    interface View {
        void mostrarPlantasGuardadas(List<Planta> plantas);
        void mostrarProgreso(boolean mostrar);
        void mostrarMensaje(String mensaje);
        void mostrarError(String error);
    }

    interface Presenter {
        void cargarPlantasGuardadas();
        void guardarInformacionIA(Planta planta, String infoIA);
    }
}
