package com.luzpaez.growplant.presentador.registro;

import android.text.TextUtils;

import com.luzpaez.growplant.contrato.RegistroContrato;
import com.luzpaez.growplant.modelo.repositorio.FirebaseRepositorio;

public class RegistroPresentador implements RegistroContrato.Presentador {

    private final RegistroContrato.Vista vista;
    private final FirebaseRepositorio repositorio;

    public RegistroPresentador(RegistroContrato.Vista vista) {
        this.vista = vista;
        this.repositorio = new FirebaseRepositorio();
    }

    @Override
    public void registrarUsuario(String nombre, String email, String contrasena, String confirmar,boolean aceptoTerminos) {
        if (TextUtils.isEmpty(nombre) || TextUtils.isEmpty(email)
                || TextUtils.isEmpty(contrasena) || TextUtils.isEmpty(confirmar)) {
            vista.mostrarMensaje("Todos los campos son obligatorios");
            return;
        }

        if (!contrasena.equals(confirmar)) {
            vista.mostrarMensaje("Las contraseñas no coinciden");
            return;
        }

        if (!isPasswordValid(contrasena)) {
            vista.mostrarMensaje("La contraseña debe tener al menos 8 caracteres, incluyendo una mayúscula, una minúscula, un número y un carácter especial.");
            return;
        }

        repositorio.registrarUsuario(nombre, email, contrasena,aceptoTerminos, new FirebaseRepositorio.RegistroCallback() {
            @Override
            public void onExito() {
                vista.mostrarMensaje("Registro exitoso. Ahora inicia sesión.");
                vista.navegarAlLogin();
            }

            @Override
            public void onError(String mensaje) {
                vista.mostrarMensaje(mensaje);
            }
        });
    }

    private boolean isPasswordValid(String password) {
        String pattern = "^(?=.*[A-Z])(?=.*[a-z])(?=.*\\d)(?=.*[@$!%*?&])[A-Za-z\\d@$!%*?&]{8,}$";
        return password.matches(pattern);
    }


}

