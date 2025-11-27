package com.luzpaez.growplant.modelo.utilidades;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class FechaUtils {

    // Devuelve la fecha actual en formato dd/MM/yyyy
    public static String hoy() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        return sdf.format(new Date());
    }

    // Si quieres también la fecha y hora
    public static String ahora() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault());
        return sdf.format(new Date());
    }

    // Método para convertir timestamp a String legible
    public static String timestampToFecha(long timestamp) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
        return sdf.format(new Date(timestamp));
    }
}

