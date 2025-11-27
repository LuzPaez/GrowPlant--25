package com.luzpaez.growplant.presentador.configuracion;

import android.text.InputType;
import android.text.TextUtils;
import android.widget.EditText;

import androidx.appcompat.app.AlertDialog;

import com.luzpaez.growplant.contrato.CuentaContrato;
import com.luzpaez.growplant.modelo.entidades.Usuario;
import com.luzpaez.growplant.modelo.repositorio.FirebaseRepositorio;

public class CuentaPresentador implements CuentaContrato.Presentador {

    private final CuentaContrato.Vista vista;
    private final FirebaseRepositorio repo;

    public CuentaPresentador(CuentaContrato.Vista vista, FirebaseRepositorio repo) {
        this.vista = vista;
        this.repo = repo;
    }

    @Override
    public void cargarDatosUsuario() {
        vista.habilitarControles(false);
        repo.obtenerUsuarioActual(new FirebaseRepositorio.ObtenerUsuarioCallback() {
            @Override
            public void onExito(Usuario usuario) {
                if (usuario != null) {
                    vista.mostrarDatosUsuario(
                            usuario.getNombreUsuario() != null ? usuario.getNombreUsuario() : "",
                            usuario.getEmail() != null ? usuario.getEmail() : ""
                    );

                }
                vista.habilitarControles(true);
            }

            @Override
            public void onError(String mensaje) {
                vista.mostrarMensaje(mensaje);
                vista.habilitarControles(true);
            }
        });
    }

    @Override
    public void actualizarDatos(String nuevoNombre, String nuevaPassword, String confirmarPassword) {
        vista.habilitarControles(false);

        boolean cambiarPassword = !TextUtils.isEmpty(nuevaPassword);

        // Validaciones básicas
        if (cambiarPassword) {
            if (!nuevaPassword.equals(confirmarPassword)) {
                vista.mostrarMensaje("Las contraseñas no coinciden.");
                vista.habilitarControles(true);
                return;
            }
            if (nuevaPassword.length() < 6) {
                vista.mostrarMensaje("La contraseña debe tener al menos 6 caracteres.");
                vista.habilitarControles(true);
                return;
            }
        }

        if (TextUtils.isEmpty(nuevoNombre) && !cambiarPassword) {
            vista.mostrarMensaje("No hay cambios para guardar.");
            vista.habilitarControles(true);
            return;
        }

        // Actualizar nombre
        if (!TextUtils.isEmpty(nuevoNombre)) {
            repo.actualizarNombre(nuevoNombre, new FirebaseRepositorio.SimpleCallback() {
                @Override
                public void onExito() {
                    vista.mostrarMensaje("Nombre actualizado correctamente.");
                }

                @Override
                public void onError(String mensaje) {
                    vista.mostrarMensaje("Error al actualizar nombre: " + mensaje);
                }
            });
        }

        // Actualizar contraseña
        if (cambiarPassword) {
            repo.obtenerUsuarioActual(new FirebaseRepositorio.ObtenerUsuarioCallback() {
                @Override
                public void onExito(Usuario usuario) {
                    if (usuario == null) {
                        vista.mostrarMensaje("Usuario no encontrado.");
                        vista.habilitarControles(true);
                        return;
                    }
                    pedirContraseñaActualYActualizar(usuario.getEmail(), nuevaPassword);
                }

                @Override
                public void onError(String mensaje) {
                    vista.mostrarMensaje("Error al obtener usuario actual: " + mensaje);
                    vista.habilitarControles(true);
                }
            });
        } else {
            vista.habilitarControles(true);
        }
    }

