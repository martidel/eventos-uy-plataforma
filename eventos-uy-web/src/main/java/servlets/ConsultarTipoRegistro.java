package servlets;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import servicios.DTTipoRegistro;
import servicios.ReglaNegocioException_Exception;

/**
 * Consulta de Tipo de Registro (CU 11).
 *
 * La URL identifica al tipo con la clave compuesta que usa el modelo:
 * /tipo-registro?edicion=Nombre+edicion&nombre=General.
 */
@WebServlet("/tipo-registro")
public class ConsultarTipoRegistro extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String nombreEdicion = request.getParameter("edicion");
        String nombreTipo = request.getParameter("nombre");

        // Quien pregunta decide que puede ver: una edicion que todavia no esta
        // Aceptada la ve solo su organizador, igual que en los patrocinios.
        String solicitante = SesionWeb.solicitante(request);

        try {
            DTTipoRegistro tipo = ClienteCentral.servicio().consultarTipoRegistro(
                    nombreEdicion, nombreTipo, solicitante);
            request.setAttribute("tipo", tipo);
            request.setAttribute("edicion", nombreEdicion);
            Paginas.forward(request, response, Paginas.CONSULTA_TIPO_REGISTRO);
        } catch (ReglaNegocioException_Exception error) {
            Paginas.noEncontrada(request, response, error.getMessage());
        }
    }
}
