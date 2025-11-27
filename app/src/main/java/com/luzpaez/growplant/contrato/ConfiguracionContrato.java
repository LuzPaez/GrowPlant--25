package com.luzpaez.growplant.contrato;

public interface ConfiguracionContrato {

    interface Vista {
        void mostrarMensaje(String mensaje);
        void regresarAlMenu();
        void irACuentaTab();
    }

    interface Presentador {
        void onRegresarPresionado();
    }
}


