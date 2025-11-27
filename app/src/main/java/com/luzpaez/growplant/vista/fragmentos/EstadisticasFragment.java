package com.luzpaez.growplant.vista.fragmentos;

import android.os.Bundle;
import android.view.*;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import com.github.mikephil.charting.charts.*;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.*;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.firebase.database.*;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.contrato.EstadisticasContrato;
import com.luzpaez.growplant.presentador.crecimientoverde.EstadisticasPresentador;
import java.util.*;

public class EstadisticasFragment extends Fragment implements EstadisticasContrato.Vista {

    private PieChart chart1, chartTareasEstado;
    private BarChart barChart, chartTareasFechas;
    private LinearProgressIndicator progressBar;
    private LinearProgressIndicator progressPuntaje;
    private TextView tvPuntajeValor, tvTotalTareas;
    private EstadisticasPresentador presentador;

    private DatabaseReference puntajeRef;
    private ValueEventListener puntajeListener;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_estadisticas, container, false);

        chart1 = view.findViewById(R.id.chart1);
        barChart = view.findViewById(R.id.barChart);
        chartTareasEstado = view.findViewById(R.id.chartTareasEstado);
        chartTareasFechas = view.findViewById(R.id.chartTareasFechas);
        progressBar = view.findViewById(R.id.progressPuntaje);
        progressPuntaje = view.findViewById(R.id.progressPuntaje);
        tvPuntajeValor = view.findViewById(R.id.tvPuntajeValor);
        tvTotalTareas = view.findViewById(R.id.tvTotalTareas);

        configurarGraficos();

        presentador = new EstadisticasPresentador(this);
        String userId = com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser().getUid();
        presentador.obtenerEstadisticas(userId);

        // Listener en tiempo real para puntaje
        puntajeRef = FirebaseDatabase.getInstance()
                .getReference("users")
                .child(userId)
                .child("puntajeAcumulado");

        return view;
    }

    @Override
    public void onStart() {
        super.onStart();
        // Escuchar cambios en puntaje en tiempo real
        puntajeListener = puntajeRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                Integer puntaje = snapshot.getValue(Integer.class);
                if (puntaje != null) {
                    mostrarPuntajeAcumulado(puntaje);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                mostrarError("Error cargando puntaje: " + error.getMessage());
            }
        });
    }

    @Override
    public void onStop() {
        super.onStop();
        // Evitar fugas de memoria
        if (puntajeRef != null && puntajeListener != null) {
            puntajeRef.removeEventListener(puntajeListener);
        }
    }

    private void configurarGraficos() {
        barChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        barChart.getAxisRight().setEnabled(false);
        barChart.getDescription().setEnabled(false);

        chartTareasFechas.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        chartTareasFechas.getAxisRight().setEnabled(false);
        chartTareasFechas.getDescription().setEnabled(false);
    }

    @Override
    public void mostrarCargando() {
        progressBar.setVisibility(View.VISIBLE);
    }

    @Override
    public void ocultarCargando() {
        progressBar.setVisibility(View.GONE);
    }

    // ---------------------- PLANTAS ----------------------
    @Override
    public void mostrarPlantasPorFamilia(List<PieEntry> entries) {
        PieDataSet dataSet = new PieDataSet(entries, "Familias");
        dataSet.setColors(ColorTemplate.COLORFUL_COLORS);
        PieData data = new PieData(dataSet);
        data.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.valueOf(Math.round(value));
            }
        });
        chart1.setData(data);
        chart1.animateY(800);
        chart1.invalidate();
    }

    @Override
    public void mostrarPlantasPorFecha(List<BarEntry> entries, List<String> labels) {
        BarDataSet dataSet = new BarDataSet(entries, "Plantas por Fecha");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.valueOf(Math.round(value));
            }
        });
        BarData data = new BarData(dataSet);
        data.setBarWidth(0.6f);
        barChart.getAxisLeft().setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.valueOf(Math.round(value));
            }
        });
        barChart.setData(data);
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setGranularity(1f);
        barChart.animateY(800);
        barChart.invalidate();
    }

    // ---------------------- TAREAS ----------------------
    @Override
    public void mostrarTareasCompletadas(float completadas, float pendientes, float porcentaje) {
        List<PieEntry> entries = List.of(
                new PieEntry(completadas, "Completadas"),
                new PieEntry(pendientes, "Pendientes")
        );

        PieDataSet dataSet = new PieDataSet(entries, "Estado de tareas");
        dataSet.setColors(new int[]{0xFF4CAF50, 0xFFFF9800}); // verde y naranja
        PieData data = new PieData(dataSet);
        data.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.valueOf(Math.round(value));
            }
        });

        chartTareasEstado.setData(data);
        chartTareasEstado.getDescription().setEnabled(false);
        chartTareasEstado.animateY(800);
        chartTareasEstado.invalidate();

        if (tvTotalTareas != null) {
            tvTotalTareas.setText("Completadas: " + completadas + " | Pendientes: " + pendientes);
        }
    }

    @Override
    public void mostrarTareasPorFecha(List<BarEntry> entries, List<String> labels) {
        BarDataSet dataSet = new BarDataSet(entries, "Tareas por Fecha");
        dataSet.setColors(0xFF4CAF50, 0xFFFF9800);
        dataSet.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.valueOf(Math.round(value));
            }
        });
        BarData data = new BarData(dataSet);
        chartTareasFechas.setData(data);
        chartTareasFechas.getAxisLeft().setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                return String.valueOf(Math.round(value));
            }
        });
        XAxis xAxis = chartTareasFechas.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setGranularity(1f);
        chartTareasFechas.animateY(800);
        chartTareasFechas.invalidate();
    }

    @Override
    public void mostrarPuntajeAcumulado(int puntaje) {
        int maxPuntos = 10000;
        progressPuntaje.setMax(maxPuntos);
        progressPuntaje.setProgress(puntaje, true);
        tvPuntajeValor.setText("🌱 Puntaje acumulado: " + puntaje + " / " + maxPuntos);

        int color;
        if (puntaje < 2500) color = ContextCompat.getColor(requireContext(), R.color.cielo_azul);
        else if (puntaje < 7000) color = ContextCompat.getColor(requireContext(), R.color.amarillo_acento);
        else color = ContextCompat.getColor(requireContext(), R.color.crecimiento_hoja);

        progressPuntaje.setIndicatorColor(color);
    }

    @Override
    public void mostrarTareasCompletadasHistorico(int completadas, int pendientes, float porcentaje, int totalHistorico) {
        // Solo consideramos tareas actuales
        mostrarTareasCompletadas(completadas, pendientes, porcentaje);
    }

    @Override
    public void mostrarError(String mensaje) {
        if (isAdded() && getContext() != null) {
            Toast.makeText(getContext(), "Error: " + mensaje, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        presentador.onDestroy();
    }
}
