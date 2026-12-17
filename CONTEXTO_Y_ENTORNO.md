# Manufactura

## Alcance del proyecto

Desarrollar y demostrar en Windows, de forma local, una tienda virtual académica con Angular y microservicios Spring Boot. El requisito indicado en el chat es replicar las guías prácticas 3 y 4 y agregar al menos dos microservicios documentados. El chat propone **Clientes y Pedidos** para la ampliación.

- **Guía 3.** Implementar Productos con MySQL y consultar Categorías mediante OpenFeign. Probar el Circuit Breaker, el fallback y el balanceo entre dos instancias del catálogo.
- **Guía 4.** Implementar los CRUD de Categorías y Productos en Angular a través del Gateway. Configurar CORS y los interceptores de encabezados, carga y errores.
- **Ampliación propuesta.** Clientes administra su propio CRUD. Pedidos consulta Clientes y Productos por OpenFeign, guarda el precio unitario de la compra y calcula el total. La propuesta inicial usa un producto por pedido. La lectura de pedidos existentes puede degradarse si falla un servicio. La creación requiere validar cliente y producto.
- **Documentación.** Preparar una guía para cada servicio nuevo con arquitectura, tablas, configuración, endpoints OpenAPI, integración con Angular y evidencias de pruebas. La colección Postman y los scripts SQL figuran entre los entregables propuestos.

[Chat incorporado al proyecto](CHAT_COMPARTIDO.md) · [Guía 3 de Productos](<Guia_Producto_Feign_Resilience4j (1).docx>) · [Guía 4 de Angular](Guia_CORS_Angular_Interceptors.docx)

## Arquitectura local prevista

| Componente | Puerto | Datos o ruta |
| --- | ---: | --- |
| Config Server | 7070 | Configuración centralizada |
| Eureka | 8761 | Registro y descubrimiento |
| API Gateway | 8080 | Punto de entrada HTTP de Angular |
| Catálogo | 8081 y 8082 | PostgreSQL `ms_catalogo`, `/categoria` |
| Productos | 8083 | MySQL `ms_producto`, `/producto` |
| Clientes | 8084 | MySQL `ms_cliente`, `/cliente` |
| Pedidos | 8085 | MySQL `ms_pedido`, `/pedido` |
| Angular | 4200 | Consume el Gateway |

Las bases de negocio son independientes. Productos, Clientes y Pedidos pueden compartir un servidor MySQL con bases y credenciales propias. El puerto 8082 corresponde a la segunda instancia del catálogo para las pruebas de balanceo.

## Entorno local verificado · 16 de diciembre de 2026

