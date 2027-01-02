"""Regression cases for the solo save checker. No world files needed."""

import unittest

from check_progress import compare, counter_map
from quests import NS, QUANTITIES, ROWS, node, uid


class QuestEvidence(unittest.TestCase):
    def setUp(self):
        self.advancements = {}
        self.progress = {}
        self.completed = {}
        for key, *_ in ROWS:
            self.advancements[NS + node(key)] = {"done": True}
            task = uid("task." + key)
            self.progress[task] = QUANTITIES.get(key, 1)
            self.completed[task] = self.completed[uid(key)] = 1

    def compare(self):
        return compare(self.advancements, self.progress, self.completed)

    def test_complete_chapter(self):
        self.assertEqual(self.compare(), ({row[0] for row in ROWS}, {}, {}))

    def test_early_patterns_wait_for_redstone(self):
        for key in ("red", "patterns"):
            task = uid("task." + key)
            del self.progress[task], self.completed[task], self.completed[uid(key)]
        self.assertEqual(self.compare()[1].get("patterns"), "red")

    def test_ready_but_missing_quest(self):
        del self.completed[uid("casting")]
        self.assertIn("casting", self.compare()[2])

    def test_missing_task_and_advancement(self):
        del self.completed[uid("task.iron")]
        del self.advancements[NS + node("copper")]
        self.assertTrue({"iron", "copper"} <= self.compare()[2].keys())

    def test_partial_stack(self):
        self.progress[uid("task.paste")] = QUANTITIES["paste"] - 1
        self.assertIn("paste", self.compare()[2])
        del self.completed[uid("task.paste")], self.completed[uid("paste")]
        del self.advancements[NS + node("paste")]
        self.assertNotIn("paste", self.compare()[2])

    def test_flat_format(self):
        key = uid("task.paste")
        row = f"{key}: 4L"
        self.assertEqual(counter_map("task_progress: { }", "task_progress"), {})
        self.assertEqual(counter_map(f"task_progress: {{\n{row}\n}}", "task_progress"), {key: 4})
        for text in ("{}", "task_progress: { bad }", f"task_progress: {{\n{row}\n{row}\n}}",
                     "task_progress: { }\ntask_progress: { }"):
            with self.subTest(text=text), self.assertRaises(ValueError):
                counter_map(text, "task_progress")


if __name__ == "__main__":
    unittest.main()
