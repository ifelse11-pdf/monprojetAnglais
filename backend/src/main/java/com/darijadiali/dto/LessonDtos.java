package com.darijadiali.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public final class LessonDtos {

    private LessonDtos() {
    }

    // ---------- lecture publique ----------

    public record LessonSummary(Long id, String slug, String title, String description,
                                String level, String category, int duration, boolean published,
                                int phraseCount, int questionCount) {
    }

    public record PhraseDto(Long id, String arabic, String darija, String phonetic, String french) {
    }

    /** Question sans la bonne reponse : la correction se fait cote serveur. */
    public record QuestionDto(Long id, String prompt, List<String> options) {
    }

    public record LessonDetail(Long id, String slug, String title, String description,
                               String level, String category, int duration,
                               List<PhraseDto> phrases, List<QuestionDto> quiz) {
    }

    public record DailyPhraseDto(PhraseDto phrase, String lessonSlug, String lessonTitle) {
    }

    // ---------- quiz ----------

    public record QuizAnswer(Long questionId, String answer) {
    }

    public record QuizSubmission(@NotNull(message = "Les réponses sont obligatoires.") List<QuizAnswer> answers) {
    }

    public record QuizCorrection(Long questionId, String correctAnswer, boolean correct) {
    }

    public record QuizResult(int score, int total, int percent, boolean passed,
                             List<QuizCorrection> corrections) {
    }

    // ---------- administration (lecture + ecriture) ----------

    public record PhraseForm(
            Long id,
            String arabic,
            @NotBlank(message = "Le darija de chaque phrase est obligatoire.") String darija,
            @NotBlank(message = "La prononciation de chaque phrase est obligatoire.") String phonetic,
            @NotBlank(message = "Le français de chaque phrase est obligatoire.") String french) {
    }

    public record QuestionForm(
            Long id,
            @NotBlank(message = "L'énoncé de chaque question est obligatoire.") String prompt,
            @NotNull(message = "Les options sont obligatoires.")
            @Size(min = 2, max = 4, message = "Chaque question doit avoir entre 2 et 4 options.")
            List<@NotBlank(message = "Une option est vide.") String> options,
            @NotBlank(message = "La bonne réponse est obligatoire.") String answer) {
    }

    public record LessonForm(
            Long id,
            @NotBlank(message = "Le titre est obligatoire.") String title,
            @NotBlank(message = "La description est obligatoire.")
            @Size(max = 500, message = "La description ne doit pas dépasser 500 caractères.")
            String description,
            @NotBlank(message = "Le niveau est obligatoire.") String level,
            @NotBlank(message = "La catégorie est obligatoire.") String category,
            @Min(value = 1, message = "La durée minimale est de 1 minute.")
            @Max(value = 120, message = "La durée maximale est de 120 minutes.")
            int duration,
            boolean published,
            @NotEmpty(message = "Ajoutez au moins une phrase.") @Valid List<PhraseForm> phrases,
            @NotEmpty(message = "Ajoutez au moins une question.") @Valid List<QuestionForm> quiz) {
    }
}
