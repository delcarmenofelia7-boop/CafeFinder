package com.coffeefinder.backend;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.transaction.annotation.Transactional;

public interface FavoriteRepository extends JpaRepository<Favorite, Long> {
    List<Favorite> findByUserEmail(String userEmail);
    Optional<Favorite> findByUserEmailAndCafeId(String userEmail, Long cafeId);
    
    // ADD THIS LINE:
    @Transactional
    void deleteByCafeId(Long cafeId);
    
}