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
            for suffix in ('-zh', '-zh-rTW'):
                translated = strings(res, suffix)
                self.assertEqual(english.keys(), translated.keys(), module + suffix)
                for key, value in english.items():
                    with self.subTest(module=module + suffix, key=key):
                        if key != 'language':
                            self.assertNotRegex(value, r'[\u4e00-\u9fff]')
                        self.assertEqual(re.findall(r'%\d+\$[sd]', value),
                                         re.findall(r'%\d+\$[sd]', translated[key]))

    def test_traditional_text_has_no_simplified_characters(self):
        simplified = set('设应开关长换动选择无启载绑键图机显车离线检测简内乐电导')
        for file in cockpit.ROOT.glob('*/src/*/res/values-zh-rTW/strings.xml'):
            for node in ET.parse(file).findall('string'):
                with self.subTest(file=file.parts[-4], key=node.get('name')):
                    self.assertFalse(set(node.text) & simplified, node.text)

    def test_every_launcher_name_says_which_app_it_is(self):
        for file in cockpit.ROOT.glob('*/src/*/res/values*/*.xml'):
            for node in ET.parse(file).findall("string[@name='app_name']"):
                self.assertRegex(node.text, '^(DashCove .+|Harbor Glass)$')

    def custom(self, **labels):
        profile, data = cockpit.read(cockpit.ROOT / 'profiles/silver.json')
        profile['labels'].update(labels)
        temp = tempfile.TemporaryDirectory()
        self.addCleanup(temp.cleanup)
        res = Path(temp.name) / 'res'
        cockpit.resources(res, profile, data)
        return {suffix: strings(res, suffix) for suffix in ('', '-zh', '-zh-rTW')}

    def test_studio_keeps_custom_labels_in_every_language(self):
        names = {'': 'DashCove Cockpit', '-zh': 'DashCove 极简座舱', '-zh-rTW': 'DashCove 極簡座艙'}
        for suffix, labels in self.custom(tile_eq='DSP').items():
            self.assertEqual('DSP', labels['tile_eq'])
            self.assertNotIn('tile_radio', labels)
            self.assertEqual(names[suffix], labels['app_name'])
        for labels in self.custom(app_name='My car').values():
            self.assertEqual('My car', labels['app_name'])

    def test_messages_use_the_name_of_a_renamed_phone_card(self):
        for labels in self.custom(tile_carplay='TLink').values():
            self.assertEqual('TLink', labels['phone_apps'])
        for labels in self.custom(tile_eq='DSP').values():
            self.assertNotIn('phone_apps', labels)

    def test_older_profiles_get_the_new_stock_labels(self):
        for labels in self.custom(**cockpit.OLD_LABELS).values():
            self.assertNotIn('carplay_hint', labels)
            self.assertTrue(labels['app_name'].startswith('DashCove '))
