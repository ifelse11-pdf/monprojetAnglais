package com.darijadiali.service;

import com.darijadiali.dto.LessonDtos.*;
import com.darijadiali.model.Lesson;
import com.darijadiali.model.Phrase;
import com.darijadiali.model.QuizQuestion;

import java.util.ArrayList;
import java.util.List;

final class LessonMapper {

    private LessonMapper() {
    }

    static LessonSummary toSummary(Lesson l) {
        return new LessonSummary(l.getId(), l.getSlug(), l.getTitle(), l.getShortDescription(),
                l.getLevel().getCode(), l.getCategory().getCode(), l.getDurationMinutes(), l.isPublished(),
                l.getPhrases().size(), l.getQuiz().size());
    }

    static PhraseDto toPhrase(Phrase p) {
        return new PhraseDto(p.getId(), p.getArabic(), p.getDarija(), p.getPhonetic(), p.getFrench());
    }

    static LessonDetail toDetail(Lesson l) {
        List<PhraseDto> phrases = l.getPhrases().stream().map(LessonMapper::toPhrase).toList();
        List<QuestionDto> quiz = l.getQuiz().stream()
                .map(q -> new QuestionDto(q.getId(), q.getPrompt(), new ArrayList<>(q.getOptions())))
                .toList();
        return new LessonDetail(l.getId(), l.getSlug(), l.getTitle(), l.getShortDescription(),
                l.getLevel().getCode(), l.getCategory().getCode(), l.getDurationMinutes(), phrases, quiz);
    }

    /** Version complete, avec les bonnes reponses, reservee a l'administration. */
    static LessonForm toForm(Lesson l) {
        List<PhraseForm> phrases = l.getPhrases().stream()
                .map(p -> new PhraseForm(p.getId(), p.getArabic(), p.getDarija(), p.getPhonetic(), p.getFrench()))
                .toList();
        List<QuestionForm> quiz = l.getQuiz().stream()
                .map((QuizQuestion q) -> new QuestionForm(q.getId(), q.getPrompt(), new ArrayList<>(q.getOptions()), q.getAnswer()))
                .toList();
        return new LessonForm(l.getId(), l.getTitle(), l.getShortDescription(), l.getLevel().getCode(),
                l.getCategory().getCode(), l.getDurationMinutes(), l.isPublished(), phrases, quiz);
    }
}
