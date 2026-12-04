# Inicia el backend MODEPSA leyendo la configuracion local del archivo .env
# Uso:  .\iniciar-backend.ps1            (compila solo si aun no existe el .jar)
#       .\iniciar-backend.ps1 -Compilar  (vuelve a compilar antes de iniciar)
param([switch]$Compilar)

$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot

# 1. Leer .env (los valores vacios se omiten para usar los de application.properties)
if (-not (Test-Path '.env')) {
    Write-Host "No existe el archivo .env. Copie .env.example como .env y complete sus valores:" -ForegroundColor Yellow
    Write-Host "    Copy-Item .env.example .env" -ForegroundColor Yellow
    exit 1
}
$lineas = Get-Content '.env'
foreach ($linea in $lineas) {
    $texto = $linea.Trim()
    if ($texto -eq '' -or $texto.StartsWith('#') -or -not $texto.Contains('=')) { continue }
    $i = $texto.IndexOf('=')
    $nombre = $texto.Substring(0, $i).Trim()
    $valor = $texto.Substring($i + 1).Trim().Trim('"').Trim("'")
    if ($valor -ne '') { Set-Item -Path "Env:$nombre" -Value $valor }
}

# 2. Clave JWT: si esta vacia, se genera una aleatoria y se guarda en .env
if ([string]::IsNullOrWhiteSpace($env:MODEPSA_JWT_SECRET)) {
    $bytes = New-Object byte[] 48
    [System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes)
    $env:MODEPSA_JWT_SECRET = [Convert]::ToBase64String($bytes)
    $nuevas = $lineas | ForEach-Object { if ($_ -match '^\s*MODEPSA_JWT_SECRET\s*=') { "MODEPSA_JWT_SECRET=$($env:MODEPSA_JWT_SECRET)" } else { $_ } }
    if (-not ($lineas -match '^\s*MODEPSA_JWT_SECRET\s*=')) { $nuevas += "MODEPSA_JWT_SECRET=$($env:MODEPSA_JWT_SECRET)" }
    Set-Content -Path '.env' -Value $nuevas -Encoding ASCII
    Write-Host "Se genero una clave JWT aleatoria y se guardo en .env" -ForegroundColor Cyan
}
if ($env:MODEPSA_JWT_SECRET.Length -lt 32) {
    Write-Host "MODEPSA_JWT_SECRET debe tener al menos 32 caracteres (revise .env)." -ForegroundColor Red
    exit 1
}

# 3. Compilar si hace falta (con el wrapper; si no hay internet, con el Maven ya descargado en modo offline)
$jar = 'target\modepsa-api-0.0.1-SNAPSHOT.jar'
if ($Compilar -or -not (Test-Path $jar)) {
    Write-Host "Compilando el backend..." -ForegroundColor Cyan
    & .\mvnw.cmd -q -DskipTests package
    if ($LASTEXITCODE -ne 0) {
        $mvn = Get-ChildItem "$env:USERPROFILE\.m2\wrapper\dists" -Recurse -Filter 'mvn.cmd' -ErrorAction SilentlyContinue |
            Where-Object { $_.Directory.Name -eq 'bin' } | Select-Object -First 1
        if (-not $mvn) { Write-Host "No se pudo compilar: revise su conexion a internet." -ForegroundColor Red; exit 1 }
        Write-Host "Reintentando sin internet con $($mvn.FullName)" -ForegroundColor Yellow
        & $mvn.FullName -o -q -DskipTests package
        if ($LASTEXITCODE -ne 0) { Write-Host "No se pudo compilar el backend." -ForegroundColor Red; exit 1 }
    }
}

# 4. Iniciar
$puerto = if ($env:PORT) { $env:PORT } else { '8080' }
Write-Host "Iniciando backend en http://localhost:$puerto (Ctrl + C para detener)" -ForegroundColor Green
java -jar $jar
