package com.darijadiali.service;

import com.darijadiali.dto.ProgressDtos.*;
import com.darijadiali.model.*;
import com.darijadiali.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProgressService {

    private static final ZoneId ZONE = ZoneId.of("Africa/Casablanca");

    private final LessonRepository lessons;
    private final PhraseRepository phrases;
    private final AppUserRepository users;
    private final LessonProgressRepository lessonProgress;
    private final PhraseProgressRepository phraseProgress;
    private final DailyActivityRepository activities;

    @Transactional
    public void recordQuizAttempt(AppUser user, Lesson lesson, int percent, boolean passed) {
        LessonProgress progress = lessonProgress.findByUserIdAndLessonId(user.getId(), lesson.getId())
                .orElseGet(() -> {
                    LessonProgress created = new LessonProgress();
                    created.setUser(users.getReferenceById(user.getId()));
                    created.setLesson(lesson);
                    return created;
                });
        progress.setAttempts(progress.getAttempts() + 1);
        progress.setBestPercent(Math.max(progress.getBestPercent(), percent));
        progress.setCompleted(progress.isCompleted() || passed);
        progress.setLastAttemptAt(Instant.now());
        lessonProgress.save(progress);
        touchActivity(user.getId());
    }

    @Transactional(readOnly = true)
    public ProgressOverview overview(AppUser user) {
        List<Lesson> published = lessons.findByPublishedTrueOrderBySortOrderAsc();
        Set<Long> publishedLessonIds = published.stream().map(Lesson::getId).collect(Collectors.toSet());
        Set<Long> publishedPhraseIds = published.stream()
                .flatMap(l -> l.getPhrases().stream())
                .map(Phrase::getId)
                .collect(Collectors.toSet());

        List<LessonStatus> statuses = lessonProgress.findByUserId(user.getId()).stream()
                .filter(lp -> publishedLessonIds.contains(lp.getLesson().getId()))
                .map(lp -> new LessonStatus(lp.getLesson().getId(), lp.getLesson().getSlug(),
                        lp.getBestPercent(), lp.getAttempts(), lp.isCompleted()))
                .toList();

        int completed = (int) statuses.stream().filter(LessonStatus::completed).count();
        int totalLessons = published.size();
        int percent = totalLessons == 0 ? 0 : Math.round(completed * 100f / totalLessons);

        int mastered = (int) phraseProgress.findByUserIdAndMasteredTrue(user.getId()).stream()
                .filter(pp -> publishedPhraseIds.contains(pp.getPhrase().getId()))
                .count();

        return new ProgressOverview(completed, totalLessons, percent, mastered,
                publishedPhraseIds.size(), computeStreak(user.getId()), statuses);
    }

    /** Cartes de revision : les phrases non maitrisees en priorite, melangees. */
    @Transactional(readOnly = true)
    public List<DeckCard> deck(AppUser user, int limit) {
        Set<Long> mastered = user == null ? Set.of()
                : phraseProgress.findByUserIdAndMasteredTrue(user.getId()).stream()
                .map(pp -> pp.getPhrase().getId())
                .collect(Collectors.toSet());

        List<DeckCard> all = new ArrayList<>();
        for (Lesson lesson : lessons.findByPublishedTrueOrderBySortOrderAsc()) {
            for (Phrase phrase : lesson.getPhrases()) {
                all.add(new DeckCard(LessonMapper.toPhrase(phrase), lesson.getTitle(),
                        mastered.contains(phrase.getId())));
            }
        }

        List<DeckCard> pool = all.stream().filter(c -> !c.mastered()).collect(Collectors.toCollection(ArrayList::new));
        if (pool.isEmpty()) {
            pool = new ArrayList<>(all);
        }
        Collections.shuffle(pool);
        return pool.stream().limit(limit).toList();
    }

    @Transactional
    public void setMastery(AppUser user, Long phraseId, boolean mastered) {
        Phrase phrase = phrases.findById(phraseId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Phrase introuvable."));
        PhraseProgress progress = phraseProgress.findByUserIdAndPhraseId(user.getId(), phraseId)
                .orElseGet(() -> {
                    PhraseProgress created = new PhraseProgress();
                    created.setUser(users.getReferenceById(user.getId()));
                    created.setPhrase(phrase);
                    return created;
                });
        progress.setMastered(mastered);
        progress.setReviewedAt(Instant.now());
        phraseProgress.save(progress);
        touchActivity(user.getId());
    }

    private void touchActivity(Long userId) {
        LocalDate today = LocalDate.now(ZONE);
        if (!activities.existsByUserIdAndActivityDate(userId, today)) {
            DailyActivity activity = new DailyActivity();
            activity.setUser(users.getReferenceById(userId));
            activity.setActivityDate(today);
            activities.save(activity);
        }
    }

    /** Nombre de jours consecutifs d'activite (aujourd'hui ou hier compris). */
    private int computeStreak(Long userId) {
        List<LocalDate> dates = activities.findDatesDesc(userId);
        if (dates.isEmpty()) {
            return 0;
        }
        LocalDate today = LocalDate.now(ZONE);
        LocalDate cursor;
        if (dates.get(0).equals(today)) {
            cursor = today;
        } else if (dates.get(0).equals(today.minusDays(1))) {
            cursor = today.minusDays(1);
        } else {
            return 0;
        }
        int streak = 0;
        for (LocalDate date : dates) {
            if (date.equals(cursor)) {
                streak++;
                cursor = cursor.minusDays(1);
            } else if (date.isBefore(cursor)) {
                break;
            }
        }
        return streak;
    }
}
