#!/usr/bin/env python3
"""Compile a local Cockpit profile without editing tracked Android resources."""
import argparse
import base64
import hashlib
import html
import json
import os
from pathlib import Path
import re
import shutil
import subprocess
import sys
import tempfile
import unicodedata
import xml.etree.ElementTree as ET

ROOT = Path(__file__).resolve().parents[1]
BASE = ROOT / 'app/src/cockpit/res'
STUDIO = ROOT / '.studio'
DEFAULT = ROOT / 'profiles/harbor.json'
ANDROID = 'http://schemas.android.com/apk/res/android'
A = '{' + ANDROID + '}'
ET.register_namespace('android', ANDROID)
ET.register_namespace('tools', 'http://schemas.android.com/tools')
TOKENS = dict(accent='panelAccent', floor='cabinFloor', card='panelFace',
              radio='panelRadio', dock='cabinDock', route='mapRoute')
LIMITS = {'clockWidth': (40, 48), 'dockHeight': (60, 84), 'cornerRadius': (0, 32)}
LABELS = dict(app_name=24, tile_carplay=12, carplay_hint=22, tile_radio=10,
              tile_eq=8, tile_settings=8, tile_apps=8, day=8, night=8)
# Stock labels before 0.3.1. Older profiles carry them without anyone having typed them.
OLD_LABELS = dict(app_name='极简座舱', carplay_hint='手机互联')


def require(ok, message):
    if not ok:
        raise ValueError(message)


def unique(entries):
    result = {}
    for name, value in entries:
        require(name not in result, 'Duplicate key ' + name)
        result[name] = value
    return result


def keys(obj, expected, section):
    require(isinstance(obj, dict), section + ' must be an object')
    diff = set(expected) ^ obj.keys()
    require(not diff, section + ' has missing or unexpected keys ' + ', '.join(sorted(diff)))


def luminance(color):
    def linear(v):
        return v / 12.92 if v <= .04045 else ((v + .055) / 1.055) ** 2.4
    return sum(w * linear(int(color[i:i+2], 16) / 255)
               for i, w in zip((1, 3, 5), (.2126, .7152, .0722)))


def check_contrast(a, b, minimum, what):
    x, y = sorted([luminance(a), luminance(b)])
    ratio = (y+.05)/(x+.05)
    require(ratio >= minimum, f'{what} contrast {ratio:.2f} is below {minimum} ({a}, {b})')


def image_size(data, suffix):
    if suffix == '.png' and data.startswith(b'\x89PNG\r\n\x1a\n') and data[12:16] == b'IHDR':
        return tuple(int.from_bytes(data[i:i+4], 'big') for i in (16,20))
    if suffix == '.webp' and data[:4] == b'RIFF' and data[8:12] == b'WEBP' and len(data) >= 30:
        if data[12:16] == b'VP8X':
            return tuple(1 + int.from_bytes(data[i:i+3], 'little') for i in (24,27))
        if data[12:16] == b'VP8L' and data[20] == 47:
            packed = int.from_bytes(data[21:25], 'little')
            return tuple(1 + ((packed >> shift) & 16383) for shift in (0,14))
        if data[12:16] == b'VP8 ' and data[23:26] == b'\x9d\x01\x2a':
            return tuple(int.from_bytes(data[i:i+2], 'little') & 16383 for i in (26,28))
    raise ValueError('Expected a PNG or WebP matching its extension')


def read(path):
    require(path.is_file() and path.stat().st_size <= 16384, 'Profile exceeds 16 KiB')
    p = json.loads(path.read_text(encoding='utf-8'), object_pairs_hook=unique)
    keys(p, ['version','labels','cards','artwork','day','night',*LIMITS], 'Profile')
    require(type(p['version']) is int and p['version'] == 1, 'Use version 1')
    require(p['cards'] in ('left','right'), 'cards must be left or right')
    for k, (low, high) in LIMITS.items():
        require(type(p[k]) is int and low <= p[k] <= high, f'{k} must be an integer in {low}..{high}')
    keys(p['labels'], LABELS, 'labels')
    for k, s in p['labels'].items():
        require(isinstance(s, str) and 0 < len(s) <= LABELS[k] and s == s.strip()
                and all(unicodedata.category(c)[0] in 'LN' or c in ' ._·+&-' for c in s),
                f'labels.{k} needs 1–{LABELS[k]} letters, digits or simple punctuation')
    for mode in ('night', 'day'):
        colors = p[mode]
        keys(colors, TOKENS, mode)
        for name, color in colors.items():
            require(isinstance(color,str) and re.fullmatch('#[A-Fa-f0-9]{6}',color),
                    f'{mode}.{name} must be #RRGGBB')
        title, key, sub = (('#0A1624','#162838','#45627C') if mode == 'day'
                           else ('#F7FAFF','#D9E4EE','#B2C9DB'))
        for bg in ('card','radio','floor'):
            check_contrast(title,colors[bg],4.5,mode+'.'+bg)
        for bg in ('card','radio'):
            check_contrast(colors['accent'],colors[bg],3,mode+'.accent on '+bg)
        for bg in ('card','dock','floor'):
            check_contrast(key,colors[bg],4.5,mode+'.'+bg+' controls')
        check_contrast(sub,colors['card'],4.5,mode+'.card subtitle')
    art = p['artwork']
    data = b''
    if art is not None:
        require(isinstance(art,str) and re.fullmatch(r'[A-Za-z0-9_-]+\.(webp|png)',art),
                'Use a sibling PNG or WebP filename, or null')
        f = path.parent / art
        require(not f.is_symlink() and f.is_file() and f.stat().st_size <= 180000,
                'Artwork must be a regular sibling file up to 180000 bytes')
        data = f.read_bytes()
        w,h = image_size(data, f.suffix)
        require(0 < w <= 1024 and 0 < h <= 512, 'Artwork must fit 1024 × 512 pixels')
    return p, data


