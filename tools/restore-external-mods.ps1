param(
    [Parameter(Mandatory = $true)][string]$ModsDirectory,
    [switch]$VerifyOnly
)
$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path $PSScriptRoot -Parent
$lock = Get-Content (Join-Path $repoRoot 'pack-lock.json') -Raw | ConvertFrom-Json
$externalMods = @($lock.externalMods | Where-Object {$null -ne $_ -and $_.enabled})
# The native bridge uses only the two local forks and CurseForge pins.
if ($externalMods.Count) { throw 'No external downloads are approved for this build. Review new pins before enabling them.' }
if ($VerifyOnly -and !(Test-Path -LiteralPath $ModsDirectory -PathType Container)) { throw "Mods directory is missing: $ModsDirectory" }
