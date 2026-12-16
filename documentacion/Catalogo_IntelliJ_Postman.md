# Arrancar Catálogo en IntelliJ y comprobar PostgreSQL

## 1. Abrir el proyecto

1. En IntelliJ IDEA selecciona **File → Open** y abre `backend/pom.xml`. Elige **Open as Project** y espera a que Maven importe los módulos.
2. En **File → Project Structure → Project** selecciona JDK 17 en **SDK**.
3. Si estás en un equipo nuevo, [prepara la base y `.env.local`](../README.md#postgresql). Para el equipo original, usa la [sección de credenciales de abajo](#credenciales-del-equipo-original).

## 2. Arrancar los tres servicios

Si ya levantaste el proyecto con `backend-local.ps1`, puedes conservar Config Server y Eureka y detener solo el Catálogo del puerto `8081` antes de pasar a IntelliJ.

```powershell
.\backend-local.ps1 -Accion Detener -Puertos 8081
```

Para cada servicio que necesites iniciar en IntelliJ, abre **Run → Edit Configurations → + → Application**. En **Main class** elige la clase de la tabla y, en **Use classpath of module**, su módulo Maven. Selecciona JDK 17 y pon **Working directory** en la raíz del repositorio, la carpeta que contiene `config-data`. En **Environment variables**, usa el selector para cargar `.env.local`. Aplica y pulsa **Run** en el orden indicado. [Variables de ejecución en IntelliJ](https://www.jetbrains.com/help/idea/program-arguments-and-environment-variables.html)

| Orden | Clase principal | Módulo | Confirma que arrancó |
| --- | --- | --- | --- |
| 1 | `com.ejemplo.msconfig.MsConfigServerApplication` | `ms-config-server` | La consola muestra el arranque en `7070` |
| 2 | `com.ejemplo.mseureka.MsEurekaServerApplication` | `ms-eureka-server` | Abre [Eureka](http://127.0.0.1:8761/) |
| 3 | `com.ejemplo.mscatalogo.MsCatalogoServiceApplication` | `ms-catalogo-service` | Abre [Actuator de Catálogo](http://127.0.0.1:8081/actuator/health) y comprueba `UP` |

Catálogo lee su conexión JDBC de [la configuración `development`](../config-data/ms-catalogo-service-development.yml). Si el puerto `8081` está ocupado, detén la otra instancia o asigna `--server.port=8091` en **Program arguments** de Catálogo y cambia el puerto de las solicitudes de Postman.

### Credenciales del equipo original

Si usas `D:\MANUFACTURA` con los accesos ya guardados en Windows, ejecuta esto desde la raíz en PowerShell. Crea `.env.local` solo si todavía no existe y guarda ahí las credenciales de Config Server y Catálogo para IntelliJ. Mantén ese archivo en tu equipo.

```powershell
if (!(Test-Path .env.local)) {
    $dir = Join-Path $env:LOCALAPPDATA 'Manufactura\credenciales'
    $config = Import-Clixml (Join-Path $dir 'config-server.xml')
    $catalogo = Import-Clixml (Join-Path $dir 'catalogo.xml')
    @(
        "MANUFACTURA_CONFIG_USER=$($config.UserName)"
        "MANUFACTURA_CONFIG_PASSWORD=$($config.GetNetworkCredential().Password)"
        "MANUFACTURA_CATALOGO_DB_USER=$($catalogo.UserName)"
        "MANUFACTURA_CATALOGO_DB_PASSWORD=$($catalogo.GetNetworkCredential().Password)"
    ) | Set-Content -LiteralPath .env.local -Encoding utf8
}
```

## 3. Probar en Postman y comprobar la misma fila en pgAdmin

1. En Postman Desktop crea una solicitud `POST http://127.0.0.1:8081/categoria`. En **Body → raw → JSON** pega el ejemplo y pulsa **Send**.

   ```json
   { "nombre": "Categoría prueba IntelliJ" }
   ```

2. Comprueba el estado `201 Created` y copia el `id` que trae la respuesta.
3. En pgAdmin abre **Manufactura - Catálogo → Databases → ms_catalogo → Query Tool**. Ejecuta [02_verificar_catalogo.sql](../sql/postgresql/02_verificar_catalogo.sql) y comprueba que la fila tiene el mismo `id` y nombre de Postman. Esa fila confirma que Catálogo escribió en PostgreSQL.
4. Vuelve a Postman y envía `DELETE http://127.0.0.1:8081/categoria/ID`, reemplazando `ID` por el número devuelto. Espera `204 No Content`. Repite la consulta en pgAdmin para comprobar que esa fila desapareció.

Para probar todo el CRUD, importa [Catalogo_PostgreSQL.postman_collection.json](../postman/Catalogo_PostgreSQL.postman_collection.json) y elige **Run collection**. Usa `catalogoUrl` con el puerto de tu instancia. Este recorrido crea, actualiza y elimina su propio registro temporal. [Ejecutar una colección en Postman](https://learning.postman.com/docs/tests-and-scripts/running-collections/intro-to-collection-runs/configure-collection-run/)
