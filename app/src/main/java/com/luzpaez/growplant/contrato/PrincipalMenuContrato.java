package com.luzpaez.growplant.contrato;

import com.luzpaez.growplant.modelo.entidades.Task;
import com.luzpaez.growplant.modelo.entidades.Usuario;

import java.util.List;

public interface PrincipalMenuContrato {
    interface Vista {
        void mostrarMensaje(String mensaje);
        void navegarAConfiguracion();
        void cerrarSesion();
        void navegarA(String destino);
        void mostrarDatosUsuario(Usuario usuario);
        void mostrarTareasHome(List<Task> tareas);
        void actualizarTotalTareasCompletadas(int total);

        void mostrarClima(String clima);
        void mostrarErrorClima(String error);

        void navegarAConsultas();
        void navegarANovedades();
        void navegarACrecimientoVerde();
        void navegarAInformacion();
    }

    interface Presentador {
        void manejarSeleccionMenu(String opcion);
        void manejarSeleccionCard(String cardId);
        void obtenerDatosUsuario();
        void obtenerTareasParaHome();
    }
}


