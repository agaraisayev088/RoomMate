package com.roommate.service;

import com.roommate.entity.RoommatePost;
import com.roommate.entity.User;
import com.roommate.repository.RoommatePostRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class RoommatePostService {

    private final RoommatePostRepository roommatePostRepository;

    public RoommatePostService(RoommatePostRepository roommatePostRepository) {
        this.roommatePostRepository = roommatePostRepository;
    }

    public List<RoommatePost> findByStudent(Long studentId) {
        return roommatePostRepository.findByStudentIdOrderByCreatedAtDesc(studentId);
    }

    public Optional<RoommatePost> findById(Long id) {
        return roommatePostRepository.findById(id);
    }

    public List<RoommatePost> search(String location, String university, Integer maxBudget) {
        String loc = location == null ? "" : location.trim();
        String uni = university == null ? "" : university.trim();
        return roommatePostRepository.searchPosts(loc, uni, maxBudget);
    }

    public long countAll() {
        return roommatePostRepository.count();
    }

    @Transactional
    public RoommatePost createPost(User student, RoommatePost post) {
        post.setId(null);
        post.setStudent(student);
        post.setTitle(post.getTitle().trim());
        post.setDescription(post.getDescription().trim());
        post.setUniversity(post.getUniversity().trim());
        post.setLocation(post.getLocation().trim());
        if (post.getPreferredGender() == null || post.getPreferredGender().isBlank()) {
            post.setPreferredGender("Fərqi yoxdur");
        }
        return roommatePostRepository.save(post);
    }

    @Transactional
    public RoommatePost updatePost(Long id, User student, RoommatePost updated) {
        RoommatePost existing = roommatePostRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Elan tapılmadı."));

        if (!existing.getStudent().getId().equals(student.getId())) {
            throw new SecurityException("Bu elanı redaktə etmək icazəniz yoxdur.");
        }

        existing.setTitle(updated.getTitle().trim());
        existing.setDescription(updated.getDescription().trim());
        existing.setUniversity(updated.getUniversity().trim());
        existing.setLocation(updated.getLocation().trim());
        existing.setMonthlyBudget(updated.getMonthlyBudget());
        existing.setPreferredGender(
                updated.getPreferredGender() == null || updated.getPreferredGender().isBlank()
                        ? "Fərqi yoxdur"
                        : updated.getPreferredGender().trim()
        );

        return roommatePostRepository.save(existing);
    }

    @Transactional
    public void deletePost(Long id, User student) {
        RoommatePost existing = roommatePostRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Elan tapılmadı."));

        if (!existing.getStudent().getId().equals(student.getId())) {
            throw new SecurityException("Bu elanı silmək icazəniz yoxdur.");
        }

        roommatePostRepository.delete(existing);
    }
}
