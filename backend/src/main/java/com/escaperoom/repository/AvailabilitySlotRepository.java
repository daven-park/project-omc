package com.escaperoom.repository;

import com.escaperoom.domain.AvailabilitySlot;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AvailabilitySlotRepository extends JpaRepository<AvailabilitySlot, Long> {

    List<AvailabilitySlot> findByThemeIdAndSlotDateOrderBySlotTime(Long themeId, LocalDate slotDate);

    Optional<AvailabilitySlot> findByThemeIdAndSlotDateAndSlotTime(
        Long themeId, LocalDate slotDate, java.time.LocalTime slotTime
    );
}
