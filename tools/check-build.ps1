# Verifie si le frontend compile est absent ou plus ancien que les sources.
# Code de sortie : 1 = compilation necessaire, 0 = a jour.
$ErrorActionPreference = 'SilentlyContinue'
$index = Join-Path $PSScriptRoot '..\target\classes\static\index.html'
if (-not (Test-Path $index)) { exit 1 }
$indexDate = (Get-Item $index).LastWriteTime
$sources = Get-ChildItem (Join-Path $PSScriptRoot '..\src\main\webapp') -Recurse -File
$newest = ($sources | Measure-Object -Property LastWriteTime -Maximum).Maximum
if ($newest -and $newest -gt $indexDate) { exit 1 }
exit 0
