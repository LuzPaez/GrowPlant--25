package com.luzpaez.growplant.vista.fragmentos;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.luzpaez.growplant.R;
import com.luzpaez.growplant.contrato.CuentaContrato;
import com.luzpaez.growplant.modelo.repositorio.FirebaseRepositorio;
import com.luzpaez.growplant.presentador.configuracion.CuentaPresentador;
import com.luzpaez.growplant.vista.actividades.LoginActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;


public class CuentaFragment extends Fragment implements CuentaContrato.Vista {

    private TextInputEditText nombreInput, correoInput, passwordInput, confirmarPasswordInput;
    private MaterialButton btnGuardar, btnEliminar;
    private CuentaContrato.Presentador presentador;

    public CuentaFragment() {
        // Constructor vacío requerido
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_cuenta, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Referencias UI
        nombreInput = view.findViewById(R.id.nombreInput);
        correoInput = view.findViewById(R.id.correoInput);
        passwordInput = view.findViewById(R.id.passwordInput);
        confirmarPasswordInput = view.findViewById(R.id.confirmarPasswordInput);
        btnGuardar = view.findViewById(R.id.btn_actualizar);
        btnEliminar = view.findViewById(R.id.btn_EliminarCuenta);

        // Bloquear edición de correo electrónico
        correoInput.setFocusable(false);
        correoInput.setClickable(false);
        correoInput.setEnabled(false);

        // Inicializar Presentador
        presentador = new CuentaPresentador(this, new FirebaseRepositorio());

        // Cargar datos del usuario actual
        presentador.cargarDatosUsuario();

        // Botón Guardar cambios
        btnGuardar.setOnClickListener(v -> {
            String nuevoNombre = getTexto(nombreInput);
            String nuevaPass = getTexto(passwordInput);
            String confirmarPass = getTexto(confirmarPasswordInput);

            new AlertDialog.Builder(requireContext())
                    .setTitle("Confirmar actualización")
                    .setMessage("¿Deseas guardar los cambios realizados en tu cuenta?")
                    .setPositiveButton("Sí", (dialog, which) ->
                            presentador.actualizarDatos(nuevoNombre, nuevaPass, confirmarPass))
                    .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                    .show();
        });

        // Botón Eliminar cuenta
        btnEliminar.setOnClickListener(v ->
                new AlertDialog.Builder(requireContext())
                        .setTitle("Eliminar cuenta")
                        .setMessage("¿Estás seguro de que deseas eliminar tu cuenta? Esta acción no se puede deshacer.")
                        .setPositiveButton("Eliminar", (dialog, which) ->
                                presentador.eliminarCuenta())
                        .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                        .show());
    }

    private String getTexto(TextInputEditText campo) {
        return campo.getText() != null ? campo.getText().toString().trim() : "";
    }

    @Override
    public void mostrarDatosUsuario(String nombre, String email) {
        nombreInput.setText(nombre);
        correoInput.setText(email);
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        Toast.makeText(requireContext(), mensaje, Toast.LENGTH_LONG).show();
    }

    @Override
    public void navegarALogin() {
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        requireActivity().finish();
    }

    @Override
    public void habilitarControles(boolean habilitar) {
        nombreInput.setEnabled(habilitar);
        passwordInput.setEnabled(habilitar);
        confirmarPasswordInput.setEnabled(habilitar);
        btnGuardar.setEnabled(habilitar);
        btnEliminar.setEnabled(habilitar);
    }

    @Override
    public Context obtenerContexto() {
        return requireContext();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (presentador != null) presentador.onDestroy();
    }
}
