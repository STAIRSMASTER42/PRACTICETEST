package com.charlesbaker.practicetester.io;

import com.charlesbaker.practicetester.model.Question;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.Set;

public final class ReviewWriter {

    private static Set<String> cachedIds = new HashSet<>();
    private static Path cachedIdsPath = null;

    private ReviewWriter() {}

    /**
     * Returns ~/.practice-tester/review_questions.txt. Creates parent directory if needed.
     */
    public static Path getDefaultReviewFile() throws IOException {
        Path dir = Paths.get(System.getProperty("user.home"), ".practice-tester");
        Files.createDirectories(dir);
        return dir.resolve("review_questions.txt");
    }

    /**
     * Lightweight parse: extracts IDs from blocks that contain "ID:" in the review file.
     */
    public static Set<String> loadExistingIds(Path reviewFile) throws IOException {
        Set<String> ids = new HashSet<>();
        if (reviewFile == null || !Files.exists(reviewFile)) return ids;
        String content = Files.readString(reviewFile, StandardCharsets.UTF_8);
        String[] blocks = content.split("\\n\\s*\\n", -1);
        for (String block : blocks) {
            String trimmed = block.trim();
            if (trimmed.isEmpty()) continue;
            for (String line : trimmed.split("\\n")) {
                line = line.trim();
                if (line.startsWith("ID:")) {
                    String value = line.substring(line.indexOf(':') + 1).trim();
                    if (!value.isEmpty()) ids.add(value);
                    break;
                }
            }
        }
        return ids;
    }

    /**
     * Appends the question's source block only if its ID is not already in the file. Uses a cached set for this run.
     */
    public static void appendIfNotPresent(Path reviewFile, Question q) throws IOException {
        if (reviewFile == null || q == null) return;
        Files.createDirectories(reviewFile.getParent());
        if (cachedIdsPath == null || !cachedIdsPath.equals(reviewFile)) {
            cachedIds = loadExistingIds(reviewFile);
            cachedIdsPath = reviewFile;
        }
        if (cachedIds.contains(q.id())) return;
        String content = q.sourceBlock() + "\n\n";
        Files.writeString(reviewFile, content, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        cachedIds.add(q.id());
    }

    /**
     * Appends the question's source block plus two newlines to the file. Creates file and parent dirs if missing.
     * @deprecated Prefer {@link #appendIfNotPresent} to avoid duplicates.
     */
    @Deprecated
    public static void appendQuestion(Path file, Question q) throws IOException {
        if (file == null || q == null) return;
        Files.createDirectories(file.getParent());
        String content = q.sourceBlock() + "\n\n";
        Files.writeString(file, content, StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }
}
