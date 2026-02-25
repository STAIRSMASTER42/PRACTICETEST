package com.charlesbaker.practicetester.core;

import com.charlesbaker.practicetester.model.Question;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class QuizSession {

    private final List<Question> questions;
    private int index;
    private int correctCount;
    private boolean submitted;
    private Boolean lastCorrect;
    private Set<String> selection;
    private boolean markedForReview;

    public QuizSession(List<Question> questions) {
        this.questions = questions != null ? new ArrayList<>(questions) : new ArrayList<>();
        this.index = 0;
        this.correctCount = 0;
        this.submitted = false;
        this.lastCorrect = null;
        this.selection = new HashSet<>();
        this.markedForReview = false;
    }

    public Question current() {
        if (questions.isEmpty() || index < 0 || index >= questions.size()) {
            return null;
        }
        return questions.get(index);
    }

    public int getIndex() {
        return index;
    }

    public int getTotal() {
        return questions.size();
    }

    public int getCorrectCount() {
        return correctCount;
    }

    public boolean isSubmitted() {
        return submitted;
    }

    public Boolean getLastCorrect() {
        return lastCorrect;
    }

    public void setMarkedForReview(boolean marked) {
        this.markedForReview = marked;
    }

    public boolean isMarkedForReview() {
        return markedForReview;
    }

    public void setSelection(Set<String> labels) {
        if (submitted) {
            throw new IllegalStateException("Cannot change selection after submit");
        }
        this.selection = labels != null ? new HashSet<>(labels) : new HashSet<>();
    }

    public Set<String> getSelection() {
        return Collections.unmodifiableSet(new HashSet<>(selection));
    }

    /**
     * Grades current selection, sets submitted and lastCorrect, increments correctCount if correct.
     * Returns true if the answer is correct.
     */
    public boolean submit() {
        if (submitted) {
            throw new IllegalStateException("Already submitted");
        }
        Question q = current();
        if (q == null) {
            throw new IllegalStateException("No current question");
        }
        submitted = true;
        lastCorrect = q.isCorrect(selection);
        if (Boolean.TRUE.equals(lastCorrect)) {
            correctCount++;
        }
        return lastCorrect;
    }

    public boolean hasNext() {
        return index + 1 < questions.size();
    }

    /**
     * Advances to next question. Only allowed when submitted. Resets submitted, lastCorrect, selection, markedForReview.
     */
    public void next() {
        if (!submitted) {
            throw new IllegalStateException("Must submit before advancing");
        }
        index++;
        submitted = false;
        lastCorrect = null;
        selection = new HashSet<>();
        markedForReview = false;
    }
}
