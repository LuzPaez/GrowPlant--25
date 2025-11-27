package com.luzpaez.growplant.contrato;

import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieEntry;
import java.util.List;

public interface EstadisticasContrato {

    interface Vista {
        void mostrarCargando();
        void ocultarCargando();
        void mostrarTareasCompletadasHistorico(int completadas, int pendientes, float porcentaje, int totalHistorico);
        void mostrarPlantasPorFamilia(List<PieEntry> entries);
        void mostrarPlantasPorFecha(List<BarEntry> entries, List<String> labels);
        void mostrarTareasCompletadas(float completadas, float pendientes, float porcentaje);
        void mostrarTareasPorFecha(List<BarEntry> entries, List<String> labels);
        void mostrarPuntajeAcumulado(int puntaje);
        void mostrarError(String mensaje);
    }

    interface Presentador {
        void obtenerEstadisticas(String userId);
        void onDestroy();
    }
}