def themes():
    root = ET.parse(BASE/'values/cockpit.xml')
    return {mode:{el.get('name'):el.text for el in style}
            for mode,style in zip(('night','day'),root.findall('style'))}


def resources(target, p, data):
    shutil.copytree(BASE, target)
    f = target/'values/cockpit.xml'
    tree = ET.parse(f)
    for mode, style in zip(('night','day'),tree.findall('style')):
        for key, attr in TOKENS.items():
            if key == 'dock':
                tree.find(f"color[@name='dock_{mode}']").text = p[mode][key]
            else:
                style.find(f"item[@name='{attr}']").text = p[mode][key]
    tree.write(f, encoding='utf-8')
    # Unchanged preset labels follow the language selected in the launcher.
    # Explicit edits are literal labels in every language.
    stock = read(DEFAULT)[0]['labels']
    edited = {key: value for key, value in p['labels'].items()
              if value not in (stock[key], OLD_LABELS.get(key))}
    if 'tile_carplay' in edited:
        edited['phone_apps'] = edited['tile_carplay']  # Messages name the card as it reads on Home.
    for f in (f, target/'values-zh/strings.xml', target/'values-zh-rTW/strings.xml'):
        tree = ET.parse(f)
        for key, value in edited.items():
            node = tree.find(f"string[@name='{key}']")
            if node is None:
                node = ET.SubElement(tree.getroot(), 'string', name=key)
            node.text = value
        tree.write(f, encoding='utf-8')
    f = target/'layout/home.xml'
    tree = ET.parse(f)
    body, _, dock = tree.getroot()
    clock, cards = body
    clock.set(A+'layout_weight',str(p['clockWidth']))
    cards.set(A+'layout_weight',str(100-p['clockWidth']))
    if p['cards'] == 'left':
        body[:] = [cards,clock]
    dock.set(A+'layout_height',str(p['dockHeight'])+'dp')
    tree.write(f, encoding='utf-8')
    for f in target.glob('values*/dimens.xml'):
        tree = ET.parse(f)
        r = tree.find("dimen[@name='panel_radius']")
        if r is not None:
            r.text = str(p['cornerRadius'])+'dp'
            tree.write(f, encoding='utf-8')
    if data:
        (target/'drawable/hero.xml').unlink()
        folder = target/'drawable-nodpi'
        folder.mkdir(exist_ok=True)
        (folder/('hero'+Path(p['artwork']).suffix)).write_bytes(data)


def stage(p, data):
    # Keep builds from different revisions separate, even if the colors are identical.
    digest = hashlib.sha256(json.dumps(p,sort_keys=True).encode()+data)
    for f in [Path(__file__), ROOT/'app/build.gradle', ROOT/'build.gradle', *sorted((ROOT/'app/src').rglob('*'))]:
        if f.is_file():
            digest.update(str(f.relative_to(ROOT)).encode())
            digest.update(f.read_bytes())
    key = digest.hexdigest()
    dest = STUDIO/key
    STUDIO.mkdir(exist_ok=True)
    if not dest.exists():
        with tempfile.TemporaryDirectory(dir=STUDIO) as td:
            tmp = Path(td)/'profile'
            resources(tmp/'res',p,data)
            (tmp/'profile.json').write_text(json.dumps(p,ensure_ascii=False,indent=2),encoding='utf-8')
            tmp.rename(dest)
    return dest


