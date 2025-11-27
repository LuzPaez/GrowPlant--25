package com.luzpaez.growplant.contrato;

public interface InformacionContrato {
    interface Vista {
        void mostrarMensaje(String mensaje);
        void regresarAlMenuPrincipal();
    }

    interface Presentador {
        void onBackPressed();
    }
}
