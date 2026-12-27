param(
    [Parameter(Mandatory = $true)]
    [string]$InstanceRoot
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
foreach ($a in $profile.installedAddons) { $ids[[string]$a.addonID] = $a.installedFile.id }
$files = @{}
foreach ($f in $manifest.files) { $files[[string]$f.projectID] = $f }
if ($ids.Count -ne $lock.addons.Count -or $files.Count -ne $lock.addons.Count) { $issues.Add('Addon count differs from lock') }
foreach ($a in $lock.addons) {
    $id = [string]$a.projectID
    if ($ids[$id] -ne $a.fileID -or $files[$id].fileID -ne $a.fileID -or $files[$id].required -ne $a.enabled) {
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
# Allow only the observed normalized hashes for this exact source version.
$knownRewrites = @{
    'config\ftbquests\quests\data.snbt' = @(
        'd7dd511fa89cc9066374f537d8e9259d6caff8fe7db0a0a04db3af393100e0a4',
        '9c6061cc910b74335fc190642beef1db067ba8f3cdf9ed1f3f6b6a286b2407e8'
    )
    'config\ftbquests\quests\chapters\01_kurtarma.snbt' = @(
        '5df6f49e8485c1ac84b863368d65669abd533b2c367e25bf9564ea7a1ae843ef',
        '22fa9a9afbbcf75c77418b7ec3ad81c9718dcd9f7bf8f27ff6d3cb702732381a'
    )
}
function Get-NewWorldTextDigest([string]$Path) {
    $body = [IO.File]::ReadAllText($Path).Replace("`r`n", "`n")
    $sha = [Security.Cryptography.SHA256]::Create()
    try {
        return [BitConverter]::ToString($sha.ComputeHash([Text.Encoding]::UTF8.GetBytes($body))).Replace('-','')
    } finally { $sha.Dispose() }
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
if ($issues.Count) { throw ($issues -join [Environment]::NewLine) }
Write-Host "Verified $($lock.modLoader), $($ids.Count) pinned addons, $($expected.Count) active JARs, quests and KubeJS files."
