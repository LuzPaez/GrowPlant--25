package com.luzpaez.growplant.contrato;
import android.net.Uri;

import com.luzpaez.growplant.modelo.entidades.Planta;

public interface AgregarPlantaContrato {

    interface Vista {
        void mostrarMensaje(String mensaje);
        void actualizarImagenPlanta(Uri imageUri);
        void limpiarCampos();
    }

    interface Presentador {
        void onSeleccionarImagen();
        void onImagenSeleccionada(Uri imageUri);
        void guardarPlanta(String nombre, String descripcion, String familia, String fecha, int cantidad);
    }
}
