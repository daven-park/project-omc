package com.escaperoom.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "availability_slots",
    uniqueConstraints = @UniqueConstraint(columnNames = {"theme_id", "slot_date", "slot_time"})
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AvailabilitySlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "theme_id", nullable = false)
    private Theme theme;

    @Column(name = "slot_date", nullable = false)
    private LocalDate slotDate;

    @Column(name = "slot_time", nullable = false)
    private LocalTime slotTime;

    @Column(nullable = false)
    private boolean available;

    @Column(name = "crawled_at", nullable = false)
    private OffsetDateTime crawledAt;

    @Builder
    public AvailabilitySlot(Theme theme, LocalDate slotDate, LocalTime slotTime,
                            boolean available, OffsetDateTime crawledAt) {
        if (theme == null) {
            throw new IllegalArgumentException("Theme must not be null");
        }
        if (slotDate == null || slotTime == null) {
            throw new IllegalArgumentException("Slot date and time must not be null");
        }
        this.theme = theme;
        this.slotDate = slotDate;
        this.slotTime = slotTime;
        this.available = available;
        this.crawledAt = crawledAt != null ? crawledAt : OffsetDateTime.now();
    }

    public void updateAvailability(boolean available) {
        this.available = available;
        this.crawledAt = OffsetDateTime.now();
    }
}
