import json
from pathlib import Path
import tempfile
import unittest
from xml.etree import ElementTree as ET

from tools import cockpit as c


class Profiles(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.base = Path(tmp.name)
        self.profile = self.base / 'my.json'
        self.p, self.data = c.read(c.DEFAULT)

    def read(self):
        self.profile.write_text(json.dumps(self.p), encoding='utf-8')
        return c.read(self.profile)

    def test_presets(self):
        for f in (c.ROOT / 'profiles').glob('*.json'):
            with self.subTest(f=f):
                p,data = c.read(f)
                out = self.base / f.stem
                c.resources(out,p,data)
                xml = ET.parse(out/'layout/home.xml').getroot()
                clock = xml[0][0 if p['cards']=='right' else 1]
                self.assertEqual(clock.get(c.A+'id'),'@+id/glance')
                self.assertEqual(clock.get(c.A+'layout_weight'),str(p['clockWidth']))
                self.assertEqual(xml[-1].get(c.A+'layout_height'),str(p['dockHeight'])+'dp')
                values = ET.parse(out/'values/cockpit.xml')
                for mode,theme in zip(('night','day'),values.findall('style')):
                    for k,attr in c.TOKENS.items():
                        node = values.find(f"color[@name='dock_{mode}']") if k=='dock' else theme.find(f"item[@name='{attr}']")
                        self.assertEqual(node.text,p[mode][k])

    def test_no_typo_or_unknown_version(self):
        for k,v in [('version',2),('cards','center'),('dockHeight',True),('clockWidth',70),('extra','ignored')]:
            with self.subTest(k=k):
                self.p = c.read(c.DEFAULT)[0]
                self.p[k] = v
                with self.assertRaises(ValueError):
                    self.read()

    def test_duplicate_keys(self):
        self.profile.write_text('{"version":1,"version":1}')
        with self.assertRaisesRegex(ValueError,'Duplicate'):
            c.read(self.profile)

    def test_bad_contrast(self):
        self.p['night']['accent'] = self.p['night']['radio']
        with self.assertRaisesRegex(ValueError,'contrast'):
            self.read()

    def test_label_injection(self):
        for label in ['@string/x','<img>',"x%1", 'a'*24, '  ']:
            self.p['labels']['app_name'] = label if len(label)!=24 else label+'!'
            with self.assertRaises(ValueError):
                self.read()

    def test_escaping(self):
        self.p['labels']['app_name'] = 'A & B'
        c.resources(self.base/'res',*self.read())
        xml = ET.parse(self.base/'res/values/cockpit.xml')
        self.assertEqual(xml.find("string[@name='app_name']").text,'A & B')

    def test_reject_invalid_artwork(self):
        (self.base/'bad.png').write_bytes(b'bad')
        (self.base/'big.png').write_bytes(bytes(180001))
        for name in ['../other.png','/tmp/a.png','photo.svg','bad.png','big.png','https://example.org/a.png']:
            self.p['artwork'] = name
            with self.assertRaises(ValueError):
                self.read()

    def test_public_preview_in_sync(self):
        out = self.base/'studio.html'
        c.preview(self.p,self.data,out)
        self.assertEqual(out.read_bytes(),(c.ROOT/'Studio.html').read_bytes())
        self.assertNotIn('data:image/',out.read_text(encoding='utf-8'))
        self.assertNotIn('@@',out.read_text(encoding='utf-8'))

if __name__ == '__main__':
    unittest.main()
