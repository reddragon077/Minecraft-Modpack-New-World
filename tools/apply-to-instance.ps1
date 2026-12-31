param(
    [Parameter(Mandatory = $true)]
    [string]$InstanceRoot
)

$ErrorActionPreference = 'Stop'
$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$instanceRootResolved = (Resolve-Path -LiteralPath $InstanceRoot).Path

if (-not (Test-Path -LiteralPath (Join-Path $repoRoot '.git'))) {
    throw "Repository root is invalid: $repoRoot"
}

if (-not (Test-Path -LiteralPath (Join-Path $instanceRootResolved 'minecraftinstance.json'))) {
    throw "The target is not a CurseForge instance: $instanceRootResolved"
}

if (Get-Process java,javaw -ErrorAction SilentlyContinue) { throw 'Close Minecraft before applying New World.' }
$mods = Join-Path $instanceRootResolved 'mods'
if (Test-Path -LiteralPath $mods) {
    $legacy = @(Get-ChildItem -LiteralPath $mods -File | Where-Object Name -Match '^(cc-tweaked|AdvancedPeripherals)-.*\.jar$')
    if ($legacy.Count) {
        $archive = Join-Path $instanceRootResolved ('backups\bridge\pre-95-' + (Get-Date -Format 'yyyyMMdd-HHmmss'))
        New-Item -ItemType Directory -Path $archive | Out-Null
        $saves = Join-Path $instanceRootResolved 'saves'
        if (Test-Path -LiteralPath $saves) {
            Copy-Item -LiteralPath $saves -Destination $archive -Recurse
            foreach ($save in Get-ChildItem -LiteralPath $saves -File -Recurse -Force) {
                $copy = Join-Path $archive $save.FullName.Substring($instanceRootResolved.Length+1)
                if ((Get-FileHash -LiteralPath $save.FullName).Hash -ne (Get-FileHash -LiteralPath $copy).Hash) { throw 'Save backup did not verify.' }
            }
        }
        foreach ($file in $legacy) { Move-Item -LiteralPath $file.FullName -Destination $archive }
        Write-Host "Backed up saves and retired bridge mods in $archive"
    }
}

# Only retire the exact two-quest development fixture, never an edited player chapter.
$fixture = Join-Path $instanceRootResolved 'config\ftbquests\quests\chapters\1111.snbt'
if (Test-Path -LiteralPath $fixture) {
    $sourceText = [IO.File]::ReadAllText($fixture).Replace("`r`n", "`n")
    $sha = [Security.Cryptography.SHA256]::Create()
    try {
        $digest = [BitConverter]::ToString($sha.ComputeHash([Text.Encoding]::UTF8.GetBytes($sourceText))).Replace('-','')
    } finally { $sha.Dispose() }
    if ($digest -ne 'fb4a0a245087a6947dbfb957ac0c9eb957f460efca82ba99b36d861fa51df618') {
        throw 'Existing chapter 1111 contains local edits. Preserve those edits before migration.'
    }
    $questBackup = Join-Path $instanceRootResolved ('backups\quests\pre-chapter1-' + (Get-Date -Format 'yyyyMMdd-HHmmss'))
    New-Item -ItemType Directory -Path $questBackup | Out-Null
    Copy-Item -LiteralPath (Join-Path $instanceRootResolved 'config\ftbquests\quests') -Destination $questBackup -Recurse
    Move-Item -LiteralPath $fixture -Destination (Join-Path $questBackup '1111.snbt')
}

foreach ($folder in @('config', 'defaultconfigs', 'kubejs')) {
    $source = Join-Path $repoRoot $folder
    $destination = Join-Path $instanceRootResolved $folder
    if (Test-Path -LiteralPath $source) {
        New-Item -ItemType Directory -Path $destination -Force | Out-Null
        Copy-Item -Path (Join-Path $source '*') -Destination $destination -Recurse -Force
    }
}

$modsDestination = Join-Path $instanceRootResolved 'mods'
New-Item -ItemType Directory -Path $modsDestination -Force | Out-Null
$repositoryMods = @{}
foreach ($pattern in @('NewWorldCore-*.jar', 'DoctorWhoMod-*.jar')) {
    $matches = @(Get-ChildItem -Path (Join-Path (Join-Path $repoRoot 'mods') $pattern) -File)
    if ($matches.Count -ne 1) {
        throw "Expected exactly one repository mod matching $pattern, found $($matches.Count)."
    }
    $repositoryMods[$pattern] = $matches[0]
}

$staleMods = @(foreach ($pattern in $repositoryMods.Keys) {
    $expectedName = $repositoryMods[$pattern].Name
    Get-ChildItem -Path (Join-Path $modsDestination $pattern) -File |
        Where-Object { $_.Name -ne $expectedName }
})

if ($staleMods.Count -gt 0) {
    $backupRoot = Join-Path $instanceRootResolved (
        'backups\custom-mods\pre-apply-' + (Get-Date -Format 'yyyyMMdd-HHmmss')
    )
    New-Item -ItemType Directory -Path $backupRoot -Force | Out-Null
    foreach ($staleMod in $staleMods) {
        Move-Item -LiteralPath $staleMod.FullName -Destination $backupRoot
        Write-Host "Backed up stale custom mod: $($staleMod.Name)"
    }
}

foreach ($repositoryMod in $repositoryMods.Values) {
    Copy-Item -LiteralPath $repositoryMod.FullName -Destination $modsDestination -Force
}

& (Join-Path $PSScriptRoot 'restore-external-mods.ps1') -ModsDirectory $modsDestination
Write-Host "Shared files and custom mods applied to $instanceRootResolved"
Write-Host 'CurseForge-managed addons remain pinned by manifest.json.'

