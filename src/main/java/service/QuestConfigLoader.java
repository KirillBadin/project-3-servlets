package service;

import model.QuestStep;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.Map;

public class QuestConfigLoader {
    private final Map<String, QuestStep> steps;

    public QuestConfigLoader() {
        try {
            InputStream inputStream = getClass().getClassLoader()
                    .getResourceAsStream("quest-config.json");

            if (inputStream == null) {
                throw new RuntimeException("Конфигурационный файл не найден");
            }

            Gson gson = new Gson();
            Type type = new TypeToken<Map<String, Map<String, Object>>>(){}.getType();
            Map<String, Map<String, Object>> config = gson.fromJson(
                    new InputStreamReader(inputStream, "UTF-8"), type);

            steps = convertConfigToSteps(config);
        } catch (Exception e) {
            throw new RuntimeException("Ошибка загрузки конфигурации", e);
        }
    }

    private Map<String, QuestStep> convertConfigToSteps(
            Map<String, Map<String, Object>> config) {
        Map<String, Object> stepsData = config.get("steps");
        Map<String, QuestStep> steps = new java.util.HashMap<>();

        for (Map.Entry<String, Object> entry : stepsData.entrySet()) {
            String stepId = entry.getKey();
            Map<String, Object> stepData = (Map<String, Object>) entry.getValue();

            String description = (String) stepData.get("description");
            Map<String, String> options = (Map<String, String>) stepData.get("options");
            Map<String, Boolean> requirements = (Map<String, Boolean>) stepData.get("requirements");
            Map<String, String> effects = (Map<String, String>) stepData.get("effects");
            Boolean isEnd = (Boolean) stepData.get("isEnd");

            steps.put(stepId, new QuestStep(
                    stepId, description, options, requirements, effects, isEnd
            ));
        }

        return steps;
    }

    public Map<String, QuestStep> getSteps() {
        return steps;
    }
}