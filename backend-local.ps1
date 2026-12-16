[CmdletBinding()]
param(
    [ValidateSet('Iniciar', 'Detener', 'Estado')]
    [string] $Accion = 'Iniciar',
    [switch] $SinCompilar,
    [int[]] $Puertos
)

$ErrorActionPreference = 'Stop'
$runtime = Join-Path $env:LOCALAPPDATA 'Manufactura\backend'
$credenciales = Join-Path $env:LOCALAPPDATA 'Manufactura\credenciales'
$servicios = [ordered]@{
    'ms-config-server' = 7070
    'ms-eureka-server' = 8761
    'ms-catalogo-service' = 8081
    'ms-catalogo-service-8082' = 8082
    'ms-producto-service' = 8083
    'ms-cliente-service' = 8084
    'ms-pedido-service' = 8085
    'ms-gateway-server' = 8080
}
$cuentasMySql = @{
    'ms-producto-service' = 'producto'
    'ms-cliente-service' = 'cliente'
    'ms-pedido-service' = 'pedido'
}

if ($Puertos) {
    foreach ($puerto in $Puertos) {
        if ($puerto -notin $servicios.Values) {
            throw "El puerto $puerto no pertenece al backend de Manufactura."
        }
    }
    $seleccionados = [ordered]@{}
    foreach ($servicio in $servicios.GetEnumerator()) {
        if ($servicio.Value -in $Puertos) {
            $seleccionados[$servicio.Key] = $servicio.Value
        }
    }
    $servicios = $seleccionados
}

function Obtener-Jar([string] $Nombre) {
    $artefacto = $Nombre -replace '-8082$', ''
    Join-Path $PSScriptRoot "backend\$artefacto\target\$artefacto.jar"
}

function Obtener-Argumentos([string] $Nombre) {
    $argumentos = '-jar "{0}"' -f (Obtener-Jar $Nombre)
    if ($Nombre -eq 'ms-catalogo-service-8082') {
        $argumentos += ' --server.port=8082'
    }
    $argumentos
}

function Buscar-Proceso([string] $Nombre) {
    $argumento = ' ' + (Obtener-Argumentos $Nombre).Replace('"', '')
    Get-CimInstance Win32_Process -Filter "Name = 'java.exe'" | Where-Object {
        ([string]$_.CommandLine).Replace('"', '').TrimEnd().EndsWith(
            $argumento, [StringComparison]::OrdinalIgnoreCase)
    }
}

function Mostrar-Estado {
    foreach ($servicio in $servicios.GetEnumerator()) {
        $proceso = Buscar-Proceso $servicio.Key | Select-Object -First 1
        $escucha = $null
        if ($proceso) {
            $escucha = Get-NetTCPConnection -State Listen -LocalAddress 127.0.0.1 -LocalPort $servicio.Value -OwningProcess $proceso.ProcessId -ErrorAction SilentlyContinue
        }
        [pscustomobject]@{
            Servicio = $servicio.Key
            Puerto = $servicio.Value
            Estado = if ($escucha) { 'Activo' } elseif ($proceso) { 'Arrancando' } else { 'Detenido' }
            PID = $proceso.ProcessId
        }
    }
}

function Esperar-HTTP([string] $Uri, [hashtable] $Cabeceras, [Diagnostics.Process] $Proceso) {
    $limite = (Get-Date).AddSeconds(75)
    do {
        if ($Proceso -and $Proceso.HasExited) {
            throw "El proceso terminó antes de responder en $Uri. Revisa los registros en $runtime."
        }
        try {
            $respuesta = Invoke-WebRequest -Uri $Uri -Headers $Cabeceras -UseBasicParsing -TimeoutSec 3
            if ($respuesta.StatusCode -eq 200) { return }
        } catch {
            Start-Sleep -Seconds 1
        }
    } while ((Get-Date) -lt $limite)

    throw "Sin respuesta en $Uri. Revisa los registros en $runtime."
}

function Iniciar-Servicio([string] $Nombre, [hashtable] $Variables) {
    $java = Join-Path $env:JAVA_HOME 'bin\java.exe'
    $anteriores = @{}
    foreach ($entrada in $Variables.GetEnumerator()) {
        $anteriores[$entrada.Key] = [Environment]::GetEnvironmentVariable($entrada.Key, 'Process')
        [Environment]::SetEnvironmentVariable($entrada.Key, $entrada.Value, 'Process')
    }

    try {
        $argumentos = '-Xms32m -Xmx192m -XX:ActiveProcessorCount=4 ' + (Obtener-Argumentos $Nombre)
        Start-Process -FilePath $java -ArgumentList $argumentos -WorkingDirectory $PSScriptRoot -WindowStyle Hidden -PassThru -RedirectStandardOutput (Join-Path $runtime "$Nombre.log") -RedirectStandardError (Join-Path $runtime "$Nombre.err.log")
    } finally {
        foreach ($entrada in $anteriores.GetEnumerator()) {
            if ($null -eq $entrada.Value) {
                Remove-Item -LiteralPath "Env:$($entrada.Key)" -ErrorAction SilentlyContinue
            } else {
                [Environment]::SetEnvironmentVariable($entrada.Key, $entrada.Value, 'Process')
            }
        }
    }
}

