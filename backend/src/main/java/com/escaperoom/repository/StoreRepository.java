package com.escaperoom.repository;

import com.escaperoom.domain.Store;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StoreRepository extends JpaRepository<Store, Long> {

    List<Store> findByRegion(String region);

    List<Store> findByRegionAndDistrict(String region, String district);
}
