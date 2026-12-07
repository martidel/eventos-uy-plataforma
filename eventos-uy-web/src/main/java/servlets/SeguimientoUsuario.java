package servlets;

import java.io.IOException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import servicios.ReglaNegocioException_Exception;

/**
 * Accion POST para seguir o dejar de seguir a otra persona, desde su perfil o
 * desde la lista de usuarios (volver=usuarios). La regla vive en el Central:
 * este servlet solo identifica a quien tiene la sesion, reenvia los dos
 * nicknames y vuelve a la pagina de donde vino.
 */
@WebServlet("/perfil/seguimiento")
public class SeguimientoUsuario extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        String solicitante = SesionWeb.solicitante(request);
        if (solicitante == null) {
            Paginas.redirect(request, response, "/iniciar-sesion");
            return;
        }

        String nickname = request.getParameter("nickname");
        if (nickname == null || nickname.isBlank()) {
            Paginas.redirect(request, response, "/usuarios");
            return;
        }
        nickname = nickname.trim();

        try {
            if ("dejar".equals(request.getParameter("accion"))) {
                ClienteCentral.servicio().dejarDeSeguirUsuario(solicitante, nickname);
            } else if ("seguir".equals(request.getParameter("accion"))) {
                ClienteCentral.servicio().seguirUsuario(solicitante, nickname);
            } else {
                volverAlPerfil(request, response, nickname, "La acción de seguimiento no es válida.");
                return;
            }
            if (desdeLaLista(request)) {
                Paginas.redirect(request, response, "/usuarios?seguimiento=1");
            } else {
                Paginas.redirect(request, response,
                        "/perfil?nickname=" + Texto.paraUrl(nickname) + "&seguimiento=1");
            }
        } catch (ReglaNegocioException_Exception error) {
            if (desdeLaLista(request)) {
                Paginas.redirect(request, response,
                        "/usuarios?error=" + Texto.paraUrl(error.getMessage()));
            } else {
                volverAlPerfil(request, response, nickname, error.getMessage());
            }
        }
    }

    /**
     * La letra (6.2): el caso de uso "se activa desde los listados de usuarios
     * o desde el perfil de un usuario". Si vino de la lista, se vuelve a la lista.
     */
    private static boolean desdeLaLista(HttpServletRequest request) {
        return "usuarios".equals(request.getParameter("volver"));
    }

    private static void volverAlPerfil(HttpServletRequest request, HttpServletResponse response,
                                       String nickname, String error) throws IOException {
        Paginas.redirect(request, response, "/perfil?nickname=" + Texto.paraUrl(nickname)
                + "&error=" + Texto.paraUrl(error));
    }
}
