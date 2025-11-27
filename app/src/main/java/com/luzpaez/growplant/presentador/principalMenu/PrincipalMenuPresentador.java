package com.luzpaez.growplant.presentador.principalMenu;

import com.luzpaez.growplant.contrato.PrincipalMenuContrato;
import com.google.firebase.auth.FirebaseAuth;
import com.luzpaez.growplant.modelo.entidades.Task;
import com.luzpaez.growplant.modelo.entidades.Usuario;
import com.luzpaez.growplant.modelo.repositorio.FirebaseRepositorio;
import com.luzpaez.growplant.presentador.informacion.ClimaPresentador;

import java.util.ArrayList;
import java.util.List;

public class PrincipalMenuPresentador implements PrincipalMenuContrato.Presentador {

    private final PrincipalMenuContrato.Vista vista;
    private final FirebaseRepositorio firebaseRepositorio;
    private ClimaPresentador climaPresentador;


    public PrincipalMenuPresentador(PrincipalMenuContrato.Vista vista) {
        this.vista = vista;
        this.firebaseRepositorio = new FirebaseRepositorio();

        this.climaPresentador = new ClimaPresentador(new com.luzpaez.growplant.contrato.ClimaContrato.View() {
            @Override
            public void mostrarClima(String clima) {
                vista.mostrarClima(clima);
            }

            @Override
            public void mostrarErrorClima(String mensaje) {
                vista.mostrarErrorClima(mensaje);
            }
        });

    }

    @Override
    public void obtenerDatosUsuario() {

        // obtener el usuario desde Firebase
        firebaseRepositorio.obtenerUsuarioActual(new FirebaseRepositorio.ObtenerUsuarioCallback() {
            @Override
            public void onExito(Usuario usuario) {

                if (usuario != null) {
                    // Envío completo del usuario a la vista PrincipalMenuActivity
                    vista.mostrarDatosUsuario(usuario);
                    climaPresentador.obtenerClima(4.60971, -74.08175);
                } else {
                    vista.mostrarMensaje("No se encontraron datos del usuario.");
                }
            }

            @Override
            public void onError(String mensaje) {
                vista.mostrarMensaje("Error: " + mensaje);
            }
        });
    }

    @Override
    public void manejarSeleccionMenu(String opcion) {

        switch (opcion) {

            case "configuracion":
                vista.navegarAConfiguracion();
                break;

            case "salir":
                cerrarSesionFirebase();
                break;

            case "consultas":
                vista.navegarAConsultas();
                break;

            case "novedades":
                vista.navegarANovedades();
                break;

            case "crecimiento":
                vista.navegarACrecimientoVerde();
                break;

            case "informacion":
                vista.navegarAInformacion();
                break;
        }
    }

    public void obtenerTareasParaHome() {

        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        firebaseRepositorio.obtenerTareasUsuario(userId, new FirebaseRepositorio.TareasCallback() {
            @Override
            public void onTareasObtenidas(List<Task> lista) {
                List<Task> pendientes = new ArrayList<>();
                for (Task t : lista) {
                    if (!t.isCompleted()) {   // solo tareas NO completadas
                        pendientes.add(t);
                    }
                }

                vista.mostrarTareasHome(pendientes);
            }

            @Override
            public void onError(String mensaje) {
                vista.mostrarMensaje("Error cargando tareas: " + mensaje);
            }
        });
    }


    public void actualizarEstadoTarea(Task task, boolean nuevoEstado) {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
        String taskId = task.getId();

        firebaseRepositorio.actualizarEstadoTarea(userId, taskId, nuevoEstado, new FirebaseRepositorio.SimpleCallback() {
            @Override
            public void onExito() {
                vista.mostrarMensaje("Tarea actualizada correctamente");
                obtenerTareasParaHome();
            }

            @Override
            public void onError(String mensaje) {
                // Mostrar error en la vista
                vista.mostrarMensaje("Error al actualizar tarea: " + mensaje);
            }
        });
    }


    @Override
    public void manejarSeleccionCard(String cardId) {
        vista.navegarA(cardId);
    }

    private void cerrarSesionFirebase() {
        FirebaseAuth.getInstance().signOut(); // Cierra la sesión actual
        vista.cerrarSesion();                 // Navega al login
    }



}
