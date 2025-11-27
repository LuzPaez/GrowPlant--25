package com.luzpaez.growplant.vista.actividades;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.util.Base64;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.google.android.material.navigation.NavigationView;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.contrato.PrincipalMenuContrato;
import com.luzpaez.growplant.modelo.entidades.Task;
import com.luzpaez.growplant.modelo.entidades.Usuario;
import com.luzpaez.growplant.presentador.principalMenu.PrincipalMenuPresentador;
import com.luzpaez.growplant.vista.adaptadores.TaskAdapter;

import java.util.ArrayList;
import java.util.List;

public class PrincipalMenuActivity extends AppCompatActivity implements PrincipalMenuContrato.Vista {

    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ImageView fotoPerfil;
    private TextView nombreUsuarioTexto;
    private TextView puntajeTexto;
    private TextView pendientesTexto;
    private TextView completadasTexto;
    private TextView txtClima;

    private RecyclerView rvTareasHome;
    private TaskAdapter taskAdapterHome;

    private PrincipalMenuPresentador presentador;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_principal_menu);

        // ---------- Vistas ----------
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        ImageView btnMenu = findViewById(R.id.btnMenu);

        MaterialCardView btnVerPlantas = findViewById(R.id.btnVerPlantas);
        MaterialCardView btnVerRecordatorios = findViewById(R.id.btnVerRecordatorios);
        MaterialCardView btnVerCrecimiento = findViewById(R.id.btnVerCrecimiento);
        MaterialCardView btnVerInformacion = findViewById(R.id.btnVerInformacion);
        txtClima = findViewById(R.id.txtClima);

        fotoPerfil = findViewById(R.id.fotoperfil);
        nombreUsuarioTexto = findViewById(R.id.nombreUsuarioTexto);
        puntajeTexto = findViewById(R.id.puntajeUsuario);
        pendientesTexto = findViewById(R.id.pendientes);
        completadasTexto = findViewById(R.id.completadas);

        // ---------- Inicializar RecyclerView ----------
        rvTareasHome = findViewById(R.id.rvListaTareas);
        rvTareasHome.setLayoutManager(new LinearLayoutManager(this));

        // El adapter correcto (solo se crea una vez)
        taskAdapterHome = new TaskAdapter(this, new ArrayList<>(), (task, isChecked) -> {
            presentador.actualizarEstadoTarea(task, isChecked);
        });
        rvTareasHome.setAdapter(taskAdapterHome);

        // ---------- Inicializar Presentador ----------
        presentador = new PrincipalMenuPresentador(this);

        // ---------- Cargar datos ----------
        presentador.obtenerDatosUsuario();
        presentador.obtenerTareasParaHome();

        // ---------- Abrir menú ----------
        btnMenu.setOnClickListener(v -> drawerLayout.openDrawer(navigationView));

        // ---------- Eventos de cards ----------
        btnVerPlantas.setOnClickListener(v -> presentador.manejarSeleccionCard("plantas"));
        btnVerRecordatorios.setOnClickListener(v -> presentador.manejarSeleccionCard("recordatorios"));
        btnVerCrecimiento.setOnClickListener(v -> presentador.manejarSeleccionCard("crecimiento"));
        btnVerInformacion.setOnClickListener(v -> presentador.manejarSeleccionCard("informacion"));

        // ---------- Menú lateral ----------
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_configuracion) presentador.manejarSeleccionMenu("configuracion");
            else if (id == R.id.nav_consultas) presentador.manejarSeleccionMenu("consultas");
            else if (id == R.id.nav_novedades) presentador.manejarSeleccionMenu("novedades");
            else if (id == R.id.nav_cerrar_sesion) presentador.manejarSeleccionMenu("salir");

            drawerLayout.closeDrawers();
            return true;
        });
    }

    // ----------------- Vista -----------------

    @Override
    public void mostrarMensaje(String mensaje) {
        Toast.makeText(this, mensaje, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void cerrarSesion() {
        mostrarMensaje("Sesión cerrada");
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    @Override
    public void navegarAConfiguracion() {
        startActivity(new Intent(this, ConfiguracionActivity.class));
    }

    @Override
    public void navegarA(String destino) {
        switch (destino) {
            case "plantas":
                startActivity(new Intent(this, RegistroPlantasHomeActivity.class));
                break;
            case "recordatorios":
                startActivity(new Intent(this, RecordatoriosActivity.class));
                break;
            case "crecimiento":
                startActivity(new Intent(this, CrecimientoVerdeActivity.class));
                break;
            case "informacion":
                startActivity(new Intent(this, InformacionActivity.class));
                break;
        }
    }

    @Override
    public void navegarAConsultas() {
        startActivity(new Intent(this, ConsultasActivity.class));
    }

    @Override
    public void navegarANovedades() {
        startActivity(new Intent(this, NovedadesActivity.class));
    }

    @Override
    public void navegarACrecimientoVerde() {
        startActivity(new Intent(this, CrecimientoVerdeActivity.class));
    }

    @Override
    public void navegarAInformacion() {
        startActivity(new Intent(this, InformacionActivity.class));
    }

    @Override
    public void mostrarDatosUsuario(Usuario usuario) {

        if (usuario.getNombreUsuario() != null)
            nombreUsuarioTexto.setText("Bienvenido " + usuario.getNombreUsuario());

        // Foto Base64
        if (usuario.getFotoPerfilUrl() != null && !usuario.getFotoPerfilUrl().isEmpty()) {
            try {
                byte[] decoded = Base64.decode(usuario.getFotoPerfilUrl(), Base64.DEFAULT);
                Bitmap bmp = BitmapFactory.decodeByteArray(decoded, 0, decoded.length);
                fotoPerfil.setImageBitmap(bmp);
            } catch (Exception e) {
                fotoPerfil.setImageResource(R.drawable.fotodefault);
            }
        } else {
            fotoPerfil.setImageResource(R.drawable.fotodefault);
        }

        puntajeTexto.setText("Puntaje:\n" + usuario.getPuntajeAcumulado());
        pendientesTexto.setText("Pendientes:\n" + usuario.getTareasPendientes());
        completadasTexto.setText("Completadas:\n" + usuario.getTareasTotalesCompletadas());

    }

    @Override
    public void actualizarTotalTareasCompletadas(int total) {
        completadasTexto.setText("Completadas:\n" + total);
    }

    @Override
    public void mostrarClima(String clima) {
        txtClima.setText(clima);
    }


    @Override
    public void mostrarErrorClima(String error) {
        txtClima.setText("Error: " + error);
    }




    @Override
    public void mostrarTareasHome(List<Task> tareas) {

        List<Task> pendientes = new ArrayList<>();
        for (Task t : tareas) {
            if (!t.isCompleted()) {
                pendientes.add(t);
            }
        }

        taskAdapterHome.getTasks().clear();
        taskAdapterHome.getTasks().addAll(pendientes);
        taskAdapterHome.notifyDataSetChanged();
    }

}
