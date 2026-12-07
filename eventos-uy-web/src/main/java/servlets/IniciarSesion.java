package servlets;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import servicios.DTUsuario;
import servicios.ReglaNegocioException_Exception;
import servicios.TipoUsuario;

/**
 * Inicio de Sesion (CU 1). Una misma direccion con dos comportamientos: doGet muestra el
 * formulario y doPost procesa lo que se escribio.
 *
 * La contrasena la verifica el Servidor Central por el servicio web; si no corresponde a un
 * usuario, contesta con un error de negocio (ReglaNegocioException_Exception).
 *
 * Tambien atiende el sitio para celular (letra, 6.3 y 7.3.1): /movil muestra este mismo
 * formulario con el diseno del celular, y desde ahi solo pueden entrar los asistentes.
 */
@WebServlet({"/iniciar-sesion", "/movil", "/movil/", "/movil/iniciar-sesion"})
public class IniciarSesion extends HttpServlet {

    private static final String TITULO = "Inicio de sesión";

    private static final String SOLO_ASISTENTES =
            "Desde el celular solo pueden iniciar sesión los asistentes.";

    /** Muestra el formulario. Si ya hay sesion, no tiene sentido: a la cartelera. */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        if (SesionWeb.usuario(request) != null) {
            if (!Paginas.esCelular(request)) {
                Paginas.redirect(request, response, "/eventos");
                return;
            }
            if (SesionWeb.esAsistente(request)) {
                Paginas.redirect(request, response, "/movil/eventos");
                return;
            }
            // Un organizador con la sesion abierta en la computadora entra al
            // celular: se le explica por que ahi no puede.
            request.setAttribute("error", SOLO_ASISTENTES);
        }
        request.setAttribute("titulo", TITULO);
        Paginas.forward(request, response, Paginas.LOGIN);
    }

    /** Procesa el formulario. */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String identificador = request.getParameter("identificador");
        String password = request.getParameter("password");

        try {
            DTUsuario usuario = ClienteCentral.servicio().iniciarSesion(identificador, password);

            // Letra, 6.3: si los datos son de un organizador, el sistema lo
            // informa y se pueden reingresar. La sesion no se abre.
            if (Paginas.esCelular(request) && usuario.getTipo() != TipoUsuario.ASISTENTE) {
                request.setAttribute("error", SOLO_ASISTENTES);
                request.setAttribute("titulo", TITULO);
                request.setAttribute("identificador", identificador);
                Paginas.forward(request, response, Paginas.LOGIN);
                return;
            }

            SesionWeb.iniciar(request, usuario);

            // Redirect y no forward: asi, si se recarga con F5, no se reenvia el formulario.
            Paginas.redirect(request, response,
                    Paginas.esCelular(request) ? "/movil/eventos" : "/eventos");

        } catch (ReglaNegocioException_Exception error) {
            // Salio mal: forward, para que la direccion NO cambie y el
            // formulario vuelva con su mensaje y con lo que ya se habia escrito.
            request.setAttribute("error", error.getMessage());
            request.setAttribute("titulo", TITULO);

            // Se devuelve el identificador para no obligar a escribirlo de
            // nuevo. La contrasena NUNCA vuelve a la pagina.
            request.setAttribute("identificador", identificador);

            Paginas.forward(request, response, Paginas.LOGIN);
        }
    }
}
