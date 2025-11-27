package com.luzpaez.growplant.contrato;

public interface RegistroContrato {

    interface Vista {
        void mostrarMensaje(String mensaje);
        void navegarAlLogin();

    }

    interface Presentador {
        void registrarUsuario(String nombre, String email, String contrasena, String confirmar,boolean aceptoTerminos);
    }
}

