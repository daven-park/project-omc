package com.escaperoom.domain;

import com.escaperoom.common.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "themes")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Theme extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "store_id", nullable = false)
    private Store store;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(length = 50)
    private String genre;

    @Column
    private Integer difficulty;

    @Column(name = "min_players")
    private Integer minPlayers;

    @Column(name = "max_players")
    private Integer maxPlayers;

    @Column(name = "duration_min")
    private Integer durationMin;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Builder
    public Theme(Store store, String name, String genre, Integer difficulty,
                 Integer minPlayers, Integer maxPlayers, Integer durationMin,
                 String imageUrl, String description) {
        if (store == null) {
            throw new IllegalArgumentException("Store must not be null");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Theme name must not be blank");
        }
        if (difficulty != null && (difficulty < 1 || difficulty > 5)) {
            throw new IllegalArgumentException("Difficulty must be between 1 and 5");
        }
        this.store = store;
        this.name = name;
        this.genre = genre;
        this.difficulty = difficulty;
        this.minPlayers = minPlayers;
        this.maxPlayers = maxPlayers;
        this.durationMin = durationMin;
        this.imageUrl = imageUrl;
        this.description = description;
    }
}
