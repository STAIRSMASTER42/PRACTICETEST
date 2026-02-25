package com.charlesbaker.practicetester.model;

import java.util.List;
import java.util.Set;

public class Question {

    private final String id;
    private final QuestionType type;
    private final String prompt;
    private final List<Choice> choices;
    private final Set<String> answerLabels;
    private final String explanation;
    private final List<String> tags;
    private final String sourceBlock;

    public Question(String id, QuestionType type, String prompt,
                    List<Choice> choices, Set<String> answerLabels,
                    String explanation, List<String> tags, String sourceBlock) {
        this.id = id;
        this.type = type;
        this.prompt = prompt;
        this.choices = choices != null ? List.copyOf(choices) : List.of();
        this.answerLabels = answerLabels != null ? Set.copyOf(answerLabels) : Set.of();
        this.explanation = explanation;
        this.tags = tags != null ? List.copyOf(tags) : List.of();
        this.sourceBlock = sourceBlock != null ? sourceBlock : "";
    }

    public String id() { return id; }
    public QuestionType type() { return type; }
    public String prompt() { return prompt; }
    public List<Choice> choices() { return choices; }
    public Set<String> answerLabels() { return answerLabels; }
    public String explanation() { return explanation; }
    public List<String> tags() { return tags; }
    public String sourceBlock() { return sourceBlock; }

    /**
     * Returns true if the set of selected choice labels exactly matches the correct answer(s).
     */
    public boolean isCorrect(Set<String> selected) {
        if (selected == null) return false;
        return answerLabels.equals(Set.copyOf(selected));
    }
}
