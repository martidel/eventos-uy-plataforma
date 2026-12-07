package servlets;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import servicios.DTEdicionEvento;
import servicios.DTEvento;
import servicios.DTRegistro;
import servicios.Publicador;
import servicios.ReglaNegocioException_Exception;
import servicios.TipoUsuario;

/**
 * Consulta de Evento (CU 7): los datos de un evento y sus ediciones publicas.
 *
 *   /evento?nombre=Maratón%20de%20Montevideo
 *
 * Lo puede ver cualquiera y solo muestra las ediciones Aceptadas; un evento finalizado ya no
 * se muestra (letra, 6.2). Esas reglas las aplica el Central: si dice que no, la pagina es la
 * de "no encontrado" con ese motivo. Cada consulta que sale bien suma una visita, de lo que se
 * ocupa FiltroVisitas (letra, 7.7). En el celular (/movil/evento) es el segundo paso de
 * Consulta de Edicion (letra, 7.3.3): las ediciones del evento, marcando en las que el
 * asistente esta registrado.
 */
@WebServlet({"/evento", "/movil/evento"})
public class ConsultarEvento extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (Paginas.celularSinAsistente(request, response)) {
            return;
        }

        Publicador central = ClienteCentral.servicio();

        // 1. El parametro que identifica al evento.
        String nombre = request.getParameter("nombre");

        try {
            // 2 y 3. El Central busca el evento y filtra sus ediciones.
            DTEvento evento = central.consultarEvento(nombre);
            List<DTEdicionEvento> ediciones =
                    new ArrayList<>(central.listarEdicionesAceptadas(nombre));

            // Orden de presentacion: de la edicion mas reciente a la mas vieja.
            ediciones.sort(Comparator.comparing(DTEdicionEvento::getFechaInicio,
                    Comparator.nullsLast(Texto.ORDEN_FECHA.reversed())));

            // Un organizador ve el enlace para agregarle una edicion. Es solo
            // navegacion: el alta vuelve a controlar en el Central quien puede.
            boolean esOrganizador = Roles.deLaSesion(request) == TipoUsuario.ORGANIZADOR;

            // 4. Todo al request.
            request.setAttribute("evento", evento);
            request.setAttribute("ediciones", ediciones);
            request.setAttribute("esOrganizador", esOrganizador);
            if (Paginas.esCelular(request)) {
                request.setAttribute("misEdiciones", edicionesDondeEstoyRegistrado(central, request));
            }
            if (request.getParameter("creado") != null) {
                request.setAttribute("aviso", "El evento se creó. Ya está publicado en la cartelera.");
            }
            if (request.getParameter("finalizado") != null) {
                request.setAttribute("aviso", "El evento fue finalizado.");
            }
            if (request.getParameter("error") != null) {
                request.setAttribute("error", request.getParameter("error"));
            }

            // 5 y 6. La vista.
            Paginas.forward(request, response, Paginas.EVENTO);

        } catch (ReglaNegocioException_Exception e) {
            // Falta el nombre, no existe o ya finalizo: la pagina 404 con el motivo.
            Paginas.noEncontrada(request, response, e.getMessage());
        }
    }

    /** Los nombres de las ediciones en las que el asistente de la sesion esta registrado. */
    private static Set<String> edicionesDondeEstoyRegistrado(Publicador central,
                                                             HttpServletRequest request)
            throws ReglaNegocioException_Exception {
        String yo = SesionWeb.solicitante(request);
        Set<String> nombres = new HashSet<>();
        for (DTRegistro r : central.listarRegistrosDeAsistente(yo, yo)) {
            nombres.add(r.getNombreEdicion());
        }
        return nombres;
    }
}
