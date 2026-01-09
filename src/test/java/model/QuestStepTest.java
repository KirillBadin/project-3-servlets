package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class QuestStepTest {
    private QuestStep questStep;
    private Map<String, String> options;
    private Map<String, Boolean> requirements;
    private Map<String, String> effects;

    @BeforeEach
    void setUp() {
        options = new HashMap<>();
        options.put("Choice 1", "step1");
        options.put("Choice 2", "step2");

        requirements = new HashMap<>();
        requirements.put("key", true);
        requirements.put("lamp", false);

        effects = new HashMap<>();
        effects.put("Choice 1", "key");
        effects.put("Choice 2", "lamp");

        questStep = new QuestStep("test_id", "Test text", options, requirements, effects, false);
    }

    @Test
    void testDefaultConstructor() {
        QuestStep defaultStep = new QuestStep();
        assertNull(defaultStep.getId());
        assertNull(defaultStep.getText());
        assertNull(defaultStep.getOptions());
        assertNull(defaultStep.getRequirements());
        assertNull(defaultStep.getEffects());
        assertFalse(defaultStep.isEnding());
    }

    @Test
    void testParameterizedConstructor() {
        assertEquals("test_id", questStep.getId());
        assertEquals("Test text", questStep.getText());
        assertEquals(options, questStep.getOptions());
        assertEquals(requirements, questStep.getRequirements());
        assertEquals(effects, questStep.getEffects());
        assertFalse(questStep.isEnding());
    }

    @Test
    void testSetAndGetId() {
        questStep.setId("new_id");
        assertEquals("new_id", questStep.getId());
    }

    @Test
    void testSetAndGetText() {
        questStep.setText("New text");
        assertEquals("New text", questStep.getText());
    }

    @Test
    void testSetAndGetOptions() {
        Map<String, String> newOptions = new HashMap<>();
        newOptions.put("New Choice", "new_step");

        questStep.setOptions(newOptions);
        assertEquals(newOptions, questStep.getOptions());
        assertEquals(1, questStep.getOptions().size());
    }

    @Test
    void testSetAndGetRequirements() {
        Map<String, Boolean> newRequirements = new HashMap<>();
        newRequirements.put("sword", true);

        questStep.setRequirements(newRequirements);
        assertEquals(newRequirements, questStep.getRequirements());
    }

    @Test
    void testSetAndGetEffects() {
        Map<String, String> newEffects = new HashMap<>();
        newEffects.put("Choice", "sword");

        questStep.setEffects(newEffects);
        assertEquals(newEffects, questStep.getEffects());
    }

    @Test
    void testSetAndIsEnding() {
        questStep.setEnding(true);
        assertTrue(questStep.isEnding());

        questStep.setEnding(false);
        assertFalse(questStep.isEnding());
    }

    @Test
    void testEquals() {
        QuestStep sameStep = new QuestStep("test_id", "Different text", null, null, null, true);
        QuestStep differentStep = new QuestStep("different_id", "Test text", options, requirements, effects, false);

        assertEquals(questStep, sameStep);
        assertNotEquals(questStep, differentStep);
        assertNotEquals(questStep, null);
        assertNotEquals(questStep, "string");
    }

    @Test
    void testHashCode() {
        QuestStep sameStep = new QuestStep("test_id", "Different", null, null, null, true);

        assertEquals(questStep.hashCode(), sameStep.hashCode());
    }

    @Test
    void testToStringNotOverridden() {
        // Проверяем, что toString() не переопределен (возвращает стандартное представление)
        String toString = questStep.toString();
        assertTrue(toString.contains("QuestStep") || toString.contains("@"));
    }

    @Test
    void testEmptyMaps() {
        QuestStep emptyStep = new QuestStep("empty", "Text",
                new HashMap<>(), new HashMap<>(), new HashMap<>(), false);

        assertNotNull(emptyStep.getOptions());
        assertNotNull(emptyStep.getRequirements());
        assertNotNull(emptyStep.getEffects());
        assertTrue(emptyStep.getOptions().isEmpty());
        assertTrue(emptyStep.getRequirements().isEmpty());
        assertTrue(emptyStep.getEffects().isEmpty());
    }
}