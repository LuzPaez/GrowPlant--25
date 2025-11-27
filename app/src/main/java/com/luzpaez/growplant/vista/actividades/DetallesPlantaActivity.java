package com.luzpaez.growplant.vista.actividades;


import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.modelo.entidades.Planta;

public class DetallesPlantaActivity extends AppCompatActivity {

    private ImageView ivPlanta;
    private TextView tvNombreComun, tvNombreCientifico, tvFamilia, tvFechaRegistro;
    private EditText etCantidad;
    private Button btnActualizar, btnEliminar;
    private String plantaId, userId;
    private DatabaseReference databaseRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalles_planta);

        // Vincular vistas
        ivPlanta = findViewById(R.id.ivPlanta);
        tvNombreComun = findViewById(R.id.tvNombreComun);
        tvNombreCientifico = findViewById(R.id.tvNombreCientifico);
        tvFamilia = findViewById(R.id.tvFamilia);
        tvFechaRegistro = findViewById(R.id.tvFechaRegistro);
        etCantidad = findViewById(R.id.etCantidad);
        FloatingActionButton btnRegresar= findViewById(R.id.btnRegresar);
        btnActualizar = findViewById(R.id.btnActualizar);
        btnEliminar = findViewById(R.id.btnEliminar);

        // Obtener IDs
        plantaId = getIntent().getStringExtra("plantaId");
        userId = getIntent().getStringExtra("userId");

        if (plantaId == null || plantaId.isEmpty()) {
            Toast.makeText(this, "No se recibió ID de planta", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (userId == null || userId.isEmpty()) {
            FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
            if (currentUser == null) {
                Toast.makeText(this, "Usuario no autenticado", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            userId = currentUser.getUid();
        }

        databaseRef = FirebaseDatabase.getInstance()
                .getReference("plants")
                .child(userId)
                .child(plantaId);

        cargarDetallesPlanta();

        // Funcionalidad del botón regresar
        btnRegresar.setOnClickListener(v -> finish());

        // Funcionalidad del botón actualizar
        btnActualizar.setOnClickListener(v -> actualizarCantidad());

        // Funcionalidad del botón eliminar
        btnEliminar.setOnClickListener(v -> eliminarPlanta());
    }

    private void cargarDetallesPlanta() {
        databaseRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Planta planta = snapshot.getValue(Planta.class);
                if (planta == null) {
                    Toast.makeText(DetallesPlantaActivity.this, "Planta no encontrada", Toast.LENGTH_SHORT).show();
                    finish();
                    return;
                }

                tvNombreComun.setText(planta.getName() != null ? planta.getName() : "Sin nombre");
                tvNombreCientifico.setText(planta.getDescription() != null ? planta.getDescription() : "Sin descripción");
                tvFamilia.setText(planta.getFamily() != null ? planta.getFamily() : "Sin familia");
                tvFechaRegistro.setText(planta.getDate() != null ? planta.getDate() : "Sin fecha");
                etCantidad.setText(String.valueOf(planta.getQuantity()));

                if (planta.getImage_url() != null && !planta.getImage_url().isEmpty()) {
                    try {
                        byte[] imageBytes = Base64.decode(planta.getImage_url(), Base64.DEFAULT);
                        Bitmap decodedImage = BitmapFactory.decodeByteArray(imageBytes, 0, imageBytes.length);
                        ivPlanta.setImageBitmap(decodedImage);
                    } catch (Exception e) {
                        ivPlanta.setImageResource(R.drawable.fotodefault);
                    }
                } else {
                    ivPlanta.setImageResource(R.drawable.fotodefault);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(DetallesPlantaActivity.this, "Error al cargar planta", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void actualizarCantidad() {
        String cantidadStr = etCantidad.getText().toString().trim();
        if (cantidadStr.isEmpty()) {
            Toast.makeText(this, "Ingrese una cantidad válida", Toast.LENGTH_SHORT).show();
            return;
        }

        int cantidad;
        try {
            cantidad = Integer.parseInt(cantidadStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Cantidad inválida", Toast.LENGTH_SHORT).show();
            return;
        }

        databaseRef.child("quantity").setValue(cantidad)
                .addOnSuccessListener(aVoid -> Toast.makeText(DetallesPlantaActivity.this, "Cantidad actualizada", Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e -> Toast.makeText(DetallesPlantaActivity.this, "Error al actualizar", Toast.LENGTH_SHORT).show());
    }

    private void eliminarPlanta() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar planta")
                .setMessage("¿Está seguro de eliminar esta planta?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    databaseRef.removeValue()
                            .addOnSuccessListener(aVoid -> {
                                Toast.makeText(DetallesPlantaActivity.this, "Planta eliminada", Toast.LENGTH_SHORT).show();
                                finish(); // Regresar a RegistroPlantasHomeActivity
                            })
                            .addOnFailureListener(e -> Toast.makeText(DetallesPlantaActivity.this, "Error al eliminar planta", Toast.LENGTH_SHORT).show());
                })
                .setNegativeButton("No", null)
                .show();
    }
}
