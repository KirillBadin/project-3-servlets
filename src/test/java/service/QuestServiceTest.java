package service;

import model.QuestStep;
import model.PlayerState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class QuestServiceTest {
    private QuestService questService;
    private PlayerState playerState;

    @BeforeEach
    void setUp() {
        questService = new QuestService();
        playerState = new PlayerState();
    }

    @Test
    void testConstructorInitializesSteps() {
        // Проверяем, что шаги инициализируются
        assertNotNull(questService.getStep("start"));
        assertNotNull(questService.getStep("door_initial"));
        assertNotNull(questService.getStep("storage_room"));
        assertNotNull(questService.getStep("hall_guarded"));
    }

    @Test
    void testGetStep() {
        // Получение существующего шага
        QuestStep startStep = questService.getStep("start");
        assertNotNull(startStep);
        assertEquals("start", startStep.getId());
        assertTrue(startStep.getText().contains("просыпаетесь"));

        // Получение несуществующего шага
        assertNull(questService.getStep("nonexistent_step"));
    }

    @Test
    void testGetStepForAllIds() {
        // Проверяем все основные шаги
        String[] stepIds = {
                "start", "door_initial", "window_initial", "door_unlocked",
                "storage_room", "inspect_room", "window_with_knowledge",
                "door_unlocked_smart", "hall_guarded", "hall_guarded_smart",
                "hall_guarded_prepared", "hall_escape", "final_door_no_key",
                "corridor_with_lamp", "hidden_path", "dark_tunnel",
                "dark_tunnel_no_lamp"
        };

        for (String stepId : stepIds) {
            QuestStep step = questService.getStep(stepId);
            assertNotNull(step, "Step " + stepId + " should not be null");
            assertEquals(stepId, step.getId());
        }
    }

    @Test
    void testGetStepForEndings() {
        // Проверяем концовки
        String[] goodEndings = {"good_end_freedom", "good_end_tunnel", "good_end_secret"};
        String[] badEndings = {"bad_end_noise", "bad_end_shaft", "bad_end_crystal",
                "bad_end_dark", "bad_end_caught"};

        for (String ending : goodEndings) {
            QuestStep step = questService.getStep(ending);
            assertNotNull(step);
            assertTrue(step.isEnding());
            assertTrue(step.getText().contains("Поздравляем"));
        }

        for (String ending : badEndings) {
            QuestStep step = questService.getStep(ending);
            assertNotNull(step);
            assertTrue(step.isEnding());
            assertTrue(step.getText().contains("Конец"));
        }
    }

    @Test
    void testProcessChoiceWithNullParameters() {
        // Null playerState
        assertNull(questService.processChoice(null, "choice"));

        // Null choice
        assertNull(questService.processChoice(playerState, null));

        // Both null
        assertNull(questService.processChoice(null, null));
    }

    @Test
    void testProcessChoiceWithInvalidStep() {
        playerState.setCurrentStepId("nonexistent_step");
        assertNull(questService.processChoice(playerState, "choice"));
    }

    @Test
    void testProcessChoiceWithInvalidChoice() {
        playerState.setCurrentStepId("start");
        assertNull(questService.processChoice(playerState, "invalid_choice"));
    }

    @Test
    void testProcessChoiceValidTransition() {
        playerState.setCurrentStepId("start");
        QuestStep nextStep = questService.processChoice(playerState, "Подойти и попробовать открыть дверь");

        assertNotNull(nextStep);
        assertEquals("door_initial", nextStep.getId());
        assertEquals("door_initial", playerState.getCurrentStepId());
    }

    @Test
    void testProcessChoiceAppliesEffects() {
        playerState.setCurrentStepId("window_initial");
        QuestStep nextStep = questService.processChoice(playerState, "Вернуться к двери (подобрать ключ)");

        assertNotNull(nextStep);
        assertEquals("door_unlocked", nextStep.getId());
        assertTrue(playerState.hasItem("key"));
        assertEquals("door_unlocked", playerState.getCurrentStepId());
    }

    @Test
    void testProcessChoiceDarkTunnelWithoutLamp() {
        playerState.setCurrentStepId("dark_tunnel");
        // У игрока нет лампы
        QuestStep nextStep = questService.processChoice(playerState, "Идти вперёд с лампой");

        // Должен перенаправить на dark_tunnel_no_lamp
        assertEquals("dark_tunnel_no_lamp", playerState.getCurrentStepId());
    }

    @Test
    void testProcessChoiceDarkTunnelWithLamp() {
        playerState.setCurrentStepId("dark_tunnel");
        playerState.addToInventory("lamp");
        QuestStep nextStep = questService.processChoice(playerState, "Идти вперёд с лампой");

        // Должен перейти к good_end_tunnel
        assertEquals("good_end_tunnel", playerState.getCurrentStepId());
    }

    @Test
    void testProcessChoiceHallEscapeWithoutKey() {
        playerState.setCurrentStepId("hall_escape");
        // У игрока нет ключа
        QuestStep nextStep = questService.processChoice(playerState, "Открыть дверь ключом");

        // Должен перенаправить на final_door_no_key
        assertEquals("final_door_no_key", playerState.getCurrentStepId());
    }

    @Test
    void testProcessChoiceHallEscapeWithKey() {
        playerState.setCurrentStepId("hall_escape");
        playerState.addToInventory("key");
        QuestStep nextStep = questService.processChoice(playerState, "Открыть дверь ключом");

        // Должен перейти к good_end_freedom
        assertEquals("good_end_freedom", playerState.getCurrentStepId());
    }

    @Test
    void testProcessChoiceWithRequirementsNotMet() {
        playerState.setCurrentStepId("hall_guarded_prepared");
        // У игрока нет лампы
        QuestStep nextStep = questService.processChoice(playerState, "Осветить лицо стража лампой");

        // Должен вернуть текущий шаг (остаться на месте)
        assertNotNull(nextStep);
        assertEquals("hall_guarded_prepared", nextStep.getId());
        assertEquals("hall_guarded_prepared", playerState.getCurrentStepId());
    }

    @Test
    void testProcessChoiceWithRequirementsMet() {
        playerState.setCurrentStepId("hall_guarded_prepared");
        playerState.addToInventory("lamp");
        QuestStep nextStep = questService.processChoice(playerState, "Осветить лицо стража лампой");

        // Должен перейти к hall_escape
        assertEquals("hall_escape", playerState.getCurrentStepId());
    }

    @Test
    void testProcessChoiceDuplicateItemNotAdded() {
        playerState.setCurrentStepId("storage_room");
        playerState.addToInventory("lamp"); // Уже есть лампа

        QuestStep nextStep = questService.processChoice(playerState, "Взять лампу и вернуться к развилке");

        assertNotNull(nextStep);
        assertEquals("corridor_with_lamp", playerState.getCurrentStepId());
        // В инвентаре все еще должна быть только одна лампа
        assertTrue(playerState.hasItem("lamp"));
    }

    @Test
    void testAllStartOptionsLeadSomewhere() {
        playerState.setCurrentStepId("start");

        Map<String, String> startOptions = questService.getStep("start").getOptions();

        for (String choice : startOptions.keySet()) {
            PlayerState tempState = new PlayerState();
            tempState.setCurrentStepId("start");

            QuestStep result = questService.processChoice(tempState, choice);
            assertNotNull(result, "Choice '" + choice + "' should lead to a valid step");
            assertNotNull(result.getId());
        }
    }

    @Test
    void testEndingStepsHaveNoOptions() {
        String[] endings = {
                "good_end_freedom", "good_end_tunnel", "good_end_secret",
                "bad_end_noise", "bad_end_shaft", "bad_end_crystal",
                "bad_end_dark", "bad_end_caught"
        };

        for (String ending : endings) {
            QuestStep step = questService.getStep(ending);
            assertNotNull(step);
            assertTrue(step.isEnding());
            assertTrue(step.getOptions().isEmpty());
        }
    }

    @Test
    void testWindowInitialEffects() {
        playerState.setCurrentStepId("window_initial");
        QuestStep nextStep = questService.processChoice(playerState, "Вернуться к двери (подобрать ключ)");

        assertNotNull(nextStep);
        assertEquals("door_unlocked", nextStep.getId());
        assertTrue(playerState.hasItem("key"));
    }

    @Test
    void testStorageRoomEffects() {
        playerState.setCurrentStepId("storage_room");

        // Проверяем оба варианта, которые дают лампу
        String[] lampChoices = {"Взять лампу и вернуться к развилке", "Взять лампу и пойти дальше"};

        for (String choice : lampChoices) {
            PlayerState tempState = new PlayerState();
            tempState.setCurrentStepId("storage_room");

            questService.processChoice(tempState, choice);
            assertTrue(tempState.hasItem("lamp"), "Choice '" + choice + "' should give lamp");
        }
    }

    @Test
    void testInspectRoomEffects() {
        playerState.setCurrentStepId("inspect_room");
        QuestStep nextStep = questService.processChoice(playerState, "Осмотреть окно внимательнее");

        assertNotNull(nextStep);
        assertEquals("window_with_knowledge", nextStep.getId());
        assertTrue(playerState.hasItem("knowledge"));
    }
}