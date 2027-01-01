"""Check packaged Nanbin item/recipe/model references against the source ZIP."""
import json
import re
import sys
from pathlib import Path
from zipfile import ZipFile

root = Path(__file__).resolve().parents[1] / 'common/src/main/resources'
assets = root / 'assets/nanbin'
errors = []


def load(path):
    return json.loads(path.read_text(encoding='utf-8-sig'))


def check(condition, detail):
    if not condition:
        errors.append(str(detail))


with ZipFile(sys.argv[1]) as upstream:
    def registry(name):
        suffix = f'/common/src/main/java/com/Nanbin/{name}/{name}.java'
        source = upstream.read(next(p for p in upstream.namelist() if p.endswith(suffix))).decode('utf-8')
        return set(re.findall(name.upper() + r'\.register\("([\w.-]+)"', source))

    original = registry('Items')
    blocks = registry('Blocks')
    recipes = {Path(p).stem for p in upstream.namelist() if '/data/nanbin/recipes/' in p and p.endswith('.json')}

items = {p.stem for p in (assets / 'items').glob('*.json')}
converted = {p.stem for p in (root / 'data/nanbin/recipe').glob('*.json')}
for directory in [assets, root / 'data/nanbin']:
    for path in directory.rglob('*.json'):
        load(path)
for item in sorted(items):
    model = load(assets / 'items' / (item + '.json'))['model']
    if model['type'] == 'minecraft:model':
        ns, key = model['model'].split(':')
        if ns != 'minecraft':
            check((root / 'assets' / ns / 'models' / (key + '.json')).is_file(), f'{item}: {key}')
    if item in blocks:
        check((assets / 'blockstates' / (item + '.json')).is_file(), f'{item}: missing blockstate')
for recipe in sorted(converted):
    data = load(root / 'data/nanbin/recipe' / (recipe + '.json'))
    for ref in [data['result']['id'], *data.get('ingredients', []), *data.get('key', {}).values()]:
        if ref.startswith('nanbin:'):
            check(ref[7:] in items, f'{recipe}: undefined {ref}')
for label, expected, actual in [('item definitions', original, items), ('recipes', recipes, converted)]:
    print(label, len(expected & actual), '/', len(expected), 'missing:', sorted(expected - actual))
    check(expected <= actual, f'incomplete {label}')
for block in blocks:
    check((assets / 'blockstates' / (block + '.json')).is_file(), f'{block}: missing blockstate')
if len(sys.argv) > 2:
    with ZipFile(sys.argv[2]) as jar:
        entries = set(jar.namelist())
        for directory in [assets, root / 'data/nanbin']:
            for path in directory.rglob('*'):
                if path.is_file():
                    key = path.relative_to(root).as_posix()
                    check(key in entries and jar.read(key) == path.read_bytes(), key)
        check('com/Nanbin/Nanbin.class' in jar.namelist(), 'missing Nanbin.class')
print('Reference errors:', len(errors), *errors, sep='\n')
sys.exit(bool(errors))
