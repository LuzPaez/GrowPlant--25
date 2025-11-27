package com.luzpaez.growplant.contrato;

public interface LoginContrato {

    interface Vista {
        void mostrarMensaje(String mensaje);
        void navegarAlMenuPrincipal();
    }

    interface Presentador {
        void validarCredenciales(String email, String contrasena);
    }
}

