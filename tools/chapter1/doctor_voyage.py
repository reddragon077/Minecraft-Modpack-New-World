"""Remove just the obsolete EMC table from the verified, project-owned 5.8.20 fork."""
import hashlib
from pathlib import Path
import sys
from zipfile import ZipFile

SRC="b9354c7407fd9831e14b2c0f81925871b205e8221c9919e1af2122d32790a1b6"
ENTRY="data/dwm/pe_custom_conversions/dwm_default.json"

def convert(source,target):
    if hashlib.sha256(source.read_bytes()).hexdigest()!=SRC:
        raise ValueError("Expected the verified 5.8.20 fork")
    with ZipFile(source) as src, ZipFile(target,"x") as dest:
        src.getinfo(ENTRY)
        for info in src.infolist():
            if info.filename!=ENTRY:
                dest.writestr(info,src.read(info))
    with ZipFile(source) as src, ZipFile(target) as dest:
        assert dest.testzip() is None and set(dest.namelist())==set(src.namelist())-{ENTRY}
        assert all(src.read(n)==dest.read(n) for n in dest.namelist())
    print(target.name,hashlib.sha256(target.read_bytes()).hexdigest())

if __name__=="__main__":
    convert(Path(sys.argv[1]),Path(sys.argv[2]))
