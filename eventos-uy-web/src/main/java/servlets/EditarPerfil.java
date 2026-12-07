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
 * Modificar Datos de Usuario (CU 5).
 *
 * Solo se puede editar el perfil propio, y no lo decide este servlet: le pasa al Central el
 * nickname de quien tiene la sesion y el Central rechaza tocar los datos de otra persona.
 * Los datos viajan como un DTAsistente o un DTOrganizador (el Central lo sabe por el tipo que
 * viaja en el XML), asi que hay que mandar el que corresponde.
 */
@WebServlet("/perfil/editar")
@MultipartConfig(
        maxFileSize = 5 * 1024 * 1024,
        maxRequestSize = 6 * 1024 * 1024
)
public class EditarPerfil extends HttpServlet {

    private static final String TITULO = "Editar perfil";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (SesionWeb.usuario(request) == null) {
            Paginas.redirect(request, response, "/iniciar-sesion");
            return;
        }
        mostrarFormulario(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        DTUsuario sesion = SesionWeb.usuario(request);
        if (sesion == null) {
            Paginas.redirect(request, response, "/iniciar-sesion");
            return;
        }

        // Igual que en el alta: se provoca aca el armado del multipart para
        // poder avisar del tamaño en vez de que salga la pagina de error.
        try {
            request.getParts();
        } catch (IllegalStateException grande) {
            request.setAttribute("error",
                    "La imagen es demasiado grande. El maximo son 5 MB.");
            mostrarFormulario(request, response);
            return;
        }

        String nickname = sesion.getNickname();
        Publicador central = ClienteCentral.servicio();

        try {
            DTUsuario datos;
            if (sesion.getTipo() == TipoUsuario.ORGANIZADOR) {
                DTOrganizador organizador = new DTOrganizador();
                organizador.setDescripcion(texto(request, "desc"));
                organizador.setSitioWeb(texto(request, "web"));
                datos = organizador;
            } else {
                DTAsistente asistente = new DTAsistente();
                asistente.setApellido(texto(request, "apellido"));
                asistente.setFechaNacimiento(fecha(request.getParameter("fnac")));
                asistente.setInstitucion(texto(request, "inst"));
                datos = asistente;
            }
            datos.setNickname(nickname);
            datos.setNombre(texto(request, "nombre"));
            datos.setCorreo(sesion.getCorreo());
            datos.setTipo(sesion.getTipo());

            central.modificarUsuario(nickname, datos,
                    request.getParameter("pass"),
                    request.getParameter("pass2"),
                    imagen(request));

            // La sesion guarda el DT de cuando se inicio sesion: si no se
            // reemplaza, el cabezal sigue mostrando el nombre viejo hasta que
            // la persona vuelva a entrar.
            SesionWeb.iniciar(request, central.consultarUsuario(nickname, nickname));

            Paginas.redirect(request, response, "/perfil?guardado=1");

        } catch (ReglaNegocioException_Exception | DatoInvalido error) {
            request.setAttribute("error", error.getMessage());
            // Vuelve lo que se habia escrito, menos las dos contrasenas.
            for (String campo : new String[]{"nombre", "apellido", "fnac",
                    "inst", "desc", "web"}) {
                request.setAttribute(campo, texto(request, campo));
            }
            mostrarFormulario(request, response);
        }
    }

    /** El formulario, con los datos actuales y la lista de instituciones. */
    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String nickname = SesionWeb.solicitante(request);
        Publicador central = ClienteCentral.servicio();
        try {
            // Se releen los datos en vez de usar los de la sesion: si la
            // persona los cambio desde la Estacion de Trabajo, el formulario
            // tiene que mostrar lo que hay en la base ahora.
            request.setAttribute("perfil", central.consultarUsuario(nickname, nickname));

            List<String> instituciones = new ArrayList<>(central.listarNombresInstituciones());
            instituciones.sort(String.CASE_INSENSITIVE_ORDER);
            request.setAttribute("instituciones", instituciones);
            request.setAttribute("titulo", TITULO);

            Paginas.forward(request, response, Paginas.PERFIL_EDITAR);

        } catch (ReglaNegocioException_Exception noExiste) {
            // El usuario de la sesion ya no esta en la base: la sesion quedo
            // vieja, asi que se cierra y se vuelve a empezar.
            SesionWeb.cerrar(request);
            Paginas.redirect(request, response, "/iniciar-sesion");
        }
    }

    private static String texto(HttpServletRequest request, String nombre) {
        String valor = request.getParameter(nombre);
        return valor == null ? "" : valor.trim();
    }

    private static DTFecha fecha(String valor) throws DatoInvalido {
        if (valor == null || valor.isBlank()) {
            return null;
        }
        try {
            LocalDate dia = LocalDate.parse(valor.trim());
            DTFecha fecha = new DTFecha();
            fecha.setDia(dia.getDayOfMonth());
            fecha.setMes(dia.getMonthValue());
            fecha.setAnio(dia.getYear());
            return fecha;
        } catch (DateTimeParseException e) {
            throw new DatoInvalido("La fecha de nacimiento no es valida.");
        }
    }

    /** Mismo criterio que las demas altas del sitio: JPEG, PNG o WebP. */
    private static DTImagen imagen(HttpServletRequest request)
            throws ServletException, IOException, DatoInvalido {

        Part parte = request.getPart("imagen");
        if (parte == null || parte.getSize() == 0) {
            return null;
        }
        if (!Set.of("image/jpeg", "image/png", "image/webp").contains(parte.getContentType())) {
            throw new DatoInvalido("Solo se permiten imágenes JPEG, PNG o WebP.");
        }
        try (var entrada = parte.getInputStream()) {
            DTImagen imagen = new DTImagen();
            imagen.setContenido(entrada.readAllBytes());
            imagen.setTipo(parte.getContentType());
            return imagen;
        }
    }

    /**
     * Un dato del formulario que no se puede ni mandar al Central (una fecha
     * mal escrita). Se muestra igual que un error de negocio.
     */
    private static final class DatoInvalido extends Exception {
        DatoInvalido(String mensaje) {
            super(mensaje);
        }
    }
}