def svg(name):
    f = BASE/'drawable'/(name+'.xml')
    if not f.exists():
        f = ROOT/'app/src/main/res/drawable'/f.name
    root = ET.parse(f).getroot()
    def paint(value):
        if value.startswith('?attr/'):
            return 'var(--'+value[6:]+')'
        return 'currentColor' if value.startswith('@color/') else value
    def draw(node):
        get = lambda k,d='':node.get(A+k,d)
        if node.tag == 'group':
            return '<g transform="translate(%s %s)">%s</g>'%(get('translateX','0'),get('translateY','0'),''.join(map(draw,node)))
        attr={'d':get('pathData'),'fill':paint(get('fillColor','none')),
              'stroke':paint(get('strokeColor','none')),'stroke-width':get('strokeWidth','1'),
              'stroke-linecap':get('strokeLineCap','butt'),'stroke-linejoin':get('strokeLineJoin','miter'),
              'fill-rule':get('fillType','nonZero').lower(),'stroke-opacity':get('strokeAlpha','1'),
              'fill-opacity':get('fillAlpha','1')}
        return '<path '+ ' '.join(f'{k}="{html.escape(v)}"' for k,v in attr.items())+'/>'
    fit='xMidYMid meet' if name=='hero' else 'none'
    return '<svg aria-hidden="true" viewBox="0 0 %s %s" preserveAspectRatio="%s">%s</svg>'%(
        root.get(A+'viewportWidth'),root.get(A+'viewportHeight'),fit,''.join(map(draw,root)))


def preview(p, data, dest):
    src = (ROOT/'tools/studio.html').read_text(encoding='utf-8')
    presets = {name:read(ROOT/'profiles'/(name+'.json'))[0] for name in ['harbor','grove','ember']}
    payload = dict(profile=p,presets=presets,themes=themes(),tokens=TOKENS,limits=LIMITS,labels=LABELS)
    if data:
        payload['image']='data:image/'+Path(p['artwork']).suffix[1:]+';base64,'+base64.b64encode(data).decode()
    src = re.sub(r'@@(\w+)@@',lambda m:svg(m[1]),src)
    src = src.replace('/*DATA*/',json.dumps(payload).replace('<',r'\u003c'))
    dest.parent.mkdir(parents=True, exist_ok=True)
    dest.write_bytes(src.encode('utf-8'))
    print(dest)


def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('action',choices=['init','check','preview','build','doctor','studio'])
    parser.add_argument('profile',type=Path,nargs='?')
    args=parser.parse_args()
    if args.action=='studio':
        require(args.profile is None, 'Studio uses public presets only. Use preview for a personal profile.')
        preview(*read(DEFAULT),ROOT/'Studio.html')
        return
    if args.action=='doctor':
        print('Preview needs only Python 3.9+ and a browser.')
        sdk=os.getenv('ANDROID_HOME') or os.getenv('ANDROID_SDK_ROOT')
        print('Java (use JDK 17)',os.getenv('JAVA_HOME') or shutil.which('java') or 'missing')
        for path in ['platforms/android-34/android.jar','build-tools/34.0.0','platform-tools']:
            print(path, 'found' if sdk and (Path(sdk)/path).exists() else 'check SDK path or local.properties')
        return
    if args.action=='init':
        dest=args.profile or ROOT/'private/my.json'
        dest.parent.mkdir(parents=True,exist_ok=True)
        with dest.open('xb') as fp:
            fp.write(DEFAULT.read_bytes())
        print(dest)
        return
    path=args.profile or ROOT/'private/my.json'
    if args.profile is None and not path.exists():
        path=DEFAULT
    p,data=read(path)
    if args.action=='check':
        print('Valid profile and contrast checks passed',path)
        return
    if args.action=='preview':
        preview(p,data,STUDIO/'preview.html')
        return
    dest=stage(p,data)
    wrapper='gradlew.bat' if os.name=='nt' else './gradlew'
    subprocess.run([wrapper,'--no-daemon','--max-workers=2','-PcockpitStudio='+dest.name,
                    'testCockpitUnitTest','lintCockpit','assembleCockpit'],cwd=ROOT,check=True)
    apk=ROOT/'app/build/outputs/apk/cockpit/app-cockpit.apk'
    require(0 < apk.stat().st_size < 300000,'APK exceeds size limit')
    out=dest/'Cockpit.apk'
    shutil.copyfile(apk,out)
    print(out,out.stat().st_size,'bytes',hashlib.sha256(out.read_bytes()).hexdigest())


if __name__=='__main__':
    try:
        main()
    except (ValueError,OSError,subprocess.CalledProcessError) as exc:
        sys.exit('Cockpit — '+str(exc))
