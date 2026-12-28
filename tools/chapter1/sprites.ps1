# New World original 16x16 printed circuits and station face sprites
$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.Drawing
$root=(Resolve-Path "$PSScriptRoot/../../kubejs/assets/kubejs/textures").Path
$circuits=@(
  @('grid_board','FFCA55','..X../.XX../XXXXX/..XX./..X..'),
  @('metal_die','FF884F','XXXXX/.XXX./..X../.XXX./XXXXX'),
  @('pattern_board','B28AFF','XXX../X.X../XXXXX/..X.X/..XXX'),
  @('network_board','55EBFF','X...X/.XXX./..X../.XXX./X...X'),
  @('automation_board','9EF887','..X../.XXX./XX.XX/.XXX./..X..'),
  @('synthesis_board','FF77AB','..X../.X.X./X.X.X/.X.X./..X..'),
  @('research_console','4FF5E3','.XXX./..X../.X.X./X...X/XXXXX'),
  @('archive_console','7BBAFF','XXXXX/X.X.X/X.X.X/X.X.X/.XXX.'),
  @('laboratory_panel','4FF5E3','X...X/X...X/.XXX./..X../..X..'),
  @('archive_panel','7BBAFF','..X../.XXX./XXXXX/.X.X./X...X'),
  @('foundry_panel','FF9B4A','..X../.XX.X/X.XXX/X.X.X/.XXX.'),
  @('production_controller','FF9B4A','X.X.X/.X.X./...../X...X/XXXXX')
)
foreach ($entry in $circuits) {
    $name,$accent,$glyph=$entry
    $face=$name -match '_(console|panel|controller)$'
    $map=$glyph.Split('/')
    $canvas=[Drawing.Bitmap]::new(16,16)
    try {
        for ($y=0;$y -lt 16;$y++) {
            for ($x=0;$x -lt 16;$x++) {
                $edge=[Math]::Min([Math]::Min($x,15-$x),[Math]::Min($y,15-$y))
                if (!$face -and ($edge -eq 0 -or ($x -gt 11 -and $y -lt $x-10))) {continue}
                $color='103141'
                if ($edge -le 1) {$color='0B1724'}
                if ($edge -eq 2) {$color='456679'}
                if ($edge -eq 3 -and $y -lt 11) {$color=$accent}
                if ($edge -ge 4) {$color='081726'}
                if ($x -ge 5 -and $x -lt 10 -and $y -ge 5 -and $y -lt 10 -and $map[$y-5][$x-5] -eq 'X') {$color=$accent}
                if ($y -in 12,13 -and $x -in 4,6,8,10) {$color=if($face){$accent}else{'ECB867'}}
                if ($face -and $edge -eq 1 -and $x -in 1,14 -and $y -in 1,14) {$color='AEC4D0'}
                $canvas.SetPixel($x,$y,[Drawing.ColorTranslator]::FromHtml('#'+$color))
            }
        }
        $folder=if($face){'block'}else{'item'}
        $canvas.Save("$root/$folder/$name.png",[Drawing.Imaging.ImageFormat]::Png)
    } finally {$canvas.Dispose()}
}
