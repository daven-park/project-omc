package com.escaperoom.repository;

import com.escaperoom.domain.VisitRecord;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface VisitRecordRepository extends JpaRepository<VisitRecord, Long> {

  List<VisitRecord> findByOwnerIdOrderByVisitedAtDesc(Long ownerId);

  @Query(
      """
        SELECT DISTINCT vr FROM VisitRecord vr
        LEFT JOIN vr.companions vc
        WHERE vr.owner.id = :userId OR vc.user.id = :userId
        ORDER BY vr.visitedAt DESC
        """)
  List<VisitRecord> findAllByParticipant(@Param("userId") Long userId);
}
