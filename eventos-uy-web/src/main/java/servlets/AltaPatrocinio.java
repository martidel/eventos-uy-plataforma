package servlets;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import servicios.DTEdicionEvento;
import servicios.DTPatrocinio;
import servicios.DTTipoRegistro;
import servicios.Publicador;
import servicios.ReglaNegocioException_Exception;
import servicios.TipoUsuario;

/**
 * Alta de Patrocinio (CU 15), en tres pasos que la direccion distingue (asi se puede volver
 * atras con el navegador y compartir el enlace de un paso):
 *
 *   /patrocinio/alta                       elegir evento
 *   /patrocinio/alta?evento=JIAP           elegir una edicion de ese evento
 *   /patrocinio/alta?edicion=JIAP%202026   cargar los datos
 *
 * Todo se pide al Servidor Central por el servicio web. Siguiendo la letra («los demás
 * listados no muestran los eventos finalizados ni las ediciones archivadas»), los pasos 1 y 2
 * dejan afuera las ediciones archivadas y las de eventos finalizados.
 */
@WebServlet("/patrocinio/alta")
public class AltaPatrocinio extends HttpServlet {

    private static final String TITULO = "Alta de patrocinio";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String nickname = exigirOrganizador(request, response);
        if (nickname == null) {
            return;
        }
        mostrarPaso(request, response, nickname);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String nickname = exigirOrganizador(request, response);
        if (nickname == null) {
            return;
        }

        String nombreEdicion = texto(request, "edicion");

