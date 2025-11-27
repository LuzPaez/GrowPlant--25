package com.luzpaez.growplant.presentador.crecimientoverde;

import androidx.annotation.NonNull;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;
import com.luzpaez.growplant.contrato.ProgresosContrato;
import com.luzpaez.growplant.modelo.entidades.Insignia;
import com.luzpaez.growplant.modelo.entidades.Novedad;
import com.luzpaez.growplant.modelo.entidades.Usuario;
import com.luzpaez.growplant.modelo.repositorio.FirebaseRepositorio;
import com.luzpaez.growplant.modelo.utilidades.FechaUtils;
import java.util.ArrayList;
import java.util.List;

public class ProgresosPresentador implements ProgresosContrato.Presentador {

    private ProgresosContrato.Vista vista;
    private FirebaseRepositorio repositorio;
    private final int[] umbrales = {1000, 2500, 5000, 8000, 10000};
    private final String[] nombresInsignias = {"Verde Novato", "Brote en Ascenso", "Dominio Verde","Cultivador Maestro", "Experto Huertero"};

    public ProgresosPresentador(ProgresosContrato.Vista vista) {
        this.vista = vista;
        repositorio = new FirebaseRepositorio();
    }

    @Override
    public void cargarDatosUsuario(String userId) {
        repositorio.obtenerUsuarioActual(new FirebaseRepositorio.ObtenerUsuarioCallback() {
            @Override
            public void onExito(Usuario usuario) {
                vista.mostrarPuntaje(usuario.getPuntajeAcumulado(), 10000);
                repositorio.obtenerInsignias(userId, new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<Insignia> insignias = new ArrayList<>();

                        for (DataSnapshot ds : snapshot.getChildren()) {
                            Insignia i = ds.getValue(Insignia.class);
                            if (i != null) {
                                // Si la insignia no tiene imagen, asigna drawable según el id
                                if (i.getImagenRes() == null || i.getImagenRes().isEmpty()) {
                                    i.setImagenRes(i.getId());
                                }
                                insignias.add(i);
                            }
                        }

                        vista.mostrarInsignias(insignias);
                        verificarProgreso(userId, usuario.getPuntajeAcumulado());
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        vista.mostrarError(error.getMessage());
                    }
                });
            }

            @Override
            public void onError(String mensaje) {
                vista.mostrarError(mensaje);
            }
        });
    }

    @Override
    public void verificarProgreso(String userId, int puntajeActual) {
        repositorio.obtenerInsignias(userId, new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (int i = 0; i < umbrales.length; i++) {
                    if (puntajeActual >= umbrales[i]) {
                        String id = "badge_" + umbrales[i];
                        if (!snapshot.hasChild(id)) {
                            // Nombre del drawable asociado
                            String imagenRes = "badge_" + umbrales[i];

                            Insignia nueva = new Insignia(
                                    id,
                                    nombresInsignias[i],
                                    "Alcanzaste " + umbrales[i] + " puntos",
                                    FechaUtils.hoy(),
                                    imagenRes //
                            );

                            repositorio.guardarInsignia(userId, nueva);
                            vista.mostrarInsigniaDesbloqueada(nueva);

                            Novedad novedad = new Novedad(
                                    null,
                                    "insignia",
                                    "Desbloqueaste la insignia: " + nueva.getNombre(),
                                    FechaUtils.hoy(),
                                    false
                            );
                            repositorio.agregarNovedad(userId, novedad);
                        }
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                vista.mostrarError(error.getMessage());
            }
        });
    }

    @Override
    public void onDestroy() {
        vista = null;
    }
}
