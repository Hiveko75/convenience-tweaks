"""Exercise the actual scanner configuration and inventory contract without a network."""
import importlib.util
import os
import tempfile
import unittest
from contextlib import chdir
from io import BytesIO
from pathlib import Path
from unittest.mock import patch, call

SCRIPT = Path(__file__).resolve().parents[2] / ".github/sonar/analysis.py"
SPEC = importlib.util.spec_from_file_location("analysis", SCRIPT)
analysis = importlib.util.module_from_spec(SPEC)
SPEC.loader.exec_module(analysis)


class ScannerTest(unittest.TestCase):
    def setUp(self):
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        self.enterContext(chdir(tmp.name))
        self.enterContext(patch.dict(os.environ, GITHUB_SHA="head", JAVA_HOME_21_X64="/jdk21",
                                     JAVA_HOME_25_X64="/jdk25", GITHUB_STEP_SUMMARY="summary"))
        analysis.OUTPUT.mkdir(parents=True)
        (analysis.OUTPUT / "previous").write_text("last")

    def test_api_encodes_values_and_uses_timeout(self):
        with patch.object(analysis, "urlopen", return_value=BytesIO(b'{"analyses": []}')) as fetch:
            self.assertEqual(analysis.api("example", path="a/b + c"), {"analyses": []})
            fetch.assert_called_once_with("https://sonarcloud.io/api/example?path=a%2Fb+%2B+c", timeout=30)

    def test_versioned_sources_and_reports(self):
        Path("src/main").mkdir(parents=True)
        Path("shared/slots/java").mkdir(parents=True)
        Path("shared/legacy/java").mkdir(parents=True)
        Path("shared/versions.json").write_text(
            '{"slots": ["26.1.2", "26.2", "26.3"], "legacy": ["1.21.1", "1.21.11"]}')
        for version in ("1.21.1", "1.21.11", "26", "26.1.2", "26.2", "26.3", "26.4"):
            folder = Path("platform/mc" + version)
            (folder / "java").mkdir(parents=True)
            if version == "26":
                continue
            (folder / "resources").mkdir()
            out = analysis.OUTPUT / version
            (out / "main").mkdir(parents=True)
            (out / "libraries").write_text(version + ".jar")
            (out / "main/Example.class").touch()
        with patch.object(analysis, "api", return_value={"analyses": [{"key": "prior"}]}):
            analysis.configure()
        props = dict(line.split("=", 1) for line in Path("sonar-project.properties").read_text().splitlines())
        self.assertEqual(len(props["sonar.modules"].split(",")), 10)
        self.assertEqual(props["legacy.sonar.java.jdkHome"], "/jdk21")
        self.assertEqual(props["legacy.sonar.java.libraries"], "1.21.11.jar")
        self.assertEqual(props["slots.sonar.java.libraries"], "26.3.jar")
        self.assertEqual(props["mc26.sonar.sources"], "java")
        self.assertEqual(props["mc1_21_11.sonar.sources"], "java,resources")
        self.assertEqual(props["src.sonar.sources"], "main")
        self.assertEqual(props["mc1_21_1.sonar.java.jdkHome"], "/jdk21")
        self.assertEqual(props["mc26_2.sonar.java.jdkHome"], "/jdk25")
        self.assertEqual(props["mc26.sonar.java.libraries"], "26.4.jar")
        self.assertEqual(props["mc26_3.sonar.java.libraries"], "26.3.jar")
        self.assertEqual((analysis.OUTPUT / "previous").read_text(), "prior")
        reports = {key.split(".")[0] for key in props if key.endswith("jacoco.xmlReportPaths")}
        self.assertEqual(reports, set(props["sonar.modules"].split(",")))
        for module in reports:
            version = props[module + ".sonar.java.libraries"].removesuffix(".jar")
            report = Path(props[module + ".sonar.coverage.jacoco.xmlReportPaths"])
            self.assertEqual(report, (analysis.OUTPUT / version / "jacoco.xml").resolve())
        (analysis.OUTPUT / "26.4/main/Example.class").unlink()
        with self.assertRaisesRegex(SystemExit, "Missing bytecode"):
            analysis.configure()

    def test_pages_ignore_unrelated_languages(self):
        first = {"components": [{"language": "java", "path": "b.java", "qualifier": "FIL"}, {}],
                 "paging": {"total": 501}}
        second = {"components": [{"language": "py", "path": "a.py", "qualifier": "UTS"}],
                  "paging": {"total": 501}}
        with patch.object(analysis, "api", side_effect=[first, second]) as api:
            self.assertEqual(analysis.inventory(), [("java", "b.java", "FIL"), ("py", "a.py", "UTS")])
            self.assertEqual([c.kwargs["p"] for c in api.call_args_list], [1, 2])

    def test_waits_for_exact_revision_and_checks_test_types(self):
        paths = "src/My File.java\0checks/test.py\0README.md\0"
        head = {"key": "new", "revision": "head"}
        with patch.object(analysis.subprocess, "check_output", return_value=paths) as tree, \
                patch.object(analysis, "api", side_effect=[{"analyses": []}, {"analyses": [head]},
                                                           {"analyses": [head]}]), \
                patch.object(analysis.time, "sleep") as sleep, \
                patch.object(analysis, "inventory", return_value=[("java", "src/My File.java", "FIL"),
                                                                  ("py", "checks/test.py", "UTS")]):
            analysis.verify()
        self.assertIn("head", tree.call_args.args[0])
        self.assertEqual(sleep.call_args_list, [call(10)])
        self.assertEqual((analysis.OUTPUT / "indexed-files.txt").read_text().splitlines(),
                         ["src/My File.java", "checks/test.py"])
        self.assertIn("0 source, 1 test", Path("summary").read_text())

    def test_rejects_stale_incomplete_and_racing_analyses(self):
        head = {"key": "new", "revision": "head"}
        self.enterContext(patch.object(analysis, "tracked_files", return_value=["a.java"]))
        self.enterContext(patch.object(analysis, "inventory", return_value=[]))
        with patch.object(analysis, "latest", return_value=head), self.assertRaisesRegex(SystemExit, "mismatch"):
            analysis.verify()
        with patch.object(analysis, "latest", side_effect=[head, {"key": "other"}]), \
                self.assertRaisesRegex(SystemExit, "changed"):
            analysis.verify()
        with patch.object(analysis, "latest", return_value={"key": "last", "revision": "head"}), \
                patch.object(analysis.time, "sleep"), self.assertRaisesRegex(SystemExit, "No new SonarQube analysis"):
            analysis.verify()
        self.assertFalse((analysis.OUTPUT / "indexed-files.txt").exists())
