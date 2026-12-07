package servlets;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import servicios.DTAsistente;
import servicios.DTFecha;
import servicios.DTImagen;
import servicios.DTOrganizador;
import servicios.DTUsuario;
import servicios.Publicador;
import servicios.ReglaNegocioException_Exception;
import servicios.TipoUsuario;

/**
 * Alta de Usuario (CU 3) desde el sitio.
 *
 * El formulario lleva un archivo y viaja como multipart/form-data: hace falta
 * @MultipartConfig, sin el cual getParameter() devuelve null hasta para los campos de texto.
 *
 * El alta la hace el Central por el servicio web. Los DT del paquete "servicios" se crean
 * vacios y se completan con setters (wsimport no genera los constructores con datos de
 * "logica"); la imagen viaja como byte[].
 */
@WebServlet("/registrarse")
@MultipartConfig(
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 6 * 1024 * 1024
)
public class Registrarse extends HttpServlet {

    private static final String TITULO = "Alta de usuario";

    private static final String[] CAMPOS = {"nick", "nombre", "correo", "apellido", "fnac",
            "inst", "desc", "web"};

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (SesionWeb.usuario(request) != null) {
            Paginas.redirect(request, response, "/eventos");
            return;
        }
        mostrarFormulario(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Tomcat arma las partes del multipart la primera vez que se pide un
        // parametro, y si el archivo pasa el maximo tira una excepcion ahi
        // mismo. Se la provoca aca a proposito para poder avisar con un
        // mensaje en vez de que salga la pagina de error 500.
        try {
            request.getParts();
        } catch (IllegalStateException grande) {
            request.setAttribute("error",
                    "La imagen es demasiado grande. El maximo son 5 MB.");
            mostrarFormulario(request, response);
            return;
        }

        String tipoElegido = texto(request, "tipo");
        boolean organizador = "organizador".equals(tipoElegido);

        // Que una fecha tenga forma de fecha es formato, no una regla de
        // negocio: se revisa aca, antes de mandar nada al Servidor Central.
        DTFecha nacimiento = null;
        if (!organizador) {
            try {
                nacimiento = fecha(request.getParameter("fnac"));
            } catch (DateTimeParseException e) {
                volverConError(request, response, tipoElegido, "La fecha de nacimiento no es valida.");
                return;
            }
        }

        // Mismo criterio que las demas altas del sitio: solo JPEG, PNG o WebP.
        if (!imagenPermitida(request)) {
            volverConError(request, response, tipoElegido, "Solo se permiten imágenes JPEG, PNG o WebP.");
            return;
        }

        Publicador central = ClienteCentral.servicio();
        try {
            DTUsuario datos = organizador
                    ? organizador(request)
                    : asistente(request, nacimiento);

            central.altaUsuario(
                    datos,
                    organizador ? TipoUsuario.ORGANIZADOR : TipoUsuario.ASISTENTE,
                    request.getParameter("pass"),
                    request.getParameter("pass2"),
                    organizador ? null : texto(request, "inst"),
                    imagen(request));

            // La cuenta quedo creada: se inicia la sesion sola, asi la persona
            // no tiene que escribir de nuevo lo que acaba de escribir.
            // El redirect es por lo mismo que en el login: que F5 no repita el alta.
            SesionWeb.iniciar(request, central.iniciarSesion(
                    texto(request, "nick"), request.getParameter("pass")));
            Paginas.redirect(request, response, "/eventos");

        } catch (ReglaNegocioException_Exception error) {
            volverConError(request, response, tipoElegido, error.getMessage());
        }
    }

    private static DTOrganizador organizador(HttpServletRequest request) {
        DTOrganizador dt = new DTOrganizador();
        datosComunes(dt, request, TipoUsuario.ORGANIZADOR);
        dt.setDescripcion(texto(request, "desc"));
        dt.setSitioWeb(texto(request, "web"));
        return dt;
    }

    private static DTAsistente asistente(HttpServletRequest request, DTFecha nacimiento) {
        DTAsistente dt = new DTAsistente();
        datosComunes(dt, request, TipoUsuario.ASISTENTE);
        dt.setApellido(texto(request, "apellido"));
        dt.setFechaNacimiento(nacimiento);
        // La institucion viaja aparte, como parametro de altaUsuario.
        return dt;
    }

    private static void datosComunes(DTUsuario dt, HttpServletRequest request, TipoUsuario tipo) {
        dt.setNickname(texto(request, "nick"));
        dt.setNombre(texto(request, "nombre"));
        dt.setCorreo(texto(request, "correo"));
        dt.setTipo(tipo);
    }

    /** Vuelve al formulario con el mensaje y todo lo escrito, menos las contrasenas. */
    private void volverConError(HttpServletRequest request, HttpServletResponse response,
                                String tipoElegido, String mensaje)
            throws ServletException, IOException {
        request.setAttribute("error", mensaje);
        request.setAttribute("tipo", tipoElegido);
        for (String campo : CAMPOS) {
            request.setAttribute(campo, texto(request, campo));
        }
        mostrarFormulario(request, response);
    }

    /** El formulario, con la lista de instituciones para el desplegable. */
    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<String> instituciones = new ArrayList<>(ClienteCentral.servicio().listarNombresInstituciones());
        instituciones.sort(String.CASE_INSENSITIVE_ORDER);
        request.setAttribute("instituciones", instituciones);
        request.setAttribute("titulo", TITULO);
        Paginas.forward(request, response, Paginas.REGISTRO);
    }

    /** Un parametro de texto, nunca null, sin los espacios de los costados. */
    private static String texto(HttpServletRequest request, String nombre) {
        String valor = request.getParameter(nombre);
        return valor == null ? "" : valor.trim();
    }

    /** La fecha que manda &lt;input type="date"&gt;, que siempre viene aaaa-mm-dd; null si esta vacia. */
    private static DTFecha fecha(String valor) {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        LocalDate dia = LocalDate.parse(valor);
        DTFecha dt = new DTFecha();
        dt.setDia(dia.getDayOfMonth());
        dt.setMes(dia.getMonthValue());
        dt.setAnio(dia.getYear());
        return dt;
    }

    /** Si no eligieron imagen, o si es JPEG, PNG o WebP. */
    private static boolean imagenPermitida(HttpServletRequest request)
            throws ServletException, IOException {
        Part parte = request.getPart("imagen");
        return parte == null || parte.getSize() == 0
                || Set.of("image/jpeg", "image/png", "image/webp").contains(parte.getContentType());
    }

    /** La imagen del formulario, o null si no eligieron ninguna. */
    private static DTImagen imagen(HttpServletRequest request)
            throws ServletException, IOException {

        Part parte = request.getPart("imagen");
        if (parte == null || parte.getSize() == 0) {
            return null;
        }
        try (var entrada = parte.getInputStream()) {
            DTImagen dt = new DTImagen();
            dt.setContenido(entrada.readAllBytes());
            dt.setTipo(parte.getContentType());
            return dt;
        }
    }
}
