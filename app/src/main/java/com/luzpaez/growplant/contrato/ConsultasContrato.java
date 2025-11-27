package com.luzpaez.growplant.contrato;

import java.util.List;

public interface ConsultasContrato {

    interface Vista {
        void mostrarConsultas(List<String> titulos, List<String> archivosHtml);
        void mostrarError(String mensaje);
    }

    interface Presentador {
        void cargarConsultas();
    }
}
