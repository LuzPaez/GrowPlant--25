package com.luzpaez.growplant.vista.fragmentos;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.contrato.RecordatoriosContrato;
import com.luzpaez.growplant.modelo.entidades.Planta;
import com.luzpaez.growplant.modelo.entidades.Task;
import com.luzpaez.growplant.presentador.recordatorios.HacerRecordatorioPresentador;
import com.luzpaez.growplant.vista.adaptadores.PlantAdapter2;

import java.util.Calendar;
import java.util.List;

public class HacerRecordatorioFragment extends Fragment implements RecordatoriosContrato.Vista {

    private RecyclerView rvPlantas;
    private MaterialAutoCompleteTextView autoCompleteTarea;
    private Button btnSeleccionarFecha, btnGuardarRecordatorio;
    private TextView tvFechaSeleccionada, tvPuntaje;
    private PlantAdapter2 plantAdapter2;
    private RecordatoriosContrato.Presentador presentador; // <-- Cambio aquí
    private Planta plantaSeleccionada;
    private String fechaSeleccionada = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_hacer_recordatorio, container, false);

        rvPlantas = view.findViewById(R.id.rvSeleccionarImagenPlanta);
        autoCompleteTarea = view.findViewById(R.id.autoCompleteTarea);
        btnSeleccionarFecha = view.findViewById(R.id.btnSeleccionarFecha);
        btnGuardarRecordatorio = view.findViewById(R.id.btnGuardarRecordatorio);
        tvFechaSeleccionada = view.findViewById(R.id.tvFechaSeleccionada);
        tvPuntaje = view.findViewById(R.id.tvPuntaje);

        rvPlantas.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));

        // Inicializamos el presentador usando la interfaz
        presentador = new HacerRecordatorioPresentador(this);
        presentador.cargarPlantas();
        presentador.cargarTareas();
        ((HacerRecordatorioPresentador) presentador).actualizarPuntajeFragment();

    // Lista de tareas predeterminadas
        String[] tareasPredeterminadas = new String[]{
                "Regar la planta",
                "Abonar la tierra",
                "Podar hojas secas",
                "Cambiar maceta",
                "Revisar plagas",
                "Fotografiar planta"
        };


        ArrayAdapter<String> adapterTareas = new ArrayAdapter<>(
                getContext(),
                R.layout.item_dropdown_tarea,
                tareasPredeterminadas
        );
        autoCompleteTarea.setAdapter(adapterTareas);

        autoCompleteTarea.setOnClickListener(v -> autoCompleteTarea.showDropDown());
        autoCompleteTarea.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) autoCompleteTarea.showDropDown();
        });


        // Botones
        btnSeleccionarFecha.setOnClickListener(v -> mostrarDatePicker());
        btnGuardarRecordatorio.setOnClickListener(v -> guardarTarea());

        return view;
    }

    private void mostrarDatePicker() {
        Calendar c = Calendar.getInstance();
        int dia = c.get(Calendar.DAY_OF_MONTH);
        int mes = c.get(Calendar.MONTH);
        int anio = c.get(Calendar.YEAR);

        DatePickerDialog datePickerDialog = new DatePickerDialog(getContext(),
                (view, year, month, dayOfMonth) -> {
                    fechaSeleccionada = dayOfMonth + "/" + (month + 1) + "/" + year;
                    tvFechaSeleccionada.setText(fechaSeleccionada);
                }, anio, mes, dia);

        datePickerDialog.show();
    }

    private void guardarTarea() {
        if (plantaSeleccionada == null) {
            mostrarMensaje("Selecciona una planta primero");
            return;
        }
        String descripcion = autoCompleteTarea.getText().toString().trim();
        if (descripcion.isEmpty()) {
            mostrarMensaje("Selecciona una tarea");
            return;
        }
        if (fechaSeleccionada.isEmpty()) {
            mostrarMensaje("Selecciona la fecha de finalización");
            return;
        }

        // Crear tarea como pendiente (completed = false)
        Task task = new Task();
        task.setPlantName(plantaSeleccionada.getName());
        task.setTaskDescription(descripcion);
        task.setDueDate(fechaSeleccionada);
        task.setImageUrl(plantaSeleccionada.getImage_url());
        task.setCompleted(false);

        // Agregar la tarea usando el presentador
        presentador.agregarTarea(task);

        // Limpiar campos
        limpiarCampos();
    }

    /** Metodos de la Vista MVP **/
    @Override
    public void mostrarPlantas(List<Planta> plantas) {
        plantAdapter2 = new PlantAdapter2(getContext(), plantas, plant -> {
            plantaSeleccionada = plant;
            mostrarMensaje("Planta seleccionada: " + plant.getName());
        });
        rvPlantas.setAdapter(plantAdapter2);
    }

    @Override
    public void mostrarTareasPendientes(List<Task> tasks) { }

    @Override
    public void mostrarTareasCompletadas(List<Task> tasks) { }

    @Override
    public void mostrarMensaje(String mensaje) {
        Toast.makeText(getContext(), mensaje, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void limpiarCampos() {
        autoCompleteTarea.setText("");
        tvFechaSeleccionada.setText("");
        plantaSeleccionada = null;
        fechaSeleccionada = "";
    }

    @Override
    public void actualizarTareaEnVista(Task task) { }

    @Override
    public void actualizarPuntaje(int puntaje) {
        tvPuntaje.setText("Puntaje: " + puntaje);
    }
}
