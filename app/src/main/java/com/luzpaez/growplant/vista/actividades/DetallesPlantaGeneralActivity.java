package com.luzpaez.growplant.vista.actividades;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.luzpaez.growplant.R;
import com.luzpaez.growplant.modelo.entidades.PlantaGeneral;

public class DetallesPlantaGeneralActivity extends AppCompatActivity {

    private ImageView ivDetallePlanta;
    private TextView tvNombreComun, tvNombreCientifico;
    private TextView tvGeneralidades, tvPropiedades, tvCultivo, tvCosecha;
    private TextView tvSeccionGeneralidades, tvSeccionPropiedades, tvSeccionCultivo, tvSeccionCosecha;
    private FloatingActionButton btnRegresar;


    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalles_planta_general);

        ivDetallePlanta = findViewById(R.id.iv_detalle_planta);
        tvNombreComun = findViewById(R.id.tv_detalle_nombre_comun);
        tvNombreCientifico = findViewById(R.id.tv_detalle_nombre_cientifico);

        // Contenidos
        tvGeneralidades = findViewById(R.id.tv_contenido_generalidades);
        tvPropiedades = findViewById(R.id.tv_contenido_propiedades);
        tvCultivo = findViewById(R.id.tv_contenido_cultivo);
        tvCosecha = findViewById(R.id.tv_contenido_cosecha);

        // Secciones (titulos)
        tvSeccionGeneralidades = findViewById(R.id.tv_seccion_generalidades);
        tvSeccionPropiedades = findViewById(R.id.tv_seccion_propiedades);
        tvSeccionCultivo = findViewById(R.id.tv_seccion_cultivo);
        tvSeccionCosecha = findViewById(R.id.tv_seccion_cosecha);

        FloatingActionButton btnRegresar= findViewById(R.id.btnRegresar);
        btnRegresar.setOnClickListener(v -> finish());

        PlantaGeneral planta = (PlantaGeneral) getIntent().getSerializableExtra("planta");
        if (planta != null) {
            cargarDetalles(planta);
        }

        // Configurar accordion
        configurarAccordion();
    }

    private void cargarDetalles(PlantaGeneral planta) {
        Glide.with(this)
                .load(planta.getUrlImagen())
                .placeholder(R.color.crecimiento_hoja)
                .into(ivDetallePlanta);

        tvNombreComun.setText(planta.getNombreComun());
        tvNombreCientifico.setText(planta.getNombreCientifico());

        // Generalidades
        tvGeneralidades.setText(planta.getResumenGeneral() + "\n" + planta.getDescripcionBotanica());

        // Propiedades
        String propiedades = "";
        if (planta.getPropiedadesYUsos().isAlimenticio()) propiedades += "Alimenticio, ";
        if (planta.getPropiedadesYUsos().isMedicinal()) propiedades += "Medicinal, ";
        if (planta.getPropiedadesYUsos().isOrnamental()) propiedades += "Ornamental";
        propiedades = propiedades.replaceAll(", $", "");
        tvPropiedades.setText(propiedades);

        // Cultivo
        tvCultivo.setText(planta.getCultivoYRiego());

        // Cosecha
        tvCosecha.setText(planta.getCosechaYManejo());
    }

    private void configurarAccordion() {
        tvSeccionGeneralidades.setOnClickListener(v -> toggleVisibility(tvGeneralidades));
        tvSeccionPropiedades.setOnClickListener(v -> toggleVisibility(tvPropiedades));
        tvSeccionCultivo.setOnClickListener(v -> toggleVisibility(tvCultivo));
        tvSeccionCosecha.setOnClickListener(v -> toggleVisibility(tvCosecha));
    }

    private void toggleVisibility(TextView tv) {
        if (tv.getVisibility() == View.VISIBLE) {
            tv.setVisibility(View.GONE);
        } else {
            tv.setVisibility(View.VISIBLE);
        }
    }
}
