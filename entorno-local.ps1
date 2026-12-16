param([switch] $SinMySQL)

function Get-CredencialMySqlManufactura {
    param(
        [Parameter(Mandatory)]
        [ValidateSet('root', 'producto', 'cliente', 'pedido')]
        [string] $Cuenta
    )

    $ruta = Join-Path $env:LOCALAPPDATA "Manufactura\credenciales\$Cuenta.xml"
    Import-Clixml -LiteralPath $ruta -ErrorAction Stop
}

& {
    $instalacion = Join-Path $env:LOCALAPPDATA 'Manufactura'
    $jdk = Join-Path $env:USERPROFILE '.jdks\jdk-17.0.21.1+2'
    $node = Join-Path $instalacion 'node-v24.24.0-win-x64'
    $npm = Join-Path $instalacion 'npm'
    $mysql = Join-Path $instalacion 'mysql-8.4.13.1-winx64\bin'
    $maven = Join-Path $env:ProgramFiles 'JetBrains\IntelliJ IDEA 2026.2.2\plugins\maven-plugin\lib\maven3'

    $servidor = Join-Path $mysql 'mysqld.exe'
    $configuracion = Join-Path $instalacion 'mysql\my.ini'
    $requeridos = @(
        (Join-Path $jdk 'bin\javac.exe')
        (Join-Path $node 'node.exe')
        (Join-Path $npm 'ng.cmd')
        (Join-Path $maven 'bin\mvn.cmd')
    )
    if (!$SinMySQL) {
        $requeridos += @($servidor, $configuracion)
    }
    foreach ($ruta in $requeridos) {
        if (!(Test-Path -LiteralPath $ruta -PathType Leaf)) {
            throw "Falta un archivo del entorno local: $ruta"
        }
    }

    $env:JAVA_HOME = $jdk
    $env:MAVEN_HOME = $maven
    $env:NPM_CONFIG_PREFIX = $npm
    $rutas = @((Join-Path $jdk 'bin'), $node, $npm, $mysql, (Join-Path $maven 'bin'))
    $rutasExistentes = $env:Path -split ';' | Where-Object { $_ -and $_ -notin $rutas }
    $env:Path = ($rutas + $rutasExistentes) -join ';'

    if ($SinMySQL) {
        Write-Host 'Entorno Manufactura activo en esta terminal.'
        return
    }

    $escucha = @(Get-NetTCPConnection -State Listen -LocalPort 3306 -ErrorAction SilentlyContinue)
    if (!$escucha.Count) {
        $opcion = '--defaults-file="{0}"' -f $configuracion
        $proceso = Start-Process -FilePath $servidor -ArgumentList $opcion -WindowStyle Hidden -PassThru
        $limite = (Get-Date).AddSeconds(20)
        do {
            if ($proceso.HasExited) {
                throw "MySQL se detuvo. Revisa $instalacion\mysql\mysql.err."
            }
            $escucha = Get-NetTCPConnection -State Listen -LocalPort 3306 -ErrorAction SilentlyContinue
            if ($escucha) { break }
            Start-Sleep -Milliseconds 250
        } while ((Get-Date) -lt $limite)

        if (!$escucha) {
            throw "MySQL no abrio el puerto 3306. Revisa $instalacion\mysql\mysql.err."
        }
    }

    foreach ($conexion in $escucha) {
        $proceso = Get-Process -Id $conexion.OwningProcess -ErrorAction SilentlyContinue
        if ($proceso.Path -ne $servidor -or $conexion.LocalAddress -ne '127.0.0.1') {
            throw 'El puerto 3306 pertenece a otro proceso o tiene una direccion de escucha distinta.'
        }
    }

    Write-Host 'Entorno Manufactura activo. MySQL escucha en 127.0.0.1:3306.'
}
