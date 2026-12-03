package com.darijadiali.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "phrase_progress",
        uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "phrase_id"}))
@Getter
@Setter
@NoArgsConstructor
public class PhraseProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id")
    private AppUser user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "phrase_id")
    private Phrase phrase;

    private boolean mastered;

    private Instant reviewedAt = Instant.now();
}
