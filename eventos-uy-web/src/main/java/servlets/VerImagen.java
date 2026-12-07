package servlets;

import java.io.IOException;
import java.util.Locale;
import java.util.Set;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import servicios.DTImagen;
import servicios.Publicador;
import servicios.ReglaNegocioException_Exception;

/**
 * Entrega la imagen de un usuario, evento, edicion o institucion:
 *
 *   /imagen?tipoEntidad=evento&amp;clave=JIAP
 *
 * Las imagenes no vienen dentro de los listados: cada pagina dice si algo tiene imagen y el
 * navegador las pide una por una a este servlet. Los bytes llegan del Central por el servicio
 * web (en Base64 dentro del XML) y se escriben tal cual en la respuesta, con su tipo.
 */
@WebServlet("/imagen")
public class VerImagen extends HttpServlet {

    private static final Set<String> TIPOS = Set.of("usuario", "evento", "edicion", "institucion");

    /** Los unicos tipos que se entregan: los mismos que acepta el Servidor Central. */
    private static final Set<String> TIPOS_DE_IMAGEN =
            Set.of("image/jpeg", "image/png", "image/webp", "image/gif");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String tipoEntidad = request.getParameter("tipoEntidad");
        String clave = request.getParameter("clave");

        if (tipoEntidad == null || clave == null || clave.isBlank() || !TIPOS.contains(tipoEntidad)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        DTImagen imagen;
        try {
            imagen = buscarImagen(ClienteCentral.servicio(), tipoEntidad, clave);
        } catch (ReglaNegocioException_Exception e) {
            // No existe lo que se pide: para el navegador es una imagen que no esta.
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        if (imagen == null || imagen.getContenido() == null || imagen.getContenido().length == 0) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // Solo se entregan imagenes. Un tipo como text/html haria que el navegador abra
        // el archivo como una pagina del sitio; nosniff evita que adivine otro tipo.
        String tipo = imagen.getTipo() == null ? "" : imagen.getTipo().trim().toLowerCase(Locale.ROOT);
        if (!TIPOS_DE_IMAGEN.contains(tipo)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        response.setHeader("X-Content-Type-Options", "nosniff");
        response.setContentType(tipo);
        response.setContentLength(imagen.getContenido().length);
        response.getOutputStream().write(imagen.getContenido());
    }

    private static DTImagen buscarImagen(Publicador central, String tipoEntidad, String clave)
            throws ReglaNegocioException_Exception {
        return switch (tipoEntidad) {
            case "usuario" -> central.obtenerImagenUsuario(clave);
            case "evento" -> central.obtenerImagenEvento(clave);
            case "edicion" -> central.obtenerImagenEdicion(clave);
            default -> central.obtenerImagenInstitucion(clave);
        };
    }
}
