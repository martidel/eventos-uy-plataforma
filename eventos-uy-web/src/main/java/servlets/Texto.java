package servlets;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import servicios.DTFecha;

/**
 * Escapa el texto que escribio una persona antes de meterlo en el HTML.
 *
 * Sin esto, alguien que se registre con el nombre "&lt;script&gt;..." logra que ese
 * script se ejecute en el navegador de cualquiera que mire la pagina. Es el
 * mismo motivo por el que en la Parte 1 se usaba textContent y no innerHTML.
 */
public final class Texto {

    private Texto() {
    }

    public static String escapar(String valor) {
        if (valor == null) {
            return "";
        }
        return valor.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;");
    }

    /**
     * Prepara un valor para ir dentro de una URL (?nombre=...): los nombres tienen espacios y
     * tildes ("Maratón de Montevideo") que no pueden ir tal cual en una direccion.
     */
    public static String paraUrl(String valor) {
        return valor == null ? "" : URLEncoder.encode(valor, StandardCharsets.UTF_8);
    }

    /**
     * Una fecha del DT como la mostraba la Parte 1: 01/10/2026. Es la DTFecha
     * que llega por el servicio web (la que genera wsimport en "servicios").
     */
    public static String fecha(DTFecha fecha) {
        if (fecha == null) {
            return "";
        }
        return String.format("%02d/%02d/%04d", fecha.getDia(), fecha.getMes(), fecha.getAnio());
    }

    /**
     * Para ordenar por una DTFecha del servicio, que no se compara sola:
     * primero el anio, despues el mes y el dia. Las listas que llegan del
     * Central se ordenan en el servlet, porque el orden es de presentacion.
     */
    public static final Comparator<DTFecha> ORDEN_FECHA = Comparator
            .comparingInt(DTFecha::getAnio)
            .thenComparingInt(DTFecha::getMes)
            .thenComparingInt(DTFecha::getDia);

    /**
     * Lo mismo para las fechas que viajan como LocalDate, como la del
     * registro. Sin esto saldria "2026-09-01" y el resto del sitio muestra
     * "01/09/2026": la misma fecha escrita de dos formas distintas en la
     * misma pantalla.
     */
    public static String fecha(LocalDate fecha) {
        if (fecha == null) {
            return "";
        }
        return String.format("%02d/%02d/%04d",
                fecha.getDayOfMonth(), fecha.getMonthValue(), fecha.getYear());
    }

    /**
     * Un importe como se escribe aca: $ 2.500 o $ 2.500,50.
     *
     * El costo viaja como Double, y mostrarlo tal cual da "2500.0", que no es
     * como se escribe la plata en ningun lado. Los simbolos se fijan a mano y
     * no se toman del sistema, asi se ve igual en la maquina de cada uno.
     */
    public static String importe(Double valor) {
        if (valor == null) {
            return "";
        }
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols();
        simbolos.setDecimalSeparator(',');
        simbolos.setGroupingSeparator('.');

        boolean redondo = valor == Math.floor(valor) && !valor.isInfinite();
        String patron = redondo ? "#,##0" : "#,##0.00";
        return "$ " + new DecimalFormat(patron, simbolos).format(valor);
    }

    /**
     * Escapa el texto y marca con mark las partes que coinciden con lo que se
     * busco, sin distinguir mayusculas, como compara la busqueda del Central.
     * Se escapa cada pedazo por separado: lo unico que se agrega como HTML es
     * la etiqueta mark.
     */
    public static String resaltar(String texto, String buscado) {
        if (texto == null) {
            return "";
        }
        if (buscado == null || buscado.isBlank()) {
            return escapar(texto);
        }
        Matcher m = Pattern.compile(Pattern.quote(buscado.trim()),
                Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE).matcher(texto);
        StringBuilder html = new StringBuilder();
        int desde = 0;
        while (m.find()) {
            html.append(escapar(texto.substring(desde, m.start())))
                .append("<mark>").append(escapar(m.group())).append("</mark>");
            desde = m.end();
        }
        return html.append(escapar(texto.substring(desde))).toString();
    }

    /** El id de un video de YouTube que viene despues de "v=": 11 caracteres. */
    private static final Pattern ID_YOUTUBE =
            Pattern.compile("[?&]v=([A-Za-z0-9_-]{11})(?![A-Za-z0-9_-])");

    /**
     * La direccion del reproductor de YouTube para el iframe (letra, 7.4).
     *
     * La logica guarda el video como https://www.youtube.com/watch?v=ID, que es
     * la direccion que se abre en el navegador; el reproductor embebido necesita
     * https://www.youtube.com/embed/ID. Devuelve null si la edicion no tiene
     * video o si la direccion no trae un id, y en ese caso no se muestra el iframe.
     */
    public static String videoEmbebido(String urlVideo) {
        if (urlVideo == null) {
            return null;
        }
        Matcher m = ID_YOUTUBE.matcher(urlVideo);
        return m.find() ? "https://www.youtube.com/embed/" + m.group(1) : null;
    }
}
