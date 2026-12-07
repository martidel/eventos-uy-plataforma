<#
.SYNOPSIS
  Baja el contrato del Servidor Central (WSDL y XSD) y lo guarda en el sitio.

.DESCRIPTION
  El sitio genera su cliente de servicios web (las clases del paquete
  "servicios") con wsimport, a partir de una COPIA del contrato guardada en
  src\main\resources\wsdl. Se usa una copia y no la direccion del servicio para
  que el sitio compile aunque el Servidor Central este apagado.

  Esa copia hay que volver a bajarla cada vez que cambia el contrato: una
  operacion nueva, un parametro distinto o un campo nuevo en un DT. Despues se
  recompila el sitio y se commitean los archivos de src\main\resources\wsdl.

  El Servidor Central tiene que estar corriendo (servidor.jar, o en el otro
  repositorio: .\mvnw.cmd -pl estacion-trabajo exec:java).

  El WSDL publicado no trae los tipos de datos: los importa desde otro
  documento (?xsd=1). El script baja los dos y cambia la referencia para que
  apunte al archivo local.

  Funciona con el PowerShell que viene con Windows (5.1).

.PARAMETER Url
  Direccion del servicio. Por defecto, http://localhost:9128/eventosuy

.EXAMPLE
  .\scripts\actualizar-wsdl.ps1
  .\scripts\actualizar-wsdl.ps1 -Url http://192.168.1.20:9128/eventosuy
#>

[CmdletBinding()]
param(
    [string]$Url = "http://localhost:9128/eventosuy"
)

$ErrorActionPreference = "Stop"

$Raiz = (Resolve-Path (Join-Path $PSScriptRoot "..")).Path
$Destino = Join-Path $Raiz "src\main\resources\wsdl"
New-Item -ItemType Directory -Force -Path $Destino | Out-Null

# UTF-8 sin BOM: con BOM, algunas herramientas de XML no leen el archivo.
$Utf8 = New-Object System.Text.UTF8Encoding $false

$Cliente = New-Object System.Net.WebClient
$Cliente.Encoding = [System.Text.Encoding]::UTF8

try {
    $Wsdl = $Cliente.DownloadString($Url + "?wsdl")
} catch {
    throw "No se pudo bajar el WSDL desde $Url. Verificar que el Servidor Central este corriendo."
}

# Los XSD de una version anterior se borran: si el contrato cambio, sobrarian.
Get-ChildItem -Path $Destino -Filter "eventosuy_schema*.xsd" | Remove-Item -Force

$Numero = 0
foreach ($Coincidencia in [regex]::Matches($Wsdl, 'schemaLocation="([^"]+)"')) {
    $Numero++
    $Ubicacion = $Coincidencia.Groups[1].Value
    $Nombre = "eventosuy_schema$Numero.xsd"
    $Xsd = $Cliente.DownloadString($Ubicacion.Replace("&amp;", "&"))
    [System.IO.File]::WriteAllText((Join-Path $Destino $Nombre), $Xsd, $Utf8)
    $Wsdl = $Wsdl.Replace("schemaLocation=""$Ubicacion""", "schemaLocation=""$Nombre""")
}

[System.IO.File]::WriteAllText((Join-Path $Destino "eventosuy.wsdl"), $Wsdl, $Utf8)

Write-Host "Contrato guardado en src\main\resources\wsdl ($Numero XSD)." -ForegroundColor Green
Write-Host "Ahora recompilar el sitio (.\mvnw.cmd package, o Maven > Reload y Build en IntelliJ)"
Write-Host "y commitear los archivos de src\main\resources\wsdl."
