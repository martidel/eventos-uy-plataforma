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
import servicios.DTEvento;
import servicios.ReglaNegocioException_Exception;

/** Muestra solo los eventos activos creados por el organizador de la sesión. */
@WebServlet("/eventos/finalizables")
public class EventosFinalizables extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String solicitante = SesionWeb.solicitante(request);
        if (solicitante == null) {
            Paginas.redirect(request, response, "/iniciar-sesion");
            return;
        }

        try {
            List<DTEvento> eventos = new ArrayList<>(
                    ClienteCentral.servicio().listarEventosFinalizables(solicitante));
            eventos.sort(Comparator.comparing(DTEvento::getNombre, String.CASE_INSENSITIVE_ORDER));
            request.setAttribute("eventos", eventos);
            if (request.getParameter("finalizado") != null) {
                request.setAttribute("aviso", "El evento fue finalizado.");
            }
            if (request.getParameter("error") != null) {
                request.setAttribute("error", request.getParameter("error"));
            }
            Paginas.forward(request, response, Paginas.EVENTOS_FINALIZABLES);
        } catch (ReglaNegocioException_Exception error) {
            Paginas.prohibida(request, response, error.getMessage());
        }
    }
}
