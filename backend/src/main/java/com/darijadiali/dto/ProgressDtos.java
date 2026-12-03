package com.darijadiali.dto;

import com.darijadiali.dto.LessonDtos.PhraseDto;

import java.util.List;

public final class ProgressDtos {

    private ProgressDtos() {
    }

    public record LessonStatus(Long lessonId, String slug, int bestPercent, int attempts, boolean completed) {
    }

    public record ProgressOverview(int completedLessons, int totalLessons, int percent,
                                   int masteredPhrases, int totalPhrases, int streak,
                                   List<LessonStatus> lessons) {
    }

    public record MasteryRequest(boolean mastered) {
    }

    public record DeckCard(PhraseDto phrase, String lessonTitle, boolean mastered) {
    }
}
