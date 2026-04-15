package com.escaperoom.repository;

import com.escaperoom.domain.Review;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ReviewRepository extends JpaRepository<Review, Long> {

    Page<Review> findByThemeId(Long themeId, Pageable pageable);

    List<Review> findByUserId(Long userId);

    @Query("""
        SELECT AVG(r.rating) FROM Review r
        WHERE r.theme.id = :themeId
        """)
    Double findAverageRatingByThemeId(@Param("themeId") Long themeId);

    long countByThemeId(Long themeId);
}
