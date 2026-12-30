import re
import tempfile
import unittest
from pathlib import Path
from xml.etree import ElementTree as ET

from tools import cockpit


def strings(res, suffix=''):
    return {node.get('name'): node.text
            for file in (res / ('values' + suffix)).glob('*.xml')
            for node in ET.parse(file).findall('string')}


class LanguageTests(unittest.TestCase):
    def test_translations_cover_every_string_and_placeholder(self):
        for module in ('app/src/main', 'app/src/cockpit', 'app/src/glass',
                       'app/src/portable', 'checker/src/main'):
            res = cockpit.ROOT / module / 'res'
            english = strings(res)
            self.assertTrue(english, module)
            for suffix in (['-zh', '-zh-rTW'] if module.startswith('checker') else ['-zh']):
                translated = strings(res, suffix)
                self.assertEqual(english.keys(), translated.keys(), module)
                for key, value in english.items():
                    with self.subTest(module=module, key=key):
                        if key != 'language':
                            self.assertNotRegex(value, r'[\u4e00-\u9fff]')
                        self.assertEqual(re.findall(r'%\d+\$[sd]', value),
                                         re.findall(r'%\d+\$[sd]', translated[key]))

    def test_studio_keeps_custom_labels_in_both_languages(self):
        with tempfile.TemporaryDirectory() as temp:
            profile, data = cockpit.read(cockpit.ROOT / 'profiles/silver.json')
            profile['labels']['tile_eq'] = 'DSP'
            res = Path(temp) / 'res'
            cockpit.resources(res, profile, data)
            for suffix in ('', '-zh'):
                labels = strings(res, suffix)
                self.assertEqual('DSP', labels['tile_eq'])
                self.assertNotIn('tile_radio', labels)
                self.assertEqual('极简座舱' if suffix else 'DashCove Cockpit', labels['app_name'])
