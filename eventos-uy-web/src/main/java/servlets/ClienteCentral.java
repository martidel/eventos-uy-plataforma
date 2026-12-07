package servlets;

import jakarta.xml.ws.BindingProvider;
import servicios.Publicador;
import servicios.PublicadorService;

import java.util.Map;

/**
 * La unica puerta del sitio hacia el Servidor Central. Se usa como si el Central estuviera
 * aca (ClienteCentral.servicio().listarEventos(categoria)), pero cada llamada arma un
 * mensaje SOAP, lo manda por HTTP a la otra computadora y convierte la respuesta en objetos
 * del paquete "servicios", que genera wsimport a partir del contrato.
 *
 * Errores: una regla de negocio que no se cumple llega como ReglaNegocioException_Exception
 * con el mensaje del Central, y se muestra en la pagina. Si el Central no responde, la
 * llamada lanza jakarta.xml.ws.WebServiceException, que los servlets no atrapan: web.xml la
 * manda a una pagina propia ("el servicio no esta disponible"), sin trazas.
 *
 * El cliente se arma una sola vez, la primera vez que alguien lo pide (no al desplegar, asi
 * Tomcat levanta aunque el Central este apagado), porque crearlo lee y analiza el contrato
 * entero. Se puede compartir porque su configuracion (direccion y tiempos de espera) se fija
 * al crearlo; un cambio en ~/.eventosUy/web.properties se ve al reiniciar Tomcat.
 */
public final class ClienteCentral {

    /** Cuanto se espera para conectarse con el Servidor Central antes de rendirse. */
    private static final int ESPERA_CONEXION_MS = 5_000;

    /** Cuanto se espera la respuesta. Sin esto, si el Central se cuelga, la pagina espera para siempre. */
    private static final int ESPERA_RESPUESTA_MS = 20_000;

    private static volatile Publicador servicio;

    private ClienteCentral() {
    }

    /** El cliente del servicio web del Servidor Central, listo para usar. */
    public static Publicador servicio() {
        Publicador actual = servicio;
        if (actual == null) {
            synchronized (ClienteCentral.class) {
                if (servicio == null) {
                    servicio = crear();
                }
                actual = servicio;
            }
        }
        return actual;
    }

    private static Publicador crear() {
        // PublicadorService lee el contrato desde el propio WAR (/wsdl/eventosuy.wsdl),
        // no desde la red: por eso crearlo no falla si el Central esta apagado.
        Publicador puerto = new PublicadorService().getPublicadorPort();

        // La direccion que dice el WSDL es la de la maquina donde se bajo; la real
        // sale de la configuracion de esta maquina.
        Map<String, Object> contexto = ((BindingProvider) puerto).getRequestContext();
        contexto.put(BindingProvider.ENDPOINT_ADDRESS_PROPERTY, ConfiguracionWeb.cargar().urlCentral());
        contexto.put("com.sun.xml.ws.connect.timeout", ESPERA_CONEXION_MS);
        contexto.put("com.sun.xml.ws.request.timeout", ESPERA_RESPUESTA_MS);
        return puerto;
    }
}
