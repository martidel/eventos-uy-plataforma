package servlets;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import servicios.DTEdicionEvento;
import servicios.DTRegistro;
import servicios.Publicador;
import servicios.ReglaNegocioException_Exception;
import servicios.TipoUsuario;

/**
 * Consulta de Registro (CU 13), solo con sesion iniciada:
 *
 *   /registro                                   asistente: sus registros; organizador: sus ediciones
 *   /registro?edicion=JIAP%202026               los registros de esa edicion (solo su organizador)
 *   /registro?edicion=JIAP%202026&asistente=x   el detalle de un registro (el asistente o el organizador)
 *
 * Un asistente tiene a lo sumo un registro por edicion, asi que edicion y asistente lo
 * identifican. Quien puede ver que lo decide el Central; si dice que no, se muestra su mensaje.
 */
@WebServlet({"/registro", "/movil/registros", "/movil/registro"})
public class ConsultarRegistro extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // 1. Los registros son privados: sin sesion, primero iniciar sesion.
        // En el celular (letra, 6.3) solo entran asistentes: /movil/registros es la
        // lista de los suyos y /movil/registro?edicion=X el detalle de uno.
        if (Paginas.celularSinAsistente(request, response)) {
            return;
        }

        TipoUsuario rol = Roles.deLaSesion(request);
        if (rol == null) {
            Paginas.redirect(request, response, "/iniciar-sesion");
            return;
        }
        boolean esAsistente = rol == TipoUsuario.ASISTENTE;
        Publicador central = ClienteCentral.servicio();
        String yo = SesionWeb.solicitante(request);
        String nombreEdicion = texto(request, "edicion");
        String asistente = texto(request, "asistente");

        // Un asistente solo puede ver el suyo: si no dice de quien, es el propio.
        if (!nombreEdicion.isEmpty() && asistente.isEmpty() && esAsistente) {
            asistente = yo;
        }

        try {
            if (nombreEdicion.isEmpty()) {
                // 2a. Sin edicion: el punto de partida segun quien es.
                if (esAsistente) {
                    request.setAttribute("registros",
                            ordenados(central.listarRegistrosDeAsistente(yo, yo),
                                    DTRegistro::getNombreEdicion));
                } else {
                    List<DTEdicionEvento> ediciones = new ArrayList<>(
                            central.listarEdicionesDeOrganizador(yo, yo));
                    ediciones.sort(Comparator.comparing(DTEdicionEvento::getNombre,
                            String.CASE_INSENSITIVE_ORDER));
                    request.setAttribute("ediciones", ediciones);
                }

            } else if (asistente.isEmpty()) {
                // 2b. Una edicion: todos sus registros (el Central exige que sea su organizador).
                request.setAttribute("registros",
                        ordenados(central.listarRegistrosDeEdicion(nombreEdicion, yo),
                                DTRegistro::getNickname));

            } else {
                // 2c. Una edicion y un asistente: el detalle de ese registro.
                request.setAttribute("registro",
                        central.consultarRegistro(nombreEdicion, asistente, yo));
                // La constancia es de quien asistio: el organizador ve si asistio,
                // pero el boton de descarga es solo para el dueno del registro.
                request.setAttribute("esMiRegistro", asistente.equals(yo));
            }

            // 3. Todo al request y a la vista.
            request.setAttribute("edicion", nombreEdicion);
            if (Paginas.esCelular(request)) {
                RegistrosCelular.preparar(request, central, yo);
            }
            Paginas.forward(request, response, Paginas.CONSULTA_REGISTRO);

        } catch (ReglaNegocioException_Exception e) {
            // No existe, o no le corresponde verlo: el Central no distingue, a proposito.
            Paginas.noEncontrada(request, response, e.getMessage());
        }
    }

    /** Las listas llegan sin un orden pensado para mostrarlas; se ordenan por la clave dada. */
    private static List<DTRegistro> ordenados(Collection<DTRegistro> registros,
                                              Function<DTRegistro, String> clave) {
        List<DTRegistro> lista = new ArrayList<>(registros);
        lista.sort(Comparator.comparing(clave, String.CASE_INSENSITIVE_ORDER));
        return lista;
    }

    private static String texto(HttpServletRequest request, String nombre) {
        String valor = request.getParameter(nombre);
        return valor == null ? "" : valor.trim();
    }
}
