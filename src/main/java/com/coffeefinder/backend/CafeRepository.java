package com.coffeefinder.backend;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface CafeRepository extends JpaRepository<Cafe, Long> {
    List<Cafe> findByLatBetweenAndLonBetween(double minLat, double maxLat, double minLon, double maxLon);

    List<Cafe> findByOwnerEmail(String ownerEmail);
    List<Cafe> findByIsVerifiedFalse();

    List<Cafe> findByIsVerifiedTrue();
    Optional<Cafe> findByIdAndIsVerifiedTrue(Long id);
    boolean existsByIdAndIsVerifiedTrue(Long id);
}