New-Item -ItemType Directory -Path $runtime -Force | Out-Null
$bloqueo = [IO.File]::Open((Join-Path $runtime 'backend.lock'), 'OpenOrCreate', 'ReadWrite', 'None')
try {
    if ($Accion -eq 'Estado') {
        Mostrar-Estado
        return
    }

    if ($Accion -eq 'Detener') {
        $nombres = [string[]]@($servicios.Keys)
        [array]::Reverse($nombres)
        foreach ($nombre in $nombres) {
            Buscar-Proceso $nombre | ForEach-Object { Stop-Process -Id $_.ProcessId }
        }
        Mostrar-Estado
        return
    }

    $usaMySql = @($servicios.Keys | Where-Object { $cuentasMySql.ContainsKey($_) }).Count -gt 0
    . (Join-Path $PSScriptRoot 'entorno-local.ps1') -SinMySQL:(!$usaMySql)

    $existentes = @{}
    foreach ($servicio in $servicios.GetEnumerator()) {
        $proceso = Buscar-Proceso $servicio.Key | Select-Object -First 1
        if ($proceso) {
            $existentes[$servicio.Key] = Get-Process -Id $proceso.ProcessId
        } elseif (Get-NetTCPConnection -State Listen -LocalPort $servicio.Value -ErrorAction SilentlyContinue) {
            throw "El puerto $($servicio.Value) ya está ocupado por otro proceso."
        }
    }

    if (!$SinCompilar -and !$Puertos -and $existentes.Count -eq 0) {
        & mvn.cmd -B -ntp -f (Join-Path $PSScriptRoot 'backend\pom.xml') package
        if ($LASTEXITCODE -ne 0) { throw 'No se pudo compilar el backend.' }
    }
    foreach ($nombre in $servicios.Keys) {
        $jar = Obtener-Jar $nombre
        if (!(Test-Path -LiteralPath $jar -PathType Leaf)) {
            throw "Falta $jar. Detén los servicios y ejecuta el arranque con compilación."
        }
    }

    $configFile = Join-Path $credenciales 'config-server.xml'
    if (!(Test-Path -LiteralPath $configFile)) {
        $buffer = New-Object byte[] 24
        $aleatorio = [Security.Cryptography.RandomNumberGenerator]::Create()
        try {
            $aleatorio.GetBytes($buffer)
        } finally {
            $aleatorio.Dispose()
        }
        $clave = ConvertTo-SecureString ([Convert]::ToBase64String($buffer)) -AsPlainText -Force
        [pscredential]::new('manufactura', $clave) | Export-Clixml -LiteralPath $configFile
    }

    $config = Import-Clixml -LiteralPath $configFile
    $configPath = (Join-Path $PSScriptRoot 'config-data') + [IO.Path]::DirectorySeparatorChar
    $comunes = @{
        MANUFACTURA_CONFIG_USER = $config.UserName
        MANUFACTURA_CONFIG_PASSWORD = $config.GetNetworkCredential().Password
        MANUFACTURA_CONFIG_URL = 'http://127.0.0.1:7070'
    }
    $configVariables = $comunes + @{ MANUFACTURA_CONFIG_LOCATION = ([uri]$configPath).AbsoluteUri }
    $basico = [Text.Encoding]::UTF8.GetBytes("$($config.UserName):$($config.GetNetworkCredential().Password)")
    $cabecerasConfig = @{ Authorization = 'Basic ' + [Convert]::ToBase64String($basico) }

    $nuevos = @()
    try {
        foreach ($servicio in $servicios.GetEnumerator()) {
            $nombre = $servicio.Key
            $variables = $comunes
            $cabeceras = @{}
            if ($nombre -eq 'ms-config-server') {
                $variables = $configVariables
                $cabeceras = $cabecerasConfig
            } elseif ($nombre -in 'ms-catalogo-service', 'ms-catalogo-service-8082') {
                $catalogo = Import-Clixml -LiteralPath (Join-Path $credenciales 'catalogo.xml')
                $variables = $comunes + @{
                    MANUFACTURA_CATALOGO_DB_USER = $catalogo.UserName
                    MANUFACTURA_CATALOGO_DB_PASSWORD = $catalogo.GetNetworkCredential().Password
                    PORT = [string]$servicio.Value
                }
            } elseif ($cuentasMySql.ContainsKey($nombre)) {
                $cuenta = $cuentasMySql[$nombre]
                $acceso = Import-Clixml -LiteralPath (Join-Path $credenciales "$cuenta.xml")
                $prefijo = 'MANUFACTURA_' + $cuenta.ToUpperInvariant() + '_DB_'
                $variables = $comunes + @{}
                $variables[$prefijo + 'USER'] = $acceso.UserName
                $variables[$prefijo + 'PASSWORD'] = $acceso.GetNetworkCredential().Password
            }

            $proceso = $existentes[$nombre]
            if (!$proceso) {
                $proceso = Iniciar-Servicio $nombre $variables
                $nuevos += $proceso
            }
            Esperar-HTTP "http://127.0.0.1:$($servicio.Value)/actuator/health" $cabeceras $proceso
            Write-Host "$nombre listo en el puerto $($servicio.Value)."
        }

        if (!$Puertos) {
            Esperar-HTTP 'http://127.0.0.1:8080/categoria' @{}
            Esperar-HTTP 'http://127.0.0.1:8080/producto' @{}
            Esperar-HTTP 'http://127.0.0.1:8080/cliente' @{}
            Esperar-HTTP 'http://127.0.0.1:8080/pedido' @{}
        }
        Mostrar-Estado
    } catch {
        foreach ($proceso in $nuevos) {
            if (!$proceso.HasExited) { $proceso | Stop-Process -ErrorAction SilentlyContinue }
        }
        throw
    }
} finally {
    $bloqueo.Dispose()
}
