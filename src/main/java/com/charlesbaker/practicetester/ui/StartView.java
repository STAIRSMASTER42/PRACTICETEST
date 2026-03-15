package com.charlesbaker.practicetester.ui;

import com.charlesbaker.practicetester.core.QuizSession;
import com.charlesbaker.practicetester.io.QuestionParser;
import com.charlesbaker.practicetester.io.ReviewWriter;
import com.charlesbaker.practicetester.model.Question;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class StartView {

    private final Stage stage;
    private final Map<String, List<Question>> questionBanks;
    private final Path reviewFile;

    private Scene startScene;
    private ComboBox<String> bankCombo;
    private ComboBox<String> tagCombo;
    private CheckBox shuffleCheckBox;
    private Label statusLabel;

    public StartView(Stage stage, Map<String, List<Question>> questionBanks, Path reviewFile) {
        this.stage = stage;
        this.questionBanks = questionBanks != null ? new LinkedHashMap<>(questionBanks) : new LinkedHashMap<>();
        this.reviewFile = reviewFile;
    }

    public void setStartScene(Scene startScene) {
        this.startScene = startScene;
    }

    public Parent buildRoot() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(30));
        root.setAlignment(Pos.TOP_CENTER);

        Label titleLabel = new Label("Practice Tester");
        titleLabel.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        bankCombo = new ComboBox<>(FXCollections.observableArrayList(questionBanks.keySet()));
        if (!questionBanks.isEmpty()) {
            bankCombo.getSelectionModel().select(0);
        }
        bankCombo.setOnAction(e -> updateTagsAndStatus());

        shuffleCheckBox = new CheckBox("Shuffle questions");
        tagCombo = new ComboBox<>();
        tagCombo.setOnAction(e -> updateStatus());

        updateTagsAndStatus();

        Button startQuizButton = new Button("Start Quiz");
        startQuizButton.setOnAction(e -> startQuiz(false));
        Button startReviewButton = new Button("Start Review Quiz");
        startReviewButton.setOnAction(e -> startQuiz(true));

        statusLabel = new Label();
        statusLabel.setStyle("-fx-font-size: 12px;");

        root.getChildren().addAll(
                titleLabel,
                new Label("Question bank:"),
                bankCombo,
                shuffleCheckBox,
                new Label("Tag filter:"),
                tagCombo,
                startQuizButton,
                startReviewButton,
                statusLabel
        );

        return root;
    }

    private List<Question> getCurrentBankQuestions() {
        String key = bankCombo.getSelectionModel().getSelectedItem();
        if (key == null) return new ArrayList<>();
        return questionBanks.getOrDefault(key, new ArrayList<>());
    }

    private void updateTagsAndStatus() {
        List<Question> bank = getCurrentBankQuestions();
        List<String> tagOptions = new ArrayList<>();
        tagOptions.add("All");
        bank.stream()
                .flatMap(q -> q.tags().stream())
                .distinct()
                .sorted()
                .forEach(tagOptions::add);
        tagCombo.setItems(FXCollections.observableList(tagOptions));
        tagCombo.getSelectionModel().select(0);
        updateStatus();
    }

    private void updateStatus() {
        List<Question> bank = getCurrentBankQuestions();
        int n = bank.size();
        String pathStr = reviewFile != null ? reviewFile.toString() : "(none)";
        statusLabel.setText("Loaded " + n + " question(s).\nReview file: " + pathStr);
    }

    private List<Question> filterByTag(List<Question> questions) {
        String selected = tagCombo.getSelectionModel().getSelectedItem();
        if (selected == null || "All".equals(selected)) return new ArrayList<>(questions);
        return questions.stream()
                .filter(q -> q.tags().contains(selected))
                .collect(Collectors.toList());
    }

    private List<Question> maybeShuffle(List<Question> list) {
        if (shuffleCheckBox.isSelected()) {
            ArrayList<Question> copy = new ArrayList<>(list);
            Collections.shuffle(copy);
            return copy;
        }
        return list;
    }

    private void startQuiz(boolean reviewMode) {
        List<Question> questions;
        if (reviewMode) {
            try {
                questions = new QuestionParser().parseQuestions(reviewFile);
            } catch (IOException ex) {
                showAlert("Could not load review file: " + ex.getMessage());
                return;
            } catch (Exception ex) {
                showAlert("Parse error in review file: " + ex.getMessage());
                return;
            }
            if (questions == null || questions.isEmpty()) {
                showAlert("No review questions yet. Mark some questions for review first.");
                return;
            }
            questions = filterByTag(questions);
            if (questions.isEmpty()) {
                showAlert("No review questions match the selected tag.");
                return;
            }
        } else {
            questions = filterByTag(getCurrentBankQuestions());
            if (questions.isEmpty()) {
                showAlert("No questions match the selected tag.");
                return;
            }
        }
        questions = maybeShuffle(questions);

        QuizSession session = new QuizSession(questions);
        Runnable onFinish = () -> { if (startScene != null) stage.setScene(startScene); };
        QuizView quizView = new QuizView(session, reviewFile, stage, onFinish);
        Scene quizScene = new Scene(quizView.buildRoot(), 600, 450);
        stage.setScene(quizScene);
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Practice Tester");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
