package com.darijadiali.service;

import com.darijadiali.dto.LessonDtos.*;
import com.darijadiali.model.AppUser;
import com.darijadiali.model.Lesson;
import com.darijadiali.model.Phrase;
import com.darijadiali.model.QuizQuestion;
import com.darijadiali.repository.LessonRepository;
import com.darijadiali.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class LessonService {

    /** Score minimal (en %) pour valider une leçon. */
    private static final int PASS_PERCENT = 60;

    private final LessonRepository lessons;
    private final ProgressService progressService;

    @Transactional(readOnly = true)
    public List<LessonSummary> list(String level, String category, String query) {
        String needle = SlugUtil.fold(query);
        return lessons.findByPublishedTrueOrderBySortOrderAsc().stream()
                .filter(l -> isBlank(level) || l.getLevel().getCode().equals(level))
                .filter(l -> isBlank(category) || l.getCategory().getCode().equals(category))
                .filter(l -> needle.isBlank() || matches(l, needle))
                .map(LessonMapper::toSummary)
                .toList();
    }

    @Transactional(readOnly = true)
    public LessonDetail get(String slug) {
        return LessonMapper.toDetail(findPublished(slug));
    }

    @Transactional(readOnly = true)
    public DailyPhraseDto dailyPhrase() {
        List<DailyPhraseDto> all = new ArrayList<>();
        for (Lesson lesson : lessons.findByPublishedTrueOrderBySortOrderAsc()) {
            for (Phrase phrase : lesson.getPhrases()) {
                all.add(new DailyPhraseDto(LessonMapper.toPhrase(phrase), lesson.getSlug(), lesson.getTitle()));
            }
        }
        if (all.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Aucune expression disponible.");
        }
        int index = (int) (LocalDate.now().toEpochDay() % all.size());
        return all.get(index);
    }

    /**
     * Corrige le quiz cote serveur. Si l'utilisateur est connecte,
     * sa progression est enregistree ; sinon on renvoie seulement le resultat.
     */
    @Transactional
    public QuizResult submitQuiz(String slug, QuizSubmission submission, AppUser user) {
        Lesson lesson = findPublished(slug);

        Map<Long, String> given = new HashMap<>();
        for (QuizAnswer answer : submission.answers()) {
            given.put(answer.questionId(), answer.answer());
        }

        int score = 0;
        List<QuizCorrection> corrections = new ArrayList<>();
        for (QuizQuestion question : lesson.getQuiz()) {
            boolean correct = question.getAnswer().equals(given.get(question.getId()));
            if (correct) {
                score++;
            }
            corrections.add(new QuizCorrection(question.getId(), question.getAnswer(), correct));
        }

        int total = lesson.getQuiz().size();
        int percent = total == 0 ? 0 : Math.round(score * 100f / total);
        boolean passed = percent >= PASS_PERCENT;

        if (user != null) {
            progressService.recordQuizAttempt(user, lesson, percent, passed);
        }
        return new QuizResult(score, total, percent, passed, corrections);
    }

    private Lesson findPublished(String slug) {
        return lessons.findBySlugAndPublishedTrue(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Leçon introuvable."));
    }

    private boolean matches(Lesson lesson, String needle) {
        if (SlugUtil.fold(lesson.getTitle()).contains(needle)
                || SlugUtil.fold(lesson.getShortDescription()).contains(needle)) {
            return true;
        }
        return lesson.getPhrases().stream().anyMatch(p ->
                SlugUtil.fold(p.getDarija()).contains(needle) || SlugUtil.fold(p.getFrench()).contains(needle));
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
