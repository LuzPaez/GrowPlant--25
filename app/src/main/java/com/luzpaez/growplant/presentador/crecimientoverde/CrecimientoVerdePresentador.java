package com.luzpaez.growplant.presentador.crecimientoverde;

import com.luzpaez.growplant.contrato.CrecimientoVerdeContrato;

import java.util.HashMap;
import java.util.Map;

public class CrecimientoVerdePresentador implements CrecimientoVerdeContrato.Presentador {

    private CrecimientoVerdeContrato.Vista vista;

    public CrecimientoVerdePresentador(CrecimientoVerdeContrato.Vista vista) {
        this.vista = vista;
    }

    @Override
    public void cargarDatosEstadisticos() {
        if (vista == null) return;
        vista.mostrarCargando(true);

        // --- Datos simulados (reemplazar por llamada a repositorio / Firebase)
        Map<String, Integer> datosFamilias = new HashMap<>();
        datosFamilias.put("Fabaceae", 5);
        datosFamilias.put("Asteraceae", 3);
        datosFamilias.put("Poaceae", 2);

        Map<String, Integer> datosFechas = new HashMap<>();
        datosFechas.put("2025-10-01", 2);
        datosFechas.put("2025-10-03", 4);
        datosFechas.put("2025-10-06", 1);
        // --------------------------------

        vista.mostrarGraficoPastel(datosFamilias);
        vista.mostrarGraficoBarras(datosFechas);
        vista.mostrarCargando(false);
    }

    @Override
    public void destruir() {
        vista = null;
    }
}
