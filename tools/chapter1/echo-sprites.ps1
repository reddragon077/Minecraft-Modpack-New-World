# Five original alloy silhouettes and sealed glass sample tubes.
$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.Drawing
$root=(Resolve-Path "$PSScriptRoot/../../kubejs/assets/kubejs/textures/item").Path
$alloy=@(
'................','................','................','.......########.','......#hhhhhhh##','.....#hllllll#s#',
'....#hlcccc#ssw#','...#hlcccc#ssww#','..#hlcccc#ssww#.','.#hhhhhh#ssww#..','#lllllll#sww#...',
'#lcccccw#ww#....','#wwwwwww#w#.....','.#########......','................','................')
$tube=@(
'......#####.....','.....#hlllw#....','.....#wwwww#....','......#hls#.....','.....#hhlls#....','....#hllllss#...',
'....#hlsssss#...','....#hsssscs#...','....#hlcccws#...','....#hccwwcs#...','....#hccccws#...',
'....#hlcccws#...','....#llwwwss#...','.....#sssss#....','......#####.....','................')
$i=0
foreach($world in @('koz','kiragi','arsiv','yarik','yanki')){
  $colors=@{'#'='101726';h='EDFFFF';l='8CBCCD';s='344D66';c=@('FF8539','61E6FF','FFE476','BB8AFF','74F691')[$i];w=@('9A342C','287CA8','BD761E','5D3E97','26786B')[$i]}
  $i++
  foreach($name in @("sample_$world","infinity_$i")){
    $canvas=[Drawing.Bitmap]::new(16,16)
    try {
      $rows=if($name.StartsWith('sample')){$tube}else{$alloy}
      for($y=0;$y -lt 16;$y++){for($x=0;$x -lt 16;$x++){
        $ch=[string]$rows[$y][$x]
        if($ch -eq '.'){continue}
        $canvas.SetPixel($x,$y,[Drawing.ColorTranslator]::FromHtml('#'+$colors[$ch]))
      }}
      $canvas.Save("$root/$name.png",[Drawing.Imaging.ImageFormat]::Png)
    } finally {$canvas.Dispose()}
  }
}
