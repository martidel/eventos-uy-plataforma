package servlets;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import servicios.DTRegistro;
import servicios.Publicador;
import servicios.ReglaNegocioException_Exception;

/**
 * Registro de Asistencia a Edicion (letra, 6.3), solo en el celular:
 *
 *   GET  /movil/asistencia   los registros del asistente: primero los que puede marcar,
 *                            despues el resto (ya asistio, o todavia no se puede)
 *   POST /movil/asistencia   registra la asistencia a la edicion "edicion"
 *
 * Se muestran todos y no solo los pendientes porque la letra pide indicar que la asistencia
 * ya estaba registrada. La regla (asistente registrado, una sola vez, edicion Aceptada que ya
 * empezo) la aplica el Central; si dice que no, se muestra su mensaje.
 */
@WebServlet("/movil/asistencia")
public class RegistrarAsistencia extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (Paginas.celularSinAsistente(request, response)) {
            return;
        }
        mostrarPendientes(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (Paginas.celularSinAsistente(request, response)) {
            return;
        }
        String edicion = request.getParameter("edicion") == null ? "" : request.getParameter("edicion").trim();
        try {
            ClienteCentral.servicio().registrarAsistencia(SesionWeb.solicitante(request), edicion);
            // Post/Redirect/Get: se vuelve al detalle del registro, que ya la muestra registrada.
            Paginas.redirect(request, response,
                    "/movil/registro?edicion=" + Texto.paraUrl(edicion) + "&asistio=1");
        } catch (ReglaNegocioException_Exception e) {
            request.setAttribute("error", e.getMessage());
            mostrarPendientes(request, response);
        }
    }

    /**
     * Todos los registros del asistente, con los que puede marcar primero. La
     * pagina pone el boton solo en esos; en el resto dice "Asistio" o por que
     * todavia no se puede.
     */
    @SuppressWarnings("unchecked")
    private static void mostrarPendientes(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Publicador central = ClienteCentral.servicio();
        String yo = SesionWeb.solicitante(request);
        try {
            request.setAttribute("registros", new ArrayList<>(central.listarRegistrosDeAsistente(yo, yo)));
        } catch (ReglaNegocioException_Exception e) {
            Paginas.noEncontrada(request, response, e.getMessage());
            return;
        }
        RegistrosCelular.preparar(request, central, yo);

        Set<String> marcables = (Set<String>) request.getAttribute("marcables");
        List<DTRegistro> primeroLosMarcables = new ArrayList<>();
        List<DTRegistro> elResto = new ArrayList<>();
        for (DTRegistro r : (List<DTRegistro>) request.getAttribute("registrosCelular")) {
            (marcables.contains(r.getNombreEdicion()) ? primeroLosMarcables : elResto).add(r);
        }
        primeroLosMarcables.addAll(elResto);
        request.setAttribute("registrosCelular", primeroLosMarcables);
        // "soloPendientes" le dice a la pagina que es la pantalla de Registrar asistencia.
        request.setAttribute("soloPendientes", Boolean.TRUE);
        Paginas.forward(request, response, Paginas.CONSULTA_REGISTRO);
    }
}
