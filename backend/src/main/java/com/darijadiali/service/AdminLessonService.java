package com.darijadiali.service;

import com.darijadiali.dto.LessonDtos.*;
import com.darijadiali.model.*;
import com.darijadiali.repository.LessonProgressRepository;
import com.darijadiali.repository.LessonRepository;
import com.darijadiali.repository.PhraseProgressRepository;
import com.darijadiali.util.SlugUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminLessonService {

    private final LessonRepository lessons;
    private final LessonProgressRepository lessonProgress;
    private final PhraseProgressRepository phraseProgress;

    @Transactional(readOnly = true)
    public List<LessonSummary> list() {
        return lessons.findAllByOrderBySortOrderAsc().stream().map(LessonMapper::toSummary).toList();
    }

    @Transactional(readOnly = true)
    public LessonForm get(Long id) {
        return LessonMapper.toForm(find(id));
    }

    @Transactional
    public LessonForm create(LessonForm form) {
        Lesson lesson = new Lesson();
        lesson.setSlug(SlugUtil.uniqueSlug(form.title(), lessons::existsBySlug));
        lesson.setSortOrder(lessons.maxSortOrder() + 1);
        apply(lesson, form);
        return LessonMapper.toForm(lessons.save(lesson));
    }

    @Transactional
    public LessonForm update(Long id, LessonForm form) {
        Lesson lesson = find(id);
        apply(lesson, form);
        return LessonMapper.toForm(lessons.save(lesson));
    }

    @Transactional
    public void delete(Long id) {
        Lesson lesson = find(id);
        List<Long> phraseIds = lesson.getPhrases().stream().map(Phrase::getId).toList();
        if (!phraseIds.isEmpty()) {
            phraseProgress.deleteByPhraseIds(phraseIds);
        }
        lessonProgress.deleteByLessonId(id);
        lessons.delete(lesson);
    }

    private Lesson find(Long id) {
        return lessons.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Leçon introuvable."));
    }

    private void apply(Lesson lesson, LessonForm form) {
        for (QuestionForm question : form.quiz()) {
            if (!question.options().contains(question.answer())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                        "La bonne réponse de « " + question.prompt() + " » doit correspondre à une option.");
            }
        }
        lesson.setTitle(form.title().trim());
        lesson.setShortDescription(form.description().trim());
        lesson.setLevel(Level.fromCode(form.level()));
        lesson.setCategory(Category.fromCode(form.category()));
        lesson.setDurationMinutes(form.duration());
        lesson.setPublished(form.published());
        syncPhrases(lesson, form.phrases());
        syncQuiz(lesson, form.quiz());
    }

    /** Met a jour les phrases en conservant les ids existants (pour ne pas perdre la progression). */
    private void syncPhrases(Lesson lesson, List<PhraseForm> forms) {
        List<Phrase> current = lesson.getPhrases();
        Map<Long, Phrase> byId = current.stream()
                .filter(p -> p.getId() != null)
                .collect(Collectors.toMap(Phrase::getId, p -> p));

        List<Phrase> next = new ArrayList<>();
        for (PhraseForm form : forms) {
            Phrase phrase = form.id() == null ? null : byId.get(form.id());
            if (phrase == null) {
                phrase = new Phrase();
            }
            phrase.setArabic(form.arabic() == null || form.arabic().isBlank() ? null : form.arabic().trim());
            phrase.setDarija(form.darija().trim());
            phrase.setPhonetic(form.phonetic().trim());
            phrase.setFrench(form.french().trim());
            next.add(phrase);
        }

        Set<Long> keptIds = next.stream().map(Phrase::getId).filter(Objects::nonNull).collect(Collectors.toSet());
        List<Long> removedIds = current.stream()
                .map(Phrase::getId)
                .filter(id -> id != null && !keptIds.contains(id))
                .toList();
        if (!removedIds.isEmpty()) {
            phraseProgress.deleteByPhraseIds(removedIds);
        }

        current.clear();
        current.addAll(next);
    }

    private void syncQuiz(Lesson lesson, List<QuestionForm> forms) {
        List<QuizQuestion> current = lesson.getQuiz();
        Map<Long, QuizQuestion> byId = current.stream()
                .filter(q -> q.getId() != null)
                .collect(Collectors.toMap(QuizQuestion::getId, q -> q));

        List<QuizQuestion> next = new ArrayList<>();
        for (QuestionForm form : forms) {
            QuizQuestion question = form.id() == null ? null : byId.get(form.id());
            if (question == null) {
                question = new QuizQuestion();
            }
            question.setPrompt(form.prompt().trim());
            question.setAnswer(form.answer());
            question.getOptions().clear();
            question.getOptions().addAll(form.options());
            next.add(question);
        }

        current.clear();
        current.addAll(next);
    }
}
