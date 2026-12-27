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
foreach ($file in Get-ChildItem -LiteralPath (Join-Path $repo 'kubejs') -File -Recurse) {
    $relative=$file.FullName.Substring($repo.Length+1)
    $runtime=Join-Path $root $relative
    if (!(Test-Path -LiteralPath $runtime) -or (Get-FileHash -LiteralPath $runtime).Hash -ne (Get-FileHash -LiteralPath $file.FullName).Hash) {
        $issues.Add("Shared script or data mismatch $relative")
    }
}
if ($issues.Count) { throw ($issues -join [Environment]::NewLine) }
Write-Host "Verified $($lock.modLoader), $($ids.Count) pinned addons, $($expected.Count) active JARs and shared KubeJS files."
