package com.darijadiali.repository;

import com.darijadiali.model.LessonProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {

    List<LessonProgress> findByUserId(Long userId);

    Optional<LessonProgress> findByUserIdAndLessonId(Long userId, Long lessonId);

    @Modifying
    @Query("delete from LessonProgress lp where lp.lesson.id = :lessonId")
    void deleteByLessonId(@Param("lessonId") Long lessonId);
}
