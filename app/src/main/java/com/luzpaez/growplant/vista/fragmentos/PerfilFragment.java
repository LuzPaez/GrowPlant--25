package com.luzpaez.growplant.vista.fragmentos;

import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.util.Base64;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.luzpaez.growplant.R;
import com.luzpaez.growplant.contrato.PerfilContrato;
import com.luzpaez.growplant.modelo.entidades.Usuario;
import com.luzpaez.growplant.presentador.configuracion.PerfilPresentador;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.io.InputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PerfilFragment extends Fragment implements PerfilContrato.Vista {

    private PerfilContrato.Presentador presentador;
    private ImageView fotoPerfil;
    private TextView nombreUsuarioTexto, emailUsuario, fechaRegistro;
    private Button btnActualizarDatos;
    private static final int PICK_IMAGE_REQUEST = 1;
    private Uri imageUri;

    // INTERFAZ para comunicar con la actividad
    public interface OnPerfilFragmentInteractionListener {
        void irACuentaTab();
    }

    private OnPerfilFragmentInteractionListener listener;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_perfil, container, false);

        fotoPerfil = view.findViewById(R.id.fotoperfil);
        nombreUsuarioTexto = view.findViewById(R.id.nombreUsuarioTexto);
        emailUsuario = view.findViewById(R.id.emailUsuario);
        fechaRegistro = view.findViewById(R.id.fechaRegistro);
        btnActualizarDatos = view.findViewById(R.id.btnIrACambiarDatos);

        presentador = new PerfilPresentador(this);
        presentador.cargarDatosUsuario();

        // Seleccionar imagen de perfil
        fotoPerfil.setOnClickListener(v -> abrirGaleria());

        // Botón para ir al tab de "Cuenta"
        btnActualizarDatos.setOnClickListener(v -> {
            if (listener != null) {
                listener.irACuentaTab();
            }
        });

        return view;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnPerfilFragmentInteractionListener) {
            listener = (OnPerfilFragmentInteractionListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " debe implementar OnPerfilFragmentInteractionListener");
        }
    }

    private void abrirGaleria() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && getActivity() != null
                && resultCode == getActivity().RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            presentador.onImagenSeleccionada(imageUri);
        }
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        Toast.makeText(getContext(), mensaje, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void mostrarDatosUsuario(Usuario usuario) {
        if (usuario == null) return;

        if (usuario.getNombreUsuario() != null) nombreUsuarioTexto.setText(usuario.getNombreUsuario());
        if (usuario.getEmail() != null) emailUsuario.setText(usuario.getEmail());

        // Fecha de registro
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null && currentUser.getMetadata() != null) {
            long timestamp = currentUser.getMetadata().getCreationTimestamp();
            if (timestamp > 0) {
                Date fecha = new Date(timestamp);
                SimpleDateFormat sdf = new SimpleDateFormat("dd 'de' MMMM 'de' yyyy", new Locale("es", "ES"));
                fechaRegistro.setText("Miembro desde: " + sdf.format(fecha));
            }
        }

        // Imagen de perfil desde Base64
        String fotoBase64 = usuario.getFotoPerfilUrl();
        if (fotoBase64 != null && !fotoBase64.isEmpty()) {
            try {
                byte[] decodedBytes = Base64.decode(fotoBase64, Base64.DEFAULT);
                Bitmap bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.length);
                fotoPerfil.setImageBitmap(bitmap);
            } catch (Exception e) {
                e.printStackTrace();
                fotoPerfil.setImageResource(R.drawable.fotodefault);
            }
        } else {
            fotoPerfil.setImageResource(R.drawable.fotodefault);
        }
    }

    @Override
    public void actualizarImagenPerfil(Uri uri) {
        // Solo actualizamos la vista con la imagen seleccionada localmente
        if (uri != null) {
            try {
                InputStream inputStream = getContext().getContentResolver().openInputStream(uri);
                Bitmap bitmap = BitmapFactory.decodeStream(inputStream);
                fotoPerfil.setImageBitmap(bitmap);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
