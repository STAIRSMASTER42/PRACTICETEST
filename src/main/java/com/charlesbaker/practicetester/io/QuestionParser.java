package com.charlesbaker.practicetester.io;

import com.charlesbaker.practicetester.model.Choice;
import com.charlesbaker.practicetester.model.Question;
import com.charlesbaker.practicetester.model.QuestionType;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class QuestionParser {

    private static final String RESOURCE_PATH = "data/questions.txt";
    private static final Pattern CHOICE_LINE = Pattern.compile("^([A-Z])\\)\\s*(.+)$");
    private static final List<Choice> TF_CHOICES = List.of(
            new Choice("A", "TRUE"),
            new Choice("B", "FALSE")
    );

    public List<Question> parseQuestions() throws IOException {
        String content = loadResource(RESOURCE_PATH);
        return parseFromContent(content);
    }

    /**
     * Parse questions from a classpath resource path (e.g. "data/econ-module-9.txt").
     */
    public List<Question> parseQuestionsFromResource(String resourcePath) throws IOException {
        String content = loadResource(resourcePath);
        return parseFromContent(content);
    }

    /**
     * Parse questions from a file path (e.g. review file).
     */
    public List<Question> parseQuestions(Path path) throws IOException {
        if (path == null || !Files.exists(path)) {
            return new ArrayList<>();
        }
        String content = Files.readString(path, StandardCharsets.UTF_8);
        return parseFromContent(content);
    }

    private List<Question> parseFromContent(String content) {
        List<String> blocks = splitIntoBlocks(content);
        List<Question> questions = new ArrayList<>();
        for (int i = 0; i < blocks.size(); i++) {
            String block = blocks.get(i).trim();
            if (block.isEmpty()) continue;
            try {
                questions.add(parseBlock(block));
            } catch (Exception e) {
                throw new IllegalStateException("Invalid question block at index " + (i + 1) + ": " + e.getMessage(), e);
            }
        }
        return questions;
    }

    private String loadResource(String path) throws IOException {
        try (InputStream in = getClass().getClassLoader().getResourceAsStream(path)) {
            if (in == null) {
                throw new IOException("Resource not found: " + path);
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private List<String> splitIntoBlocks(String content) {
        return Arrays.asList(content.split("\\n\\s*\\n", -1));
    }

    private Question parseBlock(String block) {
        KeyValueMap kv = new KeyValueMap(block);

        String id = kv.require("ID");
        String typeStr = kv.require("TYPE").trim().toUpperCase(Locale.ROOT);
        QuestionType type;
        try {
            type = QuestionType.valueOf(typeStr);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid TYPE: " + typeStr + ". Must be MC, TF, or SALL");
        }

        String prompt = kv.require("PROMPT").trim();
        if (prompt.isEmpty()) {
            throw new IllegalArgumentException("PROMPT cannot be empty");
        }

        List<Choice> choices;
        String choicesRaw = kv.get("CHOICES");
        if (type == QuestionType.TF && (choicesRaw == null || choicesRaw.trim().isEmpty())) {
            choices = TF_CHOICES;
        } else {
            if ((type == QuestionType.MC || type == QuestionType.SALL) && (choicesRaw == null || choicesRaw.trim().isEmpty())) {
                throw new IllegalArgumentException("CHOICES is required for type " + type);
            }
            choices = parseChoices(choicesRaw != null ? choicesRaw : "");
            if (choices.isEmpty() && type != QuestionType.TF) {
                throw new IllegalArgumentException("CHOICES must contain at least one choice (e.g. A) text)");
            }
        }

        String answerRaw = kv.require("ANSWER").trim();
        Set<String> answerLabels = parseAnswerLabels(answerRaw, type, choices);

        for (String label : answerLabels) {
            boolean found = choices.stream().anyMatch(c -> c.label().equals(label));
            if (!found) {
                throw new IllegalArgumentException("ANSWER label '" + label + "' is not in CHOICES");
            }
        }

        String explanation = kv.get("EXPLANATION");
        if (explanation != null) explanation = explanation.trim();

        List<String> tags = new ArrayList<>();
        String tagsRaw = kv.get("TAGS");
        if (tagsRaw != null && !tagsRaw.trim().isEmpty()) {
            tags = Arrays.stream(tagsRaw.split("[,;]"))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        }

        return new Question(id, type, prompt, choices, answerLabels, explanation, tags, block);
    }

    private List<Choice> parseChoices(String text) {
        List<Choice> result = new ArrayList<>();
        for (String line : text.split("\\n")) {
            line = line.trim();
            if (line.isEmpty()) continue;
            Matcher m = CHOICE_LINE.matcher(line);
            if (m.matches()) {
                result.add(new Choice(m.group(1), m.group(2).trim()));
            }
        }
        return result;
    }

    private Set<String> parseAnswerLabels(String answerRaw, QuestionType type, List<Choice> choices) {
        Set<String> labels = new LinkedHashSet<>();
        if (type == QuestionType.TF) {
            String u = answerRaw.toUpperCase(Locale.ROOT);
            if ("TRUE".equals(u)) labels.add("A");
            else if ("FALSE".equals(u)) labels.add("B");
            else throw new IllegalArgumentException("ANSWER for TF must be TRUE or FALSE, got: " + answerRaw);
        } else {
            for (String part : answerRaw.split("\\s*,\\s*")) {
                String label = part.trim().toUpperCase(Locale.ROOT);
                if (!label.isEmpty()) labels.add(label);
            }
            if (labels.isEmpty()) {
                throw new IllegalArgumentException("ANSWER cannot be empty");
            }
        }
        return labels;
    }

    private static class KeyValueMap {
        private static final Pattern KEY_PATTERN = Pattern.compile("\\n\\s*(ID|TYPE|PROMPT|CHOICES|ANSWER|EXPLANATION|TAGS)\\s*:");
        private final String block;

        KeyValueMap(String block) {
            this.block = block;
        }

        String require(String key) {
            String v = get(key);
            if (v == null || v.trim().isEmpty()) {
                throw new IllegalArgumentException("Missing required field: " + key);
            }
            return v.trim();
        }

        String get(String key) {
            String prefix = key + ":";
            int start = block.indexOf(prefix);
            if (start < 0) return null;
            start += prefix.length();
            int end = block.length();
            Matcher m = KEY_PATTERN.matcher(block);
            while (m.find()) {
                if (m.start() > start) {
                    end = m.start();
                    break;
                }
            }
            return block.substring(start, end).trim();
        }
    }
}
