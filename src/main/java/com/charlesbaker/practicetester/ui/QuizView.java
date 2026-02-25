package com.charlesbaker.practicetester.ui;

import com.charlesbaker.practicetester.core.QuizSession;
import com.charlesbaker.practicetester.io.ReviewWriter;
import com.charlesbaker.practicetester.model.Choice;
import com.charlesbaker.practicetester.model.Question;
import com.charlesbaker.practicetester.model.QuestionType;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class QuizView {

    private final QuizSession session;
    private final Path reviewFile;
    private final Stage stage;
    private final Runnable onFinish;

    private VBox root;
    private Label headerLabel;
    private Label promptLabel;
    private VBox choicesBox;
    private CheckBox markForReviewCheckBox;
    private Button submitButton;
    private Button nextButton;
    private Label feedbackLabel;
    private ToggleGroup radioGroup;
    private List<CheckBox> sallCheckBoxes;
    private Label explanationLabel;

    public QuizView(QuizSession session, Path reviewFile, Stage stage, Runnable onFinish) {
        this.session = session;
        this.reviewFile = reviewFile;
        this.stage = stage;
        this.onFinish = onFinish != null ? onFinish : stage::close;
    }

    public Parent buildRoot() {
        root = new VBox(12);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.TOP_LEFT);

        headerLabel = new Label();
        headerLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        promptLabel = new Label();
        promptLabel.setWrapText(true);
        promptLabel.setStyle("-fx-font-size: 16px;");
        promptLabel.setMaxWidth(Double.MAX_VALUE);

        choicesBox = new VBox(8);
        choicesBox.setPadding(new Insets(8, 0, 8, 0));

        HBox bottomRow = new HBox(15);
        bottomRow.setAlignment(Pos.CENTER_LEFT);
        markForReviewCheckBox = new CheckBox("Mark for review");
        markForReviewCheckBox.setOnAction(e -> session.setMarkedForReview(markForReviewCheckBox.isSelected()));

        submitButton = new Button("Submit");
        nextButton = new Button("Next");
        nextButton.setDisable(true);
        feedbackLabel = new Label();
        feedbackLabel.setStyle("-fx-font-weight: bold;");

        submitButton.setOnAction(e -> onSubmit());
        nextButton.setOnAction(e -> onNext());

        explanationLabel = new Label();
        explanationLabel.setWrapText(true);
        explanationLabel.setVisible(false);
        explanationLabel.setManaged(false);
        explanationLabel.setStyle("-fx-font-size: 14px; -fx-padding: 8 0 0 0;");
        explanationLabel.setMaxWidth(Double.MAX_VALUE);

        bottomRow.getChildren().addAll(markForReviewCheckBox, submitButton, nextButton, feedbackLabel);

        root.getChildren().addAll(headerLabel, promptLabel, choicesBox, explanationLabel, bottomRow);
        VBox.setVgrow(promptLabel, Priority.SOMETIMES);
        VBox.setVgrow(choicesBox, Priority.ALWAYS);

        refresh();
        return root;
    }

    private void refresh() {
        Question q = session.current();
        if (q == null) {
            return;
        }

        int total = session.getTotal();
        int idx = session.getIndex() + 1;
        headerLabel.setText("Question " + idx + " / " + total);
        promptLabel.setText(q.prompt());

        // Reset background and explanation
        root.setBackground(new Background(new BackgroundFill(Color.web("#f4f4f4"), CornerRadii.EMPTY, Insets.EMPTY)));
        feedbackLabel.setText("");
        feedbackLabel.setVisible(false);
        explanationLabel.setText("");
        explanationLabel.setVisible(false);
        explanationLabel.setManaged(false);

        // Choices
        choicesBox.getChildren().clear();
        radioGroup = null;
        sallCheckBoxes = new ArrayList<>();

        if (q.type() == QuestionType.SALL) {
            for (Choice c : q.choices()) {
                CheckBox cb = new CheckBox(c.label() + ") " + c.text());
                cb.setUserData(c.label());
                cb.setDisable(session.isSubmitted());
                sallCheckBoxes.add(cb);
                choicesBox.getChildren().add(cb);
            }
        } else {
            radioGroup = new ToggleGroup();
            for (Choice c : q.choices()) {
                RadioButton rb = new RadioButton(c.label() + ") " + c.text());
                rb.setToggleGroup(radioGroup);
                rb.setUserData(c.label());
                rb.setDisable(session.isSubmitted());
                choicesBox.getChildren().add(rb);
            }
        }

        markForReviewCheckBox.setSelected(session.isMarkedForReview());
        markForReviewCheckBox.setDisable(false);

        submitButton.setDisable(session.isSubmitted());
        nextButton.setDisable(!session.isSubmitted());

        if (session.isSubmitted()) {
            for (javafx.scene.Node n : choicesBox.getChildren()) {
                n.setDisable(true);
            }
            Boolean correct = session.getLastCorrect();
            if (correct != null) {
                feedbackLabel.setVisible(true);
                feedbackLabel.setText(correct ? "Correct!" : "Incorrect!");
                feedbackLabel.setTextFill(correct ? Color.DARKGREEN : Color.DARKRED);
            }
            if (!session.hasNext()) {
                nextButton.setText("Finish");
            }
        } else {
            nextButton.setText("Next");
        }
    }

    private Set<String> readSelectionFromUI() {
        Set<String> selected = new HashSet<>();
        Question q = session.current();
        if (q == null) return selected;
        if (q.type() == QuestionType.SALL) {
            for (CheckBox cb : sallCheckBoxes) {
                if (cb.isSelected()) {
                    selected.add((String) cb.getUserData());
                }
            }
        } else if (radioGroup != null && radioGroup.getSelectedToggle() != null) {
            Object data = radioGroup.getSelectedToggle().getUserData();
            if (data != null) selected.add((String) data);
        }
        return selected;
    }

    private void onSubmit() {
        Set<String> selected = readSelectionFromUI();
        session.setSelection(selected);
        boolean correct = session.submit();

        for (javafx.scene.Node n : choicesBox.getChildren()) {
            n.setDisable(true);
        }
        submitButton.setDisable(true);
        nextButton.setDisable(false);

        Color bg = correct ? Color.web("#c8e6c9") : Color.web("#ffcdd2");
        root.setBackground(new Background(new BackgroundFill(bg, CornerRadii.EMPTY, Insets.EMPTY)));

        feedbackLabel.setVisible(true);
        feedbackLabel.setText(correct ? "Correct!" : "Incorrect!");
        feedbackLabel.setTextFill(correct ? Color.DARKGREEN : Color.DARKRED);

        String explanation = session.current().explanation();
        if (explanation != null && !explanation.isBlank()) {
            explanationLabel.setText("Explanation: " + explanation);
            explanationLabel.setVisible(true);
            explanationLabel.setManaged(true);
        }

        if (!session.hasNext()) {
            nextButton.setText("Finish");
        }
    }

    private void onNext() {
        if (session.isMarkedForReview()) {
            try {
                ReviewWriter.appendIfNotPresent(reviewFile, session.current());
            } catch (IOException ex) {
                Alert alert = new Alert(Alert.AlertType.WARNING);
                alert.setTitle("Review export");
                alert.setHeaderText("Could not write review file");
                alert.setContentText(ex.getMessage());
                alert.showAndWait();
            }
        }
        if (session.hasNext()) {
            session.next();
            refresh();
        } else {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Quiz complete");
            alert.setHeaderText("Score: " + session.getCorrectCount() + " / " + session.getTotal());
            alert.setContentText("Thanks for practicing!");
            alert.showAndWait();
            onFinish.run();
        }
    }
}
