# eventos.uy — Servidor Web

Sitio de eventos.uy: JSP y Servlets, para la computadora y para el celular. Trabajo de Programación de Aplicaciones — Tecnólogo en Informática, UTEC.

Este es el **Nodo: Servidor Web** del diagrama de distribución de la letra (Figura 1). No tiene la lógica ni accede a la base de datos: **todo dato que muestra o modifica se lo pide al Servidor Central por servicios web SOAP**.

```
 Navegador (computadora o celular)
          |  HTTP, puerto 8080
 +--------v-----------------------+
 | Servidor Web (Tomcat)          |   este repositorio: web.war
 |   servlets, JSP, sitio /movil  |
 +--------+-----------------------+
          |  SOAP, puerto 9128 (puede ser otra computadora)
 +--------v-----------------------+
 | Servidor Central               |   repositorio eventos-uy: servidor.jar
 +--------------------------------+
```

El otro repositorio, **eventos-uy**, tiene el Servidor Central, la Estación de Trabajo y el comando único que arma los dos paquetes (`servidor.jar` y `web.war`). Su README explica la instalación completa.

## Qué hace falta

- **JDK 25**, con `JAVA_HOME` apuntando a él.
- **Tomcat 11.0.26**.
- **El Servidor Central andando**, en esta computadora o en otra de la misma red.

No hace falta tener Maven instalado: el repositorio trae el *Maven Wrapper* (`mvnw`).

## Cómo desplegarlo

El WAR lo arma el comando único del repositorio **eventos-uy** (`scripts\construir-todo.ps1`), que lo deja en `entrega\web.war`. Para desplegarlo sin IDE se copia tal cual a la carpeta `webapps` de Tomcat, o se sube con el administrador de aplicaciones de Tomcat (Manager App). Tomcat usa el nombre del archivo como ruta, así que queda en `/web`:

```powershell
$env:CATALINA_HOME = "$HOME\tomcat\apache-tomcat-11.0.26"
Copy-Item ..\eventos-uy\entrega\web.war $env:CATALINA_HOME\webapps\web.war -Force
& "$env:CATALINA_HOME\bin\catalina.bat" start
```

Para apagarlo, en una ventana con la misma `CATALINA_HOME`: `& "$env:CATALINA_HOME\bin\catalina.bat" stop`.

- Se usa `catalina.bat` porque el Tomcat del ZIP del curso no trae `startup.bat` ni `shutdown.bat`.
- `CATALINA_HOME` es obligatoria: sin ella, `catalina.bat` busca Tomcat en la carpeta donde se está parado y falla con *«The CATALINA_HOME environment variable is not defined correctly»*. También necesita `JAVA_HOME`.
- Si Tomcat ya estaba andando, con copiar el `.war` alcanza: lo recarga solo.

| Dirección | Qué es |
| --- | --- |
| http://localhost:8080/web | el sitio |
| http://localhost:8080/web/movil | el sitio para celular (solo asistentes) |

Desde otro aparato de la red, `localhost` se cambia por la IP de esta computadora.

En macOS o Linux es lo mismo: se copia `web.war` a `webapps` y se arranca con `bin/startup.sh` (se apaga con `bin/shutdown.sh`).

Para el desarrollo, `scripts\servidor.ps1` compila este repositorio, lo despliega como `ROOT.war` (queda en http://localhost:8080/, sin `/web`) y arranca Tomcat (`-Detener` lo para, `-Reiniciar` lo vuelve a armar).

## Configuración

La dirección del Servidor Central no está en el código: está en `~/.eventosUy/web.properties` del usuario que corre Tomcat (en Windows, `C:\Users\<usuario>\.eventosUy\web.properties`). Si no existe, el sitio lo crea la primera vez con estos valores:

| Clave | Por defecto | Para qué |
| --- | --- | --- |
| `central.host` | `localhost` | IP de la computadora del Servidor Central (la muestra su consola al arrancar). |
| `central.puerto` | `9128` | El mismo que `servicio.puerto` del Central. |
| `central.ruta` | `/eventosuy` | La misma que `servicio.ruta` del Central. |

Se edita el archivo y se reinicia Tomcat; no hace falta recompilar el WAR.

Si el Central no responde, el sitio muestra su propia página de «El servicio no está disponible», en vez de una traza de error. Espera 5 segundos para conectarse y 20 para recibir la respuesta.

## Cómo habla con el Servidor Central

- **El cliente lo genera `wsimport`** (plugin `jaxws-maven-plugin`) en cada compilación, a partir de una copia del contrato que está en `src/main/resources/wsdl/`. Las clases quedan en el paquete `servicios` (`target/generated-sources/wsimport`) y **no se editan a mano**.
- **`ClienteCentral`** arma un único cliente para todo el sitio, con la dirección de `web.properties` y no la del WSDL.
- **Los errores de negocio** llegan como `ReglaNegocioException_Exception`, con el mensaje del Central, y la página lo muestra.

Ojo con las clases generadas: solo traen datos. Un booleano se lee con `is…()` y no con `get…()` (`isTieneImagen()`, `isFinalizado()`), y el rol de un usuario se lee con `getTipo()`. Como las JSP se compilan recién cuando alguien abre la página, un `get…()` equivocado no lo detecta Maven: aparece como error 500 al entrar.

### Cuando cambia el contrato

Si el Servidor Central agrega una operación o cambia un DT, con el Central andando:

```powershell
.\scripts\actualizar-wsdl.ps1
```

Baja el WSDL y su XSD a `src/main/resources/wsdl/`. Después se recompila y se commitean esos dos archivos. Si el Central está en otra dirección: `-Url http://<IP>:9128/eventosuy`.

## La regla que no hay que romper

Los servlets y las JSP solo usan las clases del paquete `servicios` y piden todo por `ClienteCentral`. Ninguna regla de negocio se decide acá: el sitio puede esconder un botón que no corresponde, pero quien dice que sí o que no es siempre el Servidor Central.

La letra, en 7.1: *«La comunicación entre el Servidor Web y el Servidor Central se realiza exclusivamente mediante servicios web SOAP»*.

## Estructura

```
pom.xml                         jaxws-rt, el plugin de wsimport y el WAR
scripts/servidor.ps1            compilar, desplegar y arrancar Tomcat (desarrollo)
scripts/actualizar-wsdl.ps1     bajar el contrato del Servidor Central
src/main/java/servlets/         los controladores, ClienteCentral y la sesión
src/main/resources/wsdl/        la copia del contrato (WSDL y XSD)
src/main/resources/web.properties   plantilla de la configuración
src/main/webapp/assets/         CSS, JavaScript, fuentes y Bootstrap
src/main/webapp/WEB-INF/jsp/    las páginas (no accesibles por URL); movil/ es el sitio para celular
```

## Equipo

Proyecto hecho en equipo en el curso de Programación de Aplicaciones.
