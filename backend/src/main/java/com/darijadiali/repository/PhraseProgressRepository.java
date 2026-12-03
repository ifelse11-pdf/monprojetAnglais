package com.darijadiali.repository;

import com.darijadiali.model.PhraseProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PhraseProgressRepository extends JpaRepository<PhraseProgress, Long> {

    List<PhraseProgress> findByUserIdAndMasteredTrue(Long userId);

    Optional<PhraseProgress> findByUserIdAndPhraseId(Long userId, Long phraseId);

    @Modifying
    @Query("delete from PhraseProgress pp where pp.phrase.id in :ids")
    void deleteByPhraseIds(@Param("ids") Collection<Long> ids);
}
