param(
    [Parameter(Mandatory = $true)][string]$ModsDirectory,
    [switch]$VerifyOnly
)
$ErrorActionPreference = 'Stop'
$repoRoot = Split-Path $PSScriptRoot -Parent
$lock = Get-Content (Join-Path $repoRoot 'pack-lock.json') -Raw | ConvertFrom-Json
$externalMods = @($lock.externalMods | Where-Object {$null -ne $_ -and $_.enabled})
if ($VerifyOnly -and !(Test-Path -LiteralPath $ModsDirectory)) { throw "Mods directory is missing: $ModsDirectory" }
if (!(Test-Path -LiteralPath $ModsDirectory)) { New-Item -ItemType Directory -Path $ModsDirectory | Out-Null }
$destination = (Resolve-Path -LiteralPath $ModsDirectory).Path
foreach ($mod in $externalMods) {
    if ([IO.Path]::GetFileName($mod.fileName) -ne $mod.fileName -or !$mod.fileName.EndsWith('.jar')) { throw 'Unsafe external mod filename.' }
    $target = Join-Path $destination $mod.fileName
    if ($mod.filePattern -ne 'cc-tweaked-*.jar') { throw 'Unreviewed external mod filename pattern.' }
    $stale = @(Get-ChildItem -LiteralPath $destination -File | Where-Object {$_.Name -like $mod.filePattern -and $_.Name -ne $mod.fileName})
    if ($stale.Count) { throw "Back up the existing CC: Tweaked JAR and move it out of mods before installing $($mod.fileName). No existing file was changed." }
    if (Test-Path -LiteralPath $target) {
        if ((Get-Item -LiteralPath $target).Length -ne $mod.size -or (Get-FileHash -LiteralPath $target -Algorithm SHA512).Hash -ne $mod.sha512) {
            throw "External mod differs from the pin; preserve it before replacement: $target"
        }
        Write-Host "Verified external mod: $($mod.fileName)"
        continue
    }
    if ($VerifyOnly) { throw "Pinned external mod is missing: $target" }
    if (Get-Process java,javaw -ErrorAction SilentlyContinue) { throw 'Close Minecraft before installing external mods.' }
    $uri = [uri]$mod.url
    if ($mod.source -ne 'modrinth' -or $uri.Scheme -ne 'https' -or $uri.Host -ne 'cdn.modrinth.com') { throw 'Unsupported external download source.' }
    $temporary = Join-Path $destination ('.download-' + [guid]::NewGuid().ToString('N'))
    try {
        Invoke-WebRequest -Uri $uri.AbsoluteUri -OutFile $temporary -TimeoutSec 120 -Headers @{'User-Agent'='NewWorld-Modpack-Maintenance/1.0'}
        if ((Get-Item -LiteralPath $temporary).Length -ne $mod.size -or (Get-FileHash -LiteralPath $temporary -Algorithm SHA512).Hash -ne $mod.sha512) { throw 'External mod download does not match the published pin.' }
        $archive = [IO.Compression.ZipFile]::OpenRead($temporary)
        try { if (!$archive.Entries.Count) { throw 'Empty external mod archive.' } } finally { $archive.Dispose() }
        Move-Item -LiteralPath $temporary -Destination $target
        Write-Host "Installed pinned external mod: $($mod.fileName)"
    } finally {
        if (Test-Path -LiteralPath $temporary) { Remove-Item -LiteralPath $temporary }
    }
}
