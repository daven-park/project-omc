package com.escaperoom.repository;

import com.escaperoom.domain.Theme;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ThemeRepository extends JpaRepository<Theme, Long> {

    List<Theme> findByStoreId(Long storeId);

    @Query("""
        SELECT t FROM Theme t
        JOIN t.store s
        WHERE s.region = :region
        """)
    List<Theme> findByRegion(@Param("region") String region);

    @Query("""
        SELECT t FROM Theme t
        JOIN t.store s
        WHERE s.region = :region AND s.district = :district
        """)
    List<Theme> findByRegionAndDistrict(
        @Param("region") String region,
        @Param("district") String district
    );
}
