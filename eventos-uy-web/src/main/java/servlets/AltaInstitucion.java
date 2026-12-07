package servlets;

import java.io.IOException;
import java.util.Set;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import servicios.DTImagen;
import servicios.ReglaNegocioException_Exception;
import servicios.TipoUsuario;

/**
 * Alta de Institucion (CU 14), exclusiva para organizadores autenticados.
 *
 * Laboratorio 3: la institucion se crea en el Servidor Central, por el
 * servicio web. Las reglas (nombre unico, datos obligatorios) las aplica el
 * Central; si dice que no, el error llega como ReglaNegocioException_Exception
 * con su mensaje y se muestra en el formulario.
 */
@WebServlet("/institucion/alta")
@MultipartConfig(
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 6 * 1024 * 1024
)
public class AltaInstitucion extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!exigirOrganizador(request, response)) {
            return;
        }
        mostrarFormulario(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (!exigirOrganizador(request, response)) {
            return;
        }

        try {
            // Fuerza la lectura del multipart para detectar un archivo que
            // excede el limite y mostrar un mensaje entendible.
            request.getParts();
            String nombre = texto(request, "nombre");
            ClienteCentral.servicio().altaInstitucion(SesionWeb.solicitante(request), nombre,
                    texto(request, "descripcion"), texto(request, "sitioWeb"), imagen(request));
            Paginas.redirect(request, response, "/institucion/alta?creada="
                    + Texto.paraUrl(nombre));
        } catch (ReglaNegocioException_Exception | DatoInvalido error) {
            request.setAttribute("error", error.getMessage());
            conservarCampos(request);
            mostrarFormulario(request, response);
        } catch (IllegalStateException error) {
            request.setAttribute("error", "La imagen es demasiado grande. El maximo son 5 MB.");
            conservarCampos(request);
            mostrarFormulario(request, response);
        }
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        Paginas.forward(request, response, Paginas.ALTA_INSTITUCION);
    }

    /**
     * true cuando la persona puede seguir. Si no, esta respuesta ya quedo
     * contestada: sin sesion se la manda a iniciarla, y con sesion pero sin
     * ser organizador se le dice por que no.
     *
     * Antes los dos casos iban a /iniciar-sesion, y como esa pantalla rebota
     * a la cartelera cuando ya hay sesion, un asistente terminaba en la
     * cartelera sin entender que habia pasado.
     */
    private static boolean exigirOrganizador(HttpServletRequest request,
                                             HttpServletResponse response)
            throws ServletException, IOException {
        TipoUsuario rol = Roles.deLaSesion(request);
        if (rol == null) {
            Paginas.redirect(request, response, "/iniciar-sesion");
            return false;
        }
        if (rol != TipoUsuario.ORGANIZADOR) {
            Paginas.prohibida(request, response, "El alta de institución es para organizadores.");
            return false;
        }
        return true;
    }

    private static String texto(HttpServletRequest request, String campo) {
        String valor = request.getParameter(campo);
        return valor == null ? "" : valor.trim();
    }

    private static void conservarCampos(HttpServletRequest request) {
        for (String campo : new String[]{"nombre", "descripcion", "sitioWeb"}) {
            request.setAttribute(campo, texto(request, campo));
        }
    }

    /** Mismo criterio que el resto de las altas del sitio: JPEG, PNG o WebP, hasta 5 MB. */
    private static DTImagen imagen(HttpServletRequest request)
            throws IOException, ServletException, DatoInvalido {
        Part parte = request.getPart("imagen");
        if (parte == null || parte.getSize() == 0) {
            return null;
        }
        String tipo = parte.getContentType();
        if (tipo == null || !Set.of("image/jpeg", "image/png", "image/webp").contains(tipo)) {
            throw new DatoInvalido("Solo se permiten imagenes JPEG, PNG o WebP.");
        }
        try (var entrada = parte.getInputStream()) {
            DTImagen imagen = new DTImagen();
            imagen.setContenido(entrada.readAllBytes());
            imagen.setTipo(tipo);
            return imagen;
        }
    }

    /**
     * Un dato del formulario que no se puede ni mandar al Central (un archivo
     * que no es imagen). Se muestra igual que un error de negocio.
     */
    private static final class DatoInvalido extends Exception {
        DatoInvalido(String mensaje) {
            super(mensaje);
        }
    }
}
