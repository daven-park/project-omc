package com.escaperoom.domain;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "visit_companions",
    uniqueConstraints = @UniqueConstraint(columnNames = {"visit_record_id", "user_id"})
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class VisitCompanion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "visit_record_id", nullable = false)
    private VisitRecord visitRecord;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Builder
    public VisitCompanion(VisitRecord visitRecord, User user) {
        if (visitRecord == null) {
            throw new IllegalArgumentException("VisitRecord must not be null");
        }
        if (user == null) {
            throw new IllegalArgumentException("User must not be null");
        }
        this.visitRecord = visitRecord;
        this.user = user;
    }
}
