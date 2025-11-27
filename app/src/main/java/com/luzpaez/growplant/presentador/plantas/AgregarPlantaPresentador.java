package com.luzpaez.growplant.presentador.plantas;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;

import com.luzpaez.growplant.contrato.AgregarPlantaContrato;
import com.luzpaez.growplant.modelo.entidades.Novedad;
import com.luzpaez.growplant.modelo.entidades.Planta;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.luzpaez.growplant.modelo.repositorio.FirebaseRepositorio;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AgregarPlantaPresentador implements AgregarPlantaContrato.Presentador {

    private final AgregarPlantaContrato.Vista vista;
    private final FirebaseAuth auth;
    private final DatabaseReference dbRef;
    private final Context context;
    private Uri imageUri; // Guardar la Uri seleccionada

    public AgregarPlantaPresentador(AgregarPlantaContrato.Vista vista, Context context) {
        this.vista = vista;
        this.context = context;
        this.auth = FirebaseAuth.getInstance();
        this.dbRef = FirebaseDatabase.getInstance().getReference("plants");
    }

    @Override
    public void onSeleccionarImagen() {
        // Se maneja en la actividad
    }

    @Override
    public void onImagenSeleccionada(Uri imageUri) {
        if (imageUri == null) return;
        this.imageUri = imageUri;
        vista.actualizarImagenPlanta(imageUri);
    }

    public Uri getImageUri() {
        return imageUri;
    }

    @Override
    public void guardarPlanta(String nombre, String descripcion, String familia, String fecha, int cantidad) {
        if (imageUri == null) {
            vista.mostrarMensaje("Selecciona una imagen primero");
            return;
        }

        FirebaseUser currentUser = auth.getCurrentUser();
        if (currentUser == null) {
            vista.mostrarMensaje("Usuario no autenticado");
            return;
        }

        try {
            InputStream inputStream = context.getContentResolver().openInputStream(imageUri);
            Bitmap bitmap = decodeImageSafely(imageUri);
            inputStream.close();

            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
            String base64Image = Base64.encodeToString(baos.toByteArray(), Base64.DEFAULT);

            String userId = currentUser.getUid();
            String plantId = dbRef.child(userId).push().getKey();

            Planta planta = new Planta(nombre, descripcion, familia, fecha, cantidad, base64Image);

            dbRef.child(userId).child(plantId).setValue(planta)
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            vista.mostrarMensaje("Planta guardada correctamente");
                            vista.limpiarCampos();
                            imageUri = null; // Resetear Uri
                            //  Registrar novedad
                            String fechaNovedad = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
                            Novedad novedad = new Novedad(null, "planta", "Agregaste la planta: " + descripcion, fechaNovedad, false);
                            FirebaseRepositorio repositorio = new FirebaseRepositorio();
                            repositorio.agregarNovedad(userId, novedad);
                        } else {
                            vista.mostrarMensaje("Error al guardar la planta");
                        }
                    });

        } catch (Exception e) {
            e.printStackTrace();
            vista.mostrarMensaje("Error al procesar la imagen");
        }
    }

    private Bitmap decodeImageSafely(Uri uri) throws Exception {
        InputStream input = context.getContentResolver().openInputStream(uri);

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeStream(input, null, options);
        input.close();

        int scaleFactor = Math.max(1, Math.min(options.outWidth / 1024, options.outHeight / 1024));

        options.inJustDecodeBounds = false;
        options.inSampleSize = scaleFactor;

        input = context.getContentResolver().openInputStream(uri);
        Bitmap bitmap = BitmapFactory.decodeStream(input, null, options);
        input.close();

        return bitmap;
    }

}
