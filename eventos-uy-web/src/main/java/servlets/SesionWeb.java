package servlets;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import servicios.DTUsuario;
import servicios.TipoUsuario;

/**
 * La sesion del sitio. Guarda el DT de quien entro, nunca una entidad, y vive en el servidor
 * (letra, 7.4), no en el navegador.
 *
 * El usuario se guarda tal como llega por el servicio web (servicios.DTUsuario, que en
 * realidad es un DTAsistente o un DTOrganizador). Como esas clases solo traen datos, el rol
 * se consulta con {@link #esAsistente} y {@link #esOrganizador}, que leen su "tipo".
 */
public final class SesionWeb {

    public static final String ATRIBUTO = "usuario";

    private SesionWeb() {
    }

    /** Quien tiene la sesion iniciada, como llego del servicio web, o null si es un visitante. */
    public static DTUsuario usuario(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion == null) {
            return null;
        }
        Object valor = sesion.getAttribute(ATRIBUTO);
        return (valor instanceof DTUsuario dt) ? dt : null;
    }

    /** El nickname de quien pregunta, o null: es el "solicitante" del contrato. */
    public static String solicitante(HttpServletRequest request) {
        DTUsuario dt = usuario(request);
        return dt == null ? null : dt.getNickname();
    }

    /** Si hay sesion y es de un asistente. */
    public static boolean esAsistente(HttpServletRequest request) {
        DTUsuario dt = usuario(request);
        return dt != null && dt.getTipo() == TipoUsuario.ASISTENTE;
    }

    /** Si hay sesion y es de un organizador. */
    public static boolean esOrganizador(HttpServletRequest request) {
        DTUsuario dt = usuario(request);
        return dt != null && dt.getTipo() == TipoUsuario.ORGANIZADOR;
    }

    public static void iniciar(HttpServletRequest request, DTUsuario usuario) {
        // Al entrar se cambia el identificador de la sesion: el que tenia el visitante
        // antes de iniciarla deja de servir (evita la fijacion de sesion).
        if (request.getSession(false) != null) {
            request.changeSessionId();
        }
        request.getSession(true).setAttribute(ATRIBUTO, usuario);
    }

    public static void cerrar(HttpServletRequest request) {
        HttpSession sesion = request.getSession(false);
        if (sesion != null) {
            sesion.invalidate();
        }
    }
}
