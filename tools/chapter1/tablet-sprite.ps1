# Original 16-pixel Tanık inventory sprite. Uses the UI colors.
$ErrorActionPreference='Stop'
Add-Type -AssemblyName System.Drawing
$path=Join-Path $PSScriptRoot '../../kubejs/assets/kubejs/textures/item/tanik_tablet.png'
$colors=@{'#'='08121D';l='B3D1DC';s='354E62';c='63EBD1';g='FFC978';b='80BFFF';w='E3F5FA';p='102632'}
$rows=@(
'................','................','.##############.',
'#lllcclllllllls#','#s############s#','#s#ccccppppgw#s#',
'#s#pppppppppp#s#','#s#ccpbbpggpc#s#','#s#ccpbbpggpc#c#',
'#s#pppppppppp#s#','#s#bbpccpgppp#s#','#s############s#',
'#ssssssssssggss#','.##############.','................','................')
$canvas=[Drawing.Bitmap]::new(16,16)
try {
    for($y=0;$y -lt 16;$y++){
        if ($rows[$y].Length -ne 16){throw "Bad row $y"}
        for($x=0;$x -lt 16;$x++){
            $key=[string]$rows[$y][$x]
            if($key -ne '.'){$canvas.SetPixel($x,$y,[Drawing.ColorTranslator]::FromHtml('#'+$colors[$key]))}
        }
    }
    $canvas.Save($path,[Drawing.Imaging.ImageFormat]::Png)
} finally {$canvas.Dispose()}
