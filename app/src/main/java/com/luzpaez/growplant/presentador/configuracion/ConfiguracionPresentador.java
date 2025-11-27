package com.luzpaez.growplant.presentador.configuracion;

import com.luzpaez.growplant.contrato.ConfiguracionContrato;

public class ConfiguracionPresentador implements ConfiguracionContrato.Presentador {

    private final ConfiguracionContrato.Vista vista;

    public ConfiguracionPresentador(ConfiguracionContrato.Vista vista) {
        this.vista = vista;
    }

    @Override
    public void onRegresarPresionado() {
        vista.regresarAlMenu();
    }
}


