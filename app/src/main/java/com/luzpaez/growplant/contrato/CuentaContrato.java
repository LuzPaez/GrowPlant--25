package com.luzpaez.growplant.contrato;

import android.content.Context;

public interface CuentaContrato {

    interface Vista {
        void mostrarDatosUsuario(String nombre, String email);
        void mostrarMensaje(String mensaje);
        void navegarALogin(); // Redirige tras eliminar cuenta o cambio de contraseña
        void habilitarControles(boolean habilitar);
        Context obtenerContexto();
    }

    interface Presentador {
        void cargarDatosUsuario();
        void actualizarDatos(String nuevoNombre, String nuevaPassword, String confirmarPassword);
        void eliminarCuenta();
        void onDestroy();
    }
}

