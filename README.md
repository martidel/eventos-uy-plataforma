# eventos.uy

Plataforma de gestión de eventos hecha en equipo para Programación de Aplicaciones (Tecnólogo en Informática, UTEC, 2026). Tiene tres partes que se hablan por un servicio web SOAP: un **Servidor Central** con la lógica de negocio y la base de datos, un **sitio web** para computadora y celular, y una **Estación de Trabajo** de escritorio para administrar.

## Qué se puede hacer

- Dar de alta usuarios (organizadores y asistentes), instituciones, categorías, eventos y ediciones de eventos.
- Definir tipos de registro con cupo y costo, y registrarse a una edición.
- Registrar patrocinios de instituciones a una edición.
- Registrar la asistencia desde el celular y descargar la constancia de asistencia en PDF.
- Buscar eventos y ediciones, ver videos y consultar los eventos más visitados.
- Finalizar eventos y archivar ediciones.

## Cómo está armado

```
 Navegador (computadora o celular)
          |  HTTP
 +--------v-----------------------+
 | Sitio web (Tomcat)             |   carpeta eventos-uy-web
 |   Servlets, JSP, sitio /movil  |
 +--------+-----------------------+
          |  SOAP (JAX-WS), 45 operaciones
 +--------v-----------------------+
 | servidor.jar                   |   carpeta eventos-uy
 |   servicio web                 |
 |   Servidor Central (lógica)    |
 |   Estación de Trabajo (Swing)  |
 +--------+-----------------------+
          |  JPA
      PostgreSQL
```

El sitio no tiene ninguna clase de la lógica ni de la persistencia: solo conoce el contrato del servicio web (WSDL) y genera sus clases con `wsimport`. Por eso las dos carpetas se compilan, se prueban y se ejecutan por separado, y pueden correr en computadoras distintas.

| Carpeta | Qué contiene |
| --- | --- |
| [`eventos-uy/`](eventos-uy/) | Servidor Central, servicio web y Estación de Trabajo. Su README explica cómo instalarlo y ponerlo en marcha. |
| [`eventos-uy-web/`](eventos-uy-web/) | El sitio web (escritorio y celular). Su README explica cómo desplegarlo. |

Las dos carpetas tienen que quedar **una al lado de la otra**, como están acá: los scripts de `eventos-uy` arman el servidor y el sitio juntos.

## Tecnologías

Java 25, JPA y PostgreSQL, SOAP (JAX-WS), Servlets y JSP, JavaScript (`fetch` y `async/await`), Java Swing, JUnit, Maven y Tomcat 11.

## Pruebas

531 pruebas de lógica y 50 de servicio web y Estación de Trabajo, con 90 % de cobertura de líneas en la lógica. Cómo correrlas está en [`eventos-uy/README.md`](eventos-uy/README.md#pruebas).

## Documentación

Los diagramas (modelo de dominio, diagramas de secuencia y de comunicación) y los documentos de diseño están en [`eventos-uy/docs/`](eventos-uy/docs/README.md).

## Sobre este repositorio

Proyecto hecho en equipo en el curso de Programación de Aplicaciones. Este repositorio es una copia del código final, sin el historial de commits de los repositorios originales.
