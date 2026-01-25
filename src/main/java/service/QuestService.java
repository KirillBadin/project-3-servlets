package service;

import model.QuestStep;
import model.PlayerState;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import java.util.*;

public class QuestService {
    private final Map<String, QuestStep> steps;
    private static final Logger logger = LogManager.getLogger(QuestService.class);

    public QuestService() {
        QuestConfigLoader configLoader = new QuestConfigLoader();
        this.steps = configLoader.getSteps();
        logger.info("QuestService initialized with {} steps", steps.size());
    }

    public QuestStep getStep(String stepId) {
        QuestStep step = steps.get(stepId);
        if (step == null) {
            logger.warn("Step not found: {}", stepId);
        }
        return step;
    }

    public QuestStep processChoice(PlayerState playerState, String choice) {
        if (playerState == null || choice == null) {
            logger.error("processChoice - playerState or choice is null");
            return null;
        }

        String currentStepId = playerState.getCurrentStepId();
        logger.info("Processing choice: player at step '{}' chose '{}'",
                currentStepId, choice);

        QuestStep currentStep = getStep(currentStepId);

        if (currentStep == null) {
            logger.error("Current step not found: {}", currentStepId);
            return null;
        }

        if (!currentStep.getOptions().containsKey(choice)) {
            logger.warn("Choice '{}' not found in step: {}", choice, currentStepId);
            return null;
        }

        String nextStepId = currentStep.getOptions().get(choice);

        // Специальные проверки для шагов, требующих предметы
        if ("dark_tunnel".equals(currentStepId) && "Идти вперёд с лампой".equals(choice)) {
            if (!playerState.hasItem("lamp")) {
                logger.warn("Player tried to go through dark tunnel without lamp");
                nextStepId = "dark_tunnel_no_lamp";
            }
        }

        if ("hall_escape".equals(currentStepId) && "Открыть дверь ключом".equals(choice)) {
            if (!playerState.hasItem("key")) {
                logger.warn("Player tried to open door without key");
                nextStepId = "final_door_no_key";
            }
        }

        // Применяем эффекты выбора (добавляем предметы в инвентарь)
        applyEffects(playerState, currentStep, choice);

        // Устанавливаем следующий шаг
        playerState.setCurrentStepId(nextStepId);
        QuestStep nextStep = getStep(nextStepId);

        if (nextStep == null) {
            logger.error("Next step not found: {}", nextStepId);
            return null;
        }

        logger.info("Player moved from '{}' to '{}'", currentStepId, nextStepId);

        if (nextStep.isEnding()) {
            logger.info("Player reached ending: {}", nextStepId);
        }

        return nextStep;
    }

    private void applyEffects(PlayerState playerState, QuestStep step, String choice) {
        if (step.getEffects() == null) return;

        String item = step.getEffects().get(choice);
        if (item == null) return;

        if (!playerState.hasItem(item)) {
            playerState.addToInventory(item);
            logger.info("Player acquired item: {}", item);
        }
    }

    public boolean checkRequirements(PlayerState playerState, QuestStep step) {
        if (step.getRequirements() == null) return true;

        for (Map.Entry<String, Boolean> req : step.getRequirements().entrySet()) {
            if (req.getValue() && !playerState.hasItem(req.getKey())) {
                logger.debug("Requirement not met: need {} for step", req.getKey());
                return false;
            }
        }
        return true;
    }
}