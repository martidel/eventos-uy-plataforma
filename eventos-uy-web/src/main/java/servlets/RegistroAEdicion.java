package servlets;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import servicios.DTAsistente;
import servicios.DTEdicionEvento;
import servicios.DTEvento;
import servicios.DTTipoRegistro;
import servicios.DTUsuario;
import servicios.EstadoEdicion;
import servicios.Publicador;
import servicios.ReglaNegocioException_Exception;
import servicios.TipoUsuario;

/**
 * Registro a Edicion de Evento (CU 12), en tres pasos que distingue la direccion:
 *
 *   /registro/alta                        elegir evento
 *   /registro/alta?evento=JIAP            elegir una edicion Aceptada
 *   /registro/alta?edicion=JIAP%202026    elegir el tipo y como se registra
 *
 * Solo se pueden elegir ediciones Aceptadas, y eso lo resuelve el Central: se usa
 * listarEdicionesAceptadas() y no listarEdicionesDeEvento(), que devuelve los tres estados
 * porque el administrador los ve desde la Estacion de Trabajo.
 */
@WebServlet("/registro/alta")
public class RegistroAEdicion extends HttpServlet {

    private static final String TITULO = "Registro a edición";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String yo = exigirAsistente(request, response);
        if (yo == null) {
            return;
        }
        mostrarPaso(request, response, yo);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String yo = exigirAsistente(request, response);
        if (yo == null) {
            return;
        }

        String nombreEdicion = texto(request, "edicion");
        String tipo = texto(request, "tipo");

        // El codigo solo viaja si eligieron registrarse con patrocinio. Si
        // se manda null, el Central hace el registro general y cobra el tipo.
        String codigo = "codigo".equals(texto(request, "modo"))
                ? texto(request, "codigo")
                : null;

        try {
            ClienteCentral.servicio().altaRegistro(yo, nombreEdicion, tipo, codigo);

            Paginas.redirect(request, response,
                    "/registro/alta?hecho=" + Texto.paraUrl(nombreEdicion));

        } catch (ReglaNegocioException_Exception error) {
            request.setAttribute("error", error.getMessage());
            // Vuelve lo elegido, asi la persona corrige en vez de empezar
            // de nuevo, que es lo que pide la letra: «el asistente puede
            // modificar la seleccion o cancelar».
            request.setAttribute("tipo", tipo);
            request.setAttribute("modo", texto(request, "modo"));
            request.setAttribute("codigo", texto(request, "codigo"));
            mostrarPaso(request, response, yo);
        }
    }

    /** Arma el paso que corresponde, segun lo que diga la direccion. */
    private void mostrarPaso(HttpServletRequest request, HttpServletResponse response,
                             String yo) throws ServletException, IOException {

        Publicador central = ClienteCentral.servicio();
        String nombreEdicion = texto(request, "edicion");
        String nombreEvento = texto(request, "evento");

        try {
            if (!nombreEdicion.isEmpty()) {
                // Paso 3: los tipos de registro de esa edicion.
                //
                // Antes se arma la pantalla hay que comprobar que la edicion
                // sea elegible. El Central rechaza el registro igual si no lo
                // es, pero ofrecer el formulario de algo que nunca va a poder
                // enviarse es un callejon sin salida.
                if (!esAceptada(central, nombreEdicion)) {
                    Paginas.noEncontrada(request, response, "La edición \""
                            + nombreEdicion + "\" no está aceptada: no admite registros.");
                    return;
                }

                List<DTTipoRegistro> tipos =
                        new ArrayList<>(central.listarTiposDeRegistro(nombreEdicion));
                tipos.sort(Comparator.comparing(DTTipoRegistro::getNombre,
                        String.CASE_INSENSITIVE_ORDER));

                request.setAttribute("edicion", nombreEdicion);
                request.setAttribute("tipos", tipos);

                // Un asistente sin institucion solo puede registrarse de
                // forma general (letra, CU 12): la pantalla ni le ofrece el
                // codigo. El Central lo rechaza igual si lo fuerza.
                DTUsuario perfil = central.consultarUsuario(yo, yo);
                String institucion = (perfil instanceof DTAsistente a)
                        ? a.getInstitucion() : null;
                request.setAttribute("institucion", institucion);

                request.setAttribute("paso", "datos");

            } else if (!nombreEvento.isEmpty()) {
                // Paso 2: solo las Aceptada. A una edicion Ingresada o
                // Rechazada no se puede uno registrar.
                List<DTEdicionEvento> ediciones =
                        new ArrayList<>(central.listarEdicionesAceptadas(nombreEvento));
                ediciones.sort(Comparator.comparing(DTEdicionEvento::getNombre,
                        String.CASE_INSENSITIVE_ORDER));

                request.setAttribute("evento", nombreEvento);
                request.setAttribute("ediciones", ediciones);
                request.setAttribute("paso", "edicion");

            } else {
                // Paso 1: todos los eventos.
                List<DTEvento> eventos = new ArrayList<>(central.listarEventos(null));
                eventos.sort(Comparator.comparing(DTEvento::getNombre,
                        String.CASE_INSENSITIVE_ORDER));

                request.setAttribute("eventos", eventos);
                request.setAttribute("paso", "evento");
            }

            String hecho = texto(request, "hecho");
            if (!hecho.isEmpty()) {
                request.setAttribute("aviso", "Quedaste registrado en " + hecho + ".");
            }

            request.setAttribute("titulo", TITULO);
            Paginas.forward(request, response, Paginas.REGISTRO_ALTA);

        } catch (ReglaNegocioException_Exception e) {
            Paginas.noEncontrada(request, response, e.getMessage());
        }
    }

    /**
     * Solo un asistente con sesion se registra a una edicion. Devuelve su
     * nickname, o null si no puede seguir (y en ese caso la respuesta ya quedo
     * contestada).
     */
    private String exigirAsistente(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        TipoUsuario rol = Roles.deLaSesion(request);
        if (rol == null) {
            Paginas.redirect(request, response, "/iniciar-sesion");
            return null;
        }
        if (rol != TipoUsuario.ASISTENTE) {
            Paginas.prohibida(request, response,
                    "El registro a una edición es para asistentes.");
            return null;
        }
        return SesionWeb.solicitante(request);
    }

    /**
     * true si la edicion existe y esta Aceptada, que son las unicas a las que
     * un asistente se puede registrar (letra, CU 12).
     *
     * Se consulta sin solicitante, o sea como la ve el publico: si no esta
     * publicada, el Central la esconde y eso ya responde que no es elegible.
     */
    private boolean esAceptada(Publicador central, String nombreEdicion) {
        try {
            return central.consultarEdicion(nombreEdicion, null).getEstado()
                    == EstadoEdicion.ACEPTADA;
        } catch (ReglaNegocioException_Exception noEsVisible) {
            return false;
        }
    }

    private static String texto(HttpServletRequest request, String nombre) {
        String valor = request.getParameter(nombre);
        return valor == null ? "" : valor.trim();
    }
}
