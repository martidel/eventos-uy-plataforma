package servlets;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import servicios.DTEdicionEvento;
import servicios.DTEvento;
import servicios.EstadoEdicion;
import servicios.Publicador;
import servicios.ReglaNegocioException_Exception;

/**
 * Las ediciones de un organizador a las que todavia se les puede agregar algo (tipos de
 * registro o patrocinios): en cualquier estado salvo Archivada, y de un evento no finalizado
 * (letra, 6.2). La usan Alta de Tipo de Registro y Alta de Patrocinio; si igual llegara una
 * archivada, el Central la rechaza.
 */
final class EdicionesActivas {

    private EdicionesActivas() {
    }

    static List<DTEdicionEvento> delOrganizador(Publicador central, String nickname)
            throws ReglaNegocioException_Exception {

        // listarEventos(null) ya deja afuera los eventos finalizados.
        Set<String> eventosActivos = new HashSet<>();
        for (DTEvento e : central.listarEventos(null)) {
            eventosActivos.add(e.getNombre());
        }
        List<DTEdicionEvento> resultado = new ArrayList<>();
        for (DTEdicionEvento ed : central.listarEdicionesDeOrganizador(nickname, nickname)) {
            if (ed.getEstado() != EstadoEdicion.ARCHIVADA
                    && eventosActivos.contains(ed.getNombreEvento())) {
                resultado.add(ed);
            }
        }
        return resultado;
    }
}
