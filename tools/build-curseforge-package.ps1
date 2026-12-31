param(
    [string]$OutputDirectory = (Join-Path $PSScriptRoot '..\dist'),
    [string]$ExternalModsDirectory
)

$ErrorActionPreference = 'Stop'
$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$manifestPath = Join-Path $repoRoot 'manifest.json'

if (-not (Test-Path -LiteralPath $manifestPath)) {
    throw 'manifest.json is missing. Run refresh-from-instance.ps1 first.'
}

$staging = Join-Path ([System.IO.Path]::GetTempPath()) ('new-world-pack-' + [guid]::NewGuid().ToString('N'))
$overrides = Join-Path $staging 'overrides'
New-Item -ItemType Directory -Path $overrides -Force | Out-Null

try {
    Copy-Item -LiteralPath $manifestPath -Destination $staging
    foreach ($folder in @('config', 'defaultconfigs', 'kubejs')) {
        $source = Join-Path $repoRoot $folder
        if (Test-Path -LiteralPath $source) {
            if ($folder -ne 'config') {
                Copy-Item -LiteralPath $source -Destination $overrides -Recurse -Force
                continue
            }
            # Build the schematic folder from the public list below, never a local bridge draft.
            $targetConfig = Join-Path $overrides 'config'
            New-Item -ItemType Directory -Path $targetConfig -Force | Out-Null
            Get-ChildItem -LiteralPath $source -Force | Where-Object {
                $_.Name -notin @('worldedit','Advancedperipherals','computercraft-client.toml','computercraft-server.toml')
            } |
                Copy-Item -Destination $targetConfig -Recurse -Force
            $worldEdit = Join-Path $source 'worldedit'
            if (Test-Path -LiteralPath $worldEdit) {
                $targetWE = Join-Path $targetConfig 'worldedit'
                New-Item -ItemType Directory -Path $targetWE -Force | Out-Null
                Get-ChildItem -LiteralPath $worldEdit -Force | Where-Object { $_.Name -ne 'schematics' } |
                    Copy-Item -Destination $targetWE -Recurse -Force
            }
        }
    }

    # Package the 29 public ship schematics. Keep personal layouts and saves out.
    $schematicRoot = Join-Path $overrides 'config/worldedit/schematics'
    New-Item -ItemType Directory -Path $schematicRoot -Force | Out-Null
    foreach ($name in @('nw_sample_scanner.schem','nw_refit_arm.schem')) {
        Copy-Item -LiteralPath (Join-Path $repoRoot "structures/nw_lab/$name") -Destination $schematicRoot
    }

    foreach ($id in @('galley','nursery','wash','infirmary','archive','bridge')) {
        Copy-Item -LiteralPath (Join-Path $repoRoot "structures/nw_deck/nw_$id.schem") -Destination $schematicRoot
    }

    foreach ($id in @('mx_fe','mx_motor','mx_warp','mx_set','arc','shield','gravity','radar','mining','systems','wall_ship','wall_nav','wall_mine','walls','lights','bridge_demo','dekor','dekor2','food','care','lab')) {
        Copy-Item -LiteralPath (Join-Path $repoRoot "structures/nw_kit/nw_$id.schem") -Destination $schematicRoot
    }

    # Do not ship per-machine KubeJS authentication, even if the file exists locally.
    [IO.File]::WriteAllText((Join-Path $overrides 'kubejs/config/web_server.json'), '{"enabled":false}')
    $overrideMods = Join-Path $overrides 'mods'
    New-Item -ItemType Directory -Path $overrideMods -Force | Out-Null
    foreach ($pattern in @('NewWorldCore-*.jar', 'DoctorWhoMod-*.jar')) {
        $matches = @(Get-ChildItem -Path (Join-Path (Join-Path $repoRoot 'mods') $pattern) -File)
        if ($matches.Count -ne 1) {
            throw "Expected exactly one custom mod matching $pattern, found $($matches.Count)."
        }
        Copy-Item -LiteralPath $matches[0].FullName -Destination $overrideMods
    }
    # The bridge has no external pin. Only explicitly locked external mods may be packaged.
    if ($ExternalModsDirectory) {
        # Verify a local cache for offline builds. Only copy explicit external pins.
        $external = (Get-Content -LiteralPath (Join-Path $repoRoot 'pack-lock.json') -Raw | ConvertFrom-Json).externalMods
        foreach ($pin in $external) {
            if (!$pin.enabled) { continue }
            if ([IO.Path]::GetFileName($pin.fileName) -ne $pin.fileName -or !$pin.fileName.EndsWith('.jar')) { throw 'Invalid external pin' }
            $jar = Join-Path $ExternalModsDirectory $pin.fileName
            if ((Get-FileHash -Algorithm SHA512 -LiteralPath $jar).Hash -ne $pin.sha512) { throw 'External mod hash mismatch' }
            Copy-Item -LiteralPath $jar -Destination $overrideMods
        }
        & (Join-Path $PSScriptRoot 'restore-external-mods.ps1') -ModsDirectory $overrideMods -VerifyOnly
    } else {
        & (Join-Path $PSScriptRoot 'restore-external-mods.ps1') -ModsDirectory $overrideMods
    }

    New-Item -ItemType Directory -Path $OutputDirectory -Force | Out-Null
    $outputRoot = (Resolve-Path -LiteralPath $OutputDirectory).Path
    $output = Join-Path $outputRoot 'New-World-development.zip'
    Compress-Archive -Path (Join-Path $staging '*') -DestinationPath $output -Force
    Write-Host "CurseForge package created: $output"
}
finally {
    if (Test-Path -LiteralPath $staging) {
        $resolvedStaging = [IO.Path]::GetFullPath($staging)
        $expectedParent = [IO.Path]::GetFullPath([IO.Path]::GetTempPath()).TrimEnd([IO.Path]::DirectorySeparatorChar)
        if ((Split-Path $resolvedStaging -Parent) -ne $expectedParent -or (Split-Path $resolvedStaging -Leaf) -notmatch '^new-world-pack-[0-9a-f]{32}$') {
            throw "Refusing to remove unexpected staging path: $resolvedStaging"
        }
        Remove-Item -LiteralPath $staging -Recurse -Force
    }
}
