package com.crossai.repository;

import com.crossai.model.Listing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ListingRepository extends JpaRepository<Listing, Long> {
    
    List<Listing> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    List<Listing> findByUserIdAndPlatformOrderByCreatedAtDesc(Long userId, String platform);
}
