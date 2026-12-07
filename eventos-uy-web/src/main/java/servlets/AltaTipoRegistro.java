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
import servicios.TipoUsuario;

/**
 * Alta de Tipo de Registro (CU 10).
 *
 * El GET carga las ediciones del organizador, incluso las Ingresada y
 * Rechazada, pero no las archivadas ni las de eventos finalizados (letra, 6.2:
 * "los demas listados"; ver EdicionesActivas). El POST valida el formato de
 * los numeros y delega las reglas de negocio (propiedad de la edicion, nombre
 * repetido, edicion archivada) al Servidor Central.
 */
@WebServlet("/tipo-registro/alta")
public class AltaTipoRegistro extends HttpServlet {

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
            String solicitante = SesionWeb.solicitante(request);
            String edicion = texto(request, "edicion");
            String nombre = texto(request, "nombre");
            String descripcion = texto(request, "descripcion");
            double costo = numeroDecimal(request, "costo", "El costo");
            int cupo = numeroEntero(request, "cupo", "El cupo");

            ClienteCentral.servicio().altaTipoRegistro(
                    solicitante, edicion, nombre, descripcion, costo, cupo);
            Paginas.redirect(request, response, "/tipo-registro/alta?creado="
                    + Texto.paraUrl(nombre));

        } catch (IllegalArgumentException | ReglaNegocioException_Exception error) {
            // Dos origenes, un mismo tratamiento: un numero mal escrito (se
            // detecta aca) o una regla de negocio que dijo que no el Central.
            request.setAttribute("error", error.getMessage());
            for (String campo : new String[]{"edicion", "nombre", "descripcion", "costo", "cupo"}) {
                request.setAttribute(campo, texto(request, campo));
            }
            mostrarFormulario(request, response);
        }
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            String nickname = SesionWeb.solicitante(request);
            List<DTEdicionEvento> ediciones =
                    EdicionesActivas.delOrganizador(ClienteCentral.servicio(), nickname);
            ediciones.sort(Comparator.comparing(DTEdicionEvento::getNombre,
                    String.CASE_INSENSITIVE_ORDER));
            request.setAttribute("ediciones", ediciones);
            Paginas.forward(request, response, Paginas.ALTA_TIPO_REGISTRO);
        } catch (ReglaNegocioException_Exception error) {
            request.setAttribute("error", error.getMessage());
            request.setAttribute("ediciones", List.of());
            Paginas.forward(request, response, Paginas.ALTA_TIPO_REGISTRO);
        }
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
            Paginas.prohibida(request, response, "El alta de tipo de registro es para organizadores.");
            return false;
        }
        return true;
    }

    private static String texto(HttpServletRequest request, String campo) {
        String valor = request.getParameter(campo);
        return valor == null ? "" : valor.trim();
    }

    private static double numeroDecimal(HttpServletRequest request, String campo, String etiqueta) {
        try {
            double valor = Double.parseDouble(texto(request, campo));
            if (!Double.isFinite(valor)) {
                throw new NumberFormatException();
            }
            return valor;
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException(etiqueta + " debe ser un numero valido.");
        }
    }

    private static int numeroEntero(HttpServletRequest request, String campo, String etiqueta) {
        try {
            return Integer.parseInt(texto(request, campo));
        } catch (NumberFormatException error) {
            throw new IllegalArgumentException(etiqueta + " debe ser un numero entero valido.");
        }
    }
}
