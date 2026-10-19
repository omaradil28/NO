package org.cpts422.orbitbook.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

import java.time.LocalDate;

/** One attempt at the Apollo timeline quiz. A perfect attempt earns a one-time discount (BR9). */
@Entity
public class QuizResult {

    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne
    private User user;

    private int score;

    private boolean perfect;

    private boolean discountUsed;

    private LocalDate takenOn;

    public QuizResult() {
    }

    public QuizResult(User user, int score, boolean perfect, LocalDate takenOn) {
        this.user = user;
        this.score = score;
        this.perfect = perfect;
        this.takenOn = takenOn;
    }

    public Long getId() {
        return id;
    }

    public User getUser() {
        return user;
    }

    public int getScore() {
        return score;
    }

    public boolean isPerfect() {
        return perfect;
    }

    public boolean isDiscountUsed() {
        return discountUsed;
    }

    public void setDiscountUsed(boolean discountUsed) {
        this.discountUsed = discountUsed;
    }

    public LocalDate getTakenOn() {
        return takenOn;
    }
}
