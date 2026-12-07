package servlets;

import java.io.IOException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import servicios.ReglaNegocioException_Exception;

/**
 * POST que archiva una edición elegida en el listado de archivables, o desde
 * la consulta de la edicion (Figura 4 de la letra). Con desde=edicion vuelve a
 * la edicion, que su organizador sigue viendo, ahora Archivada.
 */
@WebServlet("/edicion/archivar")
public class ArchivarEdicion extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String solicitante = SesionWeb.solicitante(request);
        if (solicitante == null) {
            Paginas.redirect(request, response, "/iniciar-sesion");
            return;
        }

        String nombre = request.getParameter("nombre");
        if (nombre == null || nombre.isBlank()) {
            Paginas.redirect(request, response, "/ediciones/archivables");
            return;
        }

        try {
            ClienteCentral.servicio().archivarEdicion(solicitante, nombre.trim());
            if ("edicion".equals(request.getParameter("desde"))) {
                Paginas.redirect(request, response,
                        "/edicion?nombre=" + Texto.paraUrl(nombre.trim()) + "&archivada=1");
            } else {
                Paginas.redirect(request, response, "/ediciones/archivables?archivada=1");
            }
        } catch (ReglaNegocioException_Exception error) {
            Paginas.redirect(request, response, "/ediciones/archivables?error="
                    + Texto.paraUrl(error.getMessage()));
        }
    }
}
