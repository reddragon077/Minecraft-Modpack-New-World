param(
    [Parameter(Mandatory = $true)]
    [string]$BaselineJar,
    [Parameter(Mandatory = $true)]
    [string]$JdkHome,
    [Parameter(Mandatory = $true)]
    [string]$AsmJar,
    [Parameter(Mandatory = $true)]
    [string]$AsmTreeJar,
    [string]$OutputJar,
    [string]$SkillsJar,
    [string]$FarmersDelightJar,
    [string]$MinecraftInstall = (Join-Path $env:USERPROFILE 'curseforge\minecraft\Install')
)

$ErrorActionPreference = 'Stop'
$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$patchRoot = Join-Path $repoRoot 'src-patches\newworldcore'
$manifestPath = Join-Path $patchRoot 'patch-manifest.json'
$sourceRoot = Join-Path $patchRoot 'java'
$patcherSource = Join-Path $patchRoot 'tools\NewWorldClassPatcher.java'
$resourcesRoot = Join-Path $patchRoot 'resources'
$manifest = Get-Content -LiteralPath $manifestPath -Raw | ConvertFrom-Json
$baseline = (Resolve-Path -LiteralPath $BaselineJar).Path
$jdk = (Resolve-Path -LiteralPath $JdkHome).Path
$javac = Join-Path $jdk 'bin\javac.exe'
$java = Join-Path $jdk 'bin\java.exe'
$jarTool = Join-Path $jdk 'bin\jar.exe'
$asm = (Resolve-Path -LiteralPath $AsmJar).Path
$asmTree = (Resolve-Path -LiteralPath $AsmTreeJar).Path
$utf8 = [Text.UTF8Encoding]::new($false)

if (-not (Test-Path -LiteralPath $javac) -or -not (Test-Path -LiteralPath $java) -or -not (Test-Path -LiteralPath $jarTool)) {
    throw "JDK 21 tools were not found under: $jdk"
}
$actualBaselineHash = (Get-FileHash -LiteralPath $baseline -Algorithm SHA256).Hash.ToLowerInvariant()
if ($actualBaselineHash -ne $manifest.baselineSha256) {
    throw "Baseline SHA-256 mismatch. Expected $($manifest.baselineSha256), got $actualBaselineHash"
}
if ([string]::IsNullOrWhiteSpace($OutputJar)) {
    $OutputJar = Join-Path $repoRoot ("dist\NewWorldCore-1.21.1-NeoForge-{0}.jar" -f $manifest.version)
}
$output = [IO.Path]::GetFullPath($OutputJar)
if ($output -eq $baseline) {
    throw 'Output JAR must not overwrite the verified baseline.'
}
New-Item -ItemType Directory -Path ([IO.Path]::GetDirectoryName($output)) -Force | Out-Null

Add-Type -AssemblyName System.IO.Compression.FileSystem
$workRoot = Join-Path ([IO.Path]::GetTempPath()) ("newworldcore-geology-{0}" -f [guid]::NewGuid().ToString('N'))
$payloadRoot = Join-Path $workRoot 'payload'
$classesRoot = Join-Path $workRoot 'classes'
$patcherClassesRoot = Join-Path $workRoot 'patcher-classes'
New-Item -ItemType Directory -Path $payloadRoot, $classesRoot, $patcherClassesRoot -Force | Out-Null

function Read-ZipText([IO.Compression.ZipArchive]$Zip, [string]$Name) {
    $entry = $Zip.GetEntry($Name)
    if ($null -eq $entry) { throw "Missing baseline JAR entry: $Name" }
    $reader = [IO.StreamReader]::new($entry.Open(), [Text.Encoding]::UTF8)
    try { return $reader.ReadToEnd() } finally { $reader.Dispose() }
}

function Write-Utf8([string]$Path, [string]$Text) {
    New-Item -ItemType Directory -Path ([IO.Path]::GetDirectoryName($Path)) -Force | Out-Null
    [IO.File]::WriteAllText($Path, ($Text.TrimEnd("`r", "`n") + "`n"), $utf8)
}

