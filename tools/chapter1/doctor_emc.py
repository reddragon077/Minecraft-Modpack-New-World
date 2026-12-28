"""Port the owned 5.8.19 fork's single legacy ProjectE file. Preserve every other entry."""
import hashlib
import json
import sys
from pathlib import Path
from zipfile import ZipFile

SOURCE = '66c1c5e272ccb8e9c54fd879d16da75045a4c9ea07cebbf65fab455a99e38356'
ENTRY = 'data/dwm/pe_custom_conversions/dwm_default.json'


def convert(source, target):
    if hashlib.sha256(source.read_bytes()).hexdigest() != SOURCE:
        raise ValueError('Expected the verified 5.8.19 fork')
    with ZipFile(source) as original:
        data = json.loads(original.read(ENTRY))
        before = data['values']['before']
        assert len(before) == 200 and all(k.startswith('dwm:') and type(v) is int and v > 0
                                          for k, v in before.items())
        data['values']['before'] = [dict(type='projecte:item', id=k, emc_value=v)
                                    for k, v in before.items()]
        with ZipFile(target, 'x') as dest:
            for info in original.infolist():
                body = original.read(info)
                if info.filename == ENTRY:
                    body = json.dumps(data, indent=2).encode() + b'\n'
                dest.writestr(info, body)
    with ZipFile(source) as original, ZipFile(target) as dest:
        assert dest.testzip() is None and dest.namelist() == original.namelist()
        assert all(original.read(n) == dest.read(n) for n in original.namelist() if n != ENTRY)
        assert {x['id']:x['emc_value'] for x in json.loads(dest.read(ENTRY))['values']['before']} == before
    print(target.name, target.stat().st_size, hashlib.sha256(target.read_bytes()).hexdigest())


if __name__ == '__main__':
    convert(Path(sys.argv[1]), Path(sys.argv[2]))
