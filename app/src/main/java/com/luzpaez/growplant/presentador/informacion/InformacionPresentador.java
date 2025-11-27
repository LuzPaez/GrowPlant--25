package com.luzpaez.growplant.presentador.informacion;


import com.luzpaez.growplant.contrato.InformacionContrato;

public class InformacionPresentador implements InformacionContrato.Presentador {

    private InformacionContrato.Vista vista;

    public InformacionPresentador(InformacionContrato.Vista vista) {
        this.vista = vista;
    }

    @Override
    public void onBackPressed() {
        vista.mostrarMensaje("Regresando al menú principal...");
        vista.regresarAlMenuPrincipal();
    }
}
