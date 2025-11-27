package com.luzpaez.growplant.contrato;

import android.content.Context;
import android.net.Uri;

import com.luzpaez.growplant.modelo.entidades.Usuario;

public interface PerfilContrato {

    interface Vista {
        void mostrarMensaje(String mensaje);
        void mostrarDatosUsuario(Usuario usuario); // Muestra nombre, email, objetivoCultivo, fotoPerfil
        void actualizarImagenPerfil(Uri uri);

        Context getContext();
    }

    interface Presentador {
        void cargarDatosUsuario();                // Trae los datos desde Firebase
        void onActualizarNombre(String nuevoNombre);
        void onActualizarObjetivo(String nuevoObjetivo); // Nuevo metodo para actualizar objetivoCultivo
        void onSeleccionarImagen();               // Para abrir galería
        void onImagenSeleccionada(Uri imageUri);  // Cuando se selecciona la imagen
    }
}
