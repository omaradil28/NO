package org.cpts422.orbitbook.controllers;

import jakarta.servlet.http.HttpSession;
import org.cpts422.orbitbook.services.QuizService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

/** UC-10: take the Apollo timeline quiz. All scoring and discount rules are in QuizService. */
@Controller
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @GetMapping("/quiz")
    public String showQuiz(HttpSession session, Model model) {
        Long userId = SessionUser.idOrNull(session);
        if (userId == null) {
            return "redirect:/login";
        }
        model.addAttribute("events", quizService.getEventsToOrder());
        model.addAttribute("eventCount", quizService.getEventCount());
        model.addAttribute("hasDiscount", quizService.hasUnusedDiscount(userId));
        return "quiz";
    }

    @PostMapping("/quiz/submit")
    public String submitQuiz(@RequestParam List<Integer> positions, HttpSession session, Model model) {
        Long userId = SessionUser.idOrNull(session);
        if (userId == null) {
            return "redirect:/login";
        }
        int score = quizService.submitAnswers(userId, positions);
        model.addAttribute("score", score);
        model.addAttribute("eventCount", quizService.getEventCount());
        model.addAttribute("perfect", score == quizService.getEventCount());
        return "quiz-result";
    }
}
