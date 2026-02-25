package com.charlesbaker.practicetester;

import com.charlesbaker.practicetester.io.QuestionParser;
import com.charlesbaker.practicetester.io.ReviewWriter;
import com.charlesbaker.practicetester.model.Question;
import com.charlesbaker.practicetester.ui.StartView;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

public class PracticeTesterApp extends Application {

    @Override
    public void start(Stage stage) {
        List<Question> questions;
        try {
            questions = new QuestionParser().parseQuestions();
        } catch (IOException e) {
            showAlert(stage, "Could not load questions file: " + e.getMessage());
            return;
        } catch (Exception e) {
            showAlert(stage, "Parse error: " + e.getMessage());
            return;
        }

        if (questions == null || questions.isEmpty()) {
            showAlert(stage, "No questions found");
            return;
        }

        Path reviewFile;
        try {
            reviewFile = ReviewWriter.getDefaultReviewFile();
        } catch (IOException e) {
            showAlert(stage, "Could not create review directory: " + e.getMessage());
            return;
        }

        StartView startView = new StartView(stage, questions, reviewFile);
        Scene startScene = new Scene(startView.buildRoot(), 500, 400);
        startView.setStartScene(startScene);

        stage.setTitle("Practice Tester");
        stage.setScene(startScene);
        stage.show();
    }

    private void showAlert(Stage stage, String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText("Practice Tester");
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
