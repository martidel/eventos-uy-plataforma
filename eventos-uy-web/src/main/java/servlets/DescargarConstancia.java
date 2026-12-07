package servlets;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import servicios.ReglaNegocioException_Exception;

/**
 * Descarga de la constancia de asistencia en PDF (letra, 6.2 y 7.5):
 *
 *   /registro/constancia?edicion=JIAP%202026
 *
 * Solo con sesion iniciada y siempre es la constancia de quien la pide, nunca la de otro
 * nickname que venga en la direccion. El Central la entrega si esa persona esta registrada y
 * ya marco su asistencia; si no, se muestra su mensaje. El PDF se arma en el momento, viaja
 * como byte[] y este servlet solo lo entrega (application/pdf), sin guardar nada en disco.
 */
@WebServlet("/registro/constancia")
public class DescargarConstancia extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String yo = SesionWeb.solicitante(request);
        if (yo == null) {
            Paginas.redirect(request, response, "/iniciar-sesion");
            return;
        }

        String edicion = request.getParameter("edicion");
        if (edicion == null || edicion.isBlank()) {
            Paginas.noEncontrada(request, response, "Falta la edición de la constancia.");
            return;
        }

        byte[] pdf;
        try {
            pdf = ClienteCentral.servicio().obtenerConstanciaAsistencia(yo, edicion.trim());
        } catch (ReglaNegocioException_Exception error) {
            Paginas.noEncontrada(request, response, error.getMessage());
            return;
        }

        // La letra (7.5): "se descarga con el tipo application/pdf". FiltroUtf8 le
        // pone UTF-8 a todas las respuestas, y un PDF no es texto: sin sacarlo,
        // el tipo saldria "application/pdf;charset=UTF-8".
        response.setCharacterEncoding((String) null);
        response.setContentType("application/pdf");
        response.setContentLength(pdf.length);
        // Es un documento personal: que ningun navegador ni intermediario lo guarde.
        response.setHeader("Cache-Control", "private, no-store");
        response.setHeader("Content-Disposition", disposicion(edicion.trim()));
        response.getOutputStream().write(pdf);
    }

    /**
     * El nombre del archivo que propone el navegador: "constancia-JIAP-2026.pdf".
     * Lleva dos formas porque los nombres de edicion tienen tildes y espacios, y no
     * todos los navegadores entienden las dos: una solo con letras sin tilde
     * (filename) y la completa en UTF-8 (filename*).
     */
    static String disposicion(String edicion) {
        String sinTildes = Normalizer.normalize(edicion, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .replaceAll("[^A-Za-z0-9]+", "-")
                .replaceAll("^-+|-+$", "");
        if (sinTildes.isEmpty()) {
            sinTildes = "edicion";
        }
        String completo = URLEncoder.encode("constancia-" + edicion, StandardCharsets.UTF_8)
                .replace("+", "%20");
        return "attachment; filename=\"constancia-" + sinTildes + ".pdf\"; filename*=UTF-8''"
                + completo + ".pdf";
    }
}
