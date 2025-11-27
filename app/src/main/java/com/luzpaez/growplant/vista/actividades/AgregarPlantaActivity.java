package com.luzpaez.growplant.vista.actividades;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.luzpaez.growplant.BuildConfig;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.contrato.AgregarPlantaContrato;
import com.luzpaez.growplant.modelo.servicios.PlantNetService;
import com.luzpaez.growplant.presentador.plantas.AgregarPlantaPresentador;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class AgregarPlantaActivity extends AppCompatActivity implements AgregarPlantaContrato.Vista {

    private static final int PICK_IMAGE = 1;
    private static final int TAKE_PHOTO = 2;
    private static final int CAMERA_PERMISSION_CODE = 100;
    private Uri photoUri;

    private File crearArchivoImagen() throws IOException {
        String nombre = "IMG_" + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        File image = File.createTempFile(nombre, ".jpg", storageDir);
        return image;
    }

    private ImageView plantImageView;
    private EditText plantDateEditText, plantQuantityEditText;
    private TextView plantNameTextView, plantDescriptionTextView, plantFamilyTextView;
    private FloatingActionButton btnRegresar;
    private AgregarPlantaPresentador presentador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agregar_planta);

        // Inicializar Views
        plantImageView = findViewById(R.id.plantImageView);
        plantDateEditText = findViewById(R.id.plantDateEditText);
        plantQuantityEditText = findViewById(R.id.plantQuantityEditText);
        plantNameTextView = findViewById(R.id.plantNameTextView);
        plantDescriptionTextView = findViewById(R.id.plantDescriptionTextView);
        plantFamilyTextView = findViewById(R.id.plantFamilyTextView);

        Button selectImageButton = findViewById(R.id.selectImageButton);
        Button analyzeButton = findViewById(R.id.analyzeButton);
        Button saveButton = findViewById(R.id.saveButton);
        Button takePhotoButton = findViewById(R.id.takePhotoButton);
        btnRegresar = findViewById(R.id.btnRegresar);

        presentador = new AgregarPlantaPresentador(this, this);

        // Poner fecha actual
        String currentDate = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                .format(Calendar.getInstance().getTime());
        plantDateEditText.setText(currentDate);

        // Seleccionar imagen desde galería
        selectImageButton.setOnClickListener(v -> openGallery());

        // Tomar foto con cámara
        takePhotoButton.setOnClickListener(v -> openCamera());

        // Analizar imagen usando PlantNetService
        analyzeButton.setOnClickListener(v -> {
            Uri imageUri = presentador.getImageUri();
            if (imageUri != null) {
                String apiKey = BuildConfig.PLANTNET_KEY;
                PlantNetService.identificarPlanta(imageUri, apiKey, getContentResolver(), new PlantNetService.PlantNetCallback() {
                    @Override
                    public void onSuccess(String scientificName, String commonName, String familyName) {
                        runOnUiThread(() -> {
                            plantNameTextView.setText(scientificName);
                            plantDescriptionTextView.setText(commonName);
                            plantFamilyTextView.setText(familyName);
                            Toast.makeText(AgregarPlantaActivity.this, "Planta identificada", Toast.LENGTH_SHORT).show();
                        });
                    }

                    @Override
                    public void onError(String errorMessage) {
                        runOnUiThread(() -> Toast.makeText(AgregarPlantaActivity.this, errorMessage, Toast.LENGTH_SHORT).show());
                    }
                });
            } else {
                Toast.makeText(this, "Selecciona una imagen primero", Toast.LENGTH_SHORT).show();
            }
        });

        // Guardar planta
        saveButton.setOnClickListener(v -> {
            String nombre = plantNameTextView.getText().toString();
            String descripcion = plantDescriptionTextView.getText().toString();
            String familia = plantFamilyTextView.getText().toString();
            String fecha = plantDateEditText.getText().toString();
            int cantidad = Integer.parseInt(plantQuantityEditText.getText().toString());

            presentador.guardarPlanta(nombre, descripcion, familia, fecha, cantidad);
        });

        // Botón de regreso
        btnRegresar.setOnClickListener(v -> finish());
    }

    // Abrir galería
    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE);
    }

    // Abrir cámara
    private void openCamera() {
        if (checkSelfPermission(android.Manifest.permission.CAMERA) == android.content.pm.PackageManager.PERMISSION_GRANTED) {
            Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            try {
                File photoFile = crearArchivoImagen();
                photoUri = FileProvider.getUriForFile(
                        this,
                        getPackageName() + ".provider",
                        photoFile
                );

                intent.putExtra(MediaStore.EXTRA_OUTPUT, photoUri);

                intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

                startActivityForResult(intent, TAKE_PHOTO);
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Error al crear archivo de imagen", Toast.LENGTH_SHORT).show();
            }
        } else {
            requestPermissions(new String[]{android.Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);
        }
    }



    // Metodo para manejar la respuesta de permisos
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                openCamera(); // Permiso concedido
            } else {
                Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show();
            }
        }
    }


    // Convertir Bitmap a Uri temporal
    public static Uri getImageUriFromBitmap(Context context, Bitmap bitmap) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, bytes);
        String path = android.provider.MediaStore.Images.Media.insertImage(
                context.getContentResolver(), bitmap, "Planta", null);
        return Uri.parse(path);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK) return;

        if (requestCode == PICK_IMAGE && data != null) {
            Uri selectedImage = data.getData();
            presentador.onImagenSeleccionada(selectedImage);
        } else if (requestCode == TAKE_PHOTO) {
            // photoUri ya tiene la imagen completa
            presentador.onImagenSeleccionada(photoUri);
        }
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void actualizarImagenPlanta(Uri imageUri) {
        plantImageView.setImageURI(imageUri);
    }

    @Override
    public void limpiarCampos() {
        plantNameTextView.setText("");
        plantDescriptionTextView.setText("");
        plantFamilyTextView.setText("");
        plantDateEditText.setText(new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Calendar.getInstance().getTime()));
        plantQuantityEditText.setText("");
        plantImageView.setImageResource(R.drawable.fotodefault);
    }
}
