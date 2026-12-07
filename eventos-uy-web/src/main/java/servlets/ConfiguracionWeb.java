package servlets;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * La configuracion del Servidor Web, leida de ~/.eventosUy/web.properties.
 *
 * La direccion del Servidor Central no queda escrita en el codigo porque en la defensa esta
 * en otra computadora y su IP cambia segun la red: se edita el archivo y se reinicia Tomcat,
 * sin recompilar el WAR. Si no existe, se crea copiando la plantilla del WAR
 * (src/main/resources/web.properties), que apunta a esta misma maquina.
 */
final class ConfiguracionWeb {

    /** La carpeta de configuracion de eventos.uy, en la carpeta del usuario que corre Tomcat. */
    static final Path CARPETA = Path.of(System.getProperty("user.home"), ".eventosUy");

    /** El archivo del Servidor Web. */
    static final Path ARCHIVO = CARPETA.resolve("web.properties");

    private static final String PLANTILLA = "/web.properties";

    private final Properties valores;

    private ConfiguracionWeb(Properties valores) {
        this.valores = valores;
    }

    /** Lee el archivo, creandolo desde la plantilla si todavia no existe. */
    static ConfiguracionWeb cargar() {
        try {
            if (Files.notExists(ARCHIVO)) {
                Files.createDirectories(CARPETA);
                try (InputStream plantilla = ConfiguracionWeb.class.getResourceAsStream(PLANTILLA)) {
                    if (plantilla == null) {
                        throw new IOException("Falta la plantilla " + PLANTILLA + " dentro del WAR");
                    }
                    Files.copy(plantilla, ARCHIVO);
                }
            }
            Properties valores = new Properties();
            try (Reader lector = Files.newBufferedReader(ARCHIVO, StandardCharsets.UTF_8)) {
                valores.load(lector);
            }
            return new ConfiguracionWeb(valores);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer la configuracion " + ARCHIVO, e);
        }
    }

    /** La direccion del servicio del Servidor Central, por ejemplo http://localhost:9128/eventosuy. */
    String urlCentral() {
        String host = valor("central.host", "localhost");
        String puerto = valor("central.puerto", "9128");
        String ruta = valor("central.ruta", "/eventosuy");
        if (!ruta.startsWith("/")) {
            ruta = "/" + ruta;
        }
        return "http://" + host + ":" + puerto + ruta;
    }

    private String valor(String clave, String porDefecto) {
        String valor = valores.getProperty(clave);
        return valor == null || valor.isBlank() ? porDefecto : valor.trim();
    }
}
