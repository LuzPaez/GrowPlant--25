package com.luzpaez.growplant.presentador.inicioSesion;

import android.text.TextUtils;

import com.luzpaez.growplant.contrato.LoginContrato;
import com.luzpaez.growplant.modelo.repositorio.FirebaseRepositorio;

public class LoginPresentador implements LoginContrato.Presentador {

    private final LoginContrato.Vista vista;
    private final FirebaseRepositorio repositorio;

    public LoginPresentador(LoginContrato.Vista vista) {
        this.vista = vista;
        this.repositorio = new FirebaseRepositorio();
    }

    @Override
    public void validarCredenciales(String email, String contrasena) {
        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(contrasena)) {
            vista.mostrarMensaje("Todos los campos son obligatorios");
            return;
        }

        vista.mostrarMensaje("Verificando credenciales...");

        repositorio.iniciarSesion(email, contrasena, new FirebaseRepositorio.LoginCallback() {
            @Override
            public void onExito(String userId) {
                vista.mostrarMensaje("Inicio de sesión exitoso");
                vista.navegarAlMenuPrincipal();
            }

            @Override
            public void onError(String mensaje) {
                vista.mostrarMensaje(mensaje);
            }
        });
    }
}
