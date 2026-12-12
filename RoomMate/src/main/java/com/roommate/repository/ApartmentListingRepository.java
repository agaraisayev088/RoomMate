package com.roommate.repository;

import com.roommate.entity.ApartmentListing;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ApartmentListingRepository extends JpaRepository<ApartmentListing, Long> {

    List<ApartmentListing> findByOwnerIdOrderByCreatedAtDesc(Long ownerId);

    List<ApartmentListing> findAllByOrderByCreatedAtDesc();

    @Query("""
            SELECT a FROM ApartmentListing a
            WHERE (:location = '' OR LOWER(a.location) LIKE LOWER(CONCAT('%', :location, '%'))
                   OR LOWER(a.address) LIKE LOWER(CONCAT('%', :location, '%')))
              AND (:maxRent IS NULL OR a.monthlyRent <= :maxRent)
              AND (:roomCount IS NULL OR a.roomCount = :roomCount)
            ORDER BY a.createdAt DESC
            """)
    List<ApartmentListing> searchApartments(
            @Param("location") String location,
            @Param("maxRent") Integer maxRent,
            @Param("roomCount") Integer roomCount
    );
}
