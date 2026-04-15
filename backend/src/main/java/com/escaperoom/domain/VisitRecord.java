package com.escaperoom.domain;

import com.escaperoom.common.BaseEntity;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "visit_records")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VisitRecord extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "theme_id", nullable = false)
    private Theme theme;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(name = "visited_at", nullable = false)
    private LocalDate visitedAt;

    @Column(name = "is_cleared")
    private Boolean cleared;

    @OneToMany(mappedBy = "visitRecord", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<VisitCompanion> companions = new ArrayList<>();

    @Builder
    public VisitRecord(Theme theme, User owner, LocalDate visitedAt, Boolean cleared) {
        if (theme == null) {
            throw new IllegalArgumentException("Theme must not be null");
        }
        if (owner == null) {
            throw new IllegalArgumentException("Owner must not be null");
        }
        if (visitedAt == null) {
            throw new IllegalArgumentException("VisitedAt must not be null");
        }
        this.theme = theme;
        this.owner = owner;
        this.visitedAt = visitedAt;
        this.cleared = cleared;
    }
}
