package com.luzpaez.growplant.contrato;

import com.luzpaez.growplant.modelo.entidades.Insignia;
import java.util.List;

public interface ProgresosContrato {
    interface Vista {
        void mostrarPuntaje(int puntaje, int maxPuntaje);
        void mostrarInsignias(List<Insignia> insignias);
        void mostrarInsigniaDesbloqueada(Insignia insignia);
        void mostrarError(String mensaje);
    }

    interface Presentador {
        void cargarDatosUsuario(String userId);
        void verificarProgreso(String userId, int puntajeActual);
        void onDestroy();
    }
}

