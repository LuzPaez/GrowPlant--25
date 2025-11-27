package com.luzpaez.growplant.presentador.consultas;

import android.content.Context;
import com.luzpaez.growplant.contrato.ConsultasContrato;
import java.util.ArrayList;
import java.util.List;

public class ConsultasPresentador implements ConsultasContrato.Presentador {

    private final ConsultasContrato.Vista vista;
    private final Context context;

    public ConsultasPresentador(ConsultasContrato.Vista vista, Context context) {
        this.vista = vista;
        this.context = context;
    }

    @Override
    public void cargarConsultas() {
        try {
            List<String> titulos = new ArrayList<>();
            List<String> archivosHtml = new ArrayList<>();

            titulos.add("Capítulo I");
            archivosHtml.add("capitulo1_argriculturaurbana.html");

            titulos.add("Capítulo II");
            archivosHtml.add("capitulo2_Propagación_de_Plantas.html");

            titulos.add("Capítulo III");
            archivosHtml.add("capitulo3_Suelo_y_su _Fertilidad.html");

            titulos.add("Capítulo IV");
            archivosHtml.add("capitulo4_fitosanidad_huerta.html");

            titulos.add("Capítulo V");
            archivosHtml.add("capitulo5_cosecha_y_poscosecha.html");

            vista.mostrarConsultas(titulos, archivosHtml);

        } catch (Exception e) {
            vista.mostrarError("Error al cargar los capítulos: " + e.getMessage());
        }
    }
}
