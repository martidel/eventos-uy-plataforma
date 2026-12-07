package servlets;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import jakarta.servlet.http.HttpServletRequest;
import servicios.DTEdicionCompleto;
import servicios.DTFecha;
import servicios.DTRegistro;
import servicios.EstadoEdicion;
import servicios.Publicador;
import servicios.ReglaNegocioException_Exception;

/**
 * Lo que necesitan las tarjetas de registro del celular (letra, 6.3 y figura
 * 3c), ademas de lo que ya deja ConsultarRegistro: la edicion de cada
 * registro (su evento, su imagen, su estado y su fecha de inicio) y en cuales
 * se puede registrar la asistencia. Lo usan ConsultarRegistro y
 * RegistrarAsistencia.
 */
final class RegistrosCelular {

    private RegistrosCelular() {
    }

    /**
     * Toma los registros que el servlet dejo en el request ("registros", o
     * "registro" si es uno solo) y deja "registrosCelular", "edicionesDeRegistros"
     * y "marcables" para la pagina.
     */
    @SuppressWarnings("unchecked")
    static void preparar(HttpServletRequest request, Publicador central, String yo) {
        List<DTRegistro> registros = new ArrayList<>();
        if (request.getAttribute("registro") != null) {
            registros.add((DTRegistro) request.getAttribute("registro"));
        } else if (request.getAttribute("registros") != null) {
            registros.addAll((List<DTRegistro>) request.getAttribute("registros"));
        }

        Map<String, DTEdicionCompleto> ediciones = new HashMap<>();
        Set<String> marcables = new HashSet<>();
        for (DTRegistro r : registros) {
            DTEdicionCompleto edicion = null;
            try {
                edicion = central.consultarEdicion(r.getNombreEdicion(), yo);
                ediciones.put(r.getNombreEdicion(), edicion);
            } catch (ReglaNegocioException_Exception noLaVe) {
                // Una edicion archivada solo la ve su organizador: la tarjeta se
                // muestra igual, con los datos del registro, y sin el boton.
            }
            if (sePuedeMarcar(r, edicion)) {
                marcables.add(r.getNombreEdicion());
            }
        }

        request.setAttribute("registrosCelular", registros);
        request.setAttribute("edicionesDeRegistros", ediciones);
        request.setAttribute("marcables", marcables);
        if (request.getParameter("asistio") != null) {
            request.setAttribute("aviso", "Listo: registraste tu asistencia.");
        }
    }

    /**
     * La misma regla que aplica el Central al registrar la asistencia: todavia
     * no la registro, la edicion esta Aceptada y ya empezo. Aca solo decide si
     * se muestra el boton; si igual llegara un pedido, el Central lo rechaza.
     */
    static boolean sePuedeMarcar(DTRegistro registro, DTEdicionCompleto edicion) {
        if (registro.isAsistio() || edicion == null
                || edicion.getEstado() != EstadoEdicion.ACEPTADA || edicion.getFechaIni() == null) {
            return false;
        }
        DTFecha inicio = edicion.getFechaIni();
        return !LocalDate.of(inicio.getAnio(), inicio.getMes(), inicio.getDia()).isAfter(LocalDate.now());
    }
}
