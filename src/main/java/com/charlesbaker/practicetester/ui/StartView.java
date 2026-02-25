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
import java.util.List;
import java.util.stream.Collectors;

public class StartView {

    private final Stage stage;
    private final List<Question> mainBank;
    private final Path reviewFile;

    private Scene startScene;
    private ComboBox<String> tagCombo;
    private CheckBox shuffleCheckBox;
    private Label statusLabel;

    public StartView(Stage stage, List<Question> mainBank, Path reviewFile) {
        this.stage = stage;
        this.mainBank = mainBank != null ? new ArrayList<>(mainBank) : new ArrayList<>();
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

        shuffleCheckBox = new CheckBox("Shuffle questions");
        tagCombo = new ComboBox<>();
        List<String> tagOptions = new ArrayList<>();
        tagOptions.add("All");
        mainBank.stream()
                .flatMap(q -> q.tags().stream())
                .distinct()
                .sorted()
                .forEach(tagOptions::add);
        tagCombo.setItems(FXCollections.observableList(tagOptions));
        tagCombo.getSelectionModel().select(0);

        Button startQuizButton = new Button("Start Quiz");
        startQuizButton.setOnAction(e -> startQuiz(false));
        Button startReviewButton = new Button("Start Review Quiz");
        startReviewButton.setOnAction(e -> startQuiz(true));

        statusLabel = new Label();
        statusLabel.setStyle("-fx-font-size: 12px;");
        updateStatus();

        root.getChildren().addAll(
                titleLabel,
                shuffleCheckBox,
                new Label("Tag filter:"),
                tagCombo,
                startQuizButton,
                startReviewButton,
                statusLabel
        );

        return root;
    }

    private void updateStatus() {
        int n = mainBank.size();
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
            questions = filterByTag(mainBank);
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
