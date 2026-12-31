"""Remove the retired peripheral API from the owned forks. Keep legacy save conversion code."""
import gzip
from hashlib import sha256
from pathlib import Path
from zipfile import ZipFile
import sys
BRIDGE="data/dwm/structure/tardis/console_rooms/new_world_bridge_v2.nbt"
SOURCE="cf4b6d582c76775843235b9ef552710997ac3e8077421c8bd9092dba439819dc"
DROP={"ShipDisplayCapabilityRegistrar","ComputerRolePeripheral","ShipComputerPeripheral","ShipDisplayPeripheral",
      "ComputerCraftLocale","MiningTerminalPeripheral","NavigationTerminalPeripheral"}

def write(source,target,nbt=None):
    if nbt and sha256(source.read_bytes()).hexdigest()!=SOURCE:
        raise ValueError("Expected the known 5.8.21 Voyage fork")
    with ZipFile(source) as src, ZipFile(target,"x") as dest:
        for info in src.infolist():
            name=info.filename
            if name.startswith("data/computercraft/") or Path(name).stem in DROP:continue
            data=src.read(info)
            if name==BRIDGE:
                data=nbt.read_bytes()
                assert b'computercraft:' not in gzip.decompress(data)
            if name.endswith(".class"):
                assert b'dan200/computercraft' not in data and b'ShipDisplayCapabilityRegistrar' not in data,name
            if name=="META-INF/neoforge.mods.toml":assert b'computercraft' not in data
            dest.writestr(info,data)
    with ZipFile(target) as dest:
        assert dest.testzip() is None
        if nbt:assert BRIDGE in dest.namelist()
        else:assert "net/newworld/player/BridgeRenderer.class" in dest.namelist()

if __name__=="__main__":
    file=Path(sys.argv[1])
    if len(sys.argv)==2:
        staged=file.with_suffix(".bridge.tmp")
        write(file,staged)
        staged.replace(file)
    elif len(sys.argv)==3:
        assert sha256(file.read_bytes()).hexdigest()==SOURCE
        with ZipFile(file) as src:Path(sys.argv[2]).write_bytes(src.read(BRIDGE))
    else:write(file,Path(sys.argv[2]),Path(sys.argv[3]))
