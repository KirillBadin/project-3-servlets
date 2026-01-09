package model;

import java.util.Map;
import java.util.Objects;

public class QuestStep {
    private String id;
    private String text;
    private Map<String, String> options; // вариант -> nextStepId
    private Map<String, Boolean> requirements; // требования для доступности шага
    private Map<String, String> effects; // эффекты при выборе варианта
    private boolean isEnding = false;

    public QuestStep() {
    }

    public QuestStep(String id, String text, Map<String, String> options,
                     Map<String, Boolean> requirements, Map<String, String> effects, boolean isEnding) {
        this.id = id;
        this.text = text;
        this.options = options;
        this.requirements = requirements;
        this.effects = effects;
        this.isEnding = isEnding;
    }

    // Геттеры и сеттеры
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public Map<String, String> getOptions() { return options; }
    public void setOptions(Map<String, String> options) { this.options = options; }

    public Map<String, Boolean> getRequirements() { return requirements; }
    public void setRequirements(Map<String, Boolean> requirements) { this.requirements = requirements; }

    public Map<String, String> getEffects() { return effects; }
    public void setEffects(Map<String, String> effects) { this.effects = effects; }

    public boolean isEnding() { return isEnding; }
    public void setEnding(boolean ending) { isEnding = ending; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        QuestStep questStep = (QuestStep) o;
        return Objects.equals(id, questStep.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}