    private void pedirContraseñaActualYActualizar(String email, String nuevaPassword) {
        AlertDialog.Builder builder = new AlertDialog.Builder(vista.obtenerContexto());
        final EditText input = new EditText(vista.obtenerContexto());

        input.setHint("Contraseña actual");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        builder.setView(input);
        builder.setTitle("Verificación requerida");
        builder.setMessage("Por seguridad, ingresa tu contraseña actual para continuar.");

        builder.setPositiveButton("Aceptar", (dialog, which) -> {
            String passActual = input.getText().toString().trim();
            if (TextUtils.isEmpty(passActual)) {
                vista.mostrarMensaje("Debes ingresar tu contraseña actual.");
                vista.habilitarControles(true);
                return;
            }

            // Reautenticar y actualizar contraseña
            repo.reautenticar(email, passActual, new FirebaseRepositorio.SimpleCallback() {
                @Override
                public void onExito() {
                    repo.actualizarPassword(nuevaPassword, new FirebaseRepositorio.SimpleCallback() {
                        @Override
                        public void onExito() {
                            vista.mostrarMensaje("Contraseña actualizada correctamente. Por seguridad, inicia sesión nuevamente.");
                            repo.cerrarSesion();
                            vista.navegarALogin();
                        }

                        @Override
                        public void onError(String mensaje) {
                            vista.mostrarMensaje("Error al actualizar contraseña: " + mensaje);
                            vista.habilitarControles(true);
                        }
                    });
                }

                @Override
                public void onError(String mensaje) {
                    vista.mostrarMensaje("Error de autenticación: " + mensaje);
                    vista.habilitarControles(true);
                }
            });
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> {
            dialog.dismiss();
            vista.habilitarControles(true);
        });

        builder.show();
    }

    @Override
    public void eliminarCuenta() {
        vista.habilitarControles(false);

        repo.obtenerUsuarioActual(new FirebaseRepositorio.ObtenerUsuarioCallback() {
            @Override
            public void onExito(Usuario usuario) {
                if (usuario == null) {
                    vista.mostrarMensaje("Usuario no encontrado.");
                    vista.habilitarControles(true);
                    return;
                }
                pedirContraseñaActualYEliminar(usuario.getEmail());
            }

            @Override
            public void onError(String mensaje) {
                vista.mostrarMensaje("Error al obtener usuario actual: " + mensaje);
                vista.habilitarControles(true);
            }
        });
    }

    private void pedirContraseñaActualYEliminar(String email) {
        AlertDialog.Builder builder = new AlertDialog.Builder(vista.obtenerContexto());
        final EditText input = new EditText(vista.obtenerContexto());

        input.setHint("Contraseña actual");
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        builder.setView(input);
        builder.setTitle("Confirmar eliminación");
        builder.setMessage("Por seguridad, ingresa tu contraseña actual para eliminar tu cuenta.");

        builder.setPositiveButton("Eliminar", (dialog, which) -> {
            String passActual = input.getText().toString().trim();
            if (TextUtils.isEmpty(passActual)) {
                vista.mostrarMensaje("Debes ingresar tu contraseña actual.");
                vista.habilitarControles(true);
                return;
            }

            // Reautenticar y eliminar cuenta
            repo.reautenticar(email, passActual, new FirebaseRepositorio.SimpleCallback() {
                @Override
                public void onExito() {
                    repo.eliminarCuenta(new FirebaseRepositorio.SimpleCallback() {
                        @Override
                        public void onExito() {
                            vista.mostrarMensaje("Cuenta eliminada correctamente.");
                            repo.cerrarSesion();
                            vista.navegarALogin();
                        }

                        @Override
                        public void onError(String mensaje) {
                            vista.mostrarMensaje("Error al eliminar la cuenta: " + mensaje);
                            vista.habilitarControles(true);
                        }
                    });
                }

                @Override
                public void onError(String mensaje) {
                    vista.mostrarMensaje("Error de autenticación: " + mensaje);
                    vista.habilitarControles(true);
                }
            });
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> {
            dialog.dismiss();
            vista.habilitarControles(true);
        });

        builder.show();
    }

    @Override
    public void onDestroy() {
        // Liberar recursos si se usan en el futuro
    }
}
