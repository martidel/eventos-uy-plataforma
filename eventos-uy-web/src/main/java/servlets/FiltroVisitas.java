package servlets;

import java.io.IOException;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Cuenta una visita cada vez que alguien consulta un evento (letra, 7.7). Es un filtro, no
 * una linea mas en el servlet: intercepta /evento (escritorio) y /movil/evento (celular) y
 * le avisa al Servidor Central (registrarVisita), sin tocar los servlets existentes. El
 * conteo vive en el Central, asi sobrevive a reiniciar el sitio y lo ve la Estacion en
 * "Eventos mas visitados".
 *
 * Cuenta despues de armar la pagina y solo si salio bien (200) y fue un GET: un evento que
 * no existe, una pagina de error o un POST no son una visita. Si no se puede contar (el
 * Central no responde o el evento ya no existe) se anota en el registro del servidor y la
 * persona no se entera.
 */
@WebFilter(urlPatterns = {"/evento", "/movil/evento"})
public class FiltroVisitas implements Filter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain cadena)
            throws IOException, ServletException {

        // Primero se atiende la consulta, como si el filtro no existiera. Si falla,
        // la excepcion sigue de largo y no se cuenta nada.
        cadena.doFilter(request, response);

        if (request instanceof HttpServletRequest pedido
                && response instanceof HttpServletResponse respuesta
                && "GET".equals(pedido.getMethod())
                && respuesta.getStatus() == HttpServletResponse.SC_OK) {
            contar(pedido);
        }
    }

    private static void contar(HttpServletRequest pedido) {
        String nombre = pedido.getParameter("nombre");
        if (nombre == null || nombre.isBlank()) {
            return;
        }
        try {
            ClienteCentral.servicio().registrarVisita(nombre.trim());
        } catch (Exception noSeContoLaVisita) {
            // Ni la caida del Central (WebServiceException) ni un evento que
            // no existe (ReglaNegocioException_Exception) rompen la pagina.
            pedido.getServletContext().log(
                    "No se pudo contar la visita al evento \"" + nombre + "\": "
                            + noSeContoLaVisita.getMessage());
        }
    }
}
