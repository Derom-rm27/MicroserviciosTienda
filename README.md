# Microservicios Tienda · Manufactura

Aplicación local de categorías, productos, clientes y pedidos. El backend usa Java 17, Maven y Spring Boot. El frontend usa Angular 22.

## Arranque desde un clon

1. Instala Java 17, Maven, PostgreSQL 16 y MySQL 8.4. Para el frontend usa Node.js 24. Para las pruebas manuales usa Postman Desktop y, para revisar las tablas, pgAdmin o Workbench.
2. Copia `.env.example` como `.env.local` en la raíz y define una contraseña local propia para `MANUFACTURA_CONFIG_PASSWORD`. Usa las instrucciones SQL de abajo para completar las credenciales de las bases.
3. Abre `backend/pom.xml` en IntelliJ IDEA como proyecto Maven. Selecciona JDK 17 como **Project SDK**. Sigue la [guía de Catálogo desde IntelliJ](documentacion/Catalogo_IntelliJ_Postman.md) para crear las configuraciones de ejecución e indicar `.env.local` como archivo de variables.
4. Inicia los servicios en el orden de la tabla. Para probar Catálogo desde Postman basta con llegar hasta la tercera fila.
5. Para usar Angular, entra a `frontend/ms-frontend`, ejecuta `npm ci` y `npm start`, y abre [localhost:4200](http://localhost:4200/).

Config Server descarga `config-data` desde GitHub en la rama `main`. Necesita acceso a GitHub al arrancar. Para aplicar un cambio de configuración, publícalo en esa rama y reinicia el servicio que consume el YAML. `MANUFACTURA_CONFIG_GIT_URI` permite indicar otro repositorio.

| Servicio | Clase de arranque | Puerto | Base |
| --- | --- | --- | --- |
| Config Server | `MsConfigServerApplication` | 7070 | |
| Eureka | `MsEurekaServerApplication` | 8761 | |
| Catálogo | `MsCatalogoServiceApplication` | 8081 | PostgreSQL `ms_catalogo` |
| Productos | `MsProductoServiceApplication` | 8083 | MySQL `ms_producto` |
| Clientes | `MsClienteServiceApplication` | 8084 | MySQL `ms_cliente` |
| Pedidos | `MsPedidoServiceApplication` | 8085 | MySQL `ms_pedido` |
| Gateway | `MsGatewayServerApplication` | 8080 | |

### PostgreSQL

En PowerShell 7, desde la raíz del repositorio y con `psql` disponible en `PATH`, ejecuta estos comandos. Usa la misma clave de Catálogo en `.env.local`. Si el rol ya existe, conserva su contraseña actual.

```powershell
$env:MANUFACTURA_CATALOGO_DB_PASSWORD = Read-Host 'Contraseña local para manufactura_catalogo' -MaskInput
try {
    psql -h 127.0.0.1 -p 5432 -U postgres -d postgres -W -f ./sql/postgresql/01_catalogo.sql
} finally {
    Remove-Item Env:MANUFACTURA_CATALOGO_DB_PASSWORD
}
```

El script crea `manufactura_catalogo` con permiso de inicio de sesión y lo hace propietario de `ms_catalogo` al crearla. Hibernate crea `public.categoria` en el primer arranque. Las [consultas de verificación](sql/postgresql/02_verificar_catalogo.sql) se pueden abrir en el Query Tool de pgAdmin.

### MySQL

Abre [01_bases_y_usuarios.sql](sql/mysql/01_bases_y_usuarios.sql) en Workbench conectado como administrador a `127.0.0.1:3306` y ejecuta el archivo completo. MySQL muestra una contraseña aleatoria por cuenta nueva. Copia las tres claves a sus variables `MANUFACTURA_*_DB_PASSWORD` en `.env.local`. En una instalación existente, conserva las claves de los usuarios ya creados. Cada usuario tiene permisos en su propio esquema y Hibernate crea las tablas al arrancar. La conexión JDBC requiere TLS local.

### Colecciones y guías

- [Catálogo directo y PostgreSQL](postman/Catalogo_PostgreSQL.postman_collection.json)
- [Categorías y Productos a través del Gateway](postman/Manufactura.postman_collection.json)
- [Clientes y Pedidos a través del Gateway](postman/Manufactura_Clientes_Pedidos.postman_collection.json)
- [Guía 5 · Clientes](documentacion/Guia_05_Clientes.docx)
- [Guía 6 · Pedidos](documentacion/Guia_06_Pedidos.docx)

Los scripts `backend-local.ps1` y `entorno-local.ps1` corresponden al equipo Windows donde se desarrolló el proyecto. Usan rutas de instalación y credenciales protegidas por Windows. Para otro equipo, usa el arranque desde IntelliJ y las credenciales locales de `.env.local`.
