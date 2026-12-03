package com.darijadiali.repository;

import com.darijadiali.model.DailyActivity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface DailyActivityRepository extends JpaRepository<DailyActivity, Long> {

    boolean existsByUserIdAndActivityDate(Long userId, LocalDate activityDate);

    @Query("select d.activityDate from DailyActivity d where d.user.id = :userId order by d.activityDate desc")
    List<LocalDate> findDatesDesc(@Param("userId") Long userId);
}
