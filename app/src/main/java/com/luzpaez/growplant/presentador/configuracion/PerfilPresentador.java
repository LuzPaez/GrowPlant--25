package com.luzpaez.growplant.presentador.configuracion;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;

import com.luzpaez.growplant.contrato.PerfilContrato;
import com.luzpaez.growplant.modelo.entidades.Usuario;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;

public class PerfilPresentador implements PerfilContrato.Presentador {

    private final PerfilContrato.Vista vista;
    private final FirebaseAuth auth;
    private final DatabaseReference dbRef;

    public PerfilPresentador(PerfilContrato.Vista vista) {
        this.vista = vista;
        this.auth = FirebaseAuth.getInstance();
        this.dbRef = FirebaseDatabase.getInstance().getReference("users");
    }

    @Override
    public void cargarDatosUsuario() {
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            vista.mostrarMensaje("No hay usuario autenticado");
            return;
        }

        String userId = currentUser.getUid();
        dbRef.child(userId).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                Usuario usuario = task.getResult().getValue(Usuario.class);
                if (usuario != null) {
                    vista.mostrarDatosUsuario(usuario);
                } else {
                    vista.mostrarMensaje("No se encontraron datos del usuario");
                }
            } else {
                vista.mostrarMensaje("Error al cargar los datos del usuario");
            }
        });
    }

    @Override
    public void onActualizarNombre(String nuevoNombre) {
        if (nuevoNombre.isEmpty()) {
            vista.mostrarMensaje("El nombre no puede estar vacío");
            return;
        }
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) return;

        String userId = currentUser.getUid();
        dbRef.child(userId).child("nombreUsuario").setValue(nuevoNombre)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        vista.mostrarMensaje("Nombre actualizado correctamente");
                        cargarDatosUsuario();
                    } else {
                        vista.mostrarMensaje("Error al actualizar nombre");
                    }
                });
    }

    @Override
    public void onActualizarObjetivo(String nuevoObjetivo) {
        if (nuevoObjetivo.isEmpty()) {
            vista.mostrarMensaje("El objetivo no puede estar vacío");
            return;
        }
        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) return;

        String userId = currentUser.getUid();
        dbRef.child(userId).child("objetivoCultivo").setValue(nuevoObjetivo)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        vista.mostrarMensaje("Objetivo actualizado");
                        cargarDatosUsuario();
                    } else {
                        vista.mostrarMensaje("Error al actualizar objetivo");
                    }
                });
    }

    @Override
    public void onSeleccionarImagen() {
        // La vista abrirá la galería y llamará a onImagenSeleccionada
    }

    @Override
    public void onImagenSeleccionada(Uri imageUri) {
        if (imageUri == null) return;

        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) return;

        try {
            // Convertir URI a Bitmap
            InputStream inputStream = vista.getContext().getContentResolver().openInputStream(imageUri);
            Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
            inputStream.close();

            // Convertir Bitmap a Base64
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos); // Calidad 80%
            byte[] imageBytes = baos.toByteArray();
            String base64Image = Base64.encodeToString(imageBytes, Base64.DEFAULT);

            // Guardar Base64 en Realtime Database
            String userId = currentUser.getUid();
            dbRef.child(userId).child("fotoPerfilUrl").setValue(base64Image)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            vista.mostrarMensaje("Imagen de perfil actualizada correctamente");
                            vista.actualizarImagenPerfil(imageUri);
                        } else {
                            vista.mostrarMensaje("Error al guardar imagen de perfil");
                        }
                    });

        } catch (Exception e) {
            e.printStackTrace();
            vista.mostrarMensaje("Error procesando la imagen");
        }
    }
}
