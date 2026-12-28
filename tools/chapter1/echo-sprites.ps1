# Five navigation processors and sealed glass sample tubes.
$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.Drawing
$root=(Resolve-Path "$PSScriptRoot/../../kubejs/assets/kubejs/textures/item").Path
$chip=@(
'...g.g.g.g.g.g..','..############..','.#hllllllllllls#','.#lttttggttttts#',
'g#ltt######ttts#','.#ltg#hccc#ggts#','g#ltt#clwc#ttts#','.#ltg#cwlc#ggts#',
'g#ltt#cccc#ttts#','.#ltg######ggts#','g#lttttggttttts#','.#lthhtttttttts#',
'g#lttttttttttts#','.#sssssssssssss#','..############..','...g.g.g.g.g.g..')
$tube=@(
'......#####.....','.....#hlllw#....','.....#wwwww#....','......#hls#.....','.....#hhlls#....','....#hllllss#...',
'....#hlsssss#...','....#hsssscs#...','....#hlcccws#...','....#hccwwcs#...','....#hccccws#...',
'....#hlcccws#...','....#llwwwss#...','.....#sssss#....','......#####.....','................')
$i=0
foreach($world in @('koz','kiragi','arsiv','yarik','yanki')){
  $colors=@{g='FFCE65';t='123942';'#'='101726';h='EDFFFF';l='8CBCCD';s='344D66';c=@('FF8539','61E6FF','FFE476','BB8AFF','74F691')[$i];w=@('9A342C','287CA8','BD761E','5D3E97','26786B')[$i]}
  $i++
  foreach($name in @("sample_$world","infinity_$i")){
    $canvas=[Drawing.Bitmap]::new(16,16)
    try {
      $rows=if($name.StartsWith('sample')){$tube}else{$chip}
      for($y=0;$y -lt 16;$y++){for($x=0;$x -lt 16;$x++){
        $ch=[string]$rows[$y][$x]
        if($ch -eq '.'){continue}
        if ($name.StartsWith('infinity') -and $y -eq 12 -and $x -ge 7 -and $x -lt 7+$i) { $ch='c' }
        $canvas.SetPixel($x,$y,[Drawing.ColorTranslator]::FromHtml('#'+$colors[$ch]))
      }}
      $canvas.Save("$root/$name.png",[Drawing.Imaging.ImageFormat]::Png)
    } finally {$canvas.Dispose()}
  }
}
