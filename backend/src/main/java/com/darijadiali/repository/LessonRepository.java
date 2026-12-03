package com.darijadiali.repository;

import com.darijadiali.model.Lesson;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface LessonRepository extends JpaRepository<Lesson, Long> {

    List<Lesson> findByPublishedTrueOrderBySortOrderAsc();

    List<Lesson> findAllByOrderBySortOrderAsc();

    Optional<Lesson> findBySlugAndPublishedTrue(String slug);

    boolean existsBySlug(String slug);

    @Query("select coalesce(max(l.sortOrder), 0) from Lesson l")
    Integer maxSortOrder();
}
