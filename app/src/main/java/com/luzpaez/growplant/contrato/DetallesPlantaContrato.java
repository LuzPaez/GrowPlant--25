package com.luzpaez.growplant.contrato;

import com.luzpaez.growplant.modelo.entidades.Planta;

public interface DetallesPlantaContrato {

    interface Vista {
        void mostrarDetalles(Planta planta);
        void mostrarMensaje(String mensaje);
        void cerrarVista();
    }

    interface Presentador {
        void obtenerDetallesPlanta(String plantaId);
        void actualizarCantidad(String plantaId, int nuevaCantidad);
        void eliminarPlanta(String plantaId);
    }
}
