package com.luzpaez.growplant.modelo.repositorio;

import androidx.annotation.NonNull;

import com.luzpaez.growplant.modelo.entidades.Insignia;
import com.luzpaez.growplant.modelo.entidades.Novedad;
import com.luzpaez.growplant.modelo.entidades.Planta;
import com.luzpaez.growplant.modelo.entidades.Recordatorio;
import com.luzpaez.growplant.modelo.entidades.Task;
import com.luzpaez.growplant.modelo.entidades.Usuario;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class FirebaseRepositorio {

    private final FirebaseAuth mAuth;
    private final DatabaseReference mDatabase;

    public FirebaseRepositorio() {
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference("users");
    }

    // Callbacks
    public interface RegistroCallback {
        void onExito();

        void onError(String mensaje);
    }

    public interface LoginCallback {
        void onExito(String userId);

        void onError(String mensaje);
    }

    public interface SimpleCallback {
        void onExito();

        void onError(String mensaje);
    }

    public interface ObtenerUsuarioCallback {
        void onExito(Usuario usuario);

        void onError(String mensaje);
    }

    public interface TareasCallback {
        void onTareasObtenidas(List<Task> lista);
        void onError(String mensaje);
    }


    // Nodo base para recordatorios
    private final DatabaseReference mRecordatoriosDB = FirebaseDatabase.getInstance().getReference("recordatorios");

    // Registrar usuario
    public void registrarUsuario(String nombre, String email, String contrasena, boolean aceptoTerminos, RegistroCallback callback) {
        mAuth.createUserWithEmailAndPassword(email, contrasena)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            String userId = user.getUid();
                            Usuario nuevoUsuario = new Usuario(userId, nombre, email, null, null, aceptoTerminos);
                            guardarUsuarioEnDB(userId, nuevoUsuario, callback);
                        } else callback.onError("Error al obtener usuario actual.");
                    } else
                        callback.onError("Error en el registro: " + task.getException().getMessage());
                });
    }


    private void guardarUsuarioEnDB(String userId, Usuario usuario, RegistroCallback callback) {
        mDatabase.child(userId).setValue(usuario)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) callback.onExito();
                    else callback.onError("Error al guardar datos en la DB.");
                });
    }

    // Iniciar sesión
    public void iniciarSesion(String email, String contrasena, LoginCallback callback) {
        mAuth.signInWithEmailAndPassword(email, contrasena)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) callback.onExito(user.getUid());
                        else callback.onError("No se pudo obtener usuario actual.");
                    } else
                        callback.onError("Error al iniciar sesión: " + task.getException().getMessage());
                });
    }

    // Obtener usuario actual
    public void obtenerUsuarioActual(ObtenerUsuarioCallback callback) {
        String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

        DatabaseReference usuarioRef = mDatabase.child(userId);

        usuarioRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Usuario usuario = snapshot.getValue(Usuario.class);
                if (usuario == null) {
                    callback.onError("Usuario no encontrado");
                    return;
                }

                usuario.setUserId(userId);

                // Traer tareas en tiempo real
                DatabaseReference tareasRef = FirebaseDatabase.getInstance()
                        .getReference("tasks")
                        .child(userId);

                tareasRef.addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot tareasSnap) {
                        int pendientes = 0;
                        int completadas = 0;

                        for (DataSnapshot snap : tareasSnap.getChildren()) {
                            Boolean completed = snap.child("completed").getValue(Boolean.class);
                            if (completed != null) {
                                if (completed) completadas++;
                                else pendientes++;
                            }
                        }

                        usuario.setTareasPendientes(pendientes);
                        usuario.setTareasTotalesCompletadas(completadas);

                        callback.onExito(usuario);
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        usuario.setTareasPendientes(0);
                        usuario.setTareasTotalesCompletadas(0);
                        callback.onExito(usuario);
                    }
                });
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError("Error al obtener datos del usuario");
            }
        });
    }



    // Actualizar campos de usuario
    public void actualizarNombre(String nuevoNombre, SimpleCallback callback) {
        actualizarCampoUsuario("nombre", nuevoNombre, callback);
    }

    public void actualizarFotoPerfil(String fotoUrl, SimpleCallback callback) {
        actualizarCampoUsuario("fotoPerfilUrl", fotoUrl, callback);
    }

    public void actualizarObjetivoCultivo(String objetivo, SimpleCallback callback) {
        actualizarCampoUsuario("objetivoCultivo", objetivo, callback);
    }

    private void actualizarCampoUsuario(String campo, String valor, SimpleCallback callback) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            callback.onError("Usuario no autenticado.");
            return;
        }
        String uid = currentUser.getUid();
        mDatabase.child(uid).child(campo).setValue(valor)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) callback.onExito();
                    else callback.onError("Error al actualizar " + campo + ": " +
                            (task.getException() != null ? task.getException().getMessage() : "desconocido"));
                });
    }

    // Actualizar contraseña
    public void actualizarPassword(String nuevaPassword, SimpleCallback callback) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            callback.onError("Usuario no autenticado.");
            return;
        }
        currentUser.updatePassword(nuevaPassword).addOnCompleteListener(task -> {
            if (task.isSuccessful()) callback.onExito();
            else
                callback.onError(task.getException() != null ? task.getException().getMessage() : "Error al actualizar contraseña.");
        });
    }

    // Eliminar cuenta
    public void eliminarCuenta(SimpleCallback callback) {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser == null) {
            callback.onError("Usuario no autenticado.");
            return;
        }
        String uid = currentUser.getUid();
        mDatabase.child(uid).removeValue().addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                currentUser.delete().addOnCompleteListener(deleteTask -> {
                    if (deleteTask.isSuccessful()) callback.onExito();
                    else
                        callback.onError(deleteTask.getException() != null ? deleteTask.getException().getMessage() : "Error al eliminar Auth.");
                });
            } else
                callback.onError("Error al eliminar datos en DB: " + (task.getException() != null ? task.getException().getMessage() : "desconocido"));
        });
    }

    // Reautenticar
    public void reautenticar(String email, String password, SimpleCallback callback) {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user == null) {
            callback.onError("Usuario no autenticado.");
            return;
        }
        AuthCredential credential = EmailAuthProvider.getCredential(email, password);
        user.reauthenticate(credential).addOnCompleteListener(task -> {
            if (task.isSuccessful()) callback.onExito();
            else
                callback.onError(task.getException() != null ? task.getException().getMessage() : "Error al reautenticar.");
        });
    }

    public void cerrarSesion() {
        mAuth.signOut();
    }


    //logros
    public void guardarInsignia(String userId, Insignia insignia) {
        FirebaseDatabase.getInstance().getReference("badges")
                .child(userId)
                .child(insignia.getId())
                .setValue(insignia);
    }

    public void obtenerInsignias(String userId, ValueEventListener listener) {
        FirebaseDatabase.getInstance().getReference("badges")
                .child(userId)
                .addListenerForSingleValueEvent(listener);
    }
    public void agregarNovedad(String userId, Novedad novedad) {
        DatabaseReference novedadesRef = FirebaseDatabase.getInstance()
                .getReference("novedades")
                .child(userId)
                .push(); // genera un ID único
        novedadesRef.setValue(novedad);
    }


    public void obtenerTareasUsuario(String userId, TareasCallback callback) {
        DatabaseReference tareasRef = FirebaseDatabase.getInstance()
                .getReference("tasks")
                .child(userId);

        tareasRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Task> lista = new ArrayList<>();
                for (DataSnapshot child : snapshot.getChildren()) {
                    Task t = child.getValue(Task.class);
                    if (t != null) lista.add(t);
                }
                callback.onTareasObtenidas(lista);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }


    public void actualizarEstadoTarea(String userId, String taskId, boolean completado, SimpleCallback callback) {

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("tasks")
                .child(userId)
                .child(taskId)
                .child("completed");

        ref.setValue(completado)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) callback.onExito();
                    else callback.onError("No se pudo actualizar tarea");
                });
    }






}