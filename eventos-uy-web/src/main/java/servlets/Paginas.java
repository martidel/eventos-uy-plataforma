package servlets;

import java.io.IOException;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Donde esta cada JSP y las dos formas de pasarle el control.
 *
 * Las JSP viven bajo WEB-INF a proposito: lo que esta ahi adentro NO se puede
 * pedir por URL. Se llega a una pagina solo pasando por su servlet, que es lo
 * que garantiza que nadie se saltee los controles.
 */
public final class Paginas {

    public static final String EVENTOS = "/WEB-INF/jsp/eventos/listar.jsp";
    public static final String EVENTO = "/WEB-INF/jsp/eventos/consultar.jsp";
    public static final String ALTA_EVENTO = "/WEB-INF/jsp/eventos/alta.jsp";
    public static final String EVENTOS_FINALIZABLES = "/WEB-INF/jsp/eventos/finalizables.jsp";
    public static final String EDICION = "/WEB-INF/jsp/ediciones/consultar.jsp";
    public static final String ALTA_EDICION = "/WEB-INF/jsp/ediciones/alta.jsp";
    public static final String EDICIONES_ARCHIVABLES = "/WEB-INF/jsp/ediciones/archivables.jsp";
    public static final String LOGIN = "/WEB-INF/jsp/sesion/login.jsp";
    public static final String REGISTRO = "/WEB-INF/jsp/sesion/registro.jsp";
    public static final String USUARIOS = "/WEB-INF/jsp/usuarios/listar.jsp";
    public static final String PERFIL = "/WEB-INF/jsp/usuarios/perfil.jsp";
    public static final String PERFIL_EDITAR = "/WEB-INF/jsp/usuarios/editar.jsp";
    public static final String PATROCINIO_ALTA = "/WEB-INF/jsp/patrocinios/alta.jsp";
    public static final String PATROCINIO = "/WEB-INF/jsp/patrocinios/consultar.jsp";
    public static final String CONSULTA_REGISTRO = "/WEB-INF/jsp/registros/consultar.jsp";
    public static final String REGISTRO_ALTA = "/WEB-INF/jsp/registros/alta.jsp";
    public static final String ALTA_TIPO_REGISTRO = "/WEB-INF/jsp/tipos-registro/alta.jsp";
    public static final String CONSULTA_TIPO_REGISTRO = "/WEB-INF/jsp/tipos-registro/consultar.jsp";
    public static final String ALTA_INSTITUCION = "/WEB-INF/jsp/instituciones/alta.jsp";
    public static final String BUSQUEDA = "/WEB-INF/jsp/busqueda/resultados.jsp";
    public static final String NO_ENCONTRADA = "/WEB-INF/jsp/error/404.jsp";

    /**
     * Sitio para celular (letra, 7.3): la version de cada pagina para pantallas
     * chicas. Los servlets son los mismos que los de escritorio; forward() usa
     * esta version cuando el pedido llego por una ruta /movil/...
     */
    private static final Map<String, String> PARA_CELULAR = Map.of(
            LOGIN, "/WEB-INF/jsp/movil/login.jsp",
            EVENTOS, "/WEB-INF/jsp/movil/eventos.jsp",
            EVENTO, "/WEB-INF/jsp/movil/evento.jsp",
            EDICION, "/WEB-INF/jsp/movil/edicion.jsp",
            CONSULTA_REGISTRO, "/WEB-INF/jsp/movil/registros.jsp",
            NO_ENCONTRADA, "/WEB-INF/jsp/movil/no-encontrada.jsp");

    private Paginas() {
    }

    /** true si el pedido llego por el sitio para celular (/movil, /movil/...). */
    public static boolean esCelular(HttpServletRequest request) {
        return request.getServletPath().startsWith("/movil");
    }

    /**
     * En el celular solo entran asistentes con sesion (letra, 5 y 6.3). Si el
     * pedido llego por /movil y no hay un asistente, lo manda al inicio de
     * sesion del celular y devuelve true: el servlet ya no tiene que hacer nada.
     */
    public static boolean celularSinAsistente(HttpServletRequest request,
                                              HttpServletResponse response) throws IOException {
        if (esCelular(request) && !SesionWeb.esAsistente(request)) {
            redirect(request, response, "/movil");
            return true;
        }
        return false;
    }

    /**
     * La direccion del navegador NO cambia. Es para volver a mostrar un
     * formulario con su error y los datos que la persona ya habia escrito.
     */
    public static void forward(HttpServletRequest request, HttpServletResponse response,
                               String jsp) throws ServletException, IOException {
        String destino = esCelular(request) ? PARA_CELULAR.getOrDefault(jsp, jsp) : jsp;
        request.getRequestDispatcher(destino).forward(request, response);
    }

    /**
     * La direccion SI cambia. Es para despues de un POST que guardo algo: asi
     * recargar con F5 no vuelve a enviar el formulario y no se duplica el alta.
     */
    public static void redirect(HttpServletRequest request, HttpServletResponse response,
                                String ruta) throws IOException {
        response.sendRedirect(request.getContextPath() + ruta);
    }

    /**
     * Hay sesion, pero a esta persona no le corresponde la pantalla.
     *
     * No es lo mismo que mandarla a iniciar sesion: ya inicio sesion, y
     * volver a pedirsela la deja girando en el aire (si ya hay sesion,
     * /iniciar-sesion la rebota a la cartelera sin decirle nada).
     */
    public static void prohibida(HttpServletRequest request, HttpServletResponse response,
                                 String mensaje) throws ServletException, IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        request.setAttribute("titulo", "No tenés permiso para entrar acá");
        request.setAttribute("mensaje", mensaje);
        forward(request, response, NO_ENCONTRADA);
    }

    public static void noEncontrada(HttpServletRequest request, HttpServletResponse response,
                                    String mensaje) throws ServletException, IOException {
        response.setStatus(HttpServletResponse.SC_NOT_FOUND);
        request.setAttribute("mensaje", mensaje);
        forward(request, response, NO_ENCONTRADA);
    }
}
