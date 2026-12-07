package servlets;

import java.io.IOException;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import servicios.ReglaNegocioException_Exception;

/** POST del organizador para finalizar uno de sus propios eventos. */
@WebServlet("/evento/finalizar")
public class FinalizarEvento extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String solicitante = SesionWeb.solicitante(request);
        if (solicitante == null) {
            Paginas.redirect(request, response, "/iniciar-sesion");
            return;
        }

        String nombre = request.getParameter("nombre");
        if (nombre == null || nombre.isBlank()) {
            Paginas.redirect(request, response, "/eventos");
            return;
        }
        nombre = nombre.trim();

        try {
            ClienteCentral.servicio().finalizarEvento(solicitante, nombre);
            Paginas.redirect(request, response, "/eventos/finalizables?finalizado=1");
        } catch (ReglaNegocioException_Exception error) {
            Paginas.redirect(request, response,
                    "/eventos/finalizables?error="
                            + Texto.paraUrl(error.getMessage()));
        }
    }
}
