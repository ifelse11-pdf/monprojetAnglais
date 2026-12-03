package com.darijadiali.controller;

import com.darijadiali.dto.LessonDtos.*;
import com.darijadiali.model.AppUser;
import com.darijadiali.service.LessonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LessonController {

    private final LessonService lessonService;

    @GetMapping("/lessons")
    public List<LessonSummary> list(@RequestParam(required = false) String level,
                                    @RequestParam(required = false) String category,
                                    @RequestParam(name = "q", required = false) String query) {
        return lessonService.list(level, category, query);
    }

    @GetMapping("/lessons/{slug}")
    public LessonDetail get(@PathVariable String slug) {
        return lessonService.get(slug);
    }

    @PostMapping("/lessons/{slug}/quiz")
    public QuizResult submitQuiz(@PathVariable String slug,
                                 @Valid @RequestBody QuizSubmission submission,
                                 @AuthenticationPrincipal AppUser user) {
        return lessonService.submitQuiz(slug, submission, user);
    }

    @GetMapping("/phrases/daily")
    public DailyPhraseDto dailyPhrase() {
        return lessonService.dailyPhrase();
    }
}