function Build-Template([IO.Compression.ZipArchive]$Zip, [string]$Seed, [string]$Target, [object[]]$Palette) {
    $text = Read-ZipText $Zip ("data/newworldcore/geology/materializer/{0}.nwdep" -f $Seed)
    $lines = @($text -split "`r?`n")
    if ($lines.Count -lt 3 -or $lines[0] -notmatch '^size=(\d+),(\d+),(\d+)$') { throw "Invalid seed template: $Seed" }
    $sizeX = [int]$Matches[1]
    $sizeY = [int]$Matches[2]
    $sizeZ = [int]$Matches[3]
    $lines[1] = 'palette=' + (($Palette | ForEach-Object { [string]$_ }) -join ',')
    $coordinateLines = @($lines | Select-Object -Skip 2 | Where-Object { $_ -match '^\d+,\d+,\d+,\d+$' })
    Write-Utf8 (Join-Path $payloadRoot ("data\newworldcore\geology\materializer\{0}.nwdep" -f $Target)) ($lines -join "`n")
    return [pscustomobject]@{ SizeX = $sizeX; SizeY = $sizeY; SizeZ = $sizeZ; Reserve = $coordinateLines.Count }
}

try {
    $baselineZip = [IO.Compression.ZipFile]::OpenRead($baseline)
    try {
        $signatureEntries = @($baselineZip.Entries | Where-Object { $_.FullName -match '^META-INF/.*\.(SF|RSA|DSA)$' })
        if ($signatureEntries.Count -gt 0) { throw 'The baseline JAR is signed; refusing to invalidate its signature.' }
        Copy-Item -Path (Join-Path $resourcesRoot '*') -Destination $payloadRoot -Recurse -Force
        foreach ($lang in @('tr_tr','en_us')) {
            $entry = "assets/newworldcore/lang/$lang.json"
            $messages = Read-ZipText $baselineZip $entry | ConvertFrom-Json -AsHashtable
            $messages['key.newworldcore.expedition_skills'] = if ($lang -eq 'tr_tr') { 'Sefer becerileri' } else { 'Expedition skills' }
            Write-Utf8 (Join-Path $payloadRoot $entry) ($messages | ConvertTo-Json -Depth 10)
        }
        $miningTag = 'data/minecraft/tags/block/mineable/pickaxe.json'
        Write-Utf8 (Join-Path $payloadRoot $miningTag) (Read-ZipText $baselineZip $miningTag)
        & python -B -X utf8 (Join-Path $PSScriptRoot 'chapter1/hardware.py') $payloadRoot
        if ($LASTEXITCODE -ne 0) { throw 'Hardware model generation failed.' }
        & $java '-Djava.awt.headless=true' (Join-Path $PSScriptRoot 'chapter1/ShipFinishes.java') $payloadRoot
        if ($LASTEXITCODE -ne 0) { throw 'Ship surface generation failed.' }
        $depositIndex = @(Read-ZipText $baselineZip 'data/newworldcore/geology/deposits/index.txt' -split "`r?`n" | Where-Object { -not [string]::IsNullOrWhiteSpace($_) })
        $materializerIndex = @(Read-ZipText $baselineZip 'data/newworldcore/geology/materializer/index.txt' -split "`r?`n" | Where-Object { -not [string]::IsNullOrWhiteSpace($_) })

        foreach ($deposit in $manifest.newDeposits) {
            $template = Build-Template $baselineZip $deposit.seedTemplate $deposit.id $deposit.palette
            if ($template.Reserve -ne [int]$deposit.expectedReserve) { throw "Template reserve mismatch for $($deposit.id): expected $($deposit.expectedReserve), got $($template.Reserve)" }
            $definitionPath = Join-Path $resourcesRoot ("data\newworldcore\geology\deposits\{0}" -f $deposit.definition)
            $definition = Get-Content -LiteralPath $definitionPath -Raw | ConvertFrom-Json
            if ($definition.id -ne ("newworldcore:{0}" -f $deposit.id)) { throw "Definition ID mismatch for $($deposit.id)" }
            if ([int]$definition.min_reserve -ne $template.Reserve -or [int]$definition.max_reserve -ne $template.Reserve) { throw "Definition reserve does not match physical template for $($deposit.id)" }
            $definitionName = [string]$deposit.definition
            if ($depositIndex -notcontains $definitionName) { $depositIndex += $definitionName }
            $materializerLine = '{0}|{1}|{2}|{3}|{4}' -f $deposit.id, $template.SizeX, $template.SizeY, $template.SizeZ, $template.Reserve
            if ($materializerIndex -notcontains $materializerLine) { $materializerIndex += $materializerLine }
        }
        foreach ($override in $manifest.templateOverrides) { [void](Build-Template $baselineZip $override.seedTemplate $override.id $override.palette) }

        Write-Utf8 (Join-Path $payloadRoot 'data\newworldcore\geology\deposits\index.txt') ($depositIndex -join "`n")
        Write-Utf8 (Join-Path $payloadRoot 'data\newworldcore\geology\materializer\index.txt') ($materializerIndex -join "`n")
        $modsToml = Read-ZipText $baselineZip 'META-INF/neoforge.mods.toml'
        $oldVersionLine = 'version = "{0}"' -f $manifest.baselineVersion
        $newVersionLine = 'version = "{0}"' -f $manifest.version
        if (-not $modsToml.Contains($oldVersionLine)) { throw 'Baseline mod version line was not found in neoforge.mods.toml.' }
        $modsToml = $modsToml.Replace($oldVersionLine, $newVersionLine)
        $modsToml = $modsToml -replace '(?ms)^\[\[dependencies\.newworldcore\]\]\s*modId = "computercraft".*?(?=^\[\[)', ''
        if ($modsToml.Contains('computercraft')) { throw 'Unexpected peripheral dependency' }
        $modsToml += "`n[[dependencies.newworldcore]]`n" + 'modId="farmersdelight"' + "`n" + 'type="required"' + "`n" + 'versionRange="[1.3.4,1.4)"' + "`n"
        $modsToml += "[[dependencies.newworldcore]]`n" + 'modId="corn_delight"' + "`n" + 'type="required"' + "`n" + 'versionRange="[1.2.10,)"' + "`n"
        $modsToml += "`n[[mixins]]`n" + 'config = "newworldcore.mixins.json"'
        Write-Utf8 (Join-Path $payloadRoot 'META-INF\neoforge.mods.toml') $modsToml
        Copy-Item -LiteralPath $manifestPath -Destination (Join-Path $payloadRoot 'META-INF\newworld-geology-patch.json') -Force
    } finally { $baselineZip.Dispose() }

    $sourceFiles = @(Get-ChildItem -LiteralPath $sourceRoot -Recurse -Filter '*.java' -File | Select-Object -ExpandProperty FullName)
    if ($sourceFiles.Count -eq 0) { throw "No Java patch sources found under: $sourceRoot" }
    # Resolve only compile dependencies from the pinned local client. Never bundle game classes.
    $lock = Get-Content (Join-Path $repoRoot 'pack-lock.json') -Raw | ConvertFrom-Json
    $neo = $lock.modLoader -replace '^neoforge-', ''
    $lib = Join-Path $MinecraftInstall 'libraries'
    $compile = @($baseline, "$lib\net\neoforged\neoforge\$neo\neoforge-$neo-client.jar",
        "$lib\net\neoforged\neoforge\$neo\neoforge-$neo-universal.jar",
        "$lib\net\minecraft\client\1.21.1-20240808.144430\client-1.21.1-20240808.144430-srg.jar")
    foreach ($v in @($lock.modLoader, $lock.minecraftVersion)) {
        $spec = Get-Content (Join-Path $MinecraftInstall "versions\$v\$v.json") -Raw | ConvertFrom-Json
        foreach ($library in $spec.libraries) {
            $artifact = $library.downloads.artifact.path
            if ($artifact -and $artifact -notmatch 'natives-' -and (Test-Path -LiteralPath "$lib\$artifact")) { $compile += "$lib\$artifact" }
        }
    }
    $skills = @($lock.addons | Where-Object { $_.fileName -like 'puffish_skills-*.jar' })
    if ($skills.Count -ne 1) { throw 'Expected exactly one pinned Pufferfish Skills JAR.' }
    if (-not $SkillsJar) { $SkillsJar = Join-Path $MinecraftInstall ("..\Instances\New World\mods\" + $skills[0].fileName) }
    if ((Get-FileHash -LiteralPath $SkillsJar -Algorithm SHA1).Hash -ne $skills[0].sha1) { throw 'Skills JAR mismatch.' }
    $compile += (Resolve-Path -LiteralPath $SkillsJar).Path
    $fd = @($lock.addons | Where-Object projectID -eq 398521)
    if ($fd.Count -ne 1) { throw 'Expected one Farmer''s Delight pin.' }
    if (!$FarmersDelightJar) { $FarmersDelightJar = Join-Path (Split-Path $SkillsJar -Parent) $fd[0].fileName }
    if ((Get-FileHash -LiteralPath $FarmersDelightJar -Algorithm SHA1).Hash -ne $fd[0].sha1) { throw 'Farmer''s Delight JAR mismatch.' }
    $compile += (Resolve-Path -LiteralPath $FarmersDelightJar).Path
    # Verify the equipment, tablet, recipe viewer and portal APIs used by this build.
    foreach ($pattern in @('NeoSync-*.jar','appliedenergistics2-*.jar','AdvancedAE-*.jar','curios-neoforge-*.jar','geckolib-neoforge-*.jar','ftb-library-neoforge-*.jar','emi-1*.jar','immersive_portals-*.jar','jei-1*.jar','Mekanism-1*.jar','Powah-*.jar','astages-*.jar','productivemetalworks-*.jar','MultiBuilderTool-*.jar','ftb-quests-neoforge-*.jar','ftb-teams-neoforge-*.jar','architectury-*.jar')) {
        $pin = @($lock.addons | Where-Object { $_.fileName -like $pattern })
        if ($pin.Count -ne 1) { throw "Ambiguous interface pin $pattern" }
        $file = Join-Path (Split-Path $SkillsJar -Parent) $pin[0].fileName
        if ((Get-FileHash -LiteralPath $file -Algorithm SHA1).Hash -ne $pin[0].sha1) { throw "Pin mismatch $pattern" }
        $compile += $file
        if ($pattern -like 'AdvancedAE*' -or $pattern -like 'productivemetalworks*') {
            $nested = if ($pattern -like 'AdvancedAE*') { 'ae2addonlib' } else { 'productivelib' }
            $addon = [IO.Compression.ZipFile]::OpenRead($file)
            try {
                $api = @($addon.Entries | Where-Object { $_.FullName -like "META-INF/jarjar/$nested-*.jar" })
                if ($api.Count -ne 1) { throw "Expected one embedded $nested API" }
                $apiPath = Join-Path $workRoot "$nested.jar"
                [IO.Compression.ZipFileExtensions]::ExtractToFile($api[0],$apiPath)
                $compile += $apiPath
            } finally { $addon.Dispose() }
        }
    }
    $compile += @(Get-ChildItem -LiteralPath (Join-Path $repoRoot 'mods') -Filter 'DoctorWhoMod-*.jar' -File).FullName
    $argsFile = Join-Path $workRoot 'client.args'
    $compilePath = ($compile -join [IO.Path]::PathSeparator).Replace('\','/')
    [IO.File]::WriteAllText($argsFile, ('-classpath "' + $compilePath + '"'))
    & $javac --release 21 -proc:none -encoding UTF-8 "@$argsFile" -d $classesRoot $sourceFiles
    if ($LASTEXITCODE -ne 0) { throw "javac failed with exit code $LASTEXITCODE" }
    Copy-Item -Path (Join-Path $classesRoot '*') -Destination $payloadRoot -Recurse -Force

    $asmClasspath = $asm + [IO.Path]::PathSeparator + $asmTree
    & $javac --release 21 -encoding UTF-8 -classpath $asmClasspath -d $patcherClassesRoot $patcherSource
    if ($LASTEXITCODE -ne 0) { throw "class patcher javac failed with exit code $LASTEXITCODE" }
    $patcherClasspath = $patcherClassesRoot + [IO.Path]::PathSeparator + $asmClasspath
    & $java -classpath $patcherClasspath NewWorldClassPatcher $baseline $payloadRoot
    if ($LASTEXITCODE -ne 0) { throw "class patcher failed with exit code $LASTEXITCODE" }
    Copy-Item -LiteralPath $baseline -Destination $output -Force
    & $jarTool --update --file $output -C $payloadRoot .
    if ($LASTEXITCODE -ne 0) { throw "jar update failed with exit code $LASTEXITCODE" }

    & python -B -X utf8 (Join-Path $PSScriptRoot 'chapter1/bridge.py') $output
    if ($LASTEXITCODE -ne 0) { throw 'Bridge archive audit failed.' }
    $smokeSources = @(Get-ChildItem -LiteralPath (Join-Path $patchRoot 'tools') -Filter '*SmokeTest.java' -File | Select-Object -ExpandProperty FullName)
    if ($smokeSources.Count -eq 0) { throw 'No NewWorldCore smoke tests were found.' }
    $smokeRoot = Join-Path $workRoot 'smoke-classes'
    New-Item -ItemType Directory -Path $smokeRoot -Force | Out-Null
    $smokeCompileClasspath = $output + [IO.Path]::PathSeparator + $asm
    & $javac --release 21 -encoding UTF-8 -classpath $smokeCompileClasspath -d $smokeRoot $smokeSources
    if ($LASTEXITCODE -ne 0) { throw "smoke-test javac failed with exit code $LASTEXITCODE" }
    $smokeClasspath = $smokeRoot + [IO.Path]::PathSeparator + $smokeCompileClasspath
    & $java -classpath $smokeClasspath net.newworld.player.DoorwaySmokeTest
    if ($LASTEXITCODE -ne 0) { throw "doorway smoke test failed with exit code $LASTEXITCODE" }
    & $java -classpath $smokeClasspath net.newworld.player.SurfaceRulesSmokeTest
    if ($LASTEXITCODE -ne 0) { throw "surface rules smoke test failed with exit code $LASTEXITCODE" }
    & $java -classpath $smokeClasspath net.newworld.player.ExpeditionStatusSmokeTest
    if ($LASTEXITCODE -ne 0) { throw "expedition status smoke test failed with exit code $LASTEXITCODE" }
    & $java -classpath $smokeClasspath net.newworld.player.ProvisionRulesSmokeTest
    if ($LASTEXITCODE -ne 0) { throw "provisions smoke test failed with exit code $LASTEXITCODE" }
    $configRoot = Join-Path $repoRoot 'config\newworldcore'
    & $java ("-Dnewworldcore.configDir={0}" -f $configRoot) -classpath $smokeClasspath PlayerAlerts0720SmokeTest
    if ($LASTEXITCODE -ne 0) { throw "ship alerts smoke test failed with exit code $LASTEXITCODE" }
    & $java -classpath $smokeClasspath MethodIndexSmokeTest
    if ($LASTEXITCODE -ne 0) { throw "ship method index smoke test failed with exit code $LASTEXITCODE" }
    & $java -classpath $smokeClasspath net.newworld.player.DepositShapeSmokeTest
    if ($LASTEXITCODE -ne 0) { throw "Deposit shape smoke test failed" }
    & $java ("-Dnewworldcore.configDir={0}" -f $configRoot) -classpath $smokeClasspath net.newworld.player.DiscoveryAlertsSmokeTest
    if ($LASTEXITCODE -ne 0) { throw "discovery alerts smoke test failed with exit code $LASTEXITCODE" }
    & $java ("-Dnewworldcore.configDir={0}" -f $configRoot) -classpath $smokeClasspath NewWorldConfigSmokeTest
    if ($LASTEXITCODE -ne 0) { throw "config smoke test failed with exit code $LASTEXITCODE" }
    & $java ("-Dnewworldcore.configDir={0}" -f $configRoot) -classpath $smokeClasspath Navigation0610DiscoveryRuntimeSmokeTest
    if ($LASTEXITCODE -ne 0) { throw "discovery smoke test failed with exit code $LASTEXITCODE" }
    & $java ("-Dnewworldcore.configDir={0}" -f $configRoot) -classpath $smokeClasspath PlayerGeologicalFieldSurvey0620SmokeTest
    if ($LASTEXITCODE -ne 0) { throw "geological field-survey smoke test failed with exit code $LASTEXITCODE" }
    & $java ("-Dnewworldcore.configDir={0}" -f $configRoot) -classpath $smokeClasspath Navigation0630GeologyAnalysisSmokeTest
    if ($LASTEXITCODE -ne 0) { throw "geology analysis progression smoke test failed with exit code $LASTEXITCODE" }
    & $java ("-Dnewworldcore.configDir={0}" -f $configRoot) -classpath $smokeClasspath PlayerDiscoveries0650SmokeTest
    if ($LASTEXITCODE -ne 0) { throw "player discoveries smoke test failed with exit code $LASTEXITCODE" }
    & $java ("-Dnewworldcore.configDir={0}" -f $configRoot) -classpath $smokeClasspath PlayerOverview0670SmokeTest
    if ($LASTEXITCODE -ne 0) { throw "player overview smoke test failed with exit code $LASTEXITCODE" }
    & $java ("-Dnewworldcore.configDir={0}" -f $configRoot) -classpath $smokeClasspath PlayerShipLink0680SmokeTest
    if ($LASTEXITCODE -ne 0) { throw "player ship-link smoke test failed with exit code $LASTEXITCODE" }
    & $java ("-Dnewworldcore.configDir={0}" -f $configRoot) -classpath $smokeClasspath PlayerNavigation0690SmokeTest
    if ($LASTEXITCODE -ne 0) { throw "player navigation smoke test failed with exit code $LASTEXITCODE" }
    $navigationDoctorJars = @(Get-ChildItem -LiteralPath (Join-Path $repoRoot 'mods') -Filter 'DoctorWhoMod-*.jar' -File)
    & $java ("-Dnewworldcore.configDir={0}" -f $configRoot) -classpath $smokeClasspath PlayerLocation0692SmokeTest
    if ($LASTEXITCODE -ne 0) { throw "player location smoke test failed with exit code $LASTEXITCODE" }
    & $java ("-Dnewworldcore.configDir={0}" -f $configRoot) -classpath $smokeClasspath PlayerNavigationSend0693SmokeTest
    if ($LASTEXITCODE -ne 0) { throw "player navigation send smoke test failed with exit code $LASTEXITCODE" }
    & $java ("-Dnewworldcore.configDir={0}" -f $configRoot) -classpath $smokeClasspath Navigation0694WaypointSmokeTest
    if ($LASTEXITCODE -ne 0) { throw "waypoint terminal/route smoke test failed with exit code $LASTEXITCODE" }
    & $java ("-Dnewworldcore.configDir={0}" -f $configRoot) -classpath $smokeClasspath PlayerMining0700SmokeTest
    if ($LASTEXITCODE -ne 0) { throw "player mining smoke test failed with exit code $LASTEXITCODE" }
    & $java ("-Dnewworldcore.configDir={0}" -f $configRoot) -classpath $smokeClasspath PlayerMining0701SmokeTest
    if ($LASTEXITCODE -ne 0) { throw "mining yield/stop smoke test failed with exit code $LASTEXITCODE" }
    & $java ("-Dnewworldcore.configDir={0}" -f $configRoot) -classpath $smokeClasspath PlayerEmergency0710SmokeTest
    if ($LASTEXITCODE -ne 0) { throw "player emergency smoke test failed with exit code $LASTEXITCODE" }
    & $java ("-Dnewworldcore.configDir={0}" -f $configRoot) -classpath $smokeClasspath PlayerEmergencyReturn0712SmokeTest $navigationDoctorJars[0].FullName
    if ($LASTEXITCODE -ne 0) { throw "emergency return adapter smoke test failed with exit code $LASTEXITCODE" }
    if ($navigationDoctorJars.Count -ne 1) { throw 'Exactly one DoctorWhoMod JAR required for the Navigation engine estimate integration test.' }
    $navigationEngineClasspath = $smokeClasspath + [IO.Path]::PathSeparator + $navigationDoctorJars[0].FullName
    & $java '-Dnewworldcore.navigationEngineTest=true' -classpath $navigationEngineClasspath PlayerNavigation0690SmokeTest
    if ($LASTEXITCODE -ne 0) { throw "player navigation real-engine estimate smoke test failed with exit code $LASTEXITCODE" }

    $outputHash = (Get-FileHash -LiteralPath $output -Algorithm SHA256).Hash.ToLowerInvariant()
    Write-Host "Built: $output"
    Write-Host "SHA-256: $outputHash"
} finally {
    $tempRoot = [IO.Path]::GetFullPath([IO.Path]::GetTempPath())
    $resolvedWork = [IO.Path]::GetFullPath($workRoot)
    if ($resolvedWork.StartsWith($tempRoot, [StringComparison]::OrdinalIgnoreCase) -and [IO.Path]::GetFileName($resolvedWork).StartsWith('newworldcore-geology-', [StringComparison]::Ordinal)) {
        Remove-Item -LiteralPath $resolvedWork -Recurse -Force -ErrorAction SilentlyContinue
    }
}
