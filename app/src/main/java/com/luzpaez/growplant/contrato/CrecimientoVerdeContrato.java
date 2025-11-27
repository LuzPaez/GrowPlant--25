package com.luzpaez.growplant.contrato;
import java.util.Map;

public interface CrecimientoVerdeContrato {

    interface Vista {
        void mostrarGraficoPastel(Map<String, Integer> datosFamilias);
        void mostrarGraficoBarras(Map<String, Integer> datosFechas);
        void mostrarMensaje(String mensaje);
        void mostrarCargando(boolean visible);
    }

    interface Presentador {
        void cargarDatosEstadisticos();
        void destruir();
    }
}