| Herramienta | Resultado |
| --- | --- |
| IntelliJ IDEA | Instalado, versión 2026.2.2. |
| Maven | 3.9.16 incluido en IntelliJ. El script del proyecto lo activa en la terminal junto con Java 17. |
| Java | Eclipse Temurin JDK 17.0.21.1+2. Verificados `java`, `javac --release 17`, la ejecución de un programa y la detección de Java 17 por Maven. |
| PostgreSQL | 16.11 en el puerto 5432. Se restableció la contraseña de `postgres`, se verificó el acceso con SCRAM y se creó `ms_catalogo` con una cuenta propia. |
| MySQL | MySQL Community Server 8.4.13.1 LTS en `127.0.0.1:3306`. Verificados el reinicio, la conexión y las operaciones de creación, lectura, actualización y eliminación con cada cuenta. [Distribución oficial de MySQL](https://dev.mysql.com/downloads/mysql/8.4.html?os=3) |
| Node.js y npm | Node.js 24.24.0 LTS y npm 11.21.3 activos en la terminal del proyecto. [Compatibilidad oficial de Angular](https://angular.dev/reference/versions) |
| Angular CLI | 22.3.1. Una aplicación temporal generada con la CLI compiló para producción, pasó sus dos pruebas y sirvió el HTML y `main.js` con HTTP 200 en el puerto 4200. |
| Git y VS Code | Git 2.53.0 y VS Code 1.146.0 operativos. `curl.exe` está disponible para pruebas HTTP. |
| Interfaces de escritorio | MySQL Workbench 26.10.0.1 y Postman 12.41.2 instalados. Se comprobó que ambos abren, junto con el pgAdmin 4 que acompaña a PostgreSQL 16. Los tres están en Inicio → Manufactura. |
| Extensiones de VS Code | Angular Language Service, Prettier, ESLint y Material Icon Theme instaladas. |

La guía 3 indica Spring Boot 4.1.2, Spring Cloud 2025.1.4 y Springdoc 3.2.0. Verifiqué la disponibilidad de sus POM en Maven Central. Una aplicación temporal de Spring Boot 4.1.2 compiló con Maven y Java 17 y consultó cada una de las tres bases MySQL por JDBC con su propia cuenta. [Compatibilidad de Spring Cloud](https://github.com/spring-cloud/spring-cloud-release/wiki/Supported-Versions)

## Cómo activar el entorno

Desde la raíz del repositorio, ejecuta lo siguiente en PowerShell.

```powershell
. .\entorno-local.ps1
```

El [script de entorno](entorno-local.ps1) prepara `PATH`, `JAVA_HOME`, Maven y el prefijo npm en esa sesión. MySQL se inicia al activar el entorno y usa un proceso de tu cuenta de Windows. En IntelliJ, la ruta para agregar Temurin 17 como SDK del proyecto es `%USERPROFILE%\.jdks\jdk-17.0.21.1+2`.

| Base de datos MySQL | Usuario | Cuenta en PowerShell |
| --- | --- | --- |
| `ms_producto` | `manufactura_producto` | `producto` |
| `ms_cliente` | `manufactura_cliente` | `cliente` |
| `ms_pedido` | `manufactura_pedido` | `pedido` |

Las credenciales de MySQL se guardan con protección de Windows en `%LOCALAPPDATA%\Manufactura\credenciales`. La cuenta `root` se reserva para la administración. Cada cuenta de aplicación tiene permisos en su propia base. El siguiente ejemplo carga la conexión a Productos para iniciar Spring Boot desde la misma terminal.

```powershell
$credencial = Get-CredencialMySqlManufactura producto
$env:SPRING_DATASOURCE_URL = 'jdbc:mysql://127.0.0.1:3306/ms_producto?sslMode=REQUIRED'
$env:SPRING_DATASOURCE_USERNAME = $credencial.UserName
$env:SPRING_DATASOURCE_PASSWORD = $credencial.GetNetworkCredential().Password
```

## Interfaces de escritorio

- **MySQL Workbench.** Quedaron guardados los perfiles **Manufactura - Productos**, **Manufactura - Clientes** y **Manufactura - Pedidos** para `127.0.0.1:3306`, con el usuario y la base que corresponden a cada uno. Se verificó una consulta a las tres bases con MySQL Shell incluido en Workbench. Los perfiles gráficos solicitan la contraseña al abrirse.
- **Postman.** Abre desde Inicio → Manufactura → Postman. Las solicitudes de la tienda se podrán probar al levantar las API del proyecto.
- **pgAdmin 4.** Quedaron configurados y probados **PostgreSQL 16** (`localhost:5432`, usuario `postgres`) y **Manufactura - Catálogo** (`127.0.0.1:5432`, base `ms_catalogo`, usuario `manufactura_catalogo`). pgAdmin guarda las credenciales cifradas con una clave protegida en Windows. Para desarrollar el microservicio, usa el perfil de Catálogo.

Para pegar la contraseña de Productos en Workbench sin mostrarla en la consola, activa el entorno y ejecuta el siguiente comando. Cambia `producto` por `cliente` o `pedido` para los otros perfiles.

```powershell
Set-Clipboard -Value (Get-CredencialMySqlManufactura producto).GetNetworkCredential().Password
```

Las credenciales de PostgreSQL también están protegidas en `%LOCALAPPDATA%\Manufactura\credenciales`. Para copiar la contraseña administrativa sin imprimirla en la consola, ejecuta lo siguiente. Usa `catalogo.xml` si necesitas la contraseña de `manufactura_catalogo`.

```powershell
$credencial = Import-Clixml "$env:LOCALAPPDATA\Manufactura\credenciales\postgres.xml"
Set-Clipboard -Value $credencial.GetNetworkCredential().Password
```

## Backend de las guías 1 y 2

La reconstrucción inicial se basó en las guías 3 y 4 y en el chat compartido. El cotejo posterior incorpora los Word de las guías 1 y 2 y se registra en la [Guía integral de Microservicios Tienda](documentacion/Guia_Integral_Microservicios_Tienda.docx). El proyecto Maven [backend/pom.xml](backend/pom.xml) usa Java 17, Spring Boot 4.1.2, Spring Cloud 2025.1.4 y springdoc-openapi 3.2.0.

El Config Server lee [config-data](config-data/) desde GitHub en la rama `main`. Eureka, Catálogo y Gateway descargan su configuración con el perfil `development`. Catálogo y Gateway se registran en Eureka y la ruta `/categoria` usa `lb://ms-catalogo-service`. Catálogo persiste en PostgreSQL `ms_catalogo` con el usuario `manufactura_catalogo`. [Backend Git de Spring Cloud Config](https://docs.spring.io/spring-cloud-config/reference/server/environment-repository/git-backend.html)

Desde la raíz del repositorio, ejecuta el [script del backend](backend-local.ps1) en PowerShell. PostgreSQL debe estar activo en el puerto `5432`. El script inicia MySQL para Productos, Clientes y Pedidos.

```powershell
.\backend-local.ps1
.\backend-local.ps1 -Accion Estado
.\backend-local.ps1 -Accion Detener
```

El arranque normal compila los módulos y espera a que las rutas de Catálogo, Productos, Clientes y Pedidos estén disponibles. Usa `-SinCompilar` para utilizar los JAR existentes. Para recompilar con los servicios activos, detenlos primero. Los registros quedan en `%LOCALAPPDATA%\Manufactura\backend`. La credencial de Config Server se genera en el primer arranque y se protege en `%LOCALAPPDATA%\Manufactura\credenciales\config-server.xml`. En IntelliJ puedes abrir `backend/pom.xml` como proyecto Maven.

| Interfaz local | Dirección |
| --- | --- |
| Configuración de Catálogo con autenticación HTTP Basic | `http://127.0.0.1:7070/ms-catalogo-service/development` |
| Panel de Eureka | `http://127.0.0.1:8761/` |
| API de Categorías a través de Gateway | `http://127.0.0.1:8080/categoria` |
| Swagger de Catálogo | `http://127.0.0.1:8081/doc/swagger-ui.html` |

La API admite `GET` y `POST` en `/categoria`, y `GET`, `PUT` y `DELETE` en `/categoria/{id}`. El cuerpo para crear y actualizar contiene `nombre`. El alta responde `201` y la eliminación `204`.

### Verificación local del backend · 16 de diciembre de 2026

- Maven empaquetó los cuatro módulos con Java 17 y los cuatro servicios respondieron en sus puertos.
- Config Server entregó los YAML a los tres clientes y respondió `401` al solicitar configuración sin credenciales. La contraseña de PostgreSQL se mantuvo como referencia de entorno en la configuración distribuida.
- Eureka mostró Catálogo y Gateway en estado `UP`. Swagger y el documento OpenAPI de Catálogo respondieron `200`.
- A través del Gateway se listó, creó, consultó, actualizó y eliminó una categoría. La actualización se comprobó también por SQL en `ms_catalogo`. La petición con nombre en blanco respondió `400` y la consulta del registro eliminado respondió `404`.

## Guía 3 · Productos y tolerancia a fallos

El módulo [ms-producto-service](backend/ms-producto-service/pom.xml) usa MySQL `ms_producto` en el puerto `3306`. La aplicación usa la cuenta local `manufactura_producto`. Al leer productos, consulta el nombre de la categoría por OpenFeign a través de Eureka y Spring Cloud LoadBalancer. En MySQL se guardan el nombre, el precio decimal y el identificador de categoría.

| Interfaz | Dirección |
| --- | --- |
| CRUD por Gateway | `http://127.0.0.1:8080/producto` |
| Swagger de Productos | `http://127.0.0.1:8083/doc/swagger-ui.html` |
| Eventos del circuito | `http://127.0.0.1:8083/actuator/circuitbreakerevents` |

El cuerpo de `POST /producto` y `PUT /producto/{id}` admite `nombre`, `precio` y `categoriaId`. Las lecturas `GET` agregan `categoria`. Cuando la llamada a Catálogo falla, Productos devuelve HTTP `200` y una categoría con el mismo identificador y el nombre `Servicio no disponible`.

La [configuración de Productos](config-data/ms-producto-service-development.yml) conserva la ventana de 10 llamadas, el mínimo de 5 llamadas y el umbral del 50 % de la guía. El circuito espera 10 segundos antes de pasar a semiabierto y permite 3 llamadas de prueba en ese estado. El límite por llamada es de 3 segundos.

El lanzador arranca dos instancias de `ms-catalogo-service` en `8081` y `8082`, con la misma base PostgreSQL. Para repetir las pruebas se pueden controlar por puerto. Las operaciones con `-Puertos` reutilizan los JAR existentes.

```powershell
.\backend-local.ps1 -Accion Detener -Puertos 8082
.\backend-local.ps1 -Accion Detener -Puertos 8081,8082
.\backend-local.ps1 -Puertos 8081,8082
```

Los logs `ms-catalogo-service.log` y `ms-catalogo-service-8082.log` indican el puerto que atendió cada consulta. El perfil de desarrollo configura renovaciones y consultas al registro de Eureka cada 5 segundos, con un vencimiento de 15 segundos. Tras detener una instancia, espera a que desaparezca del registro. Se usa la caché de Eureka para el descubrimiento. [Spring Cloud LoadBalancer](https://docs.spring.io/spring-cloud-commons/reference/spring-cloud-commons/loadbalancer.html)

### Verificación local de la guía 3 · 16 de diciembre de 2026

- Maven empaquetó los cinco módulos con Java 17. Eureka mostró Productos `UP` en `8083` y Catálogo `UP` en `8081` y `8082`. Swagger de Productos respondió `200`.
- El Gateway permitió crear, consultar, listar, actualizar y eliminar un producto. Se comprobó en MySQL el nombre, el precio actualizado y la eliminación. Un precio negativo respondió `400`, la eliminación `204` y la consulta posterior `404`.
- Se midieron seis lecturas consecutivas de un producto. Los logs de Catálogo mostraron la secuencia `8081 → 8082 → 8081 → 8082 → 8081 → 8082`. Al retirar `8082` y actualizarse el registro, `8081` atendió otras tres consultas.
- Con ambas instancias detenidas, ocho lecturas devolvieron HTTP `200` con el fallback. Actuator registró la apertura del circuito y llamadas rechazadas por el circuito. Tras restaurar Catálogo, la categoría real volvió a aparecer y el circuito pasó de abierto a semiabierto y luego a cerrado.

## Guía 4 · Angular, CORS y Postman

El frontend [ms-frontend](frontend/ms-frontend/package.json) usa Angular 22.3.3. Incluye listas, formularios de alta y edición, y confirmación antes de eliminar en Categorías y Productos. El frontend consulta al Gateway del puerto `8080`. El selector de Productos usa las categorías disponibles y la tabla muestra la categoría que devuelve OpenFeign.

Para levantar el frontend, ejecuta estos comandos en PowerShell desde la raíz del repositorio.

```powershell
.\backend-local.ps1 -SinCompilar
. .\entorno-local.ps1 -SinMySQL
Set-Location .\frontend\ms-frontend
npm.cmd ci
npm.cmd start
```

En el navegador, [localhost:4200](http://localhost:4200/) redirige a Categorías. Ejecuta `npm.cmd run build` en esa carpeta para generar la compilación de producción en `dist/ms-frontend`.

El [Gateway local](config-data/ms-gateway-server-development.yml) admite los orígenes `http://localhost:4200` y `http://127.0.0.1:4200`. Responde al preflight, acepta `X-Request-Id` y `X-Client`, y añade y expone `X-Gateway`. Los interceptores de Angular agregan las cabeceras, mantienen visible el indicador mientras existan solicitudes pendientes y muestran mensajes según el estado HTTP. [CORS en Spring Cloud Gateway](https://docs.spring.io/spring-cloud-gateway/reference/5.0/spring-cloud-gateway-server-webflux/cors-configuration.html)

### Pruebas de API con Postman

Puedes importar [Manufactura.postman_collection.json](postman/Manufactura.postman_collection.json) desde **Import** en Postman. Ejecuta la colección completa en orden. La variable `baseUrl` apunta al Gateway local y la colección crea y elimina sus propios registros de prueba.

Desde la raíz del repositorio, la colección también se puede ejecutar con Newman, el ejecutor local de colecciones de Postman. En la verificación se ejecutaron 16 solicitudes y pasaron las 30 comprobaciones, incluidas las de CORS, ambos CRUD y los estados `400` y `404`. [Newman en la documentación de Postman](https://learning.postman.com/docs/reference/newman-cli/command-line-integration-with-newman/)

```powershell
. .\entorno-local.ps1 -SinMySQL
npx.cmd --yes newman run .\postman\Manufactura.postman_collection.json
```

### Verificación en Chrome · 16 de diciembre de 2026

- Angular compiló para producción. En Chrome se crearon, editaron y eliminaron categorías y productos. Se confirmó que la categoría actualizada aparece en la tabla de Productos y que las eliminaciones responden `204`.
- Una solicitud con demora controlada mostró «Cargando…» hasta completarse. El navegador envió un UUID en `X-Request-Id` y `X-Client: ms-frontend`, leyó `X-Gateway: ms-gateway-server` y registró un preflight permitido `200` y otro rechazado `403`.
- Con Catálogo detenido, Categorías mostró el aviso `503` y Productos siguió mostrando el registro con «Servicio no disponible». Con Gateway detenido, Angular mostró el aviso de estado `0`. Tras levantar ambos servicios volvió la categoría real en la tabla.
- Se revisaron las vistas de escritorio y móvil. Los registros de prueba se eliminaron al terminar.

### Variantes de CORS con Config Server en GitHub

- Al retirar `X-Gateway` de `exposedHeaders` en `main` y reiniciar el Gateway, `GET /categoria` respondió `200`. La cabecera siguió presente en la respuesta de red y Angular registró `X-Gateway: null`.
- Al retirar `X-Client` de `allowedHeaders`, `OPTIONS /categoria` respondió `200` con una lista que omitía `X-Client`. Chrome bloqueó la solicitud y Angular mostró el aviso de CORS con estado `0`.
- Las dos cabeceras se restauraron en `main` y se reinició el Gateway. La [guía integral](documentacion/Guia_Integral_Microservicios_Tienda.docx) incluye las capturas y los commits de las pruebas.

## Guías 5 y 6 · Clientes y Pedidos

[Guía 5 · Clientes (Word)](documentacion/Guia_05_Clientes.docx) y [Guía 6 · Pedidos (Word)](documentacion/Guia_06_Pedidos.docx) contienen los contratos HTTP, los pasos de arranque y las capturas de las pruebas en Angular.

| Módulo | MySQL | Puerto | CRUD por Gateway | Angular |
| --- | --- | --- | --- | --- |
| [ms-cliente-service](backend/ms-cliente-service/pom.xml) | `ms_cliente` | `8084` | [GET /cliente](http://127.0.0.1:8080/cliente) | [Clientes](http://localhost:4200/clientes) |
| [ms-pedido-service](backend/ms-pedido-service/pom.xml) | `ms_pedido` | `8085` | [GET /pedido](http://127.0.0.1:8080/pedido) | [Pedidos](http://localhost:4200/pedidos) |

Cada módulo usa una cuenta MySQL propia. Config Server entrega el perfil `development` y Gateway descubre ambos servicios en Eureka. El CRUD de Clientes valida DNI de ocho dígitos y devuelve `409` si se intenta repetirlo. El CRUD de Pedidos usa un cliente y un producto por registro. El servidor toma el precio de Productos, calcula el total y conserva el precio unitario al editar el mismo producto.

Pedidos resuelve por OpenFeign `GET /cliente/{id}` y `GET /producto/{id}`. Si una referencia falla durante la lectura, el pedido conserva los identificadores y los importes. Al crear o actualizar, una referencia inexistente devuelve `404` y una dependencia indisponible devuelve `503`. [Eventos del circuito de Pedidos](http://127.0.0.1:8085/actuator/circuitbreakerevents)

### Verificación local · 16 de diciembre de 2026

- La [colección de Postman de Clientes y Pedidos](postman/Manufactura_Clientes_Pedidos.postman_collection.json) pasó 59 comprobaciones en 29 solicitudes mediante Newman. Los eventos de Actuator registraron éxito en ambos clientes Feign y el pedido mostró los datos actualizados por los otros servicios.
- En Chrome se probaron alta, listado, edición y eliminación desde Angular para ambos módulos. El pedido de prueba pasó de S/ 144,75 por tres unidades a S/ 193,00 por cuatro. Se confirmó con MySQL Shell que cada usuario accede a su propio esquema y tabla.
- Con Clientes detenido, la lectura de Pedidos mantuvo su total y devolvió `cliente: null`. Crear y actualizar devolvieron `503`. Tras restaurar Clientes, reapareció la referencia y se conservó el estado original del pedido.

```powershell
. .\entorno-local.ps1 -SinMySQL
npx.cmd --yes newman run .\postman\Manufactura_Clientes_Pedidos.postman_collection.json
```
