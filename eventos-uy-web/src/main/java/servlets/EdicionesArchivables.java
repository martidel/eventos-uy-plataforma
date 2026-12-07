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
import servicios.DTEdicionEvento;
import servicios.ReglaNegocioException_Exception;

/** Lista las ediciones aceptadas y terminadas que el organizador puede archivar. */
@WebServlet("/ediciones/archivables")
public class EdicionesArchivables extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String solicitante = SesionWeb.solicitante(request);
        if (solicitante == null) {
            Paginas.redirect(request, response, "/iniciar-sesion");
            return;
        }

        try {
            List<DTEdicionEvento> ediciones =
                    new ArrayList<>(ClienteCentral.servicio().listarEdicionesArchivables(solicitante));
            ediciones.sort(Comparator.comparingInt((DTEdicionEvento e) -> e.getFechaFin().getAnio())
                    .thenComparingInt(e -> e.getFechaFin().getMes())
                    .thenComparingInt(e -> e.getFechaFin().getDia())
                    .reversed()
                    .thenComparing(DTEdicionEvento::getNombre, String.CASE_INSENSITIVE_ORDER));
            request.setAttribute("ediciones", ediciones);
            if (request.getParameter("archivada") != null) {
                request.setAttribute("aviso", "La edición fue archivada.");
            }
            if (request.getParameter("error") != null) {
                request.setAttribute("error", request.getParameter("error"));
            }
            Paginas.forward(request, response, Paginas.EDICIONES_ARCHIVABLES);
        } catch (ReglaNegocioException_Exception error) {
            Paginas.prohibida(request, response, error.getMessage());
        }
    }
}
