package com.darijadiali.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "phrases")
@Getter
@Setter
@NoArgsConstructor
public class Phrase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Ecriture arabe (facultative). */
    private String arabic;

    /** Darija en lettres latines (3 = ain, 7 = ha, etc.). */
    @Column(nullable = false)
    private String darija;

    /** Prononciation lisible pour un francophone. */
    @Column(nullable = false)
    private String phonetic;

    @Column(nullable = false)
    private String french;
}
