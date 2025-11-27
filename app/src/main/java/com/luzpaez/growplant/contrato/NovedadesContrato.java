package com.luzpaez.growplant.contrato;

import com.luzpaez.growplant.modelo.entidades.Novedad;
import java.util.List;

public interface NovedadesContrato {

    interface Vista {
        void mostrarCargando();
        void ocultarCargando();
        void mostrarNovedades(List<Novedad> novedades);
        void mostrarError(String mensaje);
    }

    interface Presentador {
        void obtenerNovedades(String userId);
        void marcarComoVisto(String userId, String novedadId);
        void onDestroy();
    }
}
