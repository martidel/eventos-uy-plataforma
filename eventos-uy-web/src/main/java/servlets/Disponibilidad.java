package servlets;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Disponibilidad del nickname y del correo mientras se escriben (letra, 7.6). Lo llama
 * assets/js/disponibilidad.js con fetch y contesta en JSON, sin dibujar ninguna pagina:
 *
 *   GET /disponibilidad?campo=nickname&valor=vale23   (o campo=correo)
 *   200 {"disponible":true|false}   400 {"error":"..."} si falta el valor o el campo es otro
 *
 * Le pregunta al Servidor Central (existeNickname, existeCorreo). Si el Central no responde
 * no se atrapa nada: para el JavaScript eso es "no se pudo verificar" y decide el Central al
 * enviar el formulario. No reemplaza la validacion del alta: altaUsuario vuelve a rechazar
 * un nickname o un correo repetido.
 */
@WebServlet("/disponibilidad")
public class Disponibilidad extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String campo = request.getParameter("campo");
        String valor = request.getParameter("valor");

        // Es una respuesta sobre datos de personas y cambia con cada alta: nada de guardarla.
        response.setHeader("Cache-Control", "no-store");
        response.setContentType("application/json");
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());

        if (valor == null || valor.isBlank()) {
            error(response, "Falta el valor a verificar.");
            return;
        }

        boolean existe;
        if ("nickname".equals(campo)) {
            existe = ClienteCentral.servicio().existeNickname(valor.trim());
        } else if ("correo".equals(campo)) {
            existe = ClienteCentral.servicio().existeCorreo(valor.trim());
        } else {
            error(response, "El campo tiene que ser nickname o correo.");
            return;
        }

        // El JSON no repite lo que escribio la persona: no hay nada que escapar.
        response.getWriter().write("{\"disponible\":" + !existe + "}");
    }

    private static void error(HttpServletResponse response, String mensaje) throws IOException {
        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        response.getWriter().write("{\"error\":\"" + mensaje + "\"}");
    }
}
