import pathlib, unittest
ROOT=pathlib.Path(__file__).resolve().parents[1]
APP=ROOT/"app/src/main/java/dev/infend/skyrimtext"
ENGINE=ROOT/"engine/src/main/java/dev/infend/skyrimtext"
class LocalAiRecovery(unittest.TestCase):
    def test_worker_crash_never_replays_request(self):
        c=(APP/"LocalAiClient.kt").read_text()
        recovery=c.split("private fun recoverProcess(",1)[1].split("private fun currentGeneration",1)[0]
        self.assertIn("failGeneration(id",recovery)
        self.assertNotIn("connect(",recovery)
        self.assertNotIn("MSG_GENERATE",recovery)
    def test_local_validation_allows_one_format_repair_without_committing_invalid_turn(self):
        ui=(APP/"MainActivity.java").read_text()
        # Since v1.0.334 both local and remote providers may repair JSON once.
        # A worker crash is still never replayed (separate test above).
        callback=ui.split("final AiStoryClient.Listener listener=new AiStoryClient.Listener(){",1)[1]
        completed=callback.split("public void onComplete(String answer){",1)[1].split("public void onError(String error){",1)[0]
        guard="if(repairAttempt==0&&game==originalGame&&ex instanceof org.json.JSONException)"
        self.assertIn(guard,completed)
        repair=completed.split(guard,1)[1]
        self.assertIn("requestAiTurn(instruction+fix,actionResolved,proposalOnly,expectedChance,customAction,1);",repair)
        self.assertIn("if(game==originalGame)ItemCatalog.restoreAiItems(originalGame.progress.aiItems);",completed)
        self.assertIn("Можно выбрать любое следующее действие; сохранение не изменилось.",repair)
        self.assertIn("AiGameTurn.parseLocalModel(answer,expectedChance)",completed)
        self.assertIn("НЕСОХРАНЁННЫЙ ОТВЕТ ИИ",ui)
        self.assertIn("if(!game.toJson().toString().equals(saved))",completed)
        self.assertLess(completed.index("if(!game.toJson().toString().equals(saved))"),completed.index("AiGameTurn.parseLocalModel(answer,expectedChance)"))
        self.assertLess(completed.index("AiGameTurn.parseLocalModel(answer,expectedChance)"),completed.index("completed.apply(next,actionResolved)"))
        self.assertLess(completed.index("completed.apply(next,actionResolved)"),completed.index("commitAiSave(next)"))
        self.assertLess(completed.index("commitAiSave(next)"),completed.index("game=next;"))
    def test_direct_qwen_prompt_and_post_action_grounding(self):
        preview=(ENGINE/"AiScenePreview.java").read_text()
        self.assertIn('endsWith("<|im_start|>assistant")',preview)
        self.assertIn(r'<think>\n\n</think>',preview)
        prompt=(APP/"AiStoryClient.java").read_text()
        self.assertIn("/no_think",prompt)
        self.assertIn("Не повторяй уже исполненное действие",prompt)
        self.assertIn("effects.hourDelta",prompt)
        self.assertIn("localChancePrompt(GameEngine game,String command)",prompt)
        self.assertIn("if(chanceOnly) AiStoryClient.localChancePrompt", (APP/"LocalAiClient.kt").read_text())
