package com.luzpaez.growplant.contrato;

public interface ClimaContrato {

    interface View {
        void mostrarClima(String clima);
        void mostrarErrorClima(String mensaje);
    }

    interface Presenter {
        void obtenerClima(double lat, double lon);
    }
}
