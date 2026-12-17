$ErrorActionPreference = 'Stop'
$baseLocal = Join-Path $env:LOCALAPPDATA 'Manufactura'
$carpeta = Join-Path $baseLocal 'credenciales'

function Obtener-Cuenta([string] $Nombre) {
    $archivo = Join-Path $carpeta "$Nombre.xml"
    if (!(Test-Path -LiteralPath $archivo)) {
        $aleatorio = [Security.Cryptography.RandomNumberGenerator]::Create()
        try {
            $bytes = New-Object byte[] 24
            $aleatorio.GetBytes($bytes)
            $clave = ([BitConverter]::ToString($bytes)).Replace('-', '')
        } finally {
            $aleatorio.Dispose()
        }
        $protegida = ConvertTo-SecureString $clave -AsPlainText -Force
        [pscredential]::new("manufactura_$Nombre", $protegida) | Export-Clixml -LiteralPath $archivo
    }
    Import-Clixml -LiteralPath $archivo
}

. (Join-Path $PSScriptRoot 'entorno-local.ps1')
$psql = (Get-Command psql.exe -ErrorAction SilentlyContinue).Source
if (!$psql) { $psql = Join-Path $env:ProgramFiles 'PostgreSQL\16\bin\psql.exe' }
$postgres = Import-Clixml -LiteralPath (Join-Path $carpeta 'postgres.xml')
$caja = Obtener-Cuenta 'caja'
$pgAnterior = $env:PGPASSWORD
$cajaAnterior = $env:MANUFACTURA_CAJA_DB_PASSWORD
try {
    $env:PGPASSWORD = $postgres.GetNetworkCredential().Password
    $env:MANUFACTURA_CAJA_DB_PASSWORD = $caja.GetNetworkCredential().Password
    & $psql -X -w -q -h 127.0.0.1 -p 5432 -U $postgres.UserName -d postgres `
        -f (Join-Path $PSScriptRoot 'sql/postgresql/03_caja.sql')
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo preparar PostgreSQL para Caja.' }
    $env:PGPASSWORD = $env:MANUFACTURA_CAJA_DB_PASSWORD
    & $psql -X -w -qAt -h 127.0.0.1 -p 5432 -U $caja.UserName -d ms_caja -c 'SELECT current_database();'
    if ($LASTEXITCODE -ne 0) { throw 'No se pudo comprobar la cuenta de Caja.' }
} finally {
    $env:PGPASSWORD = $pgAnterior
    $env:MANUFACTURA_CAJA_DB_PASSWORD = $cajaAnterior
}

$mysql = (Get-Command mysql.exe).Source
$root = Get-CredencialMySqlManufactura root
$mysqlAnterior = $env:MYSQL_PWD
try {
    foreach ($nombre in 'inventario', 'compra') {
        $cuenta = Obtener-Cuenta $nombre
        $clave = $cuenta.GetNetworkCredential().Password
        if ($clave -notmatch '^[A-F0-9]{48}$') { throw "La credencial local de $nombre tiene un formato inesperado." }
        $sql = @"
CREATE DATABASE IF NOT EXISTS ms_$nombre CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE USER IF NOT EXISTS 'manufactura_$nombre'@'localhost' IDENTIFIED BY '$clave';
GRANT ALL PRIVILEGES ON ms_$nombre.* TO 'manufactura_$nombre'@'localhost';
"@
        $env:MYSQL_PWD = $root.GetNetworkCredential().Password
        $sql | & $mysql --no-defaults -h 127.0.0.1 -P 3306 -u $root.UserName --ssl-mode=REQUIRED --batch
        if ($LASTEXITCODE -ne 0) { throw "No se pudo preparar MySQL para $nombre." }
        $env:MYSQL_PWD = $clave
        & $mysql --no-defaults -h 127.0.0.1 -P 3306 -u $cuenta.UserName --ssl-mode=REQUIRED `
            "--database=ms_$nombre" --batch --skip-column-names --execute 'SELECT DATABASE();'
        if ($LASTEXITCODE -ne 0) { throw "No se pudo comprobar la cuenta de $nombre." }
    }
} finally {
    $env:MYSQL_PWD = $mysqlAnterior
}
