package com.luzpaez.growplant.presentador.informacion;

import com.luzpaez.growplant.contrato.ClimaContrato;
import com.luzpaez.growplant.modelo.servicios.ClimaServicio;

public class ClimaPresentador implements ClimaContrato.Presenter {

    private final ClimaContrato.View vista;

    public ClimaPresentador(ClimaContrato.View vista) {
        this.vista = vista;
    }



    @Override
    public void obtenerClima(double lat, double lon) {
        ClimaServicio.obtenerClima(lat, lon, new ClimaServicio.CallbackClima() {
            @Override
            public void onSuccess(String climaTexto) {
                vista.mostrarClima(climaTexto);
            }

            @Override
            public void onError(String error) {
                vista.mostrarErrorClima(error);
            }
        });
    }

}
