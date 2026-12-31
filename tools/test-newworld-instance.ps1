param(
    [Parameter(Mandatory = $true)]
    [string]$InstanceRoot,
    [switch]$PendingCurseForgeScan
)
$ErrorActionPreference = 'Stop'
$root = (Resolve-Path -LiteralPath $InstanceRoot).Path
$repo = Split-Path $PSScriptRoot -Parent
$lock = Get-Content -LiteralPath (Join-Path $repo 'pack-lock.json') -Raw -Encoding utf8 | ConvertFrom-Json
$manifest = Get-Content -LiteralPath (Join-Path $repo 'manifest.json') -Raw -Encoding utf8 | ConvertFrom-Json
$profile = Get-Content -LiteralPath (Join-Path $root 'minecraftinstance.json') -Raw -Encoding utf8 | ConvertFrom-Json
$issues = [Collections.Generic.List[string]]::new()
$expected = @{}
function Test-NewWorldFile([string]$Folder,[string]$Name,[string]$Algorithm,[string]$Hash) {
    if ($Folder -notin @('mods','resourcepacks','shaderpacks') -or [IO.Path]::GetFileName($Name) -ne $Name) {
        throw 'Invalid pin path'
    }
    $path = Join-Path (Join-Path $root $Folder) $Name
    if (!(Test-Path -LiteralPath $path -PathType Leaf)) { $issues.Add("Missing $Folder/$Name"); return }
    if (!$Hash -or (Get-FileHash -LiteralPath $path -Algorithm $Algorithm).Hash -ne $Hash) { $issues.Add("Hash mismatch $Name") }
    if ($Folder -eq 'mods' -and $Name.EndsWith('.jar')) { $expected[$Name]=$true }
}
if ($lock.modLoader -ne $profile.baseModLoader.name -or $lock.modLoader -ne $manifest.minecraft.modLoaders[0].id) {
    $issues.Add("Expected loader $($lock.modLoader), found $($profile.baseModLoader.name)")
}
$ids = @{}
# CurseForge sometimes indexes the two local forks and optional local files.
# Only exact file names are exempt. The content and complete active set are verified below.
$localNames = @($lock.customMods.fileName) + @($lock.externalMods.fileName)
foreach ($a in $profile.installedAddons) {
    if ($localNames -contains $a.fileNameOnDisk) { continue }
    if (!$PendingCurseForgeScan -and $ids.ContainsKey([string]$a.addonID)) { $issues.Add("Duplicate project $($a.addonID)") }
    $ids[[string]$a.addonID] = $a.installedFile.id
}
$files = @{}
foreach ($f in $manifest.files) { $files[[string]$f.projectID] = $f }
if ($files.Count -ne $lock.addons.Count -or $manifest.files.Count -ne $lock.addons.Count) { $issues.Add('Manifest count differs from lock') }
if ($PendingCurseForgeScan) { Write-Warning 'Launcher catalogue may be stale. Checking manifest and actual file hashes, without attesting catalogue sync.' }
elseif ($ids.Count -ne $lock.addons.Count) { $issues.Add('Catalogue count differs from lock') }
foreach ($a in $lock.addons) {
    $id = [string]$a.projectID
    if ((!$PendingCurseForgeScan -and $ids[$id] -ne $a.fileID) -or $files[$id].fileID -ne $a.fileID -or $files[$id].required -ne $a.enabled) {
        $issues.Add("Profile or manifest mismatch for $($a.name)")
    }
    Test-NewWorldFile $a.category $a.fileName 'SHA1' $a.sha1
}
foreach ($a in $lock.customMods) { Test-NewWorldFile 'mods' $a.fileName 'SHA256' $a.sha256 }
foreach ($a in $lock.externalMods) { if ($a.enabled) { Test-NewWorldFile 'mods' $a.fileName 'SHA512' $a.sha512 } }
foreach ($jar in Get-ChildItem -LiteralPath (Join-Path $root 'mods') -Filter '*.jar' -File) {
    if (!$expected.ContainsKey($jar.Name)) { $issues.Add("Unexpected active mod $($jar.Name)") }
}
if (Test-Path -LiteralPath (Join-Path $root 'config\ftbquests\quests\chapters\1111.snbt')) {
    $issues.Add("Stale test chapter 1111 installed")
}
# FTB Quests writes its defaults and reformats the book when a world loads.
# Accept only the exact repository/runtime digest pair observed after FTB saved each page.
$knownRewrites = @{}
$observed = Get-Content -LiteralPath (Join-Path $PSScriptRoot 'chapter1\ftb-rewrites.json') -Raw -Encoding utf8 | ConvertFrom-Json
foreach ($item in $observed.PSObject.Properties) { $knownRewrites[$item.Name]=$item.Value }
function Get-NewWorldTextDigest([string]$Path) {
    $body = [IO.File]::ReadAllText($Path).Replace("`r`n", "`n")
    $sha = [Security.Cryptography.SHA256]::Create()
    try {
        return [BitConverter]::ToString($sha.ComputeHash([Text.Encoding]::UTF8.GetBytes($body))).Replace('-','')
    } finally { $sha.Dispose() }
}
# FTB also saved the four adjacent tech chapters in 14/11/12/13 order.
# Match the entire set, retaining every source hash and rejecting mixed orders.
$techOrder = Get-Content -LiteralPath (Join-Path $PSScriptRoot 'chapter1\ftb-order-variant.json') -Raw -Encoding utf8 | ConvertFrom-Json
$variant = @($techOrder.PSObject.Properties)
$matchesOrder = $variant.Count -eq 4
foreach ($item in $variant) {
    $path = Join-Path $root $item.Name
    if (!$knownRewrites.ContainsKey($item.Name) -or !(Test-Path -LiteralPath $path -PathType Leaf) -or
        (Get-NewWorldTextDigest $path) -ne $item.Value) {
        $matchesOrder = $false
        break
    }
}
if ($matchesOrder) {
    foreach ($item in $variant) { $knownRewrites[$item.Name][1] = $item.Value }
}
$shared = @((Join-Path $repo 'kubejs'),(Join-Path $repo 'config\ftbquests\quests'))
foreach ($file in Get-ChildItem -LiteralPath $shared -File -Recurse) {
    $relative=$file.FullName.Substring($repo.Length+1)
    $runtime=Join-Path $root $relative
    if (!(Test-Path -LiteralPath $runtime -PathType Leaf)) { $issues.Add("Missing $relative"); continue }
    if ((Get-FileHash -LiteralPath $runtime).Hash -eq (Get-FileHash -LiteralPath $file.FullName).Hash) { continue }
    if ($file.Extension -in '.js','.json','.snbt','.txt','.md') {
        $sourceDigest=Get-NewWorldTextDigest $file.FullName
        $instanceDigest=Get-NewWorldTextDigest $runtime
        if ($sourceDigest -eq $instanceDigest) { continue }
        $pair=$knownRewrites[$relative]
        if ($pair -and $sourceDigest -eq $pair[0] -and $instanceDigest -eq $pair[1]) { continue }
    }
    $issues.Add("Shared script or data mismatch $relative")
}
$stagesClient=Join-Path $root 'config/astages/astages-client.toml'
if (!(Test-Path -LiteralPath $stagesClient) -or [IO.File]::ReadAllText($stagesClient) -notmatch '(?m)^\s*"Recipe Viewer"\s*=\s*"JEI"') {
    $issues.Add('AStages must refresh JEI when research unlocks a recipe')
}
$webConfig=Join-Path $root 'kubejs/config/web_server.json'
if (!(Test-Path -LiteralPath $webConfig) -or (Get-Content -LiteralPath $webConfig -Raw | ConvertFrom-Json).enabled -ne $false) {
    $issues.Add('Disable the KubeJS local web server in the play profile')
}
if (Test-Path -LiteralPath (Join-Path $root 'config/ftbquests/quests/chapters/34_projecte.snbt')) {
    $issues.Add('Stale ProjectE quest page')
}
if (Get-ChildItem -Path (Join-Path $root 'kubejs/data/dwm/tardis/ars/rooms/new_world/recovery/*.json') -File -ErrorAction SilentlyContinue) {
    $issues.Add('Stale ARS recovery-room registration')
}
# Keep client-specific layout choices. Only the primary viewer and the
# overlapping shortcuts must match the pack after EMI normalizes its CSS.
$emiPath=Join-Path $root 'config\emi.css'
if (Test-Path -LiteralPath $emiPath -PathType Leaf) {
    $css=[IO.File]::ReadAllText($emiPath)
    if ($css -match '(?m)^\s*view-(recipes|uses):\s*"key\.keyboard\.(r|u)";') {
        $issues.Add('R and U are reserved for JEI')
    }
    foreach ($setting in 'enabled: false;', 'emi-config-button-visibility: hidden;', 'recipe-tree-button-visibility: hidden;',
                         'toggle-visibility: "key.keyboard.unknown";',
                         'favorite: "key.keyboard.unknown";','focus-search: "key.keyboard.unknown";') {
        if ($css -notmatch ('(?m)^\s*'+[regex]::Escape($setting)+'\s*$')) {
            $issues.Add("Check the JEI/EMI preference $setting")
        }
    }
} else {
    $issues.Add('Missing config\emi.css')
}
# Immersive Portals rewrites the warning set in arbitrary order on exit.
$portalFile = Join-Path $root 'config\immersive_portals.json'
if (Test-Path -LiteralPath $portalFile -PathType Leaf) {
    $portal = Get-Content -LiteralPath $portalFile -Raw -Encoding utf8 | ConvertFrom-Json
    if ($portal.enableWarning -ne $true -or $portal.indirectLoadingRadiusCap -ne 6 -or
        'many_mods' -notin $portal.disabledWarnings -or 'entityculling' -notin $portal.disabledWarnings) {
        $issues.Add('Check the shared Immersive Portals warning settings and indirect loading radius')
    }
} else {
    $issues.Add('Missing config\immersive_portals.json')
}
if ($issues.Count) { throw ($issues -join [Environment]::NewLine) }
Write-Host "Verified $($lock.modLoader), $($lock.addons.Count) pinned addons, $($expected.Count) active JARs, quests, KubeJS files, JEI preferences and portal settings."
