package com.roommate.repository;

import com.roommate.entity.RoommatePost;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface RoommatePostRepository extends JpaRepository<RoommatePost, Long> {

    List<RoommatePost> findByStudentIdOrderByCreatedAtDesc(Long studentId);

    List<RoommatePost> findAllByOrderByCreatedAtDesc();

    @Query("""
            SELECT p FROM RoommatePost p
            WHERE (:location = '' OR LOWER(p.location) LIKE LOWER(CONCAT('%', :location, '%')))
              AND (:university = '' OR LOWER(p.university) LIKE LOWER(CONCAT('%', :university, '%')))
              AND (:maxBudget IS NULL OR p.monthlyBudget <= :maxBudget)
            ORDER BY p.createdAt DESC
            """)
    List<RoommatePost> searchPosts(
            @Param("location") String location,
            @Param("university") String university,
            @Param("maxBudget") Integer maxBudget
    );
}