        try {
            DTPatrocinio datos = new DTPatrocinio();
            datos.setCodigoPatrocinio(texto(request, "codigo"));
            // La fecha la pone el Central con el dia de hoy; no se manda para
            // dejar claro que el formulario no la decide.
            datos.setMonto(numero(request, "monto", "El aporte economico"));
            datos.setNivel(texto(request, "nivel"));
            datos.setCantRegistrosGratis(
                    (int) numero(request, "gratis", "La cantidad de registros gratuitos"));
            datos.setInstitucion(texto(request, "institucion"));
            datos.setTipoRegistro(texto(request, "tipo"));

            ClienteCentral.servicio().altaPatrocinio(nickname, nombreEdicion, datos);

            Paginas.redirect(request, response,
                    "/patrocinio/alta?creado=" + Texto.paraUrl(nombreEdicion));

        } catch (ReglaNegocioException_Exception | DatoInvalido error) {
            request.setAttribute("error", error.getMessage());
            for (String campo : new String[]{"codigo", "monto", "nivel", "gratis",
                    "institucion", "tipo"}) {
                request.setAttribute(campo, texto(request, campo));
            }
            mostrarPaso(request, response, nickname);
        }
    }

    /** Arma el paso que corresponde, segun lo que diga la direccion. */
    private void mostrarPaso(HttpServletRequest request, HttpServletResponse response,
                             String nickname) throws ServletException, IOException {

        String nombreEdicion = texto(request, "edicion");
        String nombreEvento = texto(request, "evento");
        Publicador central = ClienteCentral.servicio();

        try {
            // Las ediciones del organizador que se pueden patrocinar: en
            // cualquier estado salvo archivada (la letra permite patrocinar una
            // edicion que todavia no fue aceptada), y de un evento no finalizado.
            List<DTEdicionEvento> suyas = EdicionesActivas.delOrganizador(central, nickname);
            suyas.sort(Comparator.comparing(DTEdicionEvento::getNombre,
                    String.CASE_INSENSITIVE_ORDER));

            if (!nombreEdicion.isEmpty()) {
                // Paso 3. La edicion elegida tiene que ser suya. El Central lo
                // rechazaria igual, pero asi no se muestra un formulario que
                // no se va a poder enviar.
                DTEdicionEvento elegida = buscar(suyas, nombreEdicion);
                if (elegida == null) {
                    Paginas.noEncontrada(request, response,
                            "No organizas ninguna edicion con ese nombre que se pueda patrocinar.");
                    return;
                }
                request.setAttribute("edicion", elegida);
                request.setAttribute("tipos", ordenados(central, nombreEdicion));
                request.setAttribute("instituciones", instituciones(central));
                request.setAttribute("paso", "datos");

            } else if (!nombreEvento.isEmpty()) {
                // Paso 2: las ediciones de ESE evento que organiza.
                List<DTEdicionEvento> delEvento = new ArrayList<>();
                for (DTEdicionEvento ed : suyas) {
                    if (nombreEvento.equals(ed.getNombreEvento())) {
                        delEvento.add(ed);
                    }
                }
                request.setAttribute("evento", nombreEvento);
                request.setAttribute("ediciones", delEvento);
                request.setAttribute("paso", "edicion");

            } else {
                // Paso 1: los eventos donde tiene alguna edicion. Listar los
                // demas seria ofrecer pantallas sin salida.
                request.setAttribute("eventos", eventosDe(suyas));
                request.setAttribute("paso", "evento");
            }

            String creada = texto(request, "creado");
            if (!creada.isEmpty()) {
                request.setAttribute("aviso",
                        "El patrocinio de la edición " + creada + " quedó registrado.");
            }

            request.setAttribute("titulo", TITULO);
            Paginas.forward(request, response, Paginas.PATROCINIO_ALTA);

        } catch (ReglaNegocioException_Exception e) {
            Paginas.noEncontrada(request, response, e.getMessage());
        }
    }

    /**
     * Solo un organizador con sesion llega a este caso de uso. Devuelve su
     * nickname, o null si la respuesta ya quedo contestada.
     */
    private static String exigirOrganizador(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        TipoUsuario rol = Roles.deLaSesion(request);
        if (rol == null) {
            Paginas.redirect(request, response, "/iniciar-sesion");
            return null;
        }
        if (rol != TipoUsuario.ORGANIZADOR) {
            Paginas.prohibida(request, response,
                    "El alta de patrocinio es para organizadores.");
            return null;
        }
        return SesionWeb.solicitante(request);
    }

    private static DTEdicionEvento buscar(List<DTEdicionEvento> ediciones, String nombre) {
        for (DTEdicionEvento ed : ediciones) {
            if (ed.getNombre().equals(nombre)) {
                return ed;
            }
        }
        return null;
    }

    /** Los nombres de evento distintos, en orden y sin repetir. */
    private static List<String> eventosDe(List<DTEdicionEvento> ediciones) {
        Set<String> nombres = new LinkedHashSet<>();
        for (DTEdicionEvento ed : ediciones) {
            if (ed.getNombreEvento() != null) {
                nombres.add(ed.getNombreEvento());
            }
        }
        List<String> resultado = new ArrayList<>(nombres);
        resultado.sort(String.CASE_INSENSITIVE_ORDER);
        return resultado;
    }

    private static List<DTTipoRegistro> ordenados(Publicador central, String nombreEdicion)
            throws ReglaNegocioException_Exception {
        List<DTTipoRegistro> tipos = new ArrayList<>(central.listarTiposDeRegistro(nombreEdicion));
        tipos.sort(Comparator.comparing(DTTipoRegistro::getNombre, String.CASE_INSENSITIVE_ORDER));
        return tipos;
    }

    private static List<String> instituciones(Publicador central) {
        List<String> nombres = new ArrayList<>(central.listarNombresInstituciones());
        nombres.sort(String.CASE_INSENSITIVE_ORDER);
        return nombres;
    }

    private static String texto(HttpServletRequest request, String nombre) {
        String valor = request.getParameter(nombre);
        return valor == null ? "" : valor.trim();
    }

    /**
     * Un numero del formulario. Que sea un numero es formato, no una regla de
     * negocio: por eso se valida aca. Que sea mayor que cero lo decide el
     * Central.
     */
    private static double numero(HttpServletRequest request, String campo, String comoSeLlama)
            throws DatoInvalido {

        String valor = texto(request, campo);
        if (valor.isEmpty()) {
            throw new DatoInvalido(comoSeLlama + " es obligatorio.");
        }
        try {
            return Double.parseDouble(valor.replace(",", "."));
        } catch (NumberFormatException noEsNumero) {
            throw new DatoInvalido(comoSeLlama + " tiene que ser un numero.");
        }
    }

    /**
     * Un dato del formulario que no se puede ni mandar al Central (un numero
     * mal escrito). Se muestra igual que un error de negocio.
     */
    private static final class DatoInvalido extends Exception {
        DatoInvalido(String mensaje) {
            super(mensaje);
        }
    }
